import java.time.LocalDateTime;

public class CDR {
    private final String numeroCuenta;
    private final String numeroLlama;
    private final String numeroLlamado;
    private final LocalDateTime timestamp;
    private final double duracionMinutos;
    private final String tipoLlamada;
    private final double callRate;
    private final boolean isPoison;

    // costructor principal para crear un objeto, recibe todos los atributos de la llamda como parametros
    public CDR(String numeroCuenta, String numeroLlama, String numeroLlamado, LocalDateTime timestamp, double duracionMinutos, String tipoLlamada, double callRate) {
        this.numeroCuenta = numeroCuenta;
        this.numeroLlama = numeroLlama;
        this.numeroLlamado = numeroLlamado;
        this.timestamp = timestamp;
        this.duracionMinutos = duracionMinutos;
        this.tipoLlamada = tipoLlamada;
        this.callRate = callRate;
        this.isPoison = false; //este objeto no es un poison pill por eso el false
    }

    //constructor privado para crear el poison pil. el constructor es privado para que solo pueda ser llamado desde el metodo estatico
    private CDR(boolean isPoison) {
        this.numeroCuenta = null;
        this.numeroLlama = null;
        this.numeroLlamado = null;
        this.timestamp = null;
        this.duracionMinutos = 0.0;
        this.tipoLlamada = null;
        this.callRate = 0.0;
        this.isPoison = isPoison; //en este caso el poison si es verdadero
    }

    //metodo estatico para crear y devolver una instancia de poison pill, al ser estatico se puede llamar sin crear una instancia
    public static CDR createPoisonPill() {
        return new CDR(true);
    }
    //metodo para verificar si es un posion pill, el consumidor usara este metodo para saber cuando detenerse
    public boolean isPoison() {
        return this.isPoison;
    }
    //metodos get para obtener el valor de cad atributo
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public double getDuracionMinutos() {
        return duracionMinutos;
    }

    public double getCallRate() {
        return callRate;
    }

    /*public String getTipoLlamada() {
        return tipoLlamada;
    }*/
}