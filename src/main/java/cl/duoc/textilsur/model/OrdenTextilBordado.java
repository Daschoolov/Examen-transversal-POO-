package cl.duoc.textilsur.model;

public final class OrdenTextilBordado extends OrdenTextil {

    private int puntadas;
    private String hilo;

    public OrdenTextilBordado(String codigo, String descripcion, int cantidadPrendas, String estado, String referenciaCliente, int puntadas, String hilo) {
        super(codigo, descripcion, cantidadPrendas, estado, referenciaCliente);
        this.puntadas = puntadas;
        this.hilo = hilo;
    }

    public OrdenTextilBordado() {
        super();
        this.puntadas = 0;
        this.hilo = "";
    }


    public int getPuntadas() {
        return puntadas;
    }

    public void setPuntadas(int puntadas) {

        if (puntadas < 1 || puntadas > 500) {
            throw new IllegalArgumentException(
                    "Las puntadas deben estar entre 1 y 500"
            );
        } else {
            this.puntadas = puntadas;
        }
    }

    public String getHilo() {
        return hilo;
    }

    public void setHilo(String hilo) {
        if (hilo == null || (!hilo.equalsIgnoreCase("Normal") && !hilo.equalsIgnoreCase("Especial"))) {
            throw new IllegalArgumentException(
                    "El hilo debe ser Normal o Especial"
            );
        } else {
            this.hilo = hilo;
        }
    }


    @Override
    public String obtenerResumen() {
        return "Bordado " + getCodigo() + " - " + getPuntadas()
                + "Centenas, hilo " + getHilo();
    }

    @Override
    public double calcularValor() {
        int costoHilo = hilo.equalsIgnoreCase("Especial") ? 150 : 50;
        return getCantidadPrendas() * getPuntadas() * costoHilo;
    }

}
