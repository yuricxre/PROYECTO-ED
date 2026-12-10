package modelo;

import java.util.ArrayList;
import java.util.List;

public class ProyectoSoftware {
    private String nombreProyecto;
    private String cliente;
    private double presupuestoMaximo;
    private ProjectManager managerResponsable;
    private List<Empleado> equipoTrabajo; // Solo Juniors y Seniors
    private List<Tarea> listaTareas;

    public ProyectoSoftware(String nombreProyecto, String cliente, double presupuestoMaximo) {
        this.nombreProyecto = nombreProyecto;
        this.cliente = cliente;
        this.presupuestoMaximo = presupuestoMaximo;
        this.equipoTrabajo = new ArrayList<>();
        this.listaTareas = new ArrayList<>();
    }

    public boolean agregarEmpleado(Empleado emp) {
        int proyectosActuales = 0;

        // Calculamos cuántos proyectos tiene el empleado actualmente
        if (emp instanceof DesarrolladorJunior) {
            proyectosActuales = (((DesarrolladorJunior) emp).getProyectoAsignado() != null) ? 1 : 0;
        } else if (emp instanceof DesarrolladorSenior) {
            proyectosActuales = ((DesarrolladorSenior) emp).getListaProyectos().size();
        } else if (emp instanceof ProjectManager) {
            proyectosActuales = ((ProjectManager) emp).getListaProyectosLiderados().size();
        }

        // Validamos la regla de negocio usando polimorfismo
        if (emp.puedeAsignarseAProyecto(proyectosActuales)) {

            // Asignación específica según el tipo
            if (emp instanceof ProjectManager) {
                this.managerResponsable = (ProjectManager) emp;
                ((ProjectManager) emp).getListaProyectosLiderados().add(this);
            } else if (emp instanceof DesarrolladorJunior) {
                this.equipoTrabajo.add(emp);
                ((DesarrolladorJunior) emp).setProyectoAsignado(this);
            } else if (emp instanceof DesarrolladorSenior) {
                this.equipoTrabajo.add(emp);
                ((DesarrolladorSenior) emp).getListaProyectos().add(this);
            }
            return true;
        } else {
            System.out.println("⚠️ BLOQUEO: No se puede asignar a '" + emp.getNombre() + "' al proyecto '"
                    + nombreProyecto + "'. Ya ha alcanzado su límite de proyectos.");
            return false;
        }
    }

    public void agregarTarea(Tarea tarea) {
        listaTareas.add(tarea);
    }

    public double calcularCosteTotal() {
        double coste = 0;
        for (Tarea t : listaTareas) {
            coste += t.calcularCosteTarea();
        }
        return coste;
    }

    public double calcularProgreso() {
        int totalEstimadas = 0;
        int totalReales = 0;
        for (Tarea t : listaTareas) {
            totalEstimadas += t.getHorasEstimadas();
            totalReales += t.getHorasReales();
        }
        return (totalEstimadas == 0) ? 0 : ((double) totalReales / totalEstimadas) * 100;
    }

    public void generarInforme() {
        System.out.println("\n========================================");
        System.out.println("INFORME EJECUTIVO: " + nombreProyecto);
        System.out.println("Cliente: " + cliente + " | Presupuesto Máx: " + presupuestoMaximo + "€");
        System.out.println(
                "Project Manager: " + (managerResponsable != null ? managerResponsable.getNombre() : "No asignado"));
        System.out.println("Equipo de Trabajo (" + equipoTrabajo.size() + " miembros):");
        for (Empleado e : equipoTrabajo) {
            e.mostrarFicha();
        }
        System.out.println("Tareas (" + listaTareas.size() + "):");
        for (Tarea t : listaTareas) {
            System.out.println(" - " + t.getCodigo() + " | Estado: " + t.getEstado() + " | Coste: "
                    + t.calcularCosteTarea() + "€");
        }
        System.out.println("Progreso General: " + String.format("%.2f", calcularProgreso()) + "%");
        System.out.println("Coste Total Acumulado: " + calcularCosteTotal() + "€");
        System.out.println("========================================\n");
    }
}