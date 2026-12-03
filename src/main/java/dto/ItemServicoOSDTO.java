package dto;

import java.math.BigDecimal;

public class ItemServicoOSDTO {
    private int codigo;
    private int codigoOS;
    private ServicoDTO servico;
    private BigDecimal valorCobrado;
    private int tempoEstimadoMinutos;

    public ItemServicoOSDTO() {
        this.servico = new ServicoDTO();
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigoOS() {
        return codigoOS;
    }

    public void setCodigoOS(int codigoOS) {
        this.codigoOS = codigoOS;
    }

    public ServicoDTO getServico() {
        return servico;
    }

    public void setServico(ServicoDTO servico) {
        this.servico = servico != null ? servico : new ServicoDTO();
    }

    public BigDecimal getValorCobrado() {
        return valorCobrado;
    }

    public void setValorCobrado(BigDecimal valorCobrado) {
        this.valorCobrado = valorCobrado;
    }

    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    public void setTempoEstimadoMinutos(int tempoEstimadoMinutos) {
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
    }
}
