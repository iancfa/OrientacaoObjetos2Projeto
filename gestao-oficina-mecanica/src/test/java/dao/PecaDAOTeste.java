package dao;

import dto.PecaDTO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class PecaDAOTeste {

    public static int cadastrarTeste() throws SQLException, IOException {
        PecaDTO pecaDTO = new PecaDTO();
        pecaDTO.setNome("Filtro de Óleo Teste");
        pecaDTO.setDescricao("Filtro de óleo linha leve");
        pecaDTO.setFabricante("Tecfil");
        pecaDTO.setPrecoUnitario(new BigDecimal("35.00"));
        pecaDTO.setQuantidadeDisponivel(20);

        Connection conn = BancoDados.conectar();
        int resultado = new PecaDAO(conn).cadastrar(pecaDTO);

        if (resultado > 0) {
            System.out.println("Peça cadastrada com sucesso. Código=" + pecaDTO.getCodigo());
            return pecaDTO.getCodigo();
        } else {
            System.out.println("Erro ao cadastrar peça.");
            return -1;
        }
    }

    public static void buscarTodosTeste() throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        List<PecaDTO> lista = new PecaDAO(conn).buscarTodos();
        for (PecaDTO p : lista) {
            System.out.println("Código=" + p.getCodigo()
                    + ", Nome=" + p.getNome()
                    + ", Fabricante=" + p.getFabricante()
                    + ", Preço=" + p.getPrecoUnitario()
                    + ", Qtd=" + p.getQuantidadeDisponivel());
        }
    }

    public static void buscarPorChaveTeste(int codigo) throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        PecaDTO p = new PecaDAO(conn).buscarPorChave(Integer.valueOf(codigo));
        if (p != null) {
            System.out.println("Encontrada -> Código=" + p.getCodigo() + ", Nome=" + p.getNome());
        } else {
            System.out.println("Peça não encontrada.");
        }
    }

    public static void atualizarTeste(int codigo) throws SQLException, IOException {
        Connection connBusca = BancoDados.conectar();
        PecaDTO p = new PecaDAO(connBusca).buscarPorChave(Integer.valueOf(codigo));
        if (p == null) {
            return;
        }
        p.setQuantidadeDisponivel(25);
        Connection conn = BancoDados.conectar();
        int resultado = new PecaDAO(conn).atualizar(p);
        if (resultado > 0) {
            System.out.println("Peça atualizada com sucesso.");
        } else {
            System.out.println("Erro ao atualizar peça.");
        }
    }

    public static void excluirTeste(int codigo) throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        int resultado = new PecaDAO(conn).excluir(Integer.valueOf(codigo));
        if (resultado > 0) {
            System.out.println("Peça excluída com sucesso.");
        } else {
            System.out.println("Erro ao excluir peça.");
        }
    }

    public static void main(String[] args) {
        try {
            int cod = PecaDAOTeste.cadastrarTeste();
            PecaDAOTeste.buscarTodosTeste();
            if (cod > 0) {
                PecaDAOTeste.buscarPorChaveTeste(cod);
                PecaDAOTeste.atualizarTeste(cod);
                PecaDAOTeste.excluirTeste(cod);
            }
        } catch (SQLException | IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
