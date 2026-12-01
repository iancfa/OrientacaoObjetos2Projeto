package service;

import dao.BancoDados;
import dao.LogDAO;
import dao.PecaDAO;
import dto.PecaDTO;
import dto.ResultadoOperacaoDTO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PecaService {

    public ResultadoOperacaoDTO<PecaDTO> cadastrar(PecaDTO peca) {
        synchronized (BancoDados.class) {
            String erroValidacao = validarCampos(peca);
            if (erroValidacao != null) {
                LogDAO.registrarErro("CADASTRO", "Peca", "-", erroValidacao);
                return ResultadoOperacaoDTO.erro(erroValidacao);
            }

            try {
                Connection conn = BancoDados.conectar();
                int resultado = new PecaDAO(conn).cadastrar(peca);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("CADASTRO", "Peca", peca.getCodigo(),
                            "Peça cadastrada: " + peca.getNome() + " (Qtd: " + peca.getQuantidadeDisponivel() + ")");
                    return ResultadoOperacaoDTO.ok("Peça cadastrada com sucesso! Código: " + peca.getCodigo(), peca);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível cadastrar a peça.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CADASTRO", "Peca", "-", "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao cadastrar peça: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<PecaDTO> atualizar(PecaDTO peca) {
        synchronized (BancoDados.class) {
            if (peca == null || peca.getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Código da peça inválido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                PecaDTO existente = new PecaDAO(connExist).buscarPorChave(Integer.valueOf(peca.getCodigo()));
                if (existente == null) {
                    String msg = "Peça código " + peca.getCodigo() + " não encontrada.";
                    LogDAO.registrarErro("ATUALIZACAO", "Peca", String.valueOf(peca.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                String erroValidacao = validarCampos(peca);
                if (erroValidacao != null) {
                    LogDAO.registrarErro("ATUALIZACAO", "Peca", String.valueOf(peca.getCodigo()), erroValidacao);
                    return ResultadoOperacaoDTO.erro(erroValidacao);
                }

                Connection connComp = BancoDados.conectar();
                int comprometida = new PecaDAO(connComp).obterQuantidadeComprometidaEmOSAtivas(peca.getCodigo());
                if (peca.getQuantidadeDisponivel() < comprometida) {
                    String msg = "Não é possível reduzir a quantidade para " + peca.getQuantidadeDisponivel()
                            + ", pois existem " + comprometida + " unidade(s) comprometida(s) em ordens de serviço em aberto.";
                    LogDAO.registrarErro("ATUALIZACAO", "Peca", String.valueOf(peca.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connUpd = BancoDados.conectar();
                int resultado = new PecaDAO(connUpd).atualizar(peca);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ATUALIZACAO", "Peca", peca.getCodigo(),
                            "Peça atualizada: " + peca.getNome() + " (Qtd disponível: " + peca.getQuantidadeDisponivel() + ")");
                    return ResultadoOperacaoDTO.ok("Peça atualizada com sucesso!", peca);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atualizar a peça.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ATUALIZACAO", "Peca", String.valueOf(peca.getCodigo()), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atualizar peça: " + e.getMessage());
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
                PecaDTO existente = new PecaDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    return ResultadoOperacaoDTO.erro("Peça código " + codigo + " não encontrada.");
                }

                Connection connVinc = BancoDados.conectar();
                if (new PecaDAO(connVinc).possuiOrdensServico(codigo)) {
                    String msg = "Peça vinculada a ordens de serviço não pode ser excluída fisicamente.";
                    LogDAO.registrarErro("EXCLUSAO", "Peca", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connDel = BancoDados.conectar();
                int resultado = new PecaDAO(connDel).excluir(Integer.valueOf(codigo));
                if (resultado > 0) {
                    LogDAO.registrarSucesso("EXCLUSAO", "Peca", codigo, "Peça excluída: " + existente.getNome());
                    return ResultadoOperacaoDTO.ok("Peça excluída com sucesso!");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível excluir a peça.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("EXCLUSAO", "Peca", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao excluir peça: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<PecaDTO> buscarPorCodigo(int codigo) {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                PecaDTO p = new PecaDAO(conn).buscarPorChave(Integer.valueOf(codigo));
                if (p == null) {
                    return ResultadoOperacaoDTO.erro("Peça não encontrada.");
                }
                return ResultadoOperacaoDTO.ok("Peça encontrada.", p);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CODIGO", "Peca", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar peça: " + e.getMessage());
            }
        }
    }

    public List<PecaDTO> listarTodos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new PecaDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "Peca", "-", "Erro ao listar peças: " + e.getMessage());
                return new ArrayList<PecaDTO>();
            }
        }
    }

    private String validarCampos(PecaDTO peca) {
        if (peca == null) {
            return "Dados da peça não informados.";
        }
        if (estaVazio(peca.getNome())) {
            return "O campo Nome da peça é obrigatório.";
        }
        if (estaVazio(peca.getDescricao())) {
            return "O campo Descrição da peça é obrigatório.";
        }
        if (estaVazio(peca.getFabricante())) {
            return "O campo Fabricante é obrigatório.";
        }
        if (peca.getPrecoUnitario() == null || peca.getPrecoUnitario().compareTo(BigDecimal.ZERO) < 0) {
            return "O preço unitário não pode ser negativo.";
        }
        if (peca.getQuantidadeDisponivel() < 0) {
            return "A quantidade disponível não pode ser negativa.";
        }
        return null;
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
