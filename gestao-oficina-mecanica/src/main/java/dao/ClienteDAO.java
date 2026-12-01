package dao;

import dto.ClienteDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements DAO<ClienteDTO, Integer> {

    private Connection conn;

    public ClienteDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(ClienteDTO clienteDTO) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "INSERT INTO cliente (nome_completo, cpf, telefone, email, data_nascimento) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            st.setString(1, clienteDTO.getNomeCompleto());
            st.setString(2, clienteDTO.getCpf());
            st.setString(3, clienteDTO.getTelefone());
            st.setString(4, clienteDTO.getEmail());
            st.setObject(5, clienteDTO.getDataNascimento());

            int linhasAfetadas = st.executeUpdate();
            if (linhasAfetadas > 0) {
                rs = st.getGeneratedKeys();
                if (rs.next()) {
                    clienteDTO.setCodigo(rs.getInt(1));
                }
            }
            return linhasAfetadas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    @Override
    public List<ClienteDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT codigo, nome_completo, cpf, telefone, email, data_nascimento FROM cliente ORDER BY nome_completo");
            rs = st.executeQuery();
            List<ClienteDTO> listaClientes = new ArrayList<ClienteDTO>();
            while (rs.next()) {
                listaClientes.add(mapearCliente(rs));
            }
            return listaClientes;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public ClienteDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT codigo, nome_completo, cpf, telefone, email, data_nascimento FROM cliente WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearCliente(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(ClienteDTO clienteDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE cliente SET nome_completo = ?, cpf = ?, telefone = ?, email = ?, data_nascimento = ? WHERE codigo = ?");
            st.setString(1, clienteDTO.getNomeCompleto());
            st.setString(2, clienteDTO.getCpf());
            st.setString(3, clienteDTO.getTelefone());
            st.setString(4, clienteDTO.getEmail());
            st.setObject(5, clienteDTO.getDataNascimento());
            st.setInt(6, clienteDTO.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    @Override
    public int excluir(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("DELETE FROM cliente WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public ClienteDTO buscarPorCpf(String cpf) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT codigo, nome_completo, cpf, telefone, email, data_nascimento FROM cliente WHERE cpf = ?");
            st.setString(1, cpf);
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearCliente(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public boolean possuiVeiculosOuOS(int codigoCliente) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "SELECT (SELECT COUNT(*) FROM veiculo WHERE codigo_cliente = ?) + "
                    + "(SELECT COUNT(*) FROM ordem_servico WHERE codigo_cliente = ?) AS total");
            st.setInt(1, codigoCliente);
            st.setInt(2, codigoCliente);
            rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
            return false;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    private ClienteDTO mapearCliente(ResultSet rs) throws SQLException {
        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setCodigo(rs.getInt("codigo"));
        clienteDTO.setNomeCompleto(rs.getString("nome_completo"));
        clienteDTO.setCpf(rs.getString("cpf"));
        clienteDTO.setTelefone(rs.getString("telefone"));
        clienteDTO.setEmail(rs.getString("email"));
        clienteDTO.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        return clienteDTO;
    }
}
