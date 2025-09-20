import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class CDRQueue {
    //declara una variable final de tipo BlockingQueue
    // "final" asegura que la referencia no se pueda cambiar de inicializada
    //esta estrutura almacena los datos de los objetos CDR
    private final BlockingQueue<CDR> queue;

    //Constructor de la clase. recibe la capacidad maxima en la cola
    public CDRQueue(int capacity) {
        //inicializa la cola y esto a su vez define cuantos objetos puede almacenar
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    //agrega objetos a la cola, si la cola esta llena el hilo se suspende automaticamente
    public void put(CDR cdr) throws InterruptedException {
        queue.put(cdr);
    }

    //este metodo toma un objeto de la cola , si no hay nada en la cola se suspendera
    public CDR take() throws InterruptedException {
        return queue.take();
    }
}