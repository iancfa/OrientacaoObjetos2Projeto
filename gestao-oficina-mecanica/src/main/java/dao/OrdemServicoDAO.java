package dao;

import dto.ClienteDTO;
import dto.HistoricoSituacaoOSDTO;
import dto.ItemPecaOSDTO;
import dto.ItemServicoOSDTO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PecaDTO;
import dto.ServicoDTO;
import dto.VeiculoDTO;
import enums.SituacaoMecanico;
import enums.SituacaoOS;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdemServicoDAO implements DAO<OrdemServicoDTO, Integer> {

    private static final String SELECT_BASE =
            "SELECT os.*, c.nome_completo AS nome_cliente, c.cpf AS cpf_cliente, c.telefone AS telefone_cliente, "
            + "v.placa AS placa_veiculo, v.marca AS marca_veiculo, v.modelo AS modelo_veiculo, "
            + "COALESCE((SELECT SUM(s.tempo_estimado_minutos) FROM os_servico s WHERE s.codigo_os = os.codigo), 0) AS tempo_estimado_total "
            + "FROM ordem_servico os "
            + "INNER JOIN cliente c ON os.codigo_cliente = c.codigo "
            + "INNER JOIN veiculo v ON os.codigo_veiculo = v.codigo ";

    private Connection conn;

    public OrdemServicoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(OrdemServicoDTO osDTO) throws SQLException {
        String sqlOS = "INSERT INTO ordem_servico (codigo_cliente, codigo_veiculo, data_entrada, "
                + "quilometragem_veiculo, descricao_problema, diagnostico_inicial, observacoes, situacao, valor_total_estimado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'ABERTA', 0.00)";
        String sqlHistorico = "INSERT INTO os_historico_situacao (codigo_os, situacao_anterior, situacao_nova, observacao, data_hora_alteracao) "
                + "VALUES (?, NULL, 'ABERTA', ?, NOW())";

        PreparedStatement stOS = null;
        PreparedStatement stHist = null;
        ResultSet rs = null;

        try {
            conn.setAutoCommit(false);

            stOS = conn.prepareStatement(sqlOS, Statement.RETURN_GENERATED_KEYS);
            stOS.setInt(1, osDTO.getCliente().getCodigo());
            stOS.setInt(2, osDTO.getVeiculo().getCodigo());
            LocalDateTime dataEntrada = osDTO.getDataEntrada() != null ? osDTO.getDataEntrada() : LocalDateTime.now();
            stOS.setObject(3, dataEntrada);
            stOS.setInt(4, osDTO.getQuilometragemVeiculo());
            stOS.setString(5, osDTO.getDescricaoProblema());
            stOS.setString(6, osDTO.getDiagnosticoInicial());
            stOS.setString(7, osDTO.getObservacoes());

            int linhasAfetadas = stOS.executeUpdate();
            if (linhasAfetadas <= 0) {
                executarRollback();
                return 0;
            }

            rs = stOS.getGeneratedKeys();
            if (rs.next()) {
                osDTO.setCodigo(rs.getInt(1));
            }
            osDTO.setSituacao(SituacaoOS.ABERTA);
            osDTO.setValorTotalEstimado(BigDecimal.ZERO);

            stHist = conn.prepareStatement(sqlHistorico);
            stHist.setInt(1, osDTO.getCodigo());
            stHist.setString(2, "Abertura da Ordem de Serviço");
            stHist.executeUpdate();

            conn.commit();
            return linhasAfetadas;
        } catch (SQLException e) {
            executarRollback();
            throw e;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(stHist);
            BancoDados.finalizarStatement(stOS);
            BancoDados.desconectar();
        }
    }

    @Override
    public List<OrdemServicoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "ORDER BY os.codigo DESC");
            rs = st.executeQuery();
            List<OrdemServicoDTO> lista = new ArrayList<OrdemServicoDTO>();
            while (rs.next()) {
                lista.add(mapearOSBasica(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public OrdemServicoDTO buscarPorChave(Integer chavePrimaria) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE os.codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            rs = st.executeQuery();
            if (rs.next()) {
                OrdemServicoDTO os = mapearOSBasica(rs);
                os.setServicos(listarServicosDaOS(chavePrimaria.intValue()));
                os.setPecas(listarPecasDaOS(chavePrimaria.intValue()));
                os.setMecanicos(listarMecanicosDaOS(chavePrimaria.intValue()));
                os.setHistoricoSituacoes(listarHistoricoDaOS(chavePrimaria.intValue()));
                return os;
            }
            return null;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    @Override
    public int atualizar(OrdemServicoDTO osDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE ordem_servico SET quilometragem_veiculo = ?, descricao_problema = ?, "
                    + "diagnostico_inicial = ?, observacoes = ?, data_ultima_atualizacao = NOW() WHERE codigo = ?");
            st.setInt(1, osDTO.getQuilometragemVeiculo());
            st.setString(2, osDTO.getDescricaoProblema());
            st.setString(3, osDTO.getDiagnosticoInicial());
            st.setString(4, osDTO.getObservacoes());
            st.setInt(5, osDTO.getCodigo());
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
            st = conn.prepareStatement("DELETE FROM ordem_servico WHERE codigo = ?");
            st.setInt(1, chavePrimaria.intValue());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public int adicionarServico(int codigoOS, ServicoDTO servicoDTO) throws SQLException {
        PreparedStatement st = null;
        try {
            conn.setAutoCommit(false);

            st = conn.prepareStatement(
                    "INSERT INTO os_servico (codigo_os, codigo_servico, valor_cobrado, tempo_estimado_minutos) VALUES (?, ?, ?, ?)");
            st.setInt(1, codigoOS);
            st.setInt(2, servicoDTO.getCodigo());
            st.setBigDecimal(3, servicoDTO.getValorMaoObra());
            st.setInt(4, servicoDTO.getTempoEstimadoMinutos());
            int linhas = st.executeUpdate();

            recalcularValorTotalNaTransacao(codigoOS);
            conn.commit();
            return linhas;
        } catch (SQLException e) {
            executarRollback();
            throw e;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public int adicionarPecaComReserva(int codigoOS, PecaDTO pecaDTO, int quantidade) throws SQLException {
        PreparedStatement stReserva = null;
        PreparedStatement stInsert = null;
        try {
            conn.setAutoCommit(false);

            stReserva = conn.prepareStatement(
                    "UPDATE peca SET quantidade_reservada = quantidade_reservada + ? "
                    + "WHERE codigo = ? AND (quantidade_disponivel - quantidade_reservada) >= ?");
            stReserva.setInt(1, quantidade);
            stReserva.setInt(2, pecaDTO.getCodigo());
            stReserva.setInt(3, quantidade);
            int linhasEstoque = stReserva.executeUpdate();
            if (linhasEstoque <= 0) {
                executarRollback();
                return 0;
            }

            stInsert = conn.prepareStatement(
                    "INSERT INTO os_peca (codigo_os, codigo_peca, quantidade, preco_unitario_cobrado) VALUES (?, ?, ?, ?)");
            stInsert.setInt(1, codigoOS);
            stInsert.setInt(2, pecaDTO.getCodigo());
            stInsert.setInt(3, quantidade);
            stInsert.setBigDecimal(4, pecaDTO.getPrecoUnitario());
            int linhas = stInsert.executeUpdate();

            recalcularValorTotalNaTransacao(codigoOS);
            conn.commit();
            return linhas;
        } catch (SQLException e) {
            executarRollback();
            throw e;
        } finally {
            BancoDados.finalizarStatement(stInsert);
            BancoDados.finalizarStatement(stReserva);
            BancoDados.desconectar();
        }
    }

    public boolean mecanicoJaAtribuido(int codigoOS, int codigoMecanico) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) AS total FROM os_mecanico WHERE codigo_os = ? AND codigo_mecanico = ?");
            st.setInt(1, codigoOS);
            st.setInt(2, codigoMecanico);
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

    public int atribuirMecanico(int codigoOS, int codigoMecanico) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("INSERT INTO os_mecanico (codigo_os, codigo_mecanico) VALUES (?, ?)");
            st.setInt(1, codigoOS);
            st.setInt(2, codigoMecanico);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.desconectar();
        }
    }

    public int atualizarSituacao(int codigoOS, SituacaoOS situacaoAnterior, SituacaoOS novaSituacao, String observacao) throws SQLException {
        String sqlUpdate;
        if (novaSituacao == SituacaoOS.EM_EXECUCAO) {
            sqlUpdate = "UPDATE ordem_servico SET situacao = ?, data_inicio_execucao = COALESCE(data_inicio_execucao, NOW()), "
                    + "data_ultima_atualizacao = NOW() WHERE codigo = ?";
        } else if (novaSituacao == SituacaoOS.CONCLUIDA) {
            sqlUpdate = "UPDATE ordem_servico SET situacao = ?, data_conclusao = NOW(), "
                    + "data_ultima_atualizacao = NOW() WHERE codigo = ?";
        } else {
            sqlUpdate = "UPDATE ordem_servico SET situacao = ?, data_ultima_atualizacao = NOW() WHERE codigo = ?";
        }

        PreparedStatement stUpd = null;
        PreparedStatement stHist = null;
        PreparedStatement stBusca = null;
        PreparedStatement stBaixa = null;
        ResultSet rsPecas = null;

        try {
            conn.setAutoCommit(false);

            stUpd = conn.prepareStatement(sqlUpdate);
            stUpd.setString(1, novaSituacao.name());
            stUpd.setInt(2, codigoOS);
            int linhas = stUpd.executeUpdate();
            if (linhas <= 0) {
                executarRollback();
                return 0;
            }

            if (novaSituacao == SituacaoOS.CONCLUIDA) {
                stBusca = conn.prepareStatement("SELECT codigo_peca, quantidade FROM os_peca WHERE codigo_os = ?");
                stBusca.setInt(1, codigoOS);
                rsPecas = stBusca.executeQuery();

                stBaixa = conn.prepareStatement(
                        "UPDATE peca SET quantidade_disponivel = quantidade_disponivel - ?, "
                        + "quantidade_reservada = GREATEST(0, quantidade_reservada - ?) WHERE codigo = ?");
                while (rsPecas.next()) {
                    int codPeca = rsPecas.getInt("codigo_peca");
                    int qtd = rsPecas.getInt("quantidade");
                    stBaixa.setInt(1, qtd);
                    stBaixa.setInt(2, qtd);
                    stBaixa.setInt(3, codPeca);
                    stBaixa.executeUpdate();
                }
            }

            stHist = conn.prepareStatement(
                    "INSERT INTO os_historico_situacao (codigo_os, situacao_anterior, situacao_nova, observacao, data_hora_alteracao) "
                    + "VALUES (?, ?, ?, ?, NOW())");
            stHist.setInt(1, codigoOS);
            stHist.setString(2, situacaoAnterior.name());
            stHist.setString(3, novaSituacao.name());
            stHist.setString(4, observacao);
            stHist.executeUpdate();

            conn.commit();
            return linhas;
        } catch (SQLException e) {
            executarRollback();
            throw e;
        } finally {
            BancoDados.finalizarResultSet(rsPecas);
            BancoDados.finalizarStatement(stBaixa);
            BancoDados.finalizarStatement(stBusca);
            BancoDados.finalizarStatement(stHist);
            BancoDados.finalizarStatement(stUpd);
            BancoDados.desconectar();
        }
    }

    public int cancelarELiberarPecas(int codigoOS, SituacaoOS situacaoAnterior, String motivo) throws SQLException {
        PreparedStatement stBusca = null;
        PreparedStatement stLibera = null;
        PreparedStatement stCancel = null;
        PreparedStatement stHist = null;
        ResultSet rsPecas = null;

        try {
            conn.setAutoCommit(false);

            stBusca = conn.prepareStatement("SELECT codigo_peca, quantidade FROM os_peca WHERE codigo_os = ?");
            stBusca.setInt(1, codigoOS);
            rsPecas = stBusca.executeQuery();

            stLibera = conn.prepareStatement("UPDATE peca SET quantidade_reservada = GREATEST(0, quantidade_reservada - ?) WHERE codigo = ?");
            while (rsPecas.next()) {
                int codPeca = rsPecas.getInt("codigo_peca");
                int qtd = rsPecas.getInt("quantidade");
                stLibera.setInt(1, qtd);
                stLibera.setInt(2, codPeca);
                stLibera.executeUpdate();
            }

            stCancel = conn.prepareStatement(
                    "UPDATE ordem_servico SET situacao = 'CANCELADA', motivo_cancelamento = ?, "
                    + "data_ultima_atualizacao = NOW() WHERE codigo = ?");
            stCancel.setString(1, motivo);
            stCancel.setInt(2, codigoOS);
            int linhas = stCancel.executeUpdate();
            if (linhas <= 0) {
                executarRollback();
                return 0;
            }

            stHist = conn.prepareStatement(
                    "INSERT INTO os_historico_situacao (codigo_os, situacao_anterior, situacao_nova, observacao, data_hora_alteracao) "
                    + "VALUES (?, ?, 'CANCELADA', ?, NOW())");
            stHist.setInt(1, codigoOS);
            stHist.setString(2, situacaoAnterior.name());
            stHist.setString(3, "Cancelamento: " + motivo);
            stHist.executeUpdate();

            conn.commit();
            return linhas;
        } catch (SQLException e) {
            executarRollback();
            throw e;
        } finally {
            BancoDados.finalizarResultSet(rsPecas);
            BancoDados.finalizarStatement(stHist);
            BancoDados.finalizarStatement(stCancel);
            BancoDados.finalizarStatement(stLibera);
            BancoDados.finalizarStatement(stBusca);
            BancoDados.desconectar();
        }
    }

    public List<OrdemServicoDTO> buscarPorSituacao(SituacaoOS situacao) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE os.situacao = ? ORDER BY os.codigo DESC");
            st.setString(1, situacao.name());
            rs = st.executeQuery();
            List<OrdemServicoDTO> lista = new ArrayList<OrdemServicoDTO>();
            while (rs.next()) {
                lista.add(mapearOSBasica(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    public List<OrdemServicoDTO> buscarOrdensEmAndamentoAtrasadas() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        String sql = "SELECT os.*, c.nome_completo AS nome_cliente, c.cpf AS cpf_cliente, c.telefone AS telefone_cliente, "
                + "v.placa AS placa_veiculo, v.marca AS marca_veiculo, v.modelo AS modelo_veiculo, "
                + "COALESCE((SELECT SUM(s.tempo_estimado_minutos) FROM os_servico s WHERE s.codigo_os = os.codigo), 0) AS tempo_estimado_total, "
                + "TIMESTAMPDIFF(MINUTE, os.data_inicio_execucao, NOW()) AS minutos_decorridos, "
                + "TIMESTAMPDIFF(SECOND, os.data_inicio_execucao, NOW()) AS segundos_decorridos "
                + "FROM ordem_servico os "
                + "INNER JOIN cliente c ON os.codigo_cliente = c.codigo "
                + "INNER JOIN veiculo v ON os.codigo_veiculo = v.codigo "
                + "WHERE os.situacao IN ('EM_EXECUCAO', 'AGUARDANDO_PECAS') "
                + "AND os.data_inicio_execucao IS NOT NULL "
                + "HAVING tempo_estimado_total > 0 AND segundos_decorridos > (tempo_estimado_total * 60) "
                + "ORDER BY segundos_decorridos DESC";

        try {
            st = conn.prepareStatement(sql);
            rs = st.executeQuery();
            List<OrdemServicoDTO> atrasadas = new ArrayList<OrdemServicoDTO>();
            while (rs.next()) {
                OrdemServicoDTO os = mapearOSBasica(rs);
                os.setMinutosDecorridos(rs.getLong("minutos_decorridos"));
                atrasadas.add(os);
            }
            return atrasadas;
        } finally {
            BancoDados.finalizarStatement(st);
            BancoDados.finalizarResultSet(rs);
            BancoDados.desconectar();
        }
    }

    private void recalcularValorTotalNaTransacao(int codigoOS) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                    "UPDATE ordem_servico SET valor_total_estimado = ("
                    + "COALESCE((SELECT SUM(valor_cobrado) FROM os_servico WHERE codigo_os = ?), 0) + "
                    + "COALESCE((SELECT SUM(quantidade * preco_unitario_cobrado) FROM os_peca WHERE codigo_os = ?), 0)"
                    + "), data_ultima_atualizacao = NOW() WHERE codigo = ?");
            st.setInt(1, codigoOS);
            st.setInt(2, codigoOS);
            st.setInt(3, codigoOS);
            st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    private List<ItemServicoOSDTO> listarServicosDaOS(int codigoOS) throws SQLException {
        List<ItemServicoOSDTO> lista = new ArrayList<ItemServicoOSDTO>();
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "SELECT item.codigo, item.codigo_os, item.codigo_servico, s.nome AS nome_servico, "
                    + "item.valor_cobrado, item.tempo_estimado_minutos "
                    + "FROM os_servico item INNER JOIN servico s ON item.codigo_servico = s.codigo "
                    + "WHERE item.codigo_os = ? ORDER BY item.codigo");
            st.setInt(1, codigoOS);
            rs = st.executeQuery();
            while (rs.next()) {
                ItemServicoOSDTO item = new ItemServicoOSDTO();
                item.setCodigo(rs.getInt("codigo"));
                item.setCodigoOS(rs.getInt("codigo_os"));
                ServicoDTO servicoDTO = new ServicoDTO();
                servicoDTO.setCodigo(rs.getInt("codigo_servico"));
                servicoDTO.setNome(rs.getString("nome_servico"));
                item.setServico(servicoDTO);
                item.setValorCobrado(rs.getBigDecimal("valor_cobrado"));
                item.setTempoEstimadoMinutos(rs.getInt("tempo_estimado_minutos"));
                lista.add(item);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private List<ItemPecaOSDTO> listarPecasDaOS(int codigoOS) throws SQLException {
        List<ItemPecaOSDTO> lista = new ArrayList<ItemPecaOSDTO>();
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "SELECT item.codigo, item.codigo_os, item.codigo_peca, p.nome AS nome_peca, "
                    + "item.quantidade, item.preco_unitario_cobrado "
                    + "FROM os_peca item INNER JOIN peca p ON item.codigo_peca = p.codigo "
                    + "WHERE item.codigo_os = ? ORDER BY item.codigo");
            st.setInt(1, codigoOS);
            rs = st.executeQuery();
            while (rs.next()) {
                ItemPecaOSDTO item = new ItemPecaOSDTO();
                item.setCodigo(rs.getInt("codigo"));
                item.setCodigoOS(rs.getInt("codigo_os"));
                PecaDTO pecaDTO = new PecaDTO();
                pecaDTO.setCodigo(rs.getInt("codigo_peca"));
                pecaDTO.setNome(rs.getString("nome_peca"));
                item.setPeca(pecaDTO);
                item.setQuantidade(rs.getInt("quantidade"));
                item.setPrecoUnitarioCobrado(rs.getBigDecimal("preco_unitario_cobrado"));
                lista.add(item);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private List<MecanicoDTO> listarMecanicosDaOS(int codigoOS) throws SQLException {
        List<MecanicoDTO> lista = new ArrayList<MecanicoDTO>();
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "SELECT m.* FROM os_mecanico om INNER JOIN mecanico m ON om.codigo_mecanico = m.codigo "
                    + "WHERE om.codigo_os = ? ORDER BY m.nome_completo");
            st.setInt(1, codigoOS);
            rs = st.executeQuery();
            while (rs.next()) {
                MecanicoDTO m = new MecanicoDTO();
                m.setCodigo(rs.getInt("codigo"));
                m.setNomeCompleto(rs.getString("nome_completo"));
                m.setCpf(rs.getString("cpf"));
                m.setTelefone(rs.getString("telefone"));
                m.setEspecialidade(rs.getString("especialidade"));
                m.setDataContratacao(rs.getObject("data_contratacao", LocalDate.class));
                m.setSituacao(SituacaoMecanico.valueOf(rs.getString("situacao")));
                lista.add(m);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private List<HistoricoSituacaoOSDTO> listarHistoricoDaOS(int codigoOS) throws SQLException {
        List<HistoricoSituacaoOSDTO> lista = new ArrayList<HistoricoSituacaoOSDTO>();
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                    "SELECT * FROM os_historico_situacao WHERE codigo_os = ? ORDER BY data_hora_alteracao ASC, codigo ASC");
            st.setInt(1, codigoOS);
            rs = st.executeQuery();
            while (rs.next()) {
                HistoricoSituacaoOSDTO h = new HistoricoSituacaoOSDTO();
                h.setCodigo(rs.getInt("codigo"));
                h.setCodigoOS(rs.getInt("codigo_os"));
                String ant = rs.getString("situacao_anterior");
                if (ant != null) {
                    h.setSituacaoAnterior(SituacaoOS.valueOf(ant));
                }
                h.setSituacaoNova(SituacaoOS.valueOf(rs.getString("situacao_nova")));
                h.setObservacao(rs.getString("observacao"));
                h.setDataHoraAlteracao(rs.getObject("data_hora_alteracao", LocalDateTime.class));
                lista.add(h);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private OrdemServicoDTO mapearOSBasica(ResultSet rs) throws SQLException {
        OrdemServicoDTO os = new OrdemServicoDTO();
        os.setCodigo(rs.getInt("codigo"));

        ClienteDTO clienteDTO = new ClienteDTO();
        clienteDTO.setCodigo(rs.getInt("codigo_cliente"));
        clienteDTO.setNomeCompleto(rs.getString("nome_cliente"));
        clienteDTO.setCpf(rs.getString("cpf_cliente"));
        clienteDTO.setTelefone(rs.getString("telefone_cliente"));
        os.setCliente(clienteDTO);

        VeiculoDTO veiculoDTO = new VeiculoDTO();
        veiculoDTO.setCodigo(rs.getInt("codigo_veiculo"));
        veiculoDTO.setPlaca(rs.getString("placa_veiculo"));
        veiculoDTO.setMarca(rs.getString("marca_veiculo"));
        veiculoDTO.setModelo(rs.getString("modelo_veiculo"));
        veiculoDTO.setCliente(clienteDTO);
        os.setVeiculo(veiculoDTO);

        os.setDataEntrada(rs.getObject("data_entrada", LocalDateTime.class));
        os.setQuilometragemVeiculo(rs.getInt("quilometragem_veiculo"));
        os.setDescricaoProblema(rs.getString("descricao_problema"));
        os.setDiagnosticoInicial(rs.getString("diagnostico_inicial"));
        os.setObservacoes(rs.getString("observacoes"));
        os.setSituacao(SituacaoOS.valueOf(rs.getString("situacao")));
        os.setDataInicioExecucao(rs.getObject("data_inicio_execucao", LocalDateTime.class));
        os.setDataConclusao(rs.getObject("data_conclusao", LocalDateTime.class));
        os.setDataUltimaAtualizacao(rs.getObject("data_ultima_atualizacao", LocalDateTime.class));
        os.setMotivoCancelamento(rs.getString("motivo_cancelamento"));
        os.setValorTotalEstimado(rs.getBigDecimal("valor_total_estimado"));
        os.setTempoEstimadoTotalMinutos(rs.getInt("tempo_estimado_total"));
        return os;
    }

    private void executarRollback() {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                LogDAO.registrarErro("ROLLBACK", "OrdemServico", "-", "Erro ao executar rollback: " + e.getMessage());
            }
        }
    }
}
