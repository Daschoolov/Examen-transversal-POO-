package cl.duoc.textilsur.model;

public abstract class OrdenTextil implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidadPrendas;
    private String estado;
    private String referenciaCliente;

    public OrdenTextil(String codigo, String descripcion, int cantidadPrendas, String estado, String referenciaCliente) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadPrendas(cantidadPrendas);
        this.estado = "Pendiente";
        setReferenciaCliente(referenciaCliente);
    }

    public OrdenTextil() {this("NO INFO", "NO DESC", 0, "NO STATUS", "NO REFERENCE");
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {

        if (codigo == null || !codigo.matches("TEX-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato TEX-0000."
            );
        }

        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {

        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La descripción de la orden es obligatoria."
            );
        }

        this.descripcion = descripcion.trim();
    }

    public int getCantidadPrendas() {
        return cantidadPrendas;
    }

    public void setCantidadPrendas(int cantidadPrendas) {

        if (cantidadPrendas < 1 || cantidadPrendas > 100) {
            throw new IllegalArgumentException(
                    "La cantidad de prendas debe estar entre 1 y 100."
            );
        }

        this.cantidadPrendas = cantidadPrendas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La estado no puede estar vacío"
            );}

        if (estado.equals("Pendiente")
        || estado.equals("En proceso")
        || estado.equals("Finalizada")) {
            this.estado = estado;
        } else {
            throw new IllegalArgumentException(
                    "Estado inválido: '" + estado + "', Use 'Pendiente', 'En proceso' o  'Finalizada' "
            );
        }
    }

    public String getReferenciaCliente() {
        return referenciaCliente;
    }

    public void setReferenciaCliente(String referenciaCliente) {

        if (referenciaCliente == null || referenciaCliente.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La orden debe tener un cliente asociado."
            );
        }

        this.referenciaCliente = referenciaCliente.trim();
    }

    @Override
    public String obtenerResumen() {
        return "Orden " + getCodigo()
                + " - Descripcion: " + getDescripcion()
                + " - Cantidad: " + getCantidadPrendas()
                + " - Estado: " + getEstado();
    }

    public abstract double calcularValor();
}
