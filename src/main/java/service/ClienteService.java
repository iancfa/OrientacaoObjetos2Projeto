package service;

import dao.BancoDados;
import dao.ClienteDAO;
import dao.LogDAO;
import dto.ClienteDTO;
import dto.ResultadoOperacaoDTO;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteService {

    public ResultadoOperacaoDTO<ClienteDTO> cadastrar(ClienteDTO cliente) {
        synchronized (BancoDados.class) {
            String erroValidacao = validarCampos(cliente);
            if (erroValidacao != null) {
                LogDAO.registrarErro("CADASTRO", "Cliente", "-", erroValidacao);
                return ResultadoOperacaoDTO.erro(erroValidacao);
            }

            cliente.setCpf(cliente.getCpf().trim());

            try {
                Connection connBusca = BancoDados.conectar();
                if (new ClienteDAO(connBusca).buscarPorCpf(cliente.getCpf()) != null) {
                    String msg = "Já existe um cliente cadastrado com o CPF " + cliente.getCpf() + ".";
                    LogDAO.registrarErro("CADASTRO", "Cliente", cliente.getCpf(), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connCadastro = BancoDados.conectar();
                int resultado = new ClienteDAO(connCadastro).cadastrar(cliente);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("CADASTRO", "Cliente", cliente.getCodigo(),
                            "Cliente cadastrado: " + cliente.getNomeCompleto());
                    return ResultadoOperacaoDTO.ok("Cliente cadastrado com sucesso! Código: " + cliente.getCodigo(), cliente);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível cadastrar o cliente no banco de dados.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CADASTRO", "Cliente", "-", "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao cadastrar cliente no banco de dados: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<ClienteDTO> atualizar(ClienteDTO cliente) {
        synchronized (BancoDados.class) {
            if (cliente == null || cliente.getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Código do cliente inválido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                ClienteDTO existente = new ClienteDAO(connExist).buscarPorChave(Integer.valueOf(cliente.getCodigo()));
                if (existente == null) {
                    String msg = "Cliente código " + cliente.getCodigo() + " não encontrado.";
                    LogDAO.registrarErro("ATUALIZACAO", "Cliente", String.valueOf(cliente.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                String erroValidacao = validarCampos(cliente);
                if (erroValidacao != null) {
                    LogDAO.registrarErro("ATUALIZACAO", "Cliente", String.valueOf(cliente.getCodigo()), erroValidacao);
                    return ResultadoOperacaoDTO.erro(erroValidacao);
                }

                cliente.setCpf(cliente.getCpf().trim());

                Connection connCpf = BancoDados.conectar();
                ClienteDTO donoDoCpf = new ClienteDAO(connCpf).buscarPorCpf(cliente.getCpf());
                if (donoDoCpf != null && donoDoCpf.getCodigo() != cliente.getCodigo()) {
                    String msg = "O CPF " + cliente.getCpf() + " já está cadastrado para outro cliente.";
                    LogDAO.registrarErro("ATUALIZACAO", "Cliente", String.valueOf(cliente.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connUpd = BancoDados.conectar();
                int resultado = new ClienteDAO(connUpd).atualizar(cliente);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ATUALIZACAO", "Cliente", cliente.getCodigo(),
                            "Dados do cliente atualizados: " + cliente.getNomeCompleto());
                    return ResultadoOperacaoDTO.ok("Cliente atualizado com sucesso!", cliente);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atualizar os dados do cliente.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ATUALIZACAO", "Cliente", String.valueOf(cliente.getCodigo()), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atualizar cliente no banco de dados: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<Void> excluir(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Informe um código de cliente válido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                ClienteDTO existente = new ClienteDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    String msg = "Cliente código " + codigo + " não encontrado.";
                    LogDAO.registrarErro("EXCLUSAO", "Cliente", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connVinc = BancoDados.conectar();
                if (new ClienteDAO(connVinc).possuiVeiculosOuOS(codigo)) {
                    String msg = "Não é possível excluir o cliente pois ele possui veículos ou ordens de serviço vinculadas.";
                    LogDAO.registrarErro("EXCLUSAO", "Cliente", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connDel = BancoDados.conectar();
                int resultado = new ClienteDAO(connDel).excluir(Integer.valueOf(codigo));
                if (resultado > 0) {
                    LogDAO.registrarSucesso("EXCLUSAO", "Cliente", codigo,
                            "Cliente excluído: " + existente.getNomeCompleto());
                    return ResultadoOperacaoDTO.ok("Cliente excluído com sucesso!");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível excluir o cliente.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("EXCLUSAO", "Cliente", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao excluir cliente no banco de dados: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<ClienteDTO> buscarPorCodigo(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Informe um código válido.");
            }
            try {
                Connection conn = BancoDados.conectar();
                ClienteDTO c = new ClienteDAO(conn).buscarPorChave(Integer.valueOf(codigo));
                if (c == null) {
                    return ResultadoOperacaoDTO.erro("Nenhum cliente encontrado com o código " + codigo + ".");
                }
                return ResultadoOperacaoDTO.ok("Cliente encontrado.", c);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CODIGO", "Cliente", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar cliente: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<ClienteDTO> buscarPorCpf(String cpf) {
        synchronized (BancoDados.class) {
            if (estaVazio(cpf)) {
                return ResultadoOperacaoDTO.erro("Informe um CPF para busca.");
            }
            try {
                Connection conn = BancoDados.conectar();
                ClienteDTO c = new ClienteDAO(conn).buscarPorCpf(cpf.trim());
                if (c == null) {
                    return ResultadoOperacaoDTO.erro("Nenhum cliente encontrado com o CPF informado.");
                }
                return ResultadoOperacaoDTO.ok("Cliente encontrado.", c);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CPF", "Cliente", cpf, "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar cliente por CPF: " + e.getMessage());
            }
        }
    }

    public List<ClienteDTO> listarTodos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new ClienteDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "Cliente", "-", "Erro ao listar clientes: " + e.getMessage());
                return new ArrayList<ClienteDTO>();
            }
        }
    }

    private String validarCampos(ClienteDTO cliente) {
        if (cliente == null) {
            return "Dados do cliente não informados.";
        }
        if (estaVazio(cliente.getNomeCompleto())) {
            return "O campo Nome Completo é obrigatório.";
        }
        if (estaVazio(cliente.getCpf())) {
            return "O campo CPF é obrigatório.";
        }
        if (estaVazio(cliente.getTelefone())) {
            return "O campo Telefone é obrigatório.";
        }
        if (estaVazio(cliente.getEmail())) {
            return "O campo E-mail é obrigatório.";
        }
        if (cliente.getDataNascimento() == null) {
            return "O campo Data de Nascimento é obrigatório.";
        }
        return null;
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
