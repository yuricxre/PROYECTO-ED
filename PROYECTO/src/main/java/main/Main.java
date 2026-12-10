package main;

import modelo.*;

public class Main {
    public static void main(String[] args) {

        // 1. Instanciar 1 ProjectManager, 1 DesarrolladorSenior y 2
        // DesarrolladorJunior.
        ProjectManager pm1 = new ProjectManager("EMP-01", "Ana García (PM)", 40.0, 15.0);
        DesarrolladorSenior senior1 = new DesarrolladorSenior("EMP-02", "Carlos López (Senior)", 35.0, 10.0);
        DesarrolladorJunior junior1 = new DesarrolladorJunior("EMP-03", "Laura Martín (Junior)", 20.0);
        DesarrolladorJunior junior2 = new DesarrolladorJunior("EMP-04", "David Ruiz (Junior)", 20.0);

        // Asignamos tutoría (Relación de mentoría)
        junior1.setTutorAsignado(senior1);
        junior2.setTutorAsignado(senior1);

        // 2. Crear 2 instancias de ProyectoSoftware
        ProyectoSoftware proyectoAlfa = new ProyectoSoftware("Proyecto Alfa", "Cliente A", 50000.0);
        ProyectoSoftware proyectoBeta = new ProyectoSoftware("Proyecto Beta", "Cliente B", 30000.0);

        // 3. Asignar el ProjectManager y el DesarrolladorSenior a ambos proyectos
        // (asignación múltiple)
        proyectoAlfa.agregarEmpleado(pm1);
        proyectoAlfa.agregarEmpleado(senior1);

        proyectoBeta.agregarEmpleado(pm1);
        proyectoBeta.agregarEmpleado(senior1);

        // 4. Asignar el primer DesarrolladorJunior al "Proyecto Alfa"
        proyectoAlfa.agregarEmpleado(junior1);

        // Creamos algunas tareas y las asignamos (Demostración de Polimorfismo en
        // costes)
        Tarea t1 = new Tarea("T-101", "Diseño BD", 40);
        t1.asignarEmpleado(senior1); // Coste Senior
        t1.imputarHoras(20);
        proyectoAlfa.agregarTarea(t1);

        Tarea t2 = new Tarea("T-102", "Maquetación Web", 30);
        t2.asignarEmpleado(junior1); // Coste Junior
        t2.imputarHoras(15);
        proyectoAlfa.agregarTarea(t2);

        Tarea t3 = new Tarea("T-201", "Despliegue Servidor", 10);
        t3.asignarEmpleado(pm1); // Coste PM
        t3.imputarHoras(5);
        proyectoBeta.agregarTarea(t3);

        // 5. Intento de infracción: Intentar asignar el mismo Junior al "Proyecto Beta"
        System.out.println("\n--- Intentando infringir regla de negocio (Junior en 2 proyectos) ---");
        proyectoBeta.agregarEmpleado(junior1); // Esto debe fallar y mostrar mensaje de error

        // Asignamos el segundo Junior a Beta para que tenga equipo
        proyectoBeta.agregarEmpleado(junior2);

        // 6. Invocar generarInforme() en ambos proyectos
        proyectoAlfa.generarInforme();
        proyectoBeta.generarInforme();
    }
}