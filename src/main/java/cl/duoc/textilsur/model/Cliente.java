package cl.duoc.textilsur.model;

public class Cliente implements Resumible {

    private String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato ENT-0000."
            );
        }

        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio."
            );
        }

        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null ||
                !correo.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "El correo electrónico no tiene un formato válido."
            );
        }

        this.correo = correo.trim();
    }


    @Override
    public String obtenerResumen() {
        return "Cliente " + getCodigo()
                + " - " + getNombre()
                + " - Correo: " + getCorreo();
    }
}
