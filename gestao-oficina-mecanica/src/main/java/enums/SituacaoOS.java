package enums;

public enum SituacaoOS {
    ABERTA("Aberta"),
    EM_EXECUCAO("Em Execução"),
    AGUARDANDO_PECAS("Aguardando Peças"),
    CONCLUIDA("Concluída"),
    CANCELADA("Cancelada");

    private final String descricao;

    SituacaoOS(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean podeTransicionarPara(SituacaoOS novaSituacao) {
        if (novaSituacao == null || this == novaSituacao) {
            return false;
        }
        if (this == CONCLUIDA || this == CANCELADA) {
            return false;
        }
        if (novaSituacao == CANCELADA) {
            return false;
        }
        if (this == ABERTA) {
            return novaSituacao == EM_EXECUCAO || novaSituacao == AGUARDANDO_PECAS;
        }
        if (this == EM_EXECUCAO) {
            return novaSituacao == AGUARDANDO_PECAS || novaSituacao == CONCLUIDA;
        }
        if (this == AGUARDANDO_PECAS) {
            return novaSituacao == EM_EXECUCAO || novaSituacao == CONCLUIDA;
        }
        return false;
    }

    public boolean estaFinalizada() {
        return this == CONCLUIDA || this == CANCELADA;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
