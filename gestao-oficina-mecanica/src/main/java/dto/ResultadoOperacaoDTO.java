package dto;

public class ResultadoOperacaoDTO<T> {
    private final boolean sucesso;
    private final String mensagem;
    private final T dados;

    private ResultadoOperacaoDTO(boolean sucesso, String mensagem, T dados) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
        this.dados = dados;
    }

    public static <T> ResultadoOperacaoDTO<T> ok(String mensagem, T dados) {
        return new ResultadoOperacaoDTO<T>(true, mensagem, dados);
    }

    public static <T> ResultadoOperacaoDTO<T> ok(String mensagem) {
        return new ResultadoOperacaoDTO<T>(true, mensagem, null);
    }

    public static <T> ResultadoOperacaoDTO<T> erro(String mensagem) {
        return new ResultadoOperacaoDTO<T>(false, mensagem, null);
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public String getMensagem() {
        return mensagem;
    }

    public T getDados() {
        return dados;
    }
}
