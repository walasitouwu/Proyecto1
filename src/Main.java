//importacion de librerias
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

//define la clase principal y extiende el JFrame para crear una ventana
public class Main extends JFrame {

    //declarion de componentes de la interfaz de usuario
    private JButton startButton;
    private JLabel statusLabel;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private ConcurrentHashMap<String, Double> accountTotals;
    private ConcurrentHashMap<String, Double> accountRates;

    // componentes de búsqueda
    private JTextField searchField;
    private JButton searchButton;
    private JLabel searchResultLabel;

    // Constantes de del proyecto
    private final String filePath = "src/cdr_data.csv";
    private final int queueCapacity = 100;
    private final int numProducers = 3;
    private final int numConsumers = 2;
// clase Main se inicializa Gui
    public Main() {
        super("Procesador de CDR proyecto 1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout(10, 10));

        // Panel superior para controles y estado
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        startButton = new JButton("Iniciar Procesamiento");
        statusLabel = new JLabel("Presiona 'Iniciar' para comenzar.", SwingConstants.CENTER);
        controlPanel.add(startButton);
        controlPanel.add(statusLabel);
        add(controlPanel, BorderLayout.NORTH);

        // Tabla de resultados
        String[] columnNames = {"Número de Cuenta", "Minutos Totales", "Tarifa Total"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Panel inferior para la búsqueda
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchPanel.add(new JLabel("Buscar por cuenta:"));
        searchField = new JTextField(15);
        searchPanel.add(searchField);
        searchButton = new JButton("Buscar");
        searchPanel.add(searchButton);
        searchResultLabel = new JLabel("Resultado de la búsqueda", SwingConstants.CENTER);
        searchPanel.add(searchResultLabel);
        add(searchPanel, BorderLayout.SOUTH);

        // menejador para el botón de inicio
        startButton.addActionListener(e -> startProcessing());

        // menejador para el botón de búsqueda
        searchButton.addActionListener(e -> searchAccount());

        setLocationRelativeTo(null);
        setVisible(true);
    }
//logica que inicia el procesamiento de un hilo
    private void startProcessing() {
        startButton.setEnabled(false);
        statusLabel.setText("Procesando registros...");
        tableModel.setRowCount(0); // Limpiar la tabla

        //muestra los totales
        accountTotals = new ConcurrentHashMap<>();
        accountRates = new ConcurrentHashMap<>();

        // crea y ejecuta un nuevo hilo
        new Thread(() -> {
            try {
                CDRQueue queue = new CDRQueue(queueCapacity); //crea la cola
                CountDownLatch producersDoneLatch = new CountDownLatch(numProducers); //sincroniza los productores
                ExecutorService executor = Executors.newCachedThreadPool(); // pool de hilos

                // Iniciar hilos consumidores
                for (int i = 0; i < numConsumers; i++) {
                    executor.execute(new CDRConsumer(queue, accountTotals, accountRates, new AtomicLong(0), "Consumidor-" + (i + 1)));
                }

                // Iniciar hilos productores
                for (int i = 0; i < numProducers; i++) {
                    executor.execute(() -> {
                        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) { //abre el archivo
                            new CDRProducer(reader, queue, new AtomicLong(0), Thread.currentThread().getName()).run();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        } finally {
                            producersDoneLatch.countDown(); //decrementa el contador cuando el productor termina
                        }
                    });
                }

                //el hilo principal espera a que todos los productores terminen
                producersDoneLatch.await();
                for (int i = 0; i < numConsumers; i++) {
                    queue.put(CDR.createPoisonPill()); //a los consumidores cuando se detengan
                }


                executor.shutdown(); //cierra el pool de hilos
                executor.awaitTermination(1, TimeUnit.MINUTES); //espera que los hilos terminen

                // actualizar la GUI con los resultados (el Gui es Graphical User Interface)
                SwingUtilities.invokeLater(this::updateUI);

            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() -> statusLabel.setText("Error al procesar: " + e.getMessage()));
            } finally {
                SwingUtilities.invokeLater(() -> startButton.setEnabled(true)); //abilita el boton para finalizar
            }
        }).start(); //inicializa el hilo de fondo
    }
//metodo para actualizar la tabla de GUI con los resultados finales
    private void updateUI() {
        tableModel.setRowCount(0); //limpia la tabla
        accountTotals.forEach((cuenta, minutos) -> { //ejecuta sobre cada una de las cuentas
            double tarifaTotal = accountRates.getOrDefault(cuenta, 0.0);
            Object[] rowData = {cuenta, String.format("%.2f", minutos), String.format("%.2f", tarifaTotal)};
            tableModel.addRow(rowData); //agrega una nueva linea a la tabla
        });

        statusLabel.setText("Procesamiento completado. " + accountTotals.size() + " cuentas encontradas.");
    }
//metodo para encontra una cuenta especifica
    private void searchAccount() {
        String cuentaBuscada = searchField.getText().trim(); //obtiene el texto (numero de cuenta)
        if (accountTotals == null) {
            searchResultLabel.setText("Presiona 'Iniciar' primero.");
            return;
        }
        if (accountTotals.containsKey(cuentaBuscada)) { //verifica si existe la cuenta
            double minutos = accountTotals.get(cuentaBuscada);
            double tarifaTotal = accountRates.getOrDefault(cuentaBuscada, 0.0);
            searchResultLabel.setText(String.format("Cuenta: %s | Minutos: %.2f | Tarifa: Q. %.2f", cuentaBuscada, minutos, tarifaTotal));
        } else {
            searchResultLabel.setText("Cuenta no encontrada.");
        }
    }
    //metodo principal para iniciar el GUi
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new); //ejecuta la creacion de eventos en Swing
    }
}