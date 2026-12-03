package dao;

import dto.MecanicoDTO;
import enums.SituacaoMecanico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MecanicoDAO implements DAO<MecanicoDTO, Integer> {

    private Connection conn;

    public MecanicoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(MecanicoDTO mecanicoDTO) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "INSERT INTO mecanico (nome_completo, cpf, telefone, especialidade, data_contratacao, situacao) "
                    + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            st.setString(1, mecanicoDTO.getNomeCompleto());
            st.setString(2, mecanicoDTO.getCpf());
            st.setString(3, mecanicoDTO.getTelefone());
            st.setString(4, mecanicoDTO.getEspecialidade());
            st.setObject(5, mecanicoDTO.getDataContratacao());
            st.setString(6, mecanicoDTO.getSituacao().name());

            int linhasAfetadas = st.executeUpdate();
            if (linhasAfetadas > 0) {
                rs = st.getGeneratedKeys();
                if (rs.next()) {
                    mecanicoDTO.setCodigo(rs.getInt(1));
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
    public List<MecanicoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico ORDER BY nome_completo");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<MecanicoDTO>();
            while (rs.next()) {
                lista.add(mapearMecanico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public MecanicoDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearMecanico(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(MecanicoDTO mecanicoDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE mecanico SET nome_completo = ?, cpf = ?, telefone = ?, especialidade = ?, "
                    + "data_contratacao = ?, situacao = ? WHERE codigo = ?");
            st.setString(1, mecanicoDTO.getNomeCompleto());
            st.setString(2, mecanicoDTO.getCpf());
            st.setString(3, mecanicoDTO.getTelefone());
            st.setString(4, mecanicoDTO.getEspecialidade());
            st.setObject(5, mecanicoDTO.getDataContratacao());
            st.setString(6, mecanicoDTO.getSituacao().name());
            st.setInt(7, mecanicoDTO.getCodigo());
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
            st = conn.prepareStatement("DELETE FROM mecanico WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public int alterarSituacao(int codigo, SituacaoMecanico situacao) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("UPDATE mecanico SET situacao = ? WHERE codigo = ?");
            st.setString(1, situacao.name());
            st.setInt(2, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public MecanicoDTO buscarPorCpf(String cpf) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE cpf = ?");
            st.setString(1, cpf);
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearMecanico(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarPorNome(String nome) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE LOWER(nome_completo) LIKE LOWER(?) ORDER BY nome_completo");
            st.setString(1, "%" + nome + "%");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<MecanicoDTO>();
            while (rs.next()) {
                lista.add(mapearMecanico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> filtrarPorEspecialidade(String especialidade) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE LOWER(especialidade) LIKE LOWER(?) ORDER BY nome_completo");
            st.setString(1, "%" + especialidade + "%");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<MecanicoDTO>();
            while (rs.next()) {
                lista.add(mapearMecanico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarAtivos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE situacao = 'ATIVO' ORDER BY nome_completo");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<MecanicoDTO>();
            while (rs.next()) {
                lista.add(mapearMecanico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public boolean possuiOrdensServico(int codigoMecanico) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) AS total FROM os_mecanico WHERE codigo_mecanico = ?");
            st.setInt(1, codigoMecanico);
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

    private MecanicoDTO mapearMecanico(ResultSet rs) throws SQLException {
        MecanicoDTO m = new MecanicoDTO();
        m.setCodigo(rs.getInt("codigo"));
        m.setNomeCompleto(rs.getString("nome_completo"));
        m.setCpf(rs.getString("cpf"));
        m.setTelefone(rs.getString("telefone"));
        m.setEspecialidade(rs.getString("especialidade"));
        m.setDataContratacao(rs.getObject("data_contratacao", LocalDate.class));
        m.setSituacao(SituacaoMecanico.valueOf(rs.getString("situacao")));
        return m;
    }
}
