package dao;

import dto.PecaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PecaDAO implements DAO<PecaDTO, Integer> {

    private Connection conn;

    public PecaDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(PecaDTO pecaDTO) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "INSERT INTO peca (nome, descricao, fabricante, preco_unitario, quantidade_disponivel, quantidade_reservada) "
                    + "VALUES (?, ?, ?, ?, ?, 0)",
                    Statement.RETURN_GENERATED_KEYS);
            st.setString(1, pecaDTO.getNome());
            st.setString(2, pecaDTO.getDescricao());
            st.setString(3, pecaDTO.getFabricante());
            st.setBigDecimal(4, pecaDTO.getPrecoUnitario());
            st.setInt(5, pecaDTO.getQuantidadeDisponivel());

            int linhasAfetadas = st.executeUpdate();
            if (linhasAfetadas > 0) {
                rs = st.getGeneratedKeys();
                if (rs.next()) {
                    pecaDTO.setCodigo(rs.getInt(1));
                }
                pecaDTO.setQuantidadeReservada(0);
            }
            return linhasAfetadas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    @Override
    public List<PecaDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM peca ORDER BY nome");
            rs = st.executeQuery();
            List<PecaDTO> lista = new ArrayList<PecaDTO>();
            while (rs.next()) {
                lista.add(mapearPeca(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public PecaDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM peca WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearPeca(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(PecaDTO pecaDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE peca SET nome = ?, descricao = ?, fabricante = ?, preco_unitario = ?, "
                    + "quantidade_disponivel = ? WHERE codigo = ?");
            st.setString(1, pecaDTO.getNome());
            st.setString(2, pecaDTO.getDescricao());
            st.setString(3, pecaDTO.getFabricante());
            st.setBigDecimal(4, pecaDTO.getPrecoUnitario());
            st.setInt(5, pecaDTO.getQuantidadeDisponivel());
            st.setInt(6, pecaDTO.getCodigo());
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
            st = conn.prepareStatement("DELETE FROM peca WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public boolean possuiOrdensServico(int codigoPeca) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) AS total FROM os_peca WHERE codigo_peca = ?");
            st.setInt(1, codigoPeca);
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

    public int obterQuantidadeComprometidaEmOSAtivas(int codigoPeca) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "SELECT COALESCE(SUM(op.quantidade), 0) AS comprometida "
                    + "FROM os_peca op INNER JOIN ordem_servico os ON op.codigo_os = os.codigo "
                    + "WHERE op.codigo_peca = ? AND os.situacao IN ('ABERTA', 'EM_EXECUCAO', 'AGUARDANDO_PECAS')");
            st.setInt(1, codigoPeca);
            rs = st.executeQuery();
            if (rs.next()) {
                return rs.getInt("comprometida");
            }
            return 0;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    private PecaDTO mapearPeca(ResultSet rs) throws SQLException {
        PecaDTO p = new PecaDTO();
        p.setCodigo(rs.getInt("codigo"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setFabricante(rs.getString("fabricante"));
        p.setPrecoUnitario(rs.getBigDecimal("preco_unitario"));
        p.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
        p.setQuantidadeReservada(rs.getInt("quantidade_reservada"));
        return p;
    }
}
