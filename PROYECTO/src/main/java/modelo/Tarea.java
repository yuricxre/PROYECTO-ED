package modelo;

public class Tarea {
    private String codigo;
    private String descripcion;
    private int horasEstimadas;
    private int horasReales;
    private EstadoTarea estado;
    private Empleado empleadoAsignado; // POLIMORFISMO

    public Tarea(String codigo, String descripcion, int horasEstimadas) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.horasEstimadas = horasEstimadas;
        this.horasReales = 0;
        this.estado = EstadoTarea.PENDIENTE;
    }

    public void imputarHoras(int horas) {
        this.horasReales += horas;
        if (this.horasReales >= this.horasEstimadas) {
            this.estado = EstadoTarea.FINALIZADA;
        } else {
            this.estado = EstadoTarea.EN_PROCESO;
        }
    }

    public void asignarEmpleado(Empleado emp) {
        this.empleadoAsignado = emp;
    }

    public double calcularCosteTarea() {
        // Uso del polimorfismo: llama al método de la subclase real (Junior, Senior o
        // PM)
        if (empleadoAsignado != null) {
            return empleadoAsignado.calcularCosteJornada(this.horasReales);
        }
        return 0.0;
    }

    // Getters
    public String getCodigo() {
        return codigo;
    }

    public int getHorasEstimadas() {
        return horasEstimadas;
    }

    public int getHorasReales() {
        return horasReales;
    }

    public EstadoTarea getEstado() {
        return estado;
    }
}