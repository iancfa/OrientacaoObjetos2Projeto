package dao;

import dto.ClienteDTO;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ClienteDAOTeste {

    public static int cadastrarTeste() throws SQLException, IOException {
        String sufixo = String.valueOf(System.currentTimeMillis() % 100);
        if (sufixo.length() == 1) {
            sufixo = "0" + sufixo;
        }

        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setNomeCompleto("Cliente Teste DAO");
        clienteDTO.setCpf("999.888.777-" + sufixo);
        clienteDTO.setTelefone("(42) 99999-1234");
        clienteDTO.setEmail("cliente.dao@teste.com");
        clienteDTO.setDataNascimento(LocalDate.of(1995, 3, 20));

        Connection conn = BancoDados.conectar();
        int resultado = new ClienteDAO(conn).cadastrar(clienteDTO);

        if (resultado > 0) {
            System.out.println("Cliente cadastrado com sucesso. Código=" + clienteDTO.getCodigo());
            return clienteDTO.getCodigo();
        } else {
            System.out.println("Erro ao cadastrar um novo cliente.");
            return -1;
        }
    }

    public static void buscarTodosTeste() throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        List<ClienteDTO> listaClientes = new ClienteDAO(conn).buscarTodos();

        for (ClienteDTO clienteDTO : listaClientes) {
            System.out.println("Código=" + clienteDTO.getCodigo()
                    + ", Nome=" + clienteDTO.getNomeCompleto()
                    + ", CPF=" + clienteDTO.getCpf()
                    + ", Telefone=" + clienteDTO.getTelefone());
        }
    }

    public static void buscarPorChaveTeste(int codigoCliente) throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        ClienteDTO clienteDTO = new ClienteDAO(conn).buscarPorChave(Integer.valueOf(codigoCliente));

        if (clienteDTO != null) {
            System.out.println("Encontrado -> Código=" + clienteDTO.getCodigo()
                    + ", Nome=" + clienteDTO.getNomeCompleto()
                    + ", CPF=" + clienteDTO.getCpf());
        } else {
            System.out.println("Cliente não encontrado.");
        }
    }

    public static void atualizarTeste(int codigoCliente) throws SQLException, IOException {
        Connection connBusca = BancoDados.conectar();
        ClienteDTO clienteDTO = new ClienteDAO(connBusca).buscarPorChave(Integer.valueOf(codigoCliente));
        if (clienteDTO == null) {
            System.out.println("Cliente não encontrado para atualização.");
            return;
        }

        clienteDTO.setNomeCompleto("Cliente Teste DAO Atualizado");
        clienteDTO.setTelefone("(42) 98888-4321");

        Connection conn = BancoDados.conectar();
        int resultado = new ClienteDAO(conn).atualizar(clienteDTO);

        if (resultado > 0) {
            System.out.println("Cliente atualizado com sucesso.");
        } else {
            System.out.println("Erro ao atualizar o cliente.");
        }
    }

    public static void excluirTeste(int codigoCliente) throws SQLException, IOException {
        Connection conn = BancoDados.conectar();
        int resultado = new ClienteDAO(conn).excluir(Integer.valueOf(codigoCliente));

        if (resultado > 0) {
            System.out.println("Cliente excluído com sucesso.");
        } else {
            System.out.println("Erro ao excluir o cliente.");
        }
    }

    public static void main(String[] args) {
        try {
            int codigoGerado = ClienteDAOTeste.cadastrarTeste();
            ClienteDAOTeste.buscarTodosTeste();
            if (codigoGerado > 0) {
                ClienteDAOTeste.buscarPorChaveTeste(codigoGerado);
                ClienteDAOTeste.atualizarTeste(codigoGerado);
                ClienteDAOTeste.excluirTeste(codigoGerado);
            }
        } catch (SQLException | IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
