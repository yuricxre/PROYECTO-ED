import re
import os
import sys


def get_default_return(return_type):
    """Devuelve una sentencia return válida para que el código Java compile."""
    t = return_type.strip()
    if t == "void":
        return ""
    if t in ("int", "long", "short", "byte"):
        return "        return 0;\n"
    if t in ("double", "float"):
        return "        return 0.0;\n"
    if t == "boolean":
        return "        return false;\n"
    if t == "char":
        return "        return '\\0';\n"
    return "        return null;\n"


def generate_java_code(puml_content, output_dir="src/main/java"):
    java_code_map = {}
    current_package = None

    # --- 1. Identificar paquete ---
    package_match = re.search(r'package\s+"?([\w\.]+)"?', puml_content)
    if package_match:
        current_package = package_match.group(1)
        package_path = current_package.replace('.', os.sep)
        target_output_dir = os.path.join(output_dir, package_path)
    else:
        target_output_dir = output_dir

    os.makedirs(target_output_dir, exist_ok=True)

    # --- 2. Parsear Clases, Interfaces y Enums (soportando {abstract}/{static} internos) ---
    item_pattern = re.compile(
        r'(?P<modifiers>abstract)?\s*(?P<type>class|interface|enum)\s+(?P<name>\w+)\s*'
        r'(?:extends\s+(?P<extends>[\w,\s]+))?\s*'
        r'(?:implements\s+(?P<implements>[\w,\s]+))?\s*\{(?P<body>(?:[^{}]|\{[^{}]*\})*)\}',
        re.DOTALL | re.IGNORECASE
    )

    # Relaciones externas: Padre <|-- Hijo  y  Hijo --|> Padre
    herencia_izq = re.findall(r'(\w+)\s*<\|\-\-\s*(\w+)', puml_content)
    herencia_der = re.findall(r'(\w+)\s*\-\-\|>\s*(\w+)', puml_content)

    impl_izq = re.findall(r'(\w+)\s*<\|\.\.\s*(\w+)', puml_content)
    impl_der = re.findall(r'(\w+)\s*\.\.\|>\s*(\w+)', puml_content)

    parsed_items = {}
    for match in item_pattern.finditer(puml_content):
        modifiers = match.group('modifiers')
        item_type = match.group('type').lower()
        item_name = match.group('name')
        item_body = match.group('body').strip()
        explicit_extends = match.group('extends')
        explicit_implements = match.group('implements')

        parsed_items[item_name] = {
            'type': item_type,
            'is_abstract': bool(modifiers and modifiers.lower() == 'abstract'),
            'body': item_body,
            'extends': [e.strip() for e in explicit_extends.split(',')] if explicit_extends else [],
            'implements': [i.strip() for i in explicit_implements.split(',')] if explicit_implements else [],
        }

    # Aplicar herencia (Parent <|-- Child)
    for parent, child in herencia_izq:
        if child in parsed_items and parent not in parsed_items[child]['extends']:
            parsed_items[child]['extends'].append(parent)
    for child, parent in herencia_der:
        if child in parsed_items and parent not in parsed_items[child]['extends']:
            parsed_items[child]['extends'].append(parent)

    # Aplicar interfaces (Interface <|.. Implementer)
    for interface_name, implementer in impl_izq:
        if implementer in parsed_items and interface_name not in parsed_items[implementer]['implements']:
            parsed_items[implementer]['implements'].append(interface_name)
    for implementer, interface_name in impl_der:
        if implementer in parsed_items and interface_name not in parsed_items[implementer]['implements']:
            parsed_items[implementer]['implements'].append(interface_name)

    # --- 3. Generar código Java ---
    for item_name, item_data in parsed_items.items():
        item_type = item_data['type']
        is_class_abstract = item_data['is_abstract']
        item_body = item_data['body']
        extends_list = item_data['extends']
        implements_list = item_data['implements']

        java_output = ""
        if current_package:
            java_output += f"package {current_package};\n\n"

        if item_type == "class":
            abstract_modifier = "abstract " if is_class_abstract else ""
            java_output += f"public {abstract_modifier}class {item_name}"
            if extends_list:
                java_output += f" extends {extends_list[0]}"
            if implements_list:
                java_output += f" implements {', '.join(implements_list)}"
            java_output += " {\n"
        elif item_type == "interface":
            java_output += f"public interface {item_name}"
            if extends_list:
                java_output += f" extends {', '.join(extends_list)}"
            java_output += " {\n"
        elif item_type == "enum":
            java_output += f"public enum {item_name} {{\n"
            enum_values = [
                v.strip() for v in item_body.split('\n')
                if v.strip() and not v.strip().startswith(('--', '==', '..'))
            ]
            if enum_values:
                java_output += "    " + ",\n    ".join(enum_values) + ";\n"
            java_output += "}\n"
            java_code_map[item_name] = java_output
            continue

        # Procesar atributos y métodos
        for raw_line in item_body.split('\n'):
            line = raw_line.strip()
            # Ignorar líneas vacías o separadores de PlantUML (--, ==, __, ..)
            if not line or re.match(r'^[-=_.]{2,}.*$', line):
                continue

            # Detectar modificadores {abstract}, {static} o *
            is_member_abstract = '{abstract}' in line or '*' in line
            is_member_static = '{static}' in line
            line = re.sub(r'\{(?:abstract|static)\}|\*', '', line).strip()

            # Detectar visibilidad si está presente
            explicit_visibility = None
            if line and line[0] in ('+', '#', '-', '~'):
                vis_char = line[0]
                if vis_char == '+':
                    explicit_visibility = "public"
                elif vis_char == '#':
                    explicit_visibility = "protected"
                elif vis_char == '-':
                    explicit_visibility = "private"
                elif vis_char == '~':
                    explicit_visibility = ""
                line = line[1:].strip()

            static_kw = "static " if is_member_static else ""

            # 1) Intentar coincidir con MÉTODO (soporta paréntesis con o sin espacios y retorno opcional)
            # Formato UML: nombre(param: Tipo) : Retorno  o  nombre(param: Tipo) Retorno
            method_uml = re.match(
                r'^(?P<name>\w+)\s*\((?P<params>.*?)\)\s*(?::?\s*(?P<return_type>[\w\.<>\[\],\s]+?))?$',
                line
            )
            # Formato Java dentro de UML: Retorno nombre(Tipo param)
            method_java = re.match(
                r'^(?P<return_type>[\w\.<>\[\]]+)\s+(?P<name>\w+)\s*\((?P<params>.*?)\)$',
                line
            )

            if method_uml or method_java:
                m = method_uml if method_uml else method_java
                visibility = explicit_visibility if explicit_visibility is not None else "public"
                vis_prefix = f"{visibility} " if visibility else ""
                method_name = m.group('name')
                params_str = m.group('params').strip()
                return_type = m.group('return_type').strip() if m.group('return_type') else "void"

                # Detectar si es constructor (mismo nombre que la clase)
                is_constructor = (method_name == item_name)

                java_params = []
                if params_str:
                    for param_pair in params_str.split(','):
                        param_pair = param_pair.strip()
                        if not param_pair:
                            continue
                        if ':' in param_pair:  # formato UML -> horas: int
                            p_name, p_type = param_pair.split(':', 1)
                            java_params.append(f"{p_type.strip()} {p_name.strip()}")
                        else:  # formato Java -> int horas
                            parts = param_pair.split()
                            if len(parts) >= 2:
                                java_params.append(f"{parts[0]} {parts[1]}")
                            else:
                                java_params.append(f"Object {param_pair}")

                java_params_str = ", ".join(java_params)

                if is_constructor:
                    java_output += f"    {vis_prefix}{method_name}({java_params_str}) {{\n        // TODO: Inicializar atributos\n    }}\n"
                elif item_type == "interface" or (is_class_abstract and is_member_abstract):
                    abstract_kw = "abstract " if item_type == "class" else ""
                    java_output += f"    {vis_prefix}{abstract_kw}{static_kw}{return_type} {method_name}({java_params_str});\n"
                else:
                    default_ret = get_default_return(return_type)
                    java_output += (
                        f"    {vis_prefix}{static_kw}{return_type} {method_name}({java_params_str}) {{\n"
                        f"        // TODO: Implementar el método\n"
                        f"{default_ret}"
                        f"    }}\n"
                    )
                continue

            # 2) Intentar coincidir con ATRIBUTO: nombre : Tipo
            attr_match = re.match(r'^(?P<name>\w+)\s*:\s*(?P<type>[\w\.<>\[\],\s]+)$', line)
            if attr_match:
                visibility = explicit_visibility if explicit_visibility is not None else "private"
                vis_prefix = f"{visibility} " if visibility else ""
                attr_name = attr_match.group('name')
                attr_type = attr_match.group('type').strip()
                java_output += f"    {vis_prefix}{static_kw}{attr_type} {attr_name};\n"

        java_output += "}\n"
        java_code_map[item_name] = java_output

    # --- 4. Escribir ficheros en disco ---
    for class_name, code in java_code_map.items():
        file_path = os.path.join(target_output_dir, f"{class_name}.java")
        with open(file_path, "w", encoding="utf-8") as f:
            f.write(code)
        print(f"Generado: {file_path}")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Uso: python plantuml_to_java.py <fichero_plantuml> [directorio_salida]")
        sys.exit(1)

    puml_file = sys.argv[1]
    output_dir = sys.argv[2] if len(sys.argv) > 2 else "src/main/java"

    try:
        with open(puml_file, 'r', encoding="utf-8") as f:
            puml_content = f.read()
        generate_java_code(puml_content, output_dir)
    except FileNotFoundError:
        print(f"Error: Fichero PlantUML '{puml_file}' no encontrado.")
        sys.exit(1)
    except Exception as e:
        print(f"Error inesperado: {e}")
        sys.exit(1)