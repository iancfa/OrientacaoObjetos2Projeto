package service;

import dao.BancoDados;
import dao.LogDAO;
import dao.ServicoDAO;
import dto.ResultadoOperacaoDTO;
import dto.ServicoDTO;
import enums.SituacaoServico;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicoService {

    public ResultadoOperacaoDTO<ServicoDTO> cadastrar(ServicoDTO servico) {
        synchronized (BancoDados.class) {
            String erroValidacao = validarCampos(servico);
            if (erroValidacao != null) {
                LogDAO.registrarErro("CADASTRO", "Servico", "-", erroValidacao);
                return ResultadoOperacaoDTO.erro(erroValidacao);
            }

            if (servico.getSituacao() == null) {
                servico.setSituacao(SituacaoServico.ATIVO);
            }

            try {
                Connection conn = BancoDados.conectar();
                int resultado = new ServicoDAO(conn).cadastrar(servico);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("CADASTRO", "Servico", servico.getCodigo(),
                            "Serviço cadastrado: " + servico.getNome());
                    return ResultadoOperacaoDTO.ok("Serviço cadastrado com sucesso! Código: " + servico.getCodigo(), servico);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível cadastrar o serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CADASTRO", "Servico", "-", "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao cadastrar serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<ServicoDTO> atualizar(ServicoDTO servico) {
        synchronized (BancoDados.class) {
            if (servico == null || servico.getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Código do serviço inválido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                ServicoDTO existente = new ServicoDAO(connExist).buscarPorChave(Integer.valueOf(servico.getCodigo()));
                if (existente == null) {
                    String msg = "Serviço código " + servico.getCodigo() + " não encontrado.";
                    LogDAO.registrarErro("ATUALIZACAO", "Servico", String.valueOf(servico.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                String erroValidacao = validarCampos(servico);
                if (erroValidacao != null) {
                    LogDAO.registrarErro("ATUALIZACAO", "Servico", String.valueOf(servico.getCodigo()), erroValidacao);
                    return ResultadoOperacaoDTO.erro(erroValidacao);
                }

                if (servico.getSituacao() == null) {
                    servico.setSituacao(existente.getSituacao());
                }

                Connection connUpd = BancoDados.conectar();
                int resultado = new ServicoDAO(connUpd).atualizar(servico);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ATUALIZACAO", "Servico", servico.getCodigo(),
                            "Serviço atualizado: " + servico.getNome());
                    return ResultadoOperacaoDTO.ok("Serviço atualizado com sucesso!", servico);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atualizar o serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ATUALIZACAO", "Servico", String.valueOf(servico.getCodigo()), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atualizar serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<Void> alterarSituacao(int codigo, SituacaoServico novaSituacao) {
        synchronized (BancoDados.class) {
            if (codigo <= 0 || novaSituacao == null) {
                return ResultadoOperacaoDTO.erro("Dados inválidos para alterar situação do serviço.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                ServicoDTO existente = new ServicoDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    return ResultadoOperacaoDTO.erro("Serviço código " + codigo + " não encontrado.");
                }

                Connection connAlt = BancoDados.conectar();
                int resultado = new ServicoDAO(connAlt).alterarSituacao(codigo, novaSituacao);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ALTERACAO_SITUACAO", "Servico", codigo,
                            "Situação do serviço alterada para " + novaSituacao.name());
                    return ResultadoOperacaoDTO.ok("Situação do serviço alterada para " + novaSituacao.getDescricao() + ".");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível alterar a situação do serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ALTERACAO_SITUACAO", "Servico", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao alterar situação do serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<Void> excluir(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Informe um código válido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                ServicoDTO existente = new ServicoDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    return ResultadoOperacaoDTO.erro("Serviço código " + codigo + " não encontrado.");
                }

                Connection connVinc = BancoDados.conectar();
                if (new ServicoDAO(connVinc).possuiOrdensServico(codigo)) {
                    String msg = "Serviço vinculado a ordens de serviço não pode ser excluído fisicamente. Desative-o para impedir o uso em novas ordens.";
                    LogDAO.registrarErro("EXCLUSAO", "Servico", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connDel = BancoDados.conectar();
                int resultado = new ServicoDAO(connDel).excluir(Integer.valueOf(codigo));
                if (resultado > 0) {
                    LogDAO.registrarSucesso("EXCLUSAO", "Servico", codigo,
                            "Serviço excluído: " + existente.getNome());
                    return ResultadoOperacaoDTO.ok("Serviço excluído com sucesso!");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível excluir o serviço.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("EXCLUSAO", "Servico", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao excluir serviço: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<ServicoDTO> buscarPorCodigo(int codigo) {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                ServicoDTO s = new ServicoDAO(conn).buscarPorChave(Integer.valueOf(codigo));
                if (s == null) {
                    return ResultadoOperacaoDTO.erro("Serviço não encontrado.");
                }
                return ResultadoOperacaoDTO.ok("Serviço encontrado.", s);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CODIGO", "Servico", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar serviço: " + e.getMessage());
            }
        }
    }

    public List<ServicoDTO> listarTodos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new ServicoDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "Servico", "-", "Erro ao listar serviços: " + e.getMessage());
                return new ArrayList<ServicoDTO>();
            }
        }
    }

    public List<ServicoDTO> listarAtivos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new ServicoDAO(conn).buscarAtivos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR_ATIVOS", "Servico", "-", "Erro ao listar serviços ativos: " + e.getMessage());
                return new ArrayList<ServicoDTO>();
            }
        }
    }

    private String validarCampos(ServicoDTO servico) {
        if (servico == null) {
            return "Dados do serviço não informados.";
        }
        if (estaVazio(servico.getNome())) {
            return "O campo Nome do serviço é obrigatório.";
        }
        if (estaVazio(servico.getDescricao())) {
            return "O campo Descrição do serviço é obrigatório.";
        }
        if (servico.getValorMaoObra() == null || servico.getValorMaoObra().compareTo(BigDecimal.ZERO) <= 0) {
            return "O valor da mão de obra deve ser maior que zero.";
        }
        if (servico.getTempoEstimadoMinutos() <= 0) {
            return "O tempo estimado de execução deve ser maior que zero.";
        }
        return null;
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
