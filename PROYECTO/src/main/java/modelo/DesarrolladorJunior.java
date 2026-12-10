package modelo;

public class DesarrolladorJunior extends Empleado {
    private DesarrolladorSenior tutorAsignado;
    private ProyectoSoftware proyectoAsignado; // Referencia al ÚNICO proyecto activo

    public DesarrolladorJunior(String idEmpleado, String nombre, double tarifaHora) {
        super(idEmpleado, nombre, tarifaHora, true);
        this.proyectoAsignado = null;
    }

    @Override
    public boolean puedeAsignarseAProyecto(int proyectosActuales) {
        // Regla de negocio crítica: Solo 1 proyecto
        return proyectosActuales < 1;
    }

    @Override
    public void mostrarFicha() {
        System.out.println("[JUNIOR] " + nombre + " | Tutor: "
                + (tutorAsignado != null ? tutorAsignado.getNombre() : "Sin asignar"));
    }

    // Getters y Setters específicos
    public ProyectoSoftware getProyectoAsignado() {
        return proyectoAsignado;
    }

    public void setProyectoAsignado(ProyectoSoftware proyectoAsignado) {
        this.proyectoAsignado = proyectoAsignado;
    }

    public void setTutorAsignado(DesarrolladorSenior tutor) {
        this.tutorAsignado = tutor;
    }
}