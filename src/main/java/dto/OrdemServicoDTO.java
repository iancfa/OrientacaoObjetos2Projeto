package dto;

import enums.SituacaoOS;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdemServicoDTO {
    private int codigo;
    private ClienteDTO cliente;
    private VeiculoDTO veiculo;
    private LocalDateTime dataEntrada;
    private int quilometragemVeiculo;
    private String descricaoProblema;
    private String diagnosticoInicial;
    private String observacoes;
    private SituacaoOS situacao;
    private LocalDateTime dataInicioExecucao;
    private LocalDateTime dataConclusao;
    private LocalDateTime dataUltimaAtualizacao;
    private String motivoCancelamento;
    private BigDecimal valorTotalEstimado;

    private int tempoEstimadoTotalMinutos;
    private long minutosDecorridos;

    private List<ItemServicoOSDTO> servicos;
    private List<ItemPecaOSDTO> pecas;
    private List<MecanicoDTO> mecanicos;
    private List<HistoricoSituacaoOSDTO> historicoSituacoes;

    public OrdemServicoDTO() {
        this.cliente = new ClienteDTO();
        this.veiculo = new VeiculoDTO();
        this.situacao = SituacaoOS.ABERTA;
        this.valorTotalEstimado = BigDecimal.ZERO;
        this.servicos = new ArrayList<ItemServicoOSDTO>();
        this.pecas = new ArrayList<ItemPecaOSDTO>();
        this.mecanicos = new ArrayList<MecanicoDTO>();
        this.historicoSituacoes = new ArrayList<HistoricoSituacaoOSDTO>();
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public ClienteDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteDTO cliente) {
        this.cliente = cliente != null ? cliente : new ClienteDTO();
    }

    public VeiculoDTO getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(VeiculoDTO veiculo) {
        this.veiculo = veiculo != null ? veiculo : new VeiculoDTO();
    }

    public LocalDateTime getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDateTime dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public int getQuilometragemVeiculo() {
        return quilometragemVeiculo;
    }

    public void setQuilometragemVeiculo(int quilometragemVeiculo) {
        this.quilometragemVeiculo = quilometragemVeiculo;
    }

    public String getDescricaoProblema() {
        return descricaoProblema;
    }

    public void setDescricaoProblema(String descricaoProblema) {
        this.descricaoProblema = descricaoProblema;
    }

    public String getDiagnosticoInicial() {
        return diagnosticoInicial;
    }

    public void setDiagnosticoInicial(String diagnosticoInicial) {
        this.diagnosticoInicial = diagnosticoInicial;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public SituacaoOS getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoOS situacao) {
        this.situacao = situacao;
    }

    public LocalDateTime getDataInicioExecucao() {
        return dataInicioExecucao;
    }

    public void setDataInicioExecucao(LocalDateTime dataInicioExecucao) {
        this.dataInicioExecucao = dataInicioExecucao;
    }

    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }

    public void setDataConclusao(LocalDateTime dataConclusao) {
        this.dataConclusao = dataConclusao;
    }

    public LocalDateTime getDataUltimaAtualizacao() {
        return dataUltimaAtualizacao;
    }

    public void setDataUltimaAtualizacao(LocalDateTime dataUltimaAtualizacao) {
        this.dataUltimaAtualizacao = dataUltimaAtualizacao;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public void setMotivoCancelamento(String motivoCancelamento) {
        this.motivoCancelamento = motivoCancelamento;
    }

    public BigDecimal getValorTotalEstimado() {
        return valorTotalEstimado;
    }

    public void setValorTotalEstimado(BigDecimal valorTotalEstimado) {
        this.valorTotalEstimado = valorTotalEstimado;
    }

    public int getTempoEstimadoTotalMinutos() {
        return tempoEstimadoTotalMinutos;
    }

    public void setTempoEstimadoTotalMinutos(int tempoEstimadoTotalMinutos) {
        this.tempoEstimadoTotalMinutos = tempoEstimadoTotalMinutos;
    }

    public long getMinutosDecorridos() {
        return minutosDecorridos;
    }

    public void setMinutosDecorridos(long minutosDecorridos) {
        this.minutosDecorridos = minutosDecorridos;
    }

    public List<ItemServicoOSDTO> getServicos() {
        return servicos;
    }

    public void setServicos(List<ItemServicoOSDTO> servicos) {
        this.servicos = servicos;
    }

    public List<ItemPecaOSDTO> getPecas() {
        return pecas;
    }

    public void setPecas(List<ItemPecaOSDTO> pecas) {
        this.pecas = pecas;
    }

    public List<MecanicoDTO> getMecanicos() {
        return mecanicos;
    }

    public void setMecanicos(List<MecanicoDTO> mecanicos) {
        this.mecanicos = mecanicos;
    }

    public List<HistoricoSituacaoOSDTO> getHistoricoSituacoes() {
        return historicoSituacoes;
    }

    public void setHistoricoSituacoes(List<HistoricoSituacaoOSDTO> historicoSituacoes) {
        this.historicoSituacoes = historicoSituacoes;
    }

    @Override
    public String toString() {
        String placa = veiculo != null && veiculo.getPlaca() != null ? veiculo.getPlaca() : "-";
        return "OS #" + codigo + " - " + placa + " [" + situacao + "] - R$ " + valorTotalEstimado;
    }
}
