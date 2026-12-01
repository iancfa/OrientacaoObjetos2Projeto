package dao;

import dto.ClienteDTO;
import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.RelatorioRankingDTO;
import dto.VeiculoDTO;
import enums.FormaPagamento;
import enums.SituacaoOS;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    private Connection conn;

    public RelatorioDAO(Connection conn) {
        this.conn = conn;
    }

    public List<OrdemServicoDTO> buscarOrdensPorPeriodoESituacao(LocalDate dataInicio, LocalDate dataFim, SituacaoOS situacao) throws SQLException {
        List<OrdemServicoDTO> lista = new ArrayList<OrdemServicoDTO>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT os.*, c.nome_completo AS nome_cliente, c.cpf AS cpf_cliente, ");
        sql.append("v.placa AS placa_veiculo, v.marca AS marca_veiculo, v.modelo AS modelo_veiculo ");
        sql.append("FROM ordem_servico os ");
        sql.append("INNER JOIN cliente c ON os.codigo_cliente = c.codigo ");
        sql.append("INNER JOIN veiculo v ON os.codigo_veiculo = v.codigo ");
        sql.append("WHERE os.data_entrada BETWEEN ? AND ? ");
        if (situacao != null) {
            sql.append("AND os.situacao = ? ");
        }
        sql.append("ORDER BY os.data_entrada DESC");

        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(sql.toString());
            st.setObject(1, dataInicio.atStartOfDay());
            st.setObject(2, dataFim.atTime(LocalTime.MAX));
            if (situacao != null) {
                st.setString(3, situacao.name());
            }

            rs = st.executeQuery();
            while (rs.next()) {
                OrdemServicoDTO os = new OrdemServicoDTO();
                os.setCodigo(rs.getInt("codigo"));

                ClienteDTO clienteDTO = new ClienteDTO();
                clienteDTO.setCodigo(rs.getInt("codigo_cliente"));
                clienteDTO.setNomeCompleto(rs.getString("nome_cliente"));
                clienteDTO.setCpf(rs.getString("cpf_cliente"));
                os.setCliente(clienteDTO);

                VeiculoDTO veiculoDTO = new VeiculoDTO();
                veiculoDTO.setCodigo(rs.getInt("codigo_veiculo"));
                veiculoDTO.setPlaca(rs.getString("placa_veiculo"));
                veiculoDTO.setMarca(rs.getString("marca_veiculo"));
                veiculoDTO.setModelo(rs.getString("modelo_veiculo"));
                os.setVeiculo(veiculoDTO);

                os.setDataEntrada(rs.getObject("data_entrada", LocalDateTime.class));
                os.setQuilometragemVeiculo(rs.getInt("quilometragem_veiculo"));
                os.setDescricaoProblema(rs.getString("descricao_problema"));
                os.setSituacao(SituacaoOS.valueOf(rs.getString("situacao")));
                os.setValorTotalEstimado(rs.getBigDecimal("valor_total_estimado"));
                lista.add(os);
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<PagamentoDTO> buscarFaturamentoPorPeriodo(LocalDate dataInicio, LocalDate dataFim) throws SQLException {
        List<PagamentoDTO> lista = new ArrayList<PagamentoDTO>();
        String sql = "SELECT p.*, c.nome_completo AS nome_cliente, v.placa AS placa_veiculo "
                + "FROM pagamento p "
                + "INNER JOIN ordem_servico os ON p.codigo_os = os.codigo "
                + "INNER JOIN cliente c ON os.codigo_cliente = c.codigo "
                + "INNER JOIN veiculo v ON os.codigo_veiculo = v.codigo "
                + "WHERE p.data_pagamento BETWEEN ? AND ? "
                + "ORDER BY p.data_pagamento DESC";

        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(sql);
            st.setObject(1, dataInicio.atStartOfDay());
            st.setObject(2, dataFim.atTime(LocalTime.MAX));
            rs = st.executeQuery();

            while (rs.next()) {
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

                lista.add(p);
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<RelatorioRankingDTO> buscarServicosMaisRealizados() throws SQLException {
        List<RelatorioRankingDTO> lista = new ArrayList<RelatorioRankingDTO>();
        String sql = "SELECT s.codigo AS codigo_item, s.nome AS nome_item, "
                + "COUNT(item.codigo) AS quantidade_total, SUM(item.valor_cobrado) AS valor_total "
                + "FROM os_servico item "
                + "INNER JOIN servico s ON item.codigo_servico = s.codigo "
                + "INNER JOIN ordem_servico os ON item.codigo_os = os.codigo "
                + "WHERE os.situacao <> 'CANCELADA' "
                + "GROUP BY s.codigo, s.nome "
                + "ORDER BY quantidade_total DESC, valor_total DESC";

        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(sql);
            rs = st.executeQuery();
            while (rs.next()) {
                RelatorioRankingDTO r = new RelatorioRankingDTO();
                r.setCodigoItem(rs.getInt("codigo_item"));
                r.setNomeItem(rs.getString("nome_item"));
                r.setQuantidadeTotal(rs.getInt("quantidade_total"));
                r.setValorTotal(rs.getBigDecimal("valor_total"));
                lista.add(r);
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<RelatorioRankingDTO> buscarPecasMaisUtilizadas() throws SQLException {
        List<RelatorioRankingDTO> lista = new ArrayList<RelatorioRankingDTO>();
        String sql = "SELECT p.codigo AS codigo_item, p.nome AS nome_item, "
                + "SUM(item.quantidade) AS quantidade_total, SUM(item.quantidade * item.preco_unitario_cobrado) AS valor_total "
                + "FROM os_peca item "
                + "INNER JOIN peca p ON item.codigo_peca = p.codigo "
                + "INNER JOIN ordem_servico os ON item.codigo_os = os.codigo "
                + "WHERE os.situacao <> 'CANCELADA' "
                + "GROUP BY p.codigo, p.nome "
                + "ORDER BY quantidade_total DESC, valor_total DESC";

        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(sql);
            rs = st.executeQuery();
            while (rs.next()) {
                RelatorioRankingDTO r = new RelatorioRankingDTO();
                r.setCodigoItem(rs.getInt("codigo_item"));
                r.setNomeItem(rs.getString("nome_item"));
                r.setQuantidadeTotal(rs.getInt("quantidade_total"));
                r.setValorTotal(rs.getBigDecimal("valor_total"));
                lista.add(r);
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }
}
