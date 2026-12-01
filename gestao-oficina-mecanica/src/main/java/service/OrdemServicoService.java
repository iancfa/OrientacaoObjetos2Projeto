package service;

import dao.BancoDados;
import dao.ClienteDAO;
import dao.LogDAO;
import dao.MecanicoDAO;
import dao.OrdemServicoDAO;
import dao.PecaDAO;
import dao.ServicoDAO;
import dao.VeiculoDAO;
import dto.ClienteDTO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PecaDTO;
import dto.ResultadoOperacaoDTO;
import dto.ServicoDTO;
import dto.VeiculoDTO;
import enums.SituacaoMecanico;
import enums.SituacaoOS;
import enums.SituacaoServico;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdemServicoService {

    public ResultadoOperacaoDTO<OrdemServicoDTO> abrirOrdemServico(OrdemServicoDTO os) {
        synchronized (BancoDados.class) {
            if (os == null) {
                return ResultadoOperacaoDTO.erro("Dados da ordem de serviço não informados.");
            }
            if (os.getCliente() == null || os.getCliente().getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Selecione um cliente cadastrado.");
            }
            if (os.getVeiculo() == null || os.getVeiculo().getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Selecione um veículo do cliente.");
            }
            if (os.getDataEntrada() == null) {
                os.setDataEntrada(LocalDateTime.now());
            }
            if (os.getQuilometragemVeiculo() < 0) {
                return ResultadoOperacaoDTO.erro("A quilometragem do veículo não pode ser negativa.");
            }
            if (estaVazio(os.getDescricaoProblema())) {
                return ResultadoOperacaoDTO.erro("Informe a descrição dos problemas relatados pelo cliente.");
            }

            try {
                Connection connCli = BancoDados.conectar();
                ClienteDTO cliente = new ClienteDAO(connCli).buscarPorChave(Integer.valueOf(os.getCliente().getCodigo()));
                if (cliente == null) {
                    return ResultadoOperacaoDTO.erro("Cliente selecionado não existe no banco de dados.");
                }

                Connection connVeic = BancoDados.conectar();
                VeiculoDTO veiculo = new VeiculoDAO(connVeic).buscarPorChave(Integer.valueOf(os.getVeiculo().getCodigo()));
                if (veiculo == null) {
                    return ResultadoOperacaoDTO.erro("Veículo selecionado não existe no banco de dados.");
                }

                if (veiculo.getCliente().getCodigo() != cliente.getCodigo()) {
                    String msg = "O veículo " + veiculo.getPlaca() + " não pertence ao cliente selecionado.";
                    LogDAO.registrarErro("ABERTURA_OS", "OrdemServico", "-", msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                os.setCliente(cliente);
                os.setVeiculo(veiculo);
                os.setSituacao(SituacaoOS.ABERTA);

                Connection connCad = BancoDados.conectar();
                int resultado = new OrdemServicoDAO(connCad).cadastrar(os);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ABERTURA_OS", "OrdemServico", os.getCodigo(),
                            "OS aberta para cliente " + cliente.getNomeCompleto() + " / veículo " + veiculo.getPlaca());
                    Connection connBusca = BancoDados.conectar();
                    OrdemServicoDTO completa = new OrdemServicoDAO(connBusca).buscarPorChave(Integer.valueOf(os.getCodigo()));
                    return ResultadoOperacaoDTO.ok("Ordem de Serviço #" + os.getCodigo() + " aberta com sucesso!", completa);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível abrir a ordem de serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ABERTURA_OS", "OrdemServico", "-", "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao abrir ordem de serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<OrdemServicoDTO> adicionarServico(int codigoOS, int codigoServico) {
        synchronized (BancoDados.class) {
            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }
                if (os.getSituacao().estaFinalizada()) {
                    String msg = "Não é possível adicionar serviços a uma OS " + os.getSituacao().getDescricao() + ".";
                    LogDAO.registrarErro("ADICIONAR_SERVICO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connServ = BancoDados.conectar();
                ServicoDTO servico = new ServicoDAO(connServ).buscarPorChave(Integer.valueOf(codigoServico));
                if (servico == null) {
                    return ResultadoOperacaoDTO.erro("Serviço não encontrado.");
                }
                if (servico.getSituacao() != SituacaoServico.ATIVO) {
                    String msg = "Somente serviços ATIVOS podem ser adicionados à ordem de serviço.";
                    LogDAO.registrarErro("ADICIONAR_SERVICO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connAdd = BancoDados.conectar();
                int resultado = new OrdemServicoDAO(connAdd).adicionarServico(codigoOS, servico);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ADICIONAR_SERVICO", "OrdemServico", codigoOS,
                            "Serviço '" + servico.getNome() + "' adicionado à OS #" + codigoOS);
                    Connection connBusca = BancoDados.conectar();
                    return ResultadoOperacaoDTO.ok("Serviço adicionado e valor total recalculado!",
                            new OrdemServicoDAO(connBusca).buscarPorChave(Integer.valueOf(codigoOS)));
                }
                return ResultadoOperacaoDTO.erro("Não foi possível adicionar o serviço à ordem de serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ADICIONAR_SERVICO", "OrdemServico", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao adicionar serviço na OS: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<OrdemServicoDTO> adicionarPeca(int codigoOS, int codigoPeca, int quantidade) {
        synchronized (BancoDados.class) {
            if (quantidade <= 0) {
                return ResultadoOperacaoDTO.erro("A quantidade de peças deve ser maior que zero.");
            }

            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }
                if (os.getSituacao().estaFinalizada()) {
                    String msg = "Não é possível adicionar peças a uma OS " + os.getSituacao().getDescricao() + ".";
                    LogDAO.registrarErro("ADICIONAR_PECA", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connPeca = BancoDados.conectar();
                PecaDTO peca = new PecaDAO(connPeca).buscarPorChave(Integer.valueOf(codigoPeca));
                if (peca == null) {
                    return ResultadoOperacaoDTO.erro("Peça não encontrada.");
                }

                int livre = peca.getQuantidadeLivre();
                if (quantidade > livre) {
                    String msg = "Estoque insuficiente para a peça '" + peca.getNome()
                            + "'. Disponível livre: " + livre + ", solicitado: " + quantidade + ".";
                    LogDAO.registrarErro("ADICIONAR_PECA", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connAdd = BancoDados.conectar();
                int resultado = new OrdemServicoDAO(connAdd).adicionarPecaComReserva(codigoOS, peca, quantidade);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ADICIONAR_PECA", "OrdemServico", codigoOS,
                            quantidade + "x '" + peca.getNome() + "' reservada(s) na OS #" + codigoOS);
                    Connection connBusca = BancoDados.conectar();
                    return ResultadoOperacaoDTO.ok("Peça adicionada e reservada com sucesso!",
                            new OrdemServicoDAO(connBusca).buscarPorChave(Integer.valueOf(codigoOS)));
                }
                return ResultadoOperacaoDTO.erro("Não foi possível adicionar a peça à ordem de serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ADICIONAR_PECA", "OrdemServico", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao adicionar peça na OS: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<OrdemServicoDTO> atribuirMecanico(int codigoOS, int codigoMecanico) {
        synchronized (BancoDados.class) {
            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }
                if (os.getSituacao().estaFinalizada()) {
                    String msg = "Não é possível atribuir mecânicos a uma OS " + os.getSituacao().getDescricao() + ".";
                    LogDAO.registrarErro("ATRIBUIR_MECANICO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connMec = BancoDados.conectar();
                MecanicoDTO mecanico = new MecanicoDAO(connMec).buscarPorChave(Integer.valueOf(codigoMecanico));
                if (mecanico == null) {
                    return ResultadoOperacaoDTO.erro("Mecânico não encontrado.");
                }
                if (mecanico.getSituacao() != SituacaoMecanico.ATIVO) {
                    String msg = "Mecânicos INATIVOS não podem ser atribuídos a ordens de serviço.";
                    LogDAO.registrarErro("ATRIBUIR_MECANICO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connVerif = BancoDados.conectar();
                if (new OrdemServicoDAO(connVerif).mecanicoJaAtribuido(codigoOS, codigoMecanico)) {
                    return ResultadoOperacaoDTO.erro("Este mecânico já está atribuído à OS #" + codigoOS + ".");
                }

                Connection connAtrib = BancoDados.conectar();
                int resultado = new OrdemServicoDAO(connAtrib).atribuirMecanico(codigoOS, codigoMecanico);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ATRIBUIR_MECANICO", "OrdemServico", codigoOS,
                            "Mecânico '" + mecanico.getNomeCompleto() + "' atribuído à OS #" + codigoOS);
                    Connection connBusca = BancoDados.conectar();
                    return ResultadoOperacaoDTO.ok("Mecânico atribuído com sucesso!",
                            new OrdemServicoDAO(connBusca).buscarPorChave(Integer.valueOf(codigoOS)));
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atribuir o mecânico à ordem de serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ATRIBUIR_MECANICO", "OrdemServico", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atribuir mecânico na OS: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<OrdemServicoDTO> atualizarSituacao(int codigoOS, SituacaoOS novaSituacao, String observacao) {
        synchronized (BancoDados.class) {
            if (novaSituacao == null) {
                return ResultadoOperacaoDTO.erro("Selecione a nova situação.");
            }

            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }

                SituacaoOS atual = os.getSituacao();
                if (atual == SituacaoOS.CONCLUIDA) {
                    String msg = "Ordens de serviço CONCLUÍDAS não podem retornar para situações anteriores.";
                    LogDAO.registrarErro("ALTERACAO_SITUACAO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }
                if (atual == SituacaoOS.CANCELADA) {
                    String msg = "Ordens de serviço CANCELADAS não podem ter sua situação alterada.";
                    LogDAO.registrarErro("ALTERACAO_SITUACAO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }
                if (novaSituacao == SituacaoOS.CANCELADA) {
                    return ResultadoOperacaoDTO.erro("Para cancelar uma ordem de serviço, utilize a opção Cancelar OS.");
                }
                if (!atual.podeTransicionarPara(novaSituacao)) {
                    String msg = "Transição de situação inválida: de " + atual.getDescricao()
                            + " para " + novaSituacao.getDescricao() + ".";
                    LogDAO.registrarErro("ALTERACAO_SITUACAO", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                String obsLimpa = observacao != null ? observacao.trim() : "";
                Connection connSit = BancoDados.conectar();
                int resultado = new OrdemServicoDAO(connSit).atualizarSituacao(codigoOS, atual, novaSituacao, obsLimpa);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ALTERACAO_SITUACAO", "OrdemServico", codigoOS,
                            "Situação alterada de " + atual.name() + " para " + novaSituacao.name()
                                    + (obsLimpa.isEmpty() ? "" : " | Obs: " + obsLimpa));
                    Connection connBusca = BancoDados.conectar();
                    return ResultadoOperacaoDTO.ok("Situação atualizada para " + novaSituacao.getDescricao() + "!",
                            new OrdemServicoDAO(connBusca).buscarPorChave(Integer.valueOf(codigoOS)));
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atualizar a situação da ordem de serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ALTERACAO_SITUACAO", "OrdemServico", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atualizar situação da OS: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<OrdemServicoDTO> cancelarOrdemServico(int codigoOS, String motivo) {
        synchronized (BancoDados.class) {
            if (estaVazio(motivo)) {
                return ResultadoOperacaoDTO.erro("Informe o motivo do cancelamento.");
            }

            try {
                Connection connOS = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(connOS).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }

                if (os.getSituacao() == SituacaoOS.CONCLUIDA) {
                    String msg = "Ordens de serviço CONCLUÍDAS não podem ser canceladas.";
                    LogDAO.registrarErro("CANCELAMENTO_OS", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }
                if (os.getSituacao() == SituacaoOS.CANCELADA) {
                    String msg = "A Ordem de Serviço #" + codigoOS + " já está cancelada.";
                    LogDAO.registrarErro("CANCELAMENTO_OS", "OrdemServico", String.valueOf(codigoOS), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connCancel = BancoDados.conectar();
                int resultado = new OrdemServicoDAO(connCancel).cancelarELiberarPecas(codigoOS, os.getSituacao(), motivo.trim());
                if (resultado > 0) {
                    LogDAO.registrarSucesso("CANCELAMENTO_OS", "OrdemServico", codigoOS,
                            "OS cancelada e peças reservadas liberadas. Motivo: " + motivo.trim());
                    Connection connBusca = BancoDados.conectar();
                    return ResultadoOperacaoDTO.ok("Ordem de Serviço #" + codigoOS + " cancelada e peças liberadas com sucesso!",
                            new OrdemServicoDAO(connBusca).buscarPorChave(Integer.valueOf(codigoOS)));
                }
                return ResultadoOperacaoDTO.erro("Não foi possível cancelar a ordem de serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CANCELAMENTO_OS", "OrdemServico", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao cancelar ordem de serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<OrdemServicoDTO> buscarPorCodigo(int codigoOS) {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                OrdemServicoDTO os = new OrdemServicoDAO(conn).buscarPorChave(Integer.valueOf(codigoOS));
                if (os == null) {
                    return ResultadoOperacaoDTO.erro("Ordem de Serviço #" + codigoOS + " não encontrada.");
                }
                return ResultadoOperacaoDTO.ok("Ordem de Serviço encontrada.", os);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CODIGO", "OrdemServico", String.valueOf(codigoOS), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar ordem de serviço: " + e.getMessage());
            }
        }
    }

    public List<OrdemServicoDTO> listarTodas() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new OrdemServicoDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "OrdemServico", "-", "Erro ao listar ordens de serviço: " + e.getMessage());
                return new ArrayList<OrdemServicoDTO>();
            }
        }
    }

    public List<OrdemServicoDTO> listarPorSituacao(SituacaoOS situacao) {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new OrdemServicoDAO(conn).buscarPorSituacao(situacao);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR_POR_SITUACAO", "OrdemServico", situacao.name(), "Erro ao listar OS por situação: " + e.getMessage());
                return new ArrayList<OrdemServicoDTO>();
            }
        }
    }

    public List<OrdemServicoDTO> listarOrdensEmAndamentoAtrasadas() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new OrdemServicoDAO(conn).buscarOrdensEmAndamentoAtrasadas();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("MONITORAR_ATRASO", "OrdemServico", "-", "Erro ao monitorar OS atrasadas: " + e.getMessage());
                return new ArrayList<OrdemServicoDTO>();
            }
        }
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
