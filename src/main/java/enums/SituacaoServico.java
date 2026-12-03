package enums;

public enum SituacaoServico {
    ATIVO("Ativo"),
    INATIVO("Inativo");

    private final String descricao;

    SituacaoServico(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
