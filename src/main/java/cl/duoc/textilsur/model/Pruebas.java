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



        OrdenTextilEstampado estampado1 = new OrdenTextilEstampado(
                "TEX-0003",
                "Poleras con estampado frontal",
                10,
                "Pendiente",
                "ENT-0003",
                "Pequeño",
                "Mate"
        );

        System.out.println("\nValor del primer estampado: $" + estampado1.calcularValor());
        System.out.println(estampado1.obtenerResumen());


        OrdenTextilEstampado estampado2 = new OrdenTextilEstampado(
                "TEX-0004",
                "Polerones con estampado brillante",
                15,
                "Pendiente",
                "ENT-0004",
                "Grande",
                "Brillante"
        );

        System.out.println("Valor del segundo estampado: $" + estampado2.calcularValor());
        System.out.println(estampado2.obtenerResumen());


        Cliente cliente1 = new Cliente(
                "ENT-0001",
                "Juan Perez",
                "juan@gmail.com"
        );

        System.out.println("\nDatos del cliente:");
        System.out.println(cliente1.obtenerResumen());
    }

}