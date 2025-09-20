import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

//permite que una clase pueda ser ejecutada por un hilo
public class CDRConsumer implements Runnable {
    // cola donde el consumidor toma los registro
    private final CDRQueue queue;
    //este mapa se utiliza para almacenar los minutos totales de llamadas para cada cuenta
    private final ConcurrentHashMap<String, Double> accountTotals;
    //este mapa se utiliza para almacenar el costo total monetario de las llamadas para cada cuenta
    private final ConcurrentHashMap<String, Double> accountRates;
    //el contador de registros que este hilo a procesado
    private final AtomicLong recordsProcessed;
    //nombre del consumidor para el registro
    private final String name;

    //iniciliza el consumidor con la cola, el mapa de totales y el nombre
    public CDRConsumer(CDRQueue queue, ConcurrentHashMap<String, Double> accountTotals, ConcurrentHashMap<String, Double> accountRates, AtomicLong recordsProcessed, String name) {
        this.queue = queue;
        this.accountTotals = accountTotals;
        this.accountRates = accountRates;
        this.recordsProcessed = recordsProcessed;
        this.name = name;
    }

    // el metodo que se ejecuta cuandi ek hilo comienza
    @Override
    public void run() {
        try {
            //bucle que se ejecuta hasta que el hilo reciba la señal de deternerse
            while (true) {
                //toma un objeto
                CDR cdr = queue.take();

                //verifica si es un poison pill
                if (cdr.isPoison()) {
                    System.out.printf("[%s] recibió la señal de terminación y finaliza.%n", name);
                    Thread.sleep(3);
                    break; //sale del bucle para que el hilo termine
                }

                //actualiza los minutos totales por cuenta
                accountTotals.compute(cdr.getNumeroCuenta(), (key, value) ->
                        (value == null) ? cdr.getDuracionMinutos() : value + cdr.getDuracionMinutos()
                );

                //actualiza el costo total por cuenta
                accountRates.compute(cdr.getNumeroCuenta(), (key, value) ->
                        (value == null) ? cdr.getDuracionMinutos() * cdr.getCallRate() : value + (cdr.getDuracionMinutos() * cdr.getCallRate())
                );

                //incrementa de forma segura el contador
                recordsProcessed.incrementAndGet();
            }
        } catch (InterruptedException e) {
            //maneja el caso en que el hilo es interrumpido mientras esta bloqueado esperando un elemnto de la cola
            System.err.printf("Hilo consumidor %s interrumpido.%n", name);
            Thread.currentThread().interrupt();
        }
    }
}

