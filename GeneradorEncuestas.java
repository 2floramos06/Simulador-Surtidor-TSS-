import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random; 

public class GeneradorEncuestas {

    public static void main(String[] args) {
        String archivoCSV = "EncuestasFase2.csv";
        int numeroEncuestas = 5000; 
        Random rand = new Random();

        String[] perfiles = {"Moto", "Auto Particular/Público", "Camioneta", "Vagoneta", "Trufi", "Micro", "Camión", "Flota"};
        String[] zonas = {"Zona Norte", "Zona Sur", "Zona Centro", "Zona Este", "Zona Oeste"};

        try (PrintWriter writer = new PrintWriter(new FileWriter(archivoCSV))) {
            writer.println("Marca temporal,ID,Tipo Vehiculo,Multiplicador Espacio,Tipo Combustible,Volumen (L),Zona Origen,Coord X,Coord Y,Distancia Max Tolerada (km),Valor Hora (Bs)");

            long tiempoActual = System.currentTimeMillis();

            for (int i = 1; i <= numeroEncuestas; i++) {
                tiempoActual += rand.nextInt(3600000); 
                String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date(tiempoActual));

                String tipo = perfiles[rand.nextInt(perfiles.length)];
                String combustible = "";
                double multiplicador = 1.0;
                double volumen = 0;
                double valorHora = 0;

                switch (tipo) {
                    case "Moto":
                        multiplicador = 0.5;
                        combustible = (rand.nextBoolean()) ? "Gasolina Especial" : "Gasolina Premium";
                        volumen = 5 + rand.nextDouble() * 10;
                        valorHora = 15.0;
                        break;
                    case "Auto Particular/Público":
                        multiplicador = 1.0;
                        combustible = (rand.nextBoolean()) ? "Gasolina Especial" : "GNV";
                        volumen = 20 + rand.nextDouble() * 30;
                        valorHora = 35.0;
                        break;
                    case "Camioneta":
                        multiplicador = 1.3;
                        combustible = (rand.nextBoolean()) ? "Gasolina Especial" : "Diésel";
                        volumen = 40 + rand.nextDouble() * 40;
                        valorHora = 45.0;
                        break;
                    case "Vagoneta":
                        multiplicador = 1.5;
                        combustible = (rand.nextBoolean()) ? "Gasolina Premium" : "Gasolina Especial";
                        volumen = 50 + rand.nextDouble() * 30;
                        valorHora = 50.0;
                        break;
                    case "Trufi":
                        multiplicador = 1.8;
                        combustible = (rand.nextBoolean()) ? "Gasolina Especial" : "GNV";
                        volumen = 40 + rand.nextDouble() * 20;
                        valorHora = 60.0;
                        break;
                    case "Micro":
                        multiplicador = 2.0;
                        combustible = "Diésel";
                        volumen = 100 + rand.nextDouble() * 50;
                        valorHora = 80.0;
                        break;
                    case "Camión":
                        multiplicador = 2.5;
                        combustible = "Diésel";
                        volumen = 200 + rand.nextDouble() * 200;
                        valorHora = 150.0;
                        break;
                    case "Flota":
                        multiplicador = 3.0;
                        combustible = "Diésel";
                        volumen = 300 + rand.nextDouble() * 200;
                        valorHora = 200.0;
                        break;
                }

                String zona = zonas[rand.nextInt(zonas.length)];
                double coordX = rand.nextDouble() * 100;
                double coordY = rand.nextDouble() * 100;
                double distMax = 5 + rand.nextDouble() * 20;
                writer.printf(Locale.US, "%s,%d,%s,%.1f,%s,%.2f,%s,%.2f,%.2f,%.2f,%.2f\n",
                        fecha, i, tipo, multiplicador, combustible, volumen, zona, coordX, coordY, distMax, valorHora);
            }
            System.out.println("¡Éxito! Base de datos sintética actualizada generada (con formato de puntos decimales).");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}