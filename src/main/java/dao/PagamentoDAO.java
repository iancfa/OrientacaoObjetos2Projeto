package dao;

import dto.ClienteDTO;
import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.VeiculoDTO;
import enums.FormaPagamento;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PagamentoDAO implements DAO<PagamentoDTO, Integer> {

    private static final String SELECT_BASE =
            "SELECT p.*, c.nome_completo AS nome_cliente, v.placa AS placa_veiculo "
            + "FROM pagamento p "
            + "INNER JOIN ordem_servico os ON p.codigo_os = os.codigo "
            + "INNER JOIN cliente c ON os.codigo_cliente = c.codigo "
            + "INNER JOIN veiculo v ON os.codigo_veiculo = v.codigo ";

    private Connection conn;

    public PagamentoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(PagamentoDTO pagamentoDTO) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "INSERT INTO pagamento (codigo_os, valor_pago, data_pagamento, forma_pagamento) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            st.setInt(1, pagamentoDTO.getOrdemServico().getCodigo());
            st.setBigDecimal(2, pagamentoDTO.getValorPago());
            LocalDateTime dt = pagamentoDTO.getDataPagamento() != null ? pagamentoDTO.getDataPagamento() : LocalDateTime.now();
            st.setObject(3, dt);
            st.setString(4, pagamentoDTO.getFormaPagamento().name());

            int linhasAfetadas = st.executeUpdate();
            if (linhasAfetadas > 0) {
                rs = st.getGeneratedKeys();
                if (rs.next()) {
                    pagamentoDTO.setCodigo(rs.getInt(1));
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
    public List<PagamentoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "ORDER BY p.data_pagamento DESC");
            rs = st.executeQuery();
            List<PagamentoDTO> lista = new ArrayList<PagamentoDTO>();
            while (rs.next()) {
                lista.add(mapearPagamento(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public PagamentoDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE p.codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                return mapearPagamento(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(PagamentoDTO pagamentoDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE pagamento SET valor_pago = ?, data_pagamento = ?, forma_pagamento = ? WHERE codigo = ?");
            st.setBigDecimal(1, pagamentoDTO.getValorPago());
            st.setObject(2, pagamentoDTO.getDataPagamento());
            st.setString(3, pagamentoDTO.getFormaPagamento().name());
            st.setInt(4, pagamentoDTO.getCodigo());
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
            st = conn.prepareStatement("DELETE FROM pagamento WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public BigDecimal calcularTotalPagoPorOS(int codigoOS) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COALESCE(SUM(valor_pago), 0.00) AS total_pago FROM pagamento WHERE codigo_os = ?");
            st.setInt(1, codigoOS);
            rs = st.executeQuery();
            if (rs.next()) {
                BigDecimal valor = rs.getBigDecimal("total_pago");
                return valor != null ? valor : BigDecimal.ZERO;
            }
            return BigDecimal.ZERO;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<PagamentoDTO> buscarPorOS(int codigoOS) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE p.codigo_os = ? ORDER BY p.data_pagamento ASC");
            st.setInt(1, codigoOS);
            rs = st.executeQuery();
            List<PagamentoDTO> lista = new ArrayList<PagamentoDTO>();
            while (rs.next()) {
                lista.add(mapearPagamento(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    private PagamentoDTO mapearPagamento(ResultSet rs) throws SQLException {
        PagamentoDTO p = new PagamentoDTO();
        p.setCodigo(rs.getInt("codigo"));
        p.setValorPago(rs.getBigDecimal("valor_pago"));
        p.setDataPagamento(rs.getObject("data_pagamento", LocalDateTime.class));
        p.setFormaPagamento(FormaPagamento.valueOf(rs.getString("forma_pagamento")));

        OrdemServicoDTO osDTO = new OrdemServicoDTO();
        osDTO.setCodigo(rs.getInt("codigo_os"));
        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setNomeCompleto(rs.getString("nome_cliente"));
        osDTO.setCliente(clienteDTO);
        VeiculoDTO veiculoDTO = new VeiculoDTO();
        veiculoDTO.setPlaca(rs.getString("placa_veiculo"));
        osDTO.setVeiculo(veiculoDTO);
        p.setOrdemServico(osDTO);
        return p;
    }
}
