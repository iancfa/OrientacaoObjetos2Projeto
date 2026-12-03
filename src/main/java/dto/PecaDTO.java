package dto;

import java.math.BigDecimal;

public class PecaDTO {
    private int codigo;
    private String nome;
    private String descricao;
    private String fabricante;
    private BigDecimal precoUnitario;
    private int quantidadeDisponivel;
    private int quantidadeReservada;

    public PecaDTO() {
    }

    public PecaDTO(int codigo, String nome, String descricao, String fabricante,
                   BigDecimal precoUnitario, int quantidadeDisponivel, int quantidadeReservada) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.fabricante = fabricante;
        this.precoUnitario = precoUnitario;
        this.quantidadeDisponivel = quantidadeDisponivel;
        this.quantidadeReservada = quantidadeReservada;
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

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(int quantidadeDisponivel) {
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public int getQuantidadeReservada() {
        return quantidadeReservada;
    }

    public void setQuantidadeReservada(int quantidadeReservada) {
        this.quantidadeReservada = quantidadeReservada;
    }

    public int getQuantidadeLivre() {
        return quantidadeDisponivel - quantidadeReservada;
    }

    @Override
    public String toString() {
        return codigo + " - " + nome + " (" + fabricante + " | Livre: " + getQuantidadeLivre() + ")";
    }
}
