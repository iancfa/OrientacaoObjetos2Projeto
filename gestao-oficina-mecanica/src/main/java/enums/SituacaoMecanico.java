package enums;

public enum SituacaoMecanico {
    ATIVO("Ativo"),
    INATIVO("Inativo");

    private final String descricao;

    SituacaoMecanico(String descricao) {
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
