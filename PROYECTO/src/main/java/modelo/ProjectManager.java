package modelo;

import java.util.ArrayList;
import java.util.List;

public class ProjectManager extends Empleado {
    private double plusGestion;
    private List<ProyectoSoftware> listaProyectosLiderados;

    public ProjectManager(String idEmpleado, String nombre, double tarifaHora, double plusGestion) {
        super(idEmpleado, nombre, tarifaHora, true);
        this.plusGestion = plusGestion;
        this.listaProyectosLiderados = new ArrayList<>();
    }

    @Override
    public double calcularCosteJornada(int horas) {
        return horas * (this.tarifaHora + this.plusGestion);
    }

    @Override
    public boolean puedeAsignarseAProyecto(int proyectosActuales) {
        return true; // Asignación múltiple permitida
    }

    public void aprobarPresupuesto() {
        System.out.println("Presupuesto aprobado por " + nombre);
    }

    public void evaluarRiesgoProyecto() {
        System.out.println("Evaluando riesgos de proyectos liderados por " + nombre);
    }

    @Override
    public void mostrarFicha() {
        System.out.println("[PM] " + nombre + " | Plus Gestión: " + plusGestion + "€ | Lidera: "
                + listaProyectosLiderados.size() + " proyectos");
    }

    public List<ProyectoSoftware> getListaProyectosLiderados() {
        return listaProyectosLiderados;
    }
}