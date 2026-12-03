package dto;

public class VeiculoDTO {
    private int codigo;
    private ClienteDTO cliente;
    private String placa;
    private String marca;
    private String modelo;
    private int anoFabricacao;
    private String cor;
    private int quilometragemAtual;

    public VeiculoDTO() {
        this.cliente = new ClienteDTO();
    }

    public VeiculoDTO(int codigo, ClienteDTO cliente, String placa, String marca, String modelo,
                      int anoFabricacao, String cor, int quilometragemAtual) {
        this.codigo = codigo;
        this.cliente = cliente != null ? cliente : new ClienteDTO();
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.anoFabricacao = anoFabricacao;
        this.cor = cor;
        this.quilometragemAtual = quilometragemAtual;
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

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnoFabricacao() {
        return anoFabricacao;
    }

    public void setAnoFabricacao(int anoFabricacao) {
        this.anoFabricacao = anoFabricacao;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public int getQuilometragemAtual() {
        return quilometragemAtual;
    }

    public void setQuilometragemAtual(int quilometragemAtual) {
        this.quilometragemAtual = quilometragemAtual;
    }

    @Override
    public String toString() {
        return codigo + " - " + placa + " (" + marca + " " + modelo + ")";
    }
}
