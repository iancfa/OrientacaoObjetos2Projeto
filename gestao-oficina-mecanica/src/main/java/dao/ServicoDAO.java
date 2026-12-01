package dao;

import dto.ServicoDTO;
import enums.SituacaoServico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO implements DAO<ServicoDTO, Integer> {

    private Connection conn;

    public ServicoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(ServicoDTO servicoDTO) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "INSERT INTO servico (nome, descricao, valor_mao_obra, tempo_estimado_minutos, situacao) "
                    + "VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            st.setString(1, servicoDTO.getNome());
            st.setString(2, servicoDTO.getDescricao());
            st.setBigDecimal(3, servicoDTO.getValorMaoObra());
            st.setInt(4, servicoDTO.getTempoEstimadoMinutos());
            st.setString(5, servicoDTO.getSituacao().name());

            int linhasAfetadas = st.executeUpdate();
            if (linhasAfetadas > 0) {
                rs = st.getGeneratedKeys();
                if (rs.next()) {
                    servicoDTO.setCodigo(rs.getInt(1));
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
    public List<ServicoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM servico ORDER BY nome");
            rs = st.executeQuery();
            List<ServicoDTO> lista = new ArrayList<ServicoDTO>();
            while (rs.next()) {
                lista.add(mapearServico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public ServicoDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM servico WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearServico(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(ServicoDTO servicoDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE servico SET nome = ?, descricao = ?, valor_mao_obra = ?, "
                    + "tempo_estimado_minutos = ?, situacao = ? WHERE codigo = ?");
            st.setString(1, servicoDTO.getNome());
            st.setString(2, servicoDTO.getDescricao());
            st.setBigDecimal(3, servicoDTO.getValorMaoObra());
            st.setInt(4, servicoDTO.getTempoEstimadoMinutos());
            st.setString(5, servicoDTO.getSituacao().name());
            st.setInt(6, servicoDTO.getCodigo());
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
            st = conn.prepareStatement("DELETE FROM servico WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public int alterarSituacao(int codigo, SituacaoServico situacao) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("UPDATE servico SET situacao = ? WHERE codigo = ?");
            st.setString(1, situacao.name());
            st.setInt(2, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public List<ServicoDTO> buscarAtivos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM servico WHERE situacao = 'ATIVO' ORDER BY nome");
            rs = st.executeQuery();
            List<ServicoDTO> lista = new ArrayList<ServicoDTO>();
            while (rs.next()) {
                lista.add(mapearServico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public boolean possuiOrdensServico(int codigoServico) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) AS total FROM os_servico WHERE codigo_servico = ?");
            st.setInt(1, codigoServico);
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

    private ServicoDTO mapearServico(ResultSet rs) throws SQLException {
        ServicoDTO s = new ServicoDTO();
        s.setCodigo(rs.getInt("codigo"));
        s.setNome(rs.getString("nome"));
        s.setDescricao(rs.getString("descricao"));
        s.setValorMaoObra(rs.getBigDecimal("valor_mao_obra"));
        s.setTempoEstimadoMinutos(rs.getInt("tempo_estimado_minutos"));
        s.setSituacao(SituacaoServico.valueOf(rs.getString("situacao")));
        return s;
    }
}
