package dto;

import enums.SituacaoMecanico;
import java.time.LocalDate;

public class MecanicoDTO {
    private int codigo;
    private String nomeCompleto;
    private String cpf;
    private String telefone;
    private String especialidade;
    private LocalDate dataContratacao;
    private SituacaoMecanico situacao;

    public MecanicoDTO() {
        this.situacao = SituacaoMecanico.ATIVO;
    }

    public MecanicoDTO(int codigo, String nomeCompleto, String cpf, String telefone,
                       String especialidade, LocalDate dataContratacao, SituacaoMecanico situacao) {
        this.codigo = codigo;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.telefone = telefone;
        this.especialidade = especialidade;
        this.dataContratacao = dataContratacao;
        this.situacao = situacao != null ? situacao : SituacaoMecanico.ATIVO;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public LocalDate getDataContratacao() {
        return dataContratacao;
    }

    public void setDataContratacao(LocalDate dataContratacao) {
        this.dataContratacao = dataContratacao;
    }

    public SituacaoMecanico getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoMecanico situacao) {
        this.situacao = situacao;
    }

    @Override
    public String toString() {
        return codigo + " - " + nomeCompleto + " [" + especialidade + " - " + situacao + "]";
    }
}
