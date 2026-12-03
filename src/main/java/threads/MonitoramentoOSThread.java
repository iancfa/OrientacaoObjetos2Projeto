package threads;

import dto.OrdemServicoDTO;
import java.util.List;
import service.OrdemServicoService;

public class MonitoramentoOSThread extends Thread {
    private final OrdemServicoService ordemServicoService;
    private final MonitoramentoOSListener listener;
    private final long intervaloMilissegundos;
    private volatile boolean executando;

    public MonitoramentoOSThread(MonitoramentoOSListener listener, long intervaloMilissegundos) {
        super("Thread-Monitoramento-OS");
        this.ordemServicoService = new OrdemServicoService();
        this.listener = listener;
        this.intervaloMilissegundos = intervaloMilissegundos > 0 ? intervaloMilissegundos : 10000L;
        this.executando = true;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (executando) {
            List<OrdemServicoDTO> atrasadas = ordemServicoService.listarOrdensEmAndamentoAtrasadas();
            if (listener != null) {
                listener.aoAtualizarOrdensAtrasadas(atrasadas);
            }
            try {
                Thread.sleep(intervaloMilissegundos);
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
