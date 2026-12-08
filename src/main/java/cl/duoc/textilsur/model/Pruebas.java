package cl.duoc.textilsur.model;

public class Pruebas {

    public static void main(String[] args) {

        OrdenTextilBordado bordado = new OrdenTextilBordado(
                "TEX-0001",
                "Poleras con logo",
                10,
                "Pendiente",
                "ENT-0001",
                20,
                "Normal"
        );

        OrdenTextilBordado bordado2 = new OrdenTextilBordado(
                "TEX-0002",
                "Polerones bordados",
                15,
                "Pendiente",
                "ENT-0002",
                30,
                "Especial"
        );


        System.out.println(bordado.obtenerResumen());
        System.out.println("Valor de la primera prenda: $" + bordado.calcularValor());

        System.out.println(bordado2.obtenerResumen());
        System.out.println("Valor de la segunda prenda: $" + bordado2.calcularValor());



    }
}