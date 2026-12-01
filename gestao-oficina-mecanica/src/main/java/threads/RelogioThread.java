package threads;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RelogioThread extends Thread {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final RelogioListener listener;
    private volatile boolean executando;

    public RelogioThread(RelogioListener listener) {
        super("Thread-Relogio-Oficina");
        this.listener = listener;
        this.executando = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (executando) {
            String agora = LocalDateTime.now().format(FORMATO);
            if (listener != null) {
                listener.aoAtualizarHorario(agora);
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                if (!executando) {
                    break;
                }
                Thread.currentThread().interrupt();
            }
        }
    }

    public void encerrar() {
        this.executando = false;
        this.interrupt();
    }
}
