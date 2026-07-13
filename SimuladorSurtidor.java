import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class SimuladorSurtidor extends JFrame {

    private JTextArea consolaSalida;
    private JButton btnCargarCSV;
    private JButton btnSimularTrazas;
    private JButton btnSimularEstocastico;
    private JLabel lblEstado;
    
    private List<Vehiculo> baseDatosCSV;
    private File archivoSeleccionado;

    static class Vehiculo {
        int id;
        String tipo;
        double volumen;
        double valorHora; 
        double tiempoOriginal; 

        public Vehiculo(int id, String tipo, double volumen, double valorHora, double tiempoOriginal) {
            this.id = id;
            this.tipo = tipo;
            this.volumen = volumen;
            this.valorHora = valorHora;
            this.tiempoOriginal = tiempoOriginal;
        }
    }

    public SimuladorSurtidor() {
        setTitle("Simulador Surtidor");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        baseDatosCSV = new ArrayList<>();

        JPanel panelSuperior = new JPanel();
        panelSuperior.setBackground(new Color(45, 52, 54));
        panelSuperior.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));

        btnCargarCSV = new JButton("1. Cargar CSV");
        btnSimularTrazas = new JButton("2. Simular (Datos Excel)");
        btnSimularEstocastico = new JButton("3. Crear Simulación Aleatoria");
        
        btnSimularTrazas.setEnabled(false); 

        lblEstado = new JLabel("Estado: Esperando acción...");
        lblEstado.setForeground(Color.WHITE);
        lblEstado.setFont(new Font("Arial", Font.BOLD, 13));

        panelSuperior.add(btnCargarCSV);
        panelSuperior.add(btnSimularTrazas);
        panelSuperior.add(btnSimularEstocastico);
        panelSuperior.add(lblEstado);

        consolaSalida = new JTextArea();
        consolaSalida.setEditable(false);
        consolaSalida.setBackground(new Color(30, 30, 30));
        consolaSalida.setForeground(new Color(0, 255, 0)); 
        consolaSalida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12)); 

        JScrollPane scrollPane = new JScrollPane(consolaSalida);
        
        add(panelSuperior, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);


        btnCargarCSV.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarArchivoCSV();
            }
        });

        btnSimularTrazas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ejecutarSimulacionTrazas();
            }
        });

        btnSimularEstocastico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pedirParametrosYSimular();
            }
        });
    }

    private void cargarArchivoCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Selecciona tu base de datos (.csv)");
        
        int seleccion = fileChooser.showOpenDialog(this);
        
        if (seleccion == JFileChooser.APPROVE_OPTION) {
            archivoSeleccionado = fileChooser.getSelectedFile();
            baseDatosCSV.clear(); 
            
            try (BufferedReader br = new BufferedReader(new FileReader(archivoSeleccionado))) {
                String linea;
                boolean primeraLinea = true;
                
                while ((linea = br.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue; 
                    if (primeraLinea) { primeraLinea = false; continue; }
                    
                    String[] columnas = linea.split(",");
                    if (columnas.length < 5) columnas = linea.split(";");
                    
                    try {
                        String idStr = columnas[0].replaceAll("[^0-9]", "");
                        int id = Integer.parseInt(idStr);
                        String tipo = columnas[2].replace("\"", "").trim();
                        double volumen = Double.parseDouble(columnas[3].replace("\"", "").trim());
                        double tiempoOriginal = Double.parseDouble(columnas[4].replace("\"", "").trim());
                        double perdidaOriginal = Double.parseDouble(columnas[5].replace("\"", "").trim());
                        
                        double valorHora = (perdidaOriginal / tiempoOriginal) * 60.0;
                        baseDatosCSV.add(new Vehiculo(id, tipo, volumen, valorHora, tiempoOriginal));
                    } catch (Exception ex) { }
                }
                
                lblEstado.setText("Estado: ¡Éxito! " + baseDatosCSV.size() + " registros cargados.");
                btnSimularTrazas.setEnabled(true);
                consolaSalida.setText("Archivo cargado: " + archivoSeleccionado.getName() + "\nListo para simular...\n");
                
            } catch (Exception ex) {
                lblEstado.setText("Estado: Error al leer el archivo.");
                JOptionPane.showMessageDialog(this, "Error leyendo el archivo CSV.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void pedirParametrosYSimular() {
        String input = JOptionPane.showInputDialog(this, 
                "¿Cuántos vehículos deseas simular aleatoriamente?", 
                "Prueba de Estrés", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                int cantidad = Integer.parseInt(input.trim());
                if(cantidad > 0) {
                    generarYEjecutarEstocastico(cantidad);
                } else {
                    JOptionPane.showMessageDialog(this, "Ingresa un número mayor a 0.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Por favor, ingresa un número entero válido.");
            }
        }
    }

    private void generarYEjecutarEstocastico(int cantidad) {
        consolaSalida.setText(""); 
        consolaSalida.append("=========================================================================================================================================\n");
        consolaSalida.append(" INICIANDO PRUEBA DE ESTRÉS N = " + cantidad + " VEHÍCULOS\n");
        consolaSalida.append("=========================================================================================================================================\n");

        List<Vehiculo> baseAleatoria = new ArrayList<>();
        String[] perfiles = {"Particular", "Transporte Público", "Interdepartamental", "Transporte Pesado"};

        for (int i = 1; i <= cantidad; i++) {
            String tipo = perfiles[(int)(Math.random() * perfiles.length)];
            double volumen = 0;
            double valorHora = 0;

            if (tipo.equals("Particular")) {
                volumen = 20 + (Math.random() * 30); 
                valorHora = 30.0;
            } else if (tipo.equals("Transporte Público")) {
                volumen = 150 + (Math.random() * 100); 
                valorHora = 150.0;
            } else if (tipo.equals("Interdepartamental")) {
                volumen = 200 + (Math.random() * 200); 
                valorHora = 150.0;
            } else { 
                volumen = 300 + (Math.random() * 300); 
                valorHora = 150.0;
            }

            baseAleatoria.add(new Vehiculo(i, tipo, volumen, valorHora, 0.0));
        }

        double precioSubvencionado = 6.96; 
        double incrementoTrimestral = 1.35; 
        double precioInternacional = 12.50; 
        double capacidadBombeo = 20.0; 
        double mediaArribos = 2.0; 
        int trimestre = 0; 

        while (precioSubvencionado <= precioInternacional + 0.1) {
            
            consolaSalida.append(String.format("\nTRIMESTRE %d | PRECIO SUBVENCIONADO: Bs. %.2f | PRECIO INTERNACIONAL: Bs. %.2f\n", trimestre, precioSubvencionado, precioInternacional));
            consolaSalida.append("-----------------------------------------------------------------------------------------------------------------------------------------\n");
            consolaSalida.append(String.format("%-4s | %-18s | %-7s | %-6s | %-6s | %-6s | %-6s | %-8s || %-10s | %-10s | %-20s\n", 
                "ID", "TIPO", "VOLUMEN", "ARRIBO", "INICIO", "TSERV", "FIN", "ESPERA", "C. SUBVEN", "C. INTERN", "DECISIÓN ALGORÍTMICA"));
            consolaSalida.append("-----------------------------------------------------------------------------------------------------------------------------------------\n");

            double relojArribo = 0.0;
            double finServicioAnterior = 0.0;

            for (Vehiculo v : baseAleatoria) {
                double R = Math.random(); 
                double tiempoEntreArribos = -mediaArribos * Math.log(1 - R);
                relojArribo += tiempoEntreArribos;
                
                double tiempoServicio = v.volumen / capacidadBombeo;
                double inicioServicio = Math.max(relojArribo, finServicioAnterior);
                double finServicio = inicioServicio + tiempoServicio;
                double tiempoEspera = inicioServicio - relojArribo;
                
                finServicioAnterior = finServicio;

                double costoOportunidad = (tiempoEspera / 60.0) * v.valorHora;
                double costoTotalSubvencionado = (v.volumen * precioSubvencionado) + costoOportunidad;
                double costoTotalInternacional = v.volumen * precioInternacional;

                String decision = (costoTotalSubvencionado > costoTotalInternacional) ? 
                                  "Surtidor Internacional" : "Surtidor Subvencionado";

                consolaSalida.append(String.format("V-%-2d | %-18s | %-7.1f | %-6.1f | %-6.1f | %-6.1f | %-6.1f | %-8.1f || Bs.%-7.1f | Bs.%-7.1f | %-20s\n",
                        v.id, v.tipo.substring(0, Math.min(v.tipo.length(), 18)), v.volumen,
                        relojArribo, inicioServicio, tiempoServicio, finServicio, tiempoEspera,
                        costoTotalSubvencionado, costoTotalInternacional, decision));
            }
            precioSubvencionado += incrementoTrimestral;
            trimestre++;
        }
        consolaSalida.append("\n=========================================================================================================================================\n");
        consolaSalida.append("PRUEBA DE ESTRÉS CONCLUIDA.\n");
    }

    private void ejecutarSimulacionTrazas() {
        consolaSalida.setText("");
        consolaSalida.append("\nINICIANDO SIMULACIÓN GUIADA (DATOS REALES DEL EXCEL)...\n");
        
        double precioSubvencionado = 6.96; 
        double incrementoTrimestral = 1.35; 
        double precioInternacional = 12.50; 
        double capacidadBombeo = 20.0; 
        int trimestre = 0; 

        while (precioSubvencionado <= precioInternacional + 0.1) {
            
            consolaSalida.append("\n=========================================================================================================================================\n");
            consolaSalida.append(String.format("TRIMESTRE %d | PRECIO SUBVENCIONADO: Bs. %.2f | PRECIO INTERNACIONAL: Bs. %.2f\n", trimestre, precioSubvencionado, precioInternacional));
            consolaSalida.append("=========================================================================================================================================\n");
            consolaSalida.append(String.format("%-4s | %-18s | %-7s | %-6s | %-6s | %-6s | %-6s | %-8s || %-10s | %-10s | %-20s\n", 
                "ID", "TIPO", "VOLUMEN", "ARRIBO", "INICIO", "TSERV", "FIN", "ESPERA", "C. SUBVEN", "C. INTERN", "DECISIÓN ALGORÍTMICA"));
            consolaSalida.append("-----------------------------------------------------------------------------------------------------------------------------------------\n");

            double finServicioAnterior = 0.0;

            for (Vehiculo v : baseDatosCSV) {
                double tiempoEspera = v.tiempoOriginal; 
                double tiempoServicio = v.volumen / capacidadBombeo;
                
                double relojArribo;
                if (tiempoEspera > 0) { relojArribo = finServicioAnterior - tiempoEspera; } 
                else { relojArribo = finServicioAnterior + 1.0; }
                
                double inicioServicio = Math.max(relojArribo, finServicioAnterior);
                double finServicio = inicioServicio + tiempoServicio;
                finServicioAnterior = finServicio;

                double costoOportunidad = (tiempoEspera / 60.0) * v.valorHora;
                double costoTotalSubvencionado = (v.volumen * precioSubvencionado) + costoOportunidad;
                double costoTotalInternacional = v.volumen * precioInternacional;

                String decision = (costoTotalSubvencionado > costoTotalInternacional) ? 
                                  "Surtidor Internacional" : "Surtidor Subvencionado";

                consolaSalida.append(String.format("V-%-2d | %-18s | %-7.1f | %-6.1f | %-6.1f | %-6.1f | %-6.1f | %-8.1f || Bs.%-7.1f | Bs.%-7.1f | %-20s\n",
                        v.id, v.tipo.substring(0, Math.min(v.tipo.length(), 18)), v.volumen,
                        relojArribo, inicioServicio, tiempoServicio, finServicio, tiempoEspera,
                        costoTotalSubvencionado, costoTotalInternacional, decision));
            }
            precioSubvencionado += incrementoTrimestral;
            trimestre++;
        }
        consolaSalida.append("\n=========================================================================================================================================\n");
        consolaSalida.append("SIMULACIÓN CONCLUIDA: El precio subvencionado ha alcanzado la paridad internacional.\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SimuladorSurtidor().setVisible(true);
            }
        });
    }
}