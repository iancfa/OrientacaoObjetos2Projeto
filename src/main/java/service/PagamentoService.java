package service;

import dao.BancoDados;
import dao.LogDAO;
import dao.OrdemServicoDAO;
import dao.PagamentoDAO;
import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.ResultadoOperacaoDTO;
import enums.SituacaoOS;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PagamentoService {

    public ResultadoOperacaoDTO<PagamentoDTO> registrarPagamento(PagamentoDTO pagamento) {
        synchronized (BancoDados.class) {
            if (pagamento == null) {
                return ResultadoOperacaoDTO.erro("Dados do pagamento não informados.");
            }
            if (pagamento.getOrdemServico() == null || pagamento.getOrdemServico().getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Selecione uma ordem de serviço válida.");
            }
            int codigoOS = pagamento.getOrdemServico().getCodigo();

            if (pagamento.getFormaPagamento() == null) {
                return ResultadoOperacaoDTO.erro("Selecione a forma de pagamento.");
            }
            if (pagamento.getValorPago() == null || pagamento.getValorPago().compareTo(BigDecimal.ZERO) <= 0) {
                String msg = "O valor do pagamento deve ser maior que zero.";
                LogDAO.registrarErro("PAGAMENTO", "Pagamento", String.valueOf(codigoOS), msg);
                return ResultadoOperacaoDTO.erro(msg);
            }

            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }
                if (os.getSituacao() != SituacaoOS.CONCLUIDA) {
                    String msg = "Pagamentos só podem ser registrados para ordens de serviço CONCLUÍDAS.";
                    LogDAO.registrarErro("PAGAMENTO", "Pagamento", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                BigDecimal totalDevido = os.getValorTotalEstimado() != null ? os.getValorTotalEstimado() : BigDecimal.ZERO;
                Connection connSoma = BancoDados.conectar();
                BigDecimal jaPago = new PagamentoDAO(connSoma).calcularTotalPagoPorOS(codigoOS);
                BigDecimal saldoPendente = totalDevido.subtract(jaPago);

                if (saldoPendente.compareTo(BigDecimal.ZERO) <= 0) {
                    String msg = "A Ordem de Serviço #" + codigoOS + " já está totalmente quitada.";
                    LogDAO.registrarErro("PAGAMENTO", "Pagamento", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                if (pagamento.getValorPago().compareTo(saldoPendente) > 0) {
                    String msg = "O valor informado (R$ " + pagamento.getValorPago()
                            + ") ultrapassa o saldo pendente da OS (R$ " + saldoPendente + ").";
                    LogDAO.registrarErro("PAGAMENTO", "Pagamento", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                if (pagamento.getDataPagamento() == null) {
                    pagamento.setDataPagamento(LocalDateTime.now());
                }

                pagamento.setOrdemServico(os);
                Connection connCad = BancoDados.conectar();
                int resultado = new PagamentoDAO(connCad).cadastrar(pagamento);
                if (resultado > 0) {
                    BigDecimal novoSaldo = saldoPendente.subtract(pagamento.getValorPago());
                    LogDAO.registrarSucesso("PAGAMENTO", "Pagamento", pagamento.getCodigo(),
                            "Pagamento de R$ " + pagamento.getValorPago() + " (" + pagamento.getFormaPagamento().name()
                                    + ") na OS #" + codigoOS + ". Saldo pendente: R$ " + novoSaldo);
                    return ResultadoOperacaoDTO.ok(
                            "Pagamento registrado com sucesso! Saldo pendente: R$ " + novoSaldo, pagamento);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível registrar o pagamento no banco de dados.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("PAGAMENTO", "Pagamento", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao registrar pagamento: " + e.getMessage());
            }
        }
    }

    public BigDecimal calcularTotalPago(int codigoOS) {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new PagamentoDAO(conn).calcularTotalPagoPorOS(codigoOS);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("SOMAR_PAGAMENTOS", "Pagamento", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return BigDecimal.ZERO;
            }
        }
    }

    public BigDecimal calcularSaldoPendente(int codigoOS) {
        synchronized (BancoDados.class) {
            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null || os.getValorTotalEstimado() == null) {
                    return BigDecimal.ZERO;
                }
                Connection connSoma = BancoDados.conectar();
                BigDecimal jaPago = new PagamentoDAO(connSoma).calcularTotalPagoPorOS(codigoOS);
                BigDecimal saldo = os.getValorTotalEstimado().subtract(jaPago);
                return saldo.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : saldo;
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("SALDO_PENDENTE", "Pagamento", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return BigDecimal.ZERO;
            }
        }
    }

    public List<PagamentoDTO> listarPorOS(int codigoOS) {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new PagamentoDAO(conn).buscarPorOS(codigoOS);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR_POR_OS", "Pagamento", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return new ArrayList<PagamentoDTO>();
            }
        }
    }

    public List<PagamentoDTO> listarTodos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new PagamentoDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "Pagamento", "-", "Erro ao listar pagamentos: " + e.getMessage());
                return new ArrayList<PagamentoDTO>();
            }
        }
    }
}
