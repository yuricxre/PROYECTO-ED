package modelo;

import java.util.ArrayList;
import java.util.List;

public class DesarrolladorSenior extends Empleado {
    private double plusEspecialidad;
    private List<ProyectoSoftware> listaProyectos;

    public DesarrolladorSenior(String idEmpleado, String nombre, double tarifaHora, double plusEspecialidad) {
        super(idEmpleado, nombre, tarifaHora, true);
        this.plusEspecialidad = plusEspecialidad;
        this.listaProyectos = new ArrayList<>();
    }

    @Override
    public double calcularCosteJornada(int horas) {
        // Override: Aplica tarifa base + plus
        return horas * (this.tarifaHora + this.plusEspecialidad);
    }

    @Override
    public boolean puedeAsignarseAProyecto(int proyectosActuales) {
        return true; // Asignación múltiple permitida
    }

    @Override
    public void mostrarFicha() {
        System.out.println(
                "[SENIOR] " + nombre + " | Plus: " + plusEspecialidad + "€ | Proyectos: " + listaProyectos.size());
    }

    public List<ProyectoSoftware> getListaProyectos() {
        return listaProyectos;
    }
}