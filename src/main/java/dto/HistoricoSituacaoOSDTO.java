package dto;

import enums.SituacaoOS;
import java.time.LocalDateTime;

public class HistoricoSituacaoOSDTO {
    private int codigo;
    private int codigoOS;
    private SituacaoOS situacaoAnterior;
    private SituacaoOS situacaoNova;
    private String observacao;
    private LocalDateTime dataHoraAlteracao;

    public HistoricoSituacaoOSDTO() {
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

    public SituacaoOS getSituacaoAnterior() {
        return situacaoAnterior;
    }

    public void setSituacaoAnterior(SituacaoOS situacaoAnterior) {
        this.situacaoAnterior = situacaoAnterior;
    }

    public SituacaoOS getSituacaoNova() {
        return situacaoNova;
    }

    public void setSituacaoNova(SituacaoOS situacaoNova) {
        this.situacaoNova = situacaoNova;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public LocalDateTime getDataHoraAlteracao() {
        return dataHoraAlteracao;
    }

    public void setDataHoraAlteracao(LocalDateTime dataHoraAlteracao) {
        this.dataHoraAlteracao = dataHoraAlteracao;
    }
}
