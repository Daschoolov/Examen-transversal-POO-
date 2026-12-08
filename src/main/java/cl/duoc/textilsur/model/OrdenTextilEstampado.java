package cl.duoc.textilsur.model;

public final class OrdenTextilEstampado extends OrdenTextil {

    private String tamano;
    private String acabado;

    public OrdenTextilEstampado(String codigo, String descripcion,
                                int cantidadPrendas, String estado,
                                String referenciaCliente, String tamano,
                                String acabado) {

        super(codigo, descripcion, cantidadPrendas, estado, referenciaCliente);

        setTamano(tamano);
        setAcabado(acabado);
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
        if (tamano ==  null ||
                (!tamano.equalsIgnoreCase("pequeño")&&
                 !tamano.equalsIgnoreCase("grande"))) throw new IllegalArgumentException(
                "El tamaño solo puede ser pequeño o grande"
        );

        this.tamano = tamano;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (acabado == null ||
                (!acabado.equalsIgnoreCase("Mate") &&
                        !acabado.equalsIgnoreCase("Brillante"))) {

            throw new IllegalArgumentException(
                    "El acabado debe ser Mate o Brillante."
            );
        }

        this.acabado = acabado;
    }


    @Override
    public double calcularValor() {
        int costoTamano = tamano.equalsIgnoreCase("Grande") ? 3500 : 2000;
        int costoAcabado =  acabado.equalsIgnoreCase("Brillante") ? 500 : 0;
        return getCantidadPrendas() * (costoTamano + costoAcabado);
    }


    @Override
    public String obtenerResumen() {
        return "Estampado " + getCodigo() + " - " + getTamano()
                + ", Acabado " + getAcabado();
    };
}
