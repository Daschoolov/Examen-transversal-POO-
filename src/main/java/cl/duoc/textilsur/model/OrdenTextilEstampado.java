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

    private int calcularValor() {
        int costoTamano = 0;
        int costoAcabado = 0;

        if (this.getTamano().equals("grande")) {
            costoTamano = 3500;
        } else if (this.getTamano().equals("pequeño")) {
            costoTamano = 2000;
        }
        if (this.getAcabado().equals("mate")) {
            costoAcabado = 0;
        }  else if (this.getAcabado().equals("brillante")) {
            costoAcabado = 500;
        }
        int costo = getCantidadPrendas() * (costoTamano + costoAcabado);

        return costo;
    }

}
