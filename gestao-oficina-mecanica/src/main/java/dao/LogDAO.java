package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogDAO {
    private static final String DIRETORIO_LOGS = "logs";
    private static final String ARQUIVO_LOG = "sistema_oficina.log";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static synchronized void registrar(String operacao, String entidade, String idRegistro, String resultado, String descricao) {
        BufferedWriter writer = null;
        try {
            File pasta = new File(DIRETORIO_LOGS);
            if (!pasta.exists()) {
                pasta.mkdirs();
            }

            File arquivo = new File(pasta, ARQUIVO_LOG);
            writer = new BufferedWriter(new FileWriter(arquivo, true));

            LocalDateTime agora = LocalDateTime.now();
            String linha = String.format(
                    "[%s] [%s] | OPERACAO: %s | ENTIDADE: %s | ID: %s | RESULTADO: %s | DESCRICAO: %s",
                    agora.format(FORMATO_DATA),
                    agora.format(FORMATO_HORA),
                    valorSeguro(operacao),
                    valorSeguro(entidade),
                    valorSeguro(idRegistro),
                    valorSeguro(resultado),
                    valorSeguro(descricao)
            );

            writer.write(linha);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            System.err.println("Aviso: não foi possível gravar no arquivo de log: " + e.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.err.println("Aviso: erro ao fechar arquivo de log: " + e.getMessage());
                }
            }
        }
    }

    public static void registrarSucesso(String operacao, String entidade, int idRegistro, String descricao) {
        registrar(operacao, entidade, String.valueOf(idRegistro), "SUCESSO", descricao);
    }

    public static void registrarSucesso(String operacao, String entidade, String idRegistro, String descricao) {
        registrar(operacao, entidade, idRegistro, "SUCESSO", descricao);
    }

    public static void registrarErro(String operacao, String entidade, String idRegistro, String descricao) {
        registrar(operacao, entidade, idRegistro, "ERRO", descricao);
    }

    public static File obterArquivoLog() {
        return new File(DIRETORIO_LOGS, ARQUIVO_LOG);
    }

    public static synchronized String lerConteudoLog() {
        File arquivo = obterArquivoLog();
        if (!arquivo.exists()) {
            return "Nenhum registro de log gravado ainda.";
        }

        StringBuilder conteudo = new StringBuilder();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(arquivo));
            String linha = reader.readLine();
            while (linha != null) {
                conteudo.append(linha).append("\n");
                linha = reader.readLine();
            }
            return conteudo.toString();
        } catch (IOException e) {
            return "Erro ao ler arquivo de log: " + e.getMessage();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.err.println("Aviso: erro ao fechar leitor de log: " + e.getMessage());
                }
            }
        }
    }

    private static String valorSeguro(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return "-";
        }
        return texto.replace("\n", " ").replace("\r", " ");
    }
}
