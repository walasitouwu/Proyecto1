import java.io.BufferedReader;
//import java.io.FileReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

//implementacion de la interfaz Runnable, permite que una instancia de esta clase pueda ser ejecutada por un hilo
public class CDRProducer implements Runnable {
    //declaracion de variables finales
    private final BufferedReader reader;
    private final CDRQueue queue;
    private final AtomicLong recordsProcessed;
    private final String name;

    //para convertir una cadena de texto que representa una fecha
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    //inicializa las variables de la clase y recibe los recursos necesarios para trabajar
    public CDRProducer(BufferedReader reader, CDRQueue queue, AtomicLong recordsProcessed, String name) {
        this.reader = reader;
        this.queue = queue;
        this.recordsProcessed = recordsProcessed;
        this.name = name;
    }

    //este metodo se inicializa cuando el hilo es iniciado
    @Override
    public void run() {
        String line;
        try {
            //while ((line = reader.read()) != null){
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                Thread.sleep(2);
                if (parts.length < 6) {
                    continue;
                }

                String numeroCuenta = parts[0];
                String numeroLlama = parts[1];
                String numeroLlamado = parts[2];
                LocalDateTime timestamp = LocalDateTime.parse(parts[3], FORMATTER);
                double duracionMinutos = Double.parseDouble(parts[4].replace(',', '.'));
                double callRate = Double.parseDouble(parts[5].replace(',', '.'));
                String tipoLlamada = parts[6];

                // Crea un nuevo objeto CDR con los datos leídos del archivo.
                CDR cdr = new CDR(numeroCuenta, numeroLlama, numeroLlamado, timestamp, duracionMinutos, tipoLlamada, callRate);
                // Si la cola está llena, el hilo se bloqueará (esperará) hasta que haya espacio.
                queue.put(cdr);
                // Incrementa el contador de registros procesados de forma segura.
                recordsProcessed.incrementAndGet();

            }
        } catch (Exception e) {
            // Si ocurre un error al leer el archivo o procesar los datos
            System.err.printf("Error en el productor %s: %s%n", name, e.getMessage());
            Thread.currentThread().interrupt(); // interrumpe el hilo para detenerlo
        } finally {
            // este bloque de código se ejecuta siempre, haya o no una excepcion
            try {
                reader.close(); // cierra el lector del archivo para liberar los recursos del sistema
            } catch (Exception e) {
                System.err.printf("Error al cerrar el lector en el productor %s: %s%n", name, e.getMessage());
            }
        }
    }
}