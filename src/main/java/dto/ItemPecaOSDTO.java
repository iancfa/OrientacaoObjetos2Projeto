package dto;

import java.math.BigDecimal;

public class ItemPecaOSDTO {
    private int codigo;
    private int codigoOS;
    private PecaDTO peca;
    private int quantidade;
    private BigDecimal precoUnitarioCobrado;

    public ItemPecaOSDTO() {
        this.peca = new PecaDTO();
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

    public PecaDTO getPeca() {
        return peca;
    }

    public void setPeca(PecaDTO peca) {
        this.peca = peca != null ? peca : new PecaDTO();
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitarioCobrado() {
        return precoUnitarioCobrado;
    }

    public void setPrecoUnitarioCobrado(BigDecimal precoUnitarioCobrado) {
        this.precoUnitarioCobrado = precoUnitarioCobrado;
    }

    public BigDecimal getSubtotal() {
        if (precoUnitarioCobrado == null) {
            return BigDecimal.ZERO;
        }
        return precoUnitarioCobrado.multiply(BigDecimal.valueOf(quantidade));
    }
}
