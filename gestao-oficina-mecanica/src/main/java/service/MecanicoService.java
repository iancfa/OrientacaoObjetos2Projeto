package service;

import dao.BancoDados;
import dao.LogDAO;
import dao.MecanicoDAO;
import dto.MecanicoDTO;
import dto.ResultadoOperacaoDTO;
import enums.SituacaoMecanico;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MecanicoService {

    public ResultadoOperacaoDTO<MecanicoDTO> cadastrar(MecanicoDTO mecanico) {
        synchronized (BancoDados.class) {
            String erroValidacao = validarCampos(mecanico);
            if (erroValidacao != null) {
                LogDAO.registrarErro("CADASTRO", "Mecanico", "-", erroValidacao);
                return ResultadoOperacaoDTO.erro(erroValidacao);
            }

            mecanico.setCpf(mecanico.getCpf().trim());
            if (mecanico.getSituacao() == null) {
                mecanico.setSituacao(SituacaoMecanico.ATIVO);
            }

            try {
                Connection connCpf = BancoDados.conectar();
                if (new MecanicoDAO(connCpf).buscarPorCpf(mecanico.getCpf()) != null) {
                    String msg = "Já existe um mecânico cadastrado com o CPF " + mecanico.getCpf() + ".";
                    LogDAO.registrarErro("CADASTRO", "Mecanico", mecanico.getCpf(), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connCad = BancoDados.conectar();
                int resultado = new MecanicoDAO(connCad).cadastrar(mecanico);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("CADASTRO", "Mecanico", mecanico.getCodigo(),
                            "Mecânico cadastrado: " + mecanico.getNomeCompleto());
                    return ResultadoOperacaoDTO.ok("Mecânico cadastrado com sucesso! Código: " + mecanico.getCodigo(), mecanico);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível cadastrar o mecânico.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CADASTRO", "Mecanico", "-", "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao cadastrar mecânico: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<MecanicoDTO> atualizar(MecanicoDTO mecanico) {
        synchronized (BancoDados.class) {
            if (mecanico == null || mecanico.getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Código do mecânico inválido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                MecanicoDTO existente = new MecanicoDAO(connExist).buscarPorChave(Integer.valueOf(mecanico.getCodigo()));
                if (existente == null) {
                    String msg = "Mecânico código " + mecanico.getCodigo() + " não encontrado.";
                    LogDAO.registrarErro("ATUALIZACAO", "Mecanico", String.valueOf(mecanico.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                String erroValidacao = validarCampos(mecanico);
                if (erroValidacao != null) {
                    LogDAO.registrarErro("ATUALIZACAO", "Mecanico", String.valueOf(mecanico.getCodigo()), erroValidacao);
                    return ResultadoOperacaoDTO.erro(erroValidacao);
                }

                mecanico.setCpf(mecanico.getCpf().trim());
                if (mecanico.getSituacao() == null) {
                    mecanico.setSituacao(existente.getSituacao());
                }

                Connection connCpf = BancoDados.conectar();
                MecanicoDTO donoCpf = new MecanicoDAO(connCpf).buscarPorCpf(mecanico.getCpf());
                if (donoCpf != null && donoCpf.getCodigo() != mecanico.getCodigo()) {
                    String msg = "O CPF " + mecanico.getCpf() + " já está cadastrado para outro mecânico.";
                    LogDAO.registrarErro("ATUALIZACAO", "Mecanico", String.valueOf(mecanico.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connUpd = BancoDados.conectar();
                int resultado = new MecanicoDAO(connUpd).atualizar(mecanico);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ATUALIZACAO", "Mecanico", mecanico.getCodigo(),
                            "Dados do mecânico atualizados: " + mecanico.getNomeCompleto() + " [" + mecanico.getSituacao() + "]");
                    return ResultadoOperacaoDTO.ok("Mecânico atualizado com sucesso!", mecanico);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atualizar o mecânico.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ATUALIZACAO", "Mecanico", String.valueOf(mecanico.getCodigo()), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atualizar mecânico: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<Void> alterarSituacao(int codigo, SituacaoMecanico novaSituacao) {
        synchronized (BancoDados.class) {
            if (codigo <= 0 || novaSituacao == null) {
                return ResultadoOperacaoDTO.erro("Dados inválidos para alterar situação do mecânico.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                MecanicoDTO existente = new MecanicoDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    return ResultadoOperacaoDTO.erro("Mecânico código " + codigo + " não encontrado.");
                }

                Connection connAlt = BancoDados.conectar();
                int resultado = new MecanicoDAO(connAlt).alterarSituacao(codigo, novaSituacao);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ALTERACAO_SITUACAO", "Mecanico", codigo,
                            "Situação alterada para " + novaSituacao.name());
                    return ResultadoOperacaoDTO.ok("Situação do mecânico alterada para " + novaSituacao.getDescricao() + ".");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível alterar a situação do mecânico.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ALTERACAO_SITUACAO", "Mecanico", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao alterar situação do mecânico: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<Void> excluir(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Código inválido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                MecanicoDTO existente = new MecanicoDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    return ResultadoOperacaoDTO.erro("Mecânico código " + codigo + " não encontrado.");
                }

                Connection connVinc = BancoDados.conectar();
                if (new MecanicoDAO(connVinc).possuiOrdensServico(codigo)) {
                    String msg = "Mecânico vinculado a ordens de serviço não pode ser excluído fisicamente. Utilize a opção Desativar.";
                    LogDAO.registrarErro("EXCLUSAO", "Mecanico", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connDel = BancoDados.conectar();
                int resultado = new MecanicoDAO(connDel).excluir(Integer.valueOf(codigo));
                if (resultado > 0) {
                    LogDAO.registrarSucesso("EXCLUSAO", "Mecanico", codigo,
                            "Mecânico excluído: " + existente.getNomeCompleto());
                    return ResultadoOperacaoDTO.ok("Mecânico excluído com sucesso!");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível excluir o mecânico.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("EXCLUSAO", "Mecanico", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao excluir mecânico: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<MecanicoDTO> buscarPorCodigo(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Informe um código válido.");
            }
            try {
                Connection conn = BancoDados.conectar();
                MecanicoDTO m = new MecanicoDAO(conn).buscarPorChave(Integer.valueOf(codigo));
                if (m == null) {
                    return ResultadoOperacaoDTO.erro("Nenhum mecânico encontrado com o código " + codigo + ".");
                }
                return ResultadoOperacaoDTO.ok("Mecânico encontrado.", m);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CODIGO", "Mecanico", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar mecânico: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<MecanicoDTO> buscarPorCpf(String cpf) {
        synchronized (BancoDados.class) {
            if (estaVazio(cpf)) {
                return ResultadoOperacaoDTO.erro("Informe o CPF para busca.");
            }
            try {
                Connection conn = BancoDados.conectar();
                MecanicoDTO m = new MecanicoDAO(conn).buscarPorCpf(cpf.trim());
                if (m == null) {
                    return ResultadoOperacaoDTO.erro("Nenhum mecânico encontrado com o CPF informado.");
                }
                return ResultadoOperacaoDTO.ok("Mecânico encontrado.", m);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CPF", "Mecanico", cpf, "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar mecânico por CPF: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<List<MecanicoDTO>> buscarPorNome(String nome) {
        synchronized (BancoDados.class) {
            if (estaVazio(nome)) {
                return ResultadoOperacaoDTO.erro("Informe um nome para busca.");
            }
            try {
                Connection conn = BancoDados.conectar();
                List<MecanicoDTO> lista = new MecanicoDAO(conn).buscarPorNome(nome.trim());
                if (lista.isEmpty()) {
                    return ResultadoOperacaoDTO.erro("Nenhum mecânico encontrado com o nome informado.");
                }
                return ResultadoOperacaoDTO.ok("Mecânicos encontrados.", lista);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_NOME", "Mecanico", nome, "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar mecânico por nome: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<List<MecanicoDTO>> filtrarPorEspecialidade(String especialidade) {
        synchronized (BancoDados.class) {
            if (estaVazio(especialidade)) {
                return ResultadoOperacaoDTO.erro("Informe uma especialidade para filtrar.");
            }
            try {
                Connection conn = BancoDados.conectar();
                List<MecanicoDTO> lista = new MecanicoDAO(conn).filtrarPorEspecialidade(especialidade.trim());
                if (lista.isEmpty()) {
                    return ResultadoOperacaoDTO.erro("Nenhum mecânico encontrado para a especialidade informada.");
                }
                return ResultadoOperacaoDTO.ok("Mecânicos filtrados com sucesso.", lista);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("FILTRAR_ESPECIALIDADE", "Mecanico", especialidade, "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao filtrar mecânicos: " + e.getMessage());
            }
        }
    }

    public List<MecanicoDTO> listarTodos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new MecanicoDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "Mecanico", "-", "Erro ao listar mecânicos: " + e.getMessage());
                return new ArrayList<MecanicoDTO>();
            }
        }
    }

    public List<MecanicoDTO> listarAtivos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new MecanicoDAO(conn).buscarAtivos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR_ATIVOS", "Mecanico", "-", "Erro ao listar mecânicos ativos: " + e.getMessage());
                return new ArrayList<MecanicoDTO>();
            }
        }
    }

    private String validarCampos(MecanicoDTO mecanico) {
        if (mecanico == null) {
            return "Dados do mecânico não informados.";
        }
        if (estaVazio(mecanico.getNomeCompleto())) {
            return "O campo Nome Completo é obrigatório.";
        }
        if (estaVazio(mecanico.getCpf())) {
            return "O campo CPF é obrigatório.";
        }
        if (estaVazio(mecanico.getTelefone())) {
            return "O campo Telefone é obrigatório.";
        }
        if (estaVazio(mecanico.getEspecialidade())) {
            return "O campo Especialidade é obrigatório.";
        }
        if (mecanico.getDataContratacao() == null) {
            return "O campo Data de Contratação é obrigatório.";
        }
        return null;
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
