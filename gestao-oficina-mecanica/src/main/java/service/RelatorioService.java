package service;

import dao.BancoDados;
import dao.ExportadorXlsDAO;
import dao.LogDAO;
import dao.RelatorioDAO;
import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.RelatorioRankingDTO;
import dto.ResultadoOperacaoDTO;
import enums.SituacaoOS;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RelatorioService {

    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final ExportadorXlsDAO exportadorXlsDAO;

    public RelatorioService() {
        this.exportadorXlsDAO = new ExportadorXlsDAO();
    }

    public ResultadoOperacaoDTO<List<OrdemServicoDTO>> gerarRelatorioOrdensServico(
            LocalDate dataInicio, LocalDate dataFim, SituacaoOS situacao) {
        synchronized (BancoDados.class) {
            if (dataInicio == null || dataFim == null) {
                return ResultadoOperacaoDTO.erro("Informe a data inicial e a data final do período.");
            }
            if (dataInicio.isAfter(dataFim)) {
                return ResultadoOperacaoDTO.erro("A data inicial não pode ser posterior à data final.");
            }
            try {
                Connection conn = BancoDados.conectar();
                List<OrdemServicoDTO> dados = new RelatorioDAO(conn).buscarOrdensPorPeriodoESituacao(dataInicio, dataFim, situacao);
                return ResultadoOperacaoDTO.ok("Relatório gerado com " + dados.size() + " registro(s).", dados);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("RELATORIO_OS", "Relatorio", "-", "Erro ao gerar relatório de OS: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao gerar relatório de ordens de serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<List<PagamentoDTO>> gerarRelatorioFaturamento(LocalDate dataInicio, LocalDate dataFim) {
        synchronized (BancoDados.class) {
            if (dataInicio == null || dataFim == null) {
                return ResultadoOperacaoDTO.erro("Informe a data inicial e a data final do período.");
            }
            if (dataInicio.isAfter(dataFim)) {
                return ResultadoOperacaoDTO.erro("A data inicial não pode ser posterior à data final.");
            }
            try {
                Connection conn = BancoDados.conectar();
                List<PagamentoDTO> dados = new RelatorioDAO(conn).buscarFaturamentoPorPeriodo(dataInicio, dataFim);
                return ResultadoOperacaoDTO.ok("Relatório de faturamento gerado com " + dados.size() + " pagamento(s).", dados);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("RELATORIO_FATURAMENTO", "Relatorio", "-", "Erro ao gerar relatório de faturamento: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao gerar relatório de faturamento: " + e.getMessage());
            }
        }
    }

    public BigDecimal calcularTotalFaturamento(List<PagamentoDTO> pagamentos) {
        BigDecimal total = BigDecimal.ZERO;
        if (pagamentos != null) {
            for (PagamentoDTO p : pagamentos) {
                if (p.getValorPago() != null) {
                    total = total.add(p.getValorPago());
                }
            }
        }
        return total;
    }

    public List<RelatorioRankingDTO> gerarRankingServicosMaisRealizados() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new RelatorioDAO(conn).buscarServicosMaisRealizados();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("RELATORIO_SERVICOS", "Relatorio", "-", "Erro ao consultar ranking de serviços: " + e.getMessage());
                return new ArrayList<RelatorioRankingDTO>();
            }
        }
    }

    public List<RelatorioRankingDTO> gerarRankingPecasMaisUtilizadas() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new RelatorioDAO(conn).buscarPecasMaisUtilizadas();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("RELATORIO_PECAS", "Relatorio", "-", "Erro ao consultar ranking de peças: " + e.getMessage());
                return new ArrayList<RelatorioRankingDTO>();
            }
        }
    }

    public ResultadoOperacaoDTO<File> exportarOrdensServicoXls(File destino, List<OrdemServicoDTO> ordens) {
        String[] cabecalhos = new String[] {
            "Código OS", "Data Entrada", "Cliente", "Veículo", "Placa", "Situação", "Valor Total (R$)"
        };
        List<String[]> linhas = new ArrayList<String[]>();
        for (OrdemServicoDTO os : ordens) {
            String dataStr = os.getDataEntrada() != null ? os.getDataEntrada().format(FORMATO_DATA_HORA) : "-";
            String modelo = os.getVeiculo().getMarca() + " " + os.getVeiculo().getModelo();
            linhas.add(new String[] {
                String.valueOf(os.getCodigo()),
                dataStr,
                os.getCliente().getNomeCompleto(),
                modelo.trim(),
                os.getVeiculo().getPlaca(),
                os.getSituacao().getDescricao(),
                os.getValorTotalEstimado() != null ? os.getValorTotalEstimado().toString() : "0.00"
            });
        }
        return exportadorXlsDAO.exportarTabelaParaXls(destino, "Ordens de Servico", cabecalhos, linhas);
    }

    public ResultadoOperacaoDTO<File> exportarFaturamentoXls(File destino, List<PagamentoDTO> pagamentos) {
        String[] cabecalhos = new String[] {
            "Cód. Pagamento", "Cód. OS", "Data Pagamento", "Cliente", "Placa", "Forma Pagamento", "Valor Pago (R$)"
        };
        List<String[]> linhas = new ArrayList<String[]>();
        for (PagamentoDTO p : pagamentos) {
            String dataStr = p.getDataPagamento() != null ? p.getDataPagamento().format(FORMATO_DATA_HORA) : "-";
            linhas.add(new String[] {
                String.valueOf(p.getCodigo()),
                String.valueOf(p.getOrdemServico().getCodigo()),
                dataStr,
                p.getOrdemServico().getCliente().getNomeCompleto(),
                p.getOrdemServico().getVeiculo().getPlaca(),
                p.getFormaPagamento().getDescricao(),
                p.getValorPago() != null ? p.getValorPago().toString() : "0.00"
            });
        }
        BigDecimal total = calcularTotalFaturamento(pagamentos);
        linhas.add(new String[] {"", "", "", "", "", "TOTAL RECEBIDO:", total.toString()});
        return exportadorXlsDAO.exportarTabelaParaXls(destino, "Faturamento", cabecalhos, linhas);
    }

    public ResultadoOperacaoDTO<File> exportarRankingXls(File destino, String tituloAba, List<RelatorioRankingDTO> ranking) {
        String[] cabecalhos = new String[] {
            "Código", "Item", "Quantidade Total", "Valor Total (R$)"
        };
        List<String[]> linhas = new ArrayList<String[]>();
        for (RelatorioRankingDTO r : ranking) {
            linhas.add(new String[] {
                String.valueOf(r.getCodigoItem()),
                r.getNomeItem(),
                String.valueOf(r.getQuantidadeTotal()),
                r.getValorTotal() != null ? r.getValorTotal().toString() : "0.00"
            });
        }
        return exportadorXlsDAO.exportarTabelaParaXls(destino, tituloAba, cabecalhos, linhas);
    }
}
