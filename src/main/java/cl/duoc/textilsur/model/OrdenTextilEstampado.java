package cl.duoc.textilsur.model;

public final class OrdenTextilEstampado extends OrdenTextil {

    private String tamano;
    private String acabado;

    public OrdenTextilEstampado(String codigo, String descripcion, int cantidadPrendas, String estado, String referenciaCliente, String tamano, String acabado) {
        super(codigo, descripcion, cantidadPrendas, estado, referenciaCliente);
        this.tamano = tamano;
        this.acabado = acabado;
    }

    public OrdenTextilEstampado() {
        super();
        this.tamano = "";
        this.acabado = "";
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        this.acabado = acabado;
    }


    @Override
    public double calcularValor() {
        int costoTamano = tamano.equalsIgnoreCase("grande") ? 3500 : 2000;
        int costoAcabado =  acabado.equalsIgnoreCase("brillante") ? 500 : 0;
        return getCantidadPrendas() * (costoTamano + costoAcabado);
    }


    @Override
    public String obtenerResumen() {
        return "Estampado " + getCodigo() + " - " + getTamano()
                + ", Acabado " + getAcabado();
    };
}
