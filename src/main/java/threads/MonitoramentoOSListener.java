package threads;

import dto.OrdemServicoDTO;
import java.util.List;

public interface MonitoramentoOSListener {
    void aoAtualizarOrdensAtrasadas(List<OrdemServicoDTO> ordensAtrasadas);
}
