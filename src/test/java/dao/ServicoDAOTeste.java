package dao;

import dto.ServicoDTO;
import enums.SituacaoServico;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ServicoDAOTeste {

    public static int cadastrarTeste() throws SQLException, IOException {
        ServicoDTO servicoDTO = new ServicoDTO();
        servicoDTO.setNome("Alinhamento e Balanceamento Teste");
        servicoDTO.setDescricao("Alinhamento 3D e balanceamento das 4 rodas");
        servicoDTO.setValorMaoObra(new BigDecimal("150.00"));
        servicoDTO.setTempoEstimadoMinutos(60);
        servicoDTO.setSituacao(SituacaoServico.ATIVO);

        Connection conn = BancoDados.conectar();
        int resultado = new ServicoDAO(conn).cadastrar(servicoDTO);

        if (resultado > 0) {
            System.out.println("Serviço cadastrado com sucesso. Código=" + servicoDTO.getCodigo());
            return servicoDTO.getCodigo();
        } else {
            System.out.println("Erro ao cadastrar serviço.");
            return -1;
        }
    }

    public static void buscarTodosTeste() throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        List<ServicoDTO> lista = new ServicoDAO(conn).buscarTodos();

        for (ServicoDTO s : lista) {
            System.out.println("Código=" + s.getCodigo()
                    + ", Nome=" + s.getNome()
                    + ", Mão de Obra=" + s.getValorMaoObra()
                    + ", Tempo=" + s.getTempoEstimadoMinutos() + " min");
        }
    }

    public static void buscarPorChaveTeste(int codigo) throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        ServicoDTO s = new ServicoDAO(conn).buscarPorChave(Integer.valueOf(codigo));
        if (s != null) {
            System.out.println("Encontrado -> Código=" + s.getCodigo() + ", Nome=" + s.getNome());
        } else {
            System.out.println("Serviço não encontrado.");
        }
    }

    public static void atualizarTeste(int codigo) throws SQLException, IOException {
        Connection connBusca = BancoDados.conectar();
        ServicoDTO s = new ServicoDAO(connBusca).buscarPorChave(Integer.valueOf(codigo));
        if (s == null) {
            return;
        }
        s.setValorMaoObra(new BigDecimal("180.00"));
        Connection conn = BancoDados.conectar();
        int resultado = new ServicoDAO(conn).atualizar(s);
        if (resultado > 0) {
            System.out.println("Serviço atualizado com sucesso.");
        } else {
            System.out.println("Erro ao atualizar serviço.");
        }
    }

    public static void excluirTeste(int codigo) throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        int resultado = new ServicoDAO(conn).excluir(Integer.valueOf(codigo));
        if (resultado > 0) {
            System.out.println("Serviço excluído com sucesso.");
        } else {
            System.out.println("Erro ao excluir serviço.");
        }
    }

    public static void main(String[] args) {
        try {
            int cod = ServicoDAOTeste.cadastrarTeste();
            ServicoDAOTeste.buscarTodosTeste();
            if (cod > 0) {
                ServicoDAOTeste.buscarPorChaveTeste(cod);
                ServicoDAOTeste.atualizarTeste(cod);
                ServicoDAOTeste.excluirTeste(cod);
            }
        } catch (SQLException | IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
