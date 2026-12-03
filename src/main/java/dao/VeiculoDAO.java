package dao;

import dto.ClienteDTO;
import dto.VeiculoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VeiculoDAO implements DAO<VeiculoDTO, Integer> {

    private static final String SELECT_BASE =
            "SELECT v.codigo, v.codigo_cliente, v.placa, v.marca, v.modelo, v.ano_fabricacao, "
            + "v.cor, v.quilometragem_atual, c.nome_completo AS nome_proprietario, "
            + "c.cpf AS cpf_proprietario, c.telefone AS telefone_proprietario, c.email AS email_proprietario "
            + "FROM veiculo v INNER JOIN cliente c ON v.codigo_cliente = c.codigo ";

    private Connection conn;

    public VeiculoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(VeiculoDTO veiculoDTO) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "INSERT INTO veiculo (codigo_cliente, placa, marca, modelo, ano_fabricacao, cor, quilometragem_atual) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            st.setInt(1, veiculoDTO.getCliente().getCodigo());
            st.setString(2, veiculoDTO.getPlaca());
            st.setString(3, veiculoDTO.getMarca());
            st.setString(4, veiculoDTO.getModelo());
            st.setInt(5, veiculoDTO.getAnoFabricacao());
            st.setString(6, veiculoDTO.getCor());
            st.setInt(7, veiculoDTO.getQuilometragemAtual());

            int linhasAfetadas = st.executeUpdate();
            if (linhasAfetadas > 0) {
                rs = st.getGeneratedKeys();
                if (rs.next()) {
                    veiculoDTO.setCodigo(rs.getInt(1));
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
    public List<VeiculoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "ORDER BY v.codigo DESC");
            rs = st.executeQuery();
            List<VeiculoDTO> listaVeiculos = new ArrayList<VeiculoDTO>();
            while (rs.next()) {
                listaVeiculos.add(mapearVeiculo(rs));
            }
            return listaVeiculos;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public VeiculoDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE v.codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearVeiculo(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(VeiculoDTO veiculoDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE veiculo SET codigo_cliente = ?, placa = ?, marca = ?, modelo = ?, "
                    + "ano_fabricacao = ?, cor = ?, quilometragem_atual = ? WHERE codigo = ?");
            st.setInt(1, veiculoDTO.getCliente().getCodigo());
            st.setString(2, veiculoDTO.getPlaca());
            st.setString(3, veiculoDTO.getMarca());
            st.setString(4, veiculoDTO.getModelo());
            st.setInt(5, veiculoDTO.getAnoFabricacao());
            st.setString(6, veiculoDTO.getCor());
            st.setInt(7, veiculoDTO.getQuilometragemAtual());
            st.setInt(8, veiculoDTO.getCodigo());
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
            st = conn.prepareStatement("DELETE FROM veiculo WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public VeiculoDTO buscarPorPlaca(String placa) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE UPPER(v.placa) = UPPER(?)");
            st.setString(1, placa);
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearVeiculo(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<VeiculoDTO> buscarPorCpfProprietario(String cpf) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE c.cpf = ? ORDER BY v.placa");
            st.setString(1, cpf);
            rs = st.executeQuery();
            List<VeiculoDTO> lista = new ArrayList<VeiculoDTO>();
            while (rs.next()) {
                lista.add(mapearVeiculo(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<VeiculoDTO> buscarPorCliente(int codigoCliente) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE v.codigo_cliente = ? ORDER BY v.placa");
            st.setInt(1, codigoCliente);
            rs = st.executeQuery();
            List<VeiculoDTO> lista = new ArrayList<VeiculoDTO>();
            while (rs.next()) {
                lista.add(mapearVeiculo(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public boolean possuiOrdensServico(int codigoVeiculo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) AS total FROM ordem_servico WHERE codigo_veiculo = ?");
            st.setInt(1, codigoVeiculo);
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

    private VeiculoDTO mapearVeiculo(ResultSet rs) throws SQLException {
        VeiculoDTO v = new VeiculoDTO();
        v.setCodigo(rs.getInt("codigo"));
        v.setPlaca(rs.getString("placa"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnoFabricacao(rs.getInt("ano_fabricacao"));
        v.setCor(rs.getString("cor"));
        v.setQuilometragemAtual(rs.getInt("quilometragem_atual"));

        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setCodigo(rs.getInt("codigo_cliente"));
        clienteDTO.setNomeCompleto(rs.getString("nome_proprietario"));
        clienteDTO.setCpf(rs.getString("cpf_proprietario"));
        clienteDTO.setTelefone(rs.getString("telefone_proprietario"));
        clienteDTO.setEmail(rs.getString("email_proprietario"));
        v.setCliente(clienteDTO);
        return v;
    }
}
