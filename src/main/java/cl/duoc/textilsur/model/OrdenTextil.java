package cl.duoc.textilsur.model;

public abstract class OrdenTextil implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidadPrendas;
    public String estado;
    public String referenciaCliente;

    public OrdenTextil(String codigo, String descripcion, int cantidadPrendas, String estado, String referenciaCliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadPrendas = cantidadPrendas;
        this.estado = estado;
        this.referenciaCliente = referenciaCliente;
    }

    public OrdenTextil() {this("NO INFO", "NO DESC", 0, "NO STATUS", "NO REFERENCE");
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadPrendas() {
        return cantidadPrendas;
    }

    public void setCantidadPrendas(int cantidadPrendas) {
        this.cantidadPrendas = cantidadPrendas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getReferenciaCliente() {
        return referenciaCliente;
    }

    public void setReferenciaCliente(String referenciaCliente) {
        this.referenciaCliente = referenciaCliente;
    }

    @Override
    public String obtenerResumen() {
        return "";
    }

    public abstract double calcularValor();
}
