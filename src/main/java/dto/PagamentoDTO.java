package dto;

import enums.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagamentoDTO {
    private int codigo;
    private OrdemServicoDTO ordemServico;
    private BigDecimal valorPago;
    private LocalDateTime dataPagamento;
    private FormaPagamento formaPagamento;

    public PagamentoDTO() {
        this.ordemServico = new OrdemServicoDTO();
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public OrdemServicoDTO getOrdemServico() {
        return ordemServico;
    }

    public void setOrdemServico(OrdemServicoDTO ordemServico) {
        this.ordemServico = ordemServico != null ? ordemServico : new OrdemServicoDTO();
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) {
        this.valorPago = valorPago;
    }

    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDateTime dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }
}
