package dto;

import enums.SituacaoServico;
import java.math.BigDecimal;

public class ServicoDTO {
    private int codigo;
    private String nome;
    private String descricao;
    private BigDecimal valorMaoObra;
    private int tempoEstimadoMinutos;
    private SituacaoServico situacao;

    public ServicoDTO() {
        this.situacao = SituacaoServico.ATIVO;
    }

    public ServicoDTO(int codigo, String nome, String descricao, BigDecimal valorMaoObra,
                      int tempoEstimadoMinutos, SituacaoServico situacao) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.valorMaoObra = valorMaoObra;
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
        this.situacao = situacao != null ? situacao : SituacaoServico.ATIVO;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValorMaoObra() {
        return valorMaoObra;
    }

    public void setValorMaoObra(BigDecimal valorMaoObra) {
        this.valorMaoObra = valorMaoObra;
    }

    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    public void setTempoEstimadoMinutos(int tempoEstimadoMinutos) {
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
    }

    public SituacaoServico getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoServico situacao) {
        this.situacao = situacao;
    }

    @Override
    public String toString() {
        return codigo + " - " + nome + " (R$ " + valorMaoObra + " / " + tempoEstimadoMinutos + " min)";
    }
}
