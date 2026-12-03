package service;

import dao.BancoDados;
import dao.ClienteDAO;
import dao.LogDAO;
import dao.VeiculoDAO;
import dto.ClienteDTO;
import dto.ResultadoOperacaoDTO;
import dto.VeiculoDTO;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class VeiculoService {

    public ResultadoOperacaoDTO<VeiculoDTO> cadastrar(VeiculoDTO veiculo) {
        synchronized (BancoDados.class) {
            String erroValidacao = validarCampos(veiculo);
            if (erroValidacao != null) {
                LogDAO.registrarErro("CADASTRO", "Veiculo", "-", erroValidacao);
                return ResultadoOperacaoDTO.erro(erroValidacao);
            }

            veiculo.setPlaca(veiculo.getPlaca().trim().toUpperCase());

            try {
                Connection connCli = BancoDados.conectar();
                ClienteDTO proprietario = new ClienteDAO(connCli).buscarPorChave(Integer.valueOf(veiculo.getCliente().getCodigo()));
                if (proprietario == null) {
                    String msg = "Cliente proprietário (código " + veiculo.getCliente().getCodigo() + ") não encontrado.";
                    LogDAO.registrarErro("CADASTRO", "Veiculo", veiculo.getPlaca(), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connPlaca = BancoDados.conectar();
                if (new VeiculoDAO(connPlaca).buscarPorPlaca(veiculo.getPlaca()) != null) {
                    String msg = "Já existe um veículo cadastrado com a placa " + veiculo.getPlaca() + ".";
                    LogDAO.registrarErro("CADASTRO", "Veiculo", veiculo.getPlaca(), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                veiculo.setCliente(proprietario);
                Connection connCad = BancoDados.conectar();
                int resultado = new VeiculoDAO(connCad).cadastrar(veiculo);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("CADASTRO", "Veiculo", veiculo.getCodigo(),
                            "Veículo cadastrado: " + veiculo.getPlaca() + " (" + veiculo.getModelo() + ")");
                    return ResultadoOperacaoDTO.ok("Veículo cadastrado com sucesso! Código: " + veiculo.getCodigo(), veiculo);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível cadastrar o veículo no banco de dados.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CADASTRO", "Veiculo", veiculo.getPlaca(), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao cadastrar veículo: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<VeiculoDTO> atualizar(VeiculoDTO veiculo) {
        synchronized (BancoDados.class) {
            if (veiculo == null || veiculo.getCodigo() <= 0) {
                return ResultadoOperacaoDTO.erro("Código do veículo inválido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                VeiculoDTO existente = new VeiculoDAO(connExist).buscarPorChave(Integer.valueOf(veiculo.getCodigo()));
                if (existente == null) {
                    String msg = "Veículo código " + veiculo.getCodigo() + " não encontrado.";
                    LogDAO.registrarErro("ATUALIZACAO", "Veiculo", String.valueOf(veiculo.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                String erroValidacao = validarCampos(veiculo);
                if (erroValidacao != null) {
                    LogDAO.registrarErro("ATUALIZACAO", "Veiculo", String.valueOf(veiculo.getCodigo()), erroValidacao);
                    return ResultadoOperacaoDTO.erro(erroValidacao);
                }

                veiculo.setPlaca(veiculo.getPlaca().trim().toUpperCase());

                Connection connCli = BancoDados.conectar();
                ClienteDTO proprietario = new ClienteDAO(connCli).buscarPorChave(Integer.valueOf(veiculo.getCliente().getCodigo()));
                if (proprietario == null) {
                    return ResultadoOperacaoDTO.erro("Cliente proprietário informado não existe.");
                }
                veiculo.setCliente(proprietario);

                Connection connPlaca = BancoDados.conectar();
                VeiculoDTO donoDaPlaca = new VeiculoDAO(connPlaca).buscarPorPlaca(veiculo.getPlaca());
                if (donoDaPlaca != null && donoDaPlaca.getCodigo() != veiculo.getCodigo()) {
                    String msg = "A placa " + veiculo.getPlaca() + " já está cadastrada para outro veículo.";
                    LogDAO.registrarErro("ATUALIZACAO", "Veiculo", String.valueOf(veiculo.getCodigo()), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connUpd = BancoDados.conectar();
                int resultado = new VeiculoDAO(connUpd).atualizar(veiculo);
                if (resultado > 0) {
                    LogDAO.registrarSucesso("ATUALIZACAO", "Veiculo", veiculo.getCodigo(),
                            "Veículo atualizado: " + veiculo.getPlaca());
                    return ResultadoOperacaoDTO.ok("Veículo atualizado com sucesso!", veiculo);
                }
                return ResultadoOperacaoDTO.erro("Não foi possível atualizar o veículo.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("ATUALIZACAO", "Veiculo", String.valueOf(veiculo.getCodigo()), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao atualizar veículo: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<Void> excluir(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Informe um código de veículo válido.");
            }

            try {
                Connection connExist = BancoDados.conectar();
                VeiculoDTO existente = new VeiculoDAO(connExist).buscarPorChave(Integer.valueOf(codigo));
                if (existente == null) {
                    String msg = "Veículo código " + codigo + " não encontrado.";
                    LogDAO.registrarErro("EXCLUSAO", "Veiculo", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connVinc = BancoDados.conectar();
                if (new VeiculoDAO(connVinc).possuiOrdensServico(codigo)) {
                    String msg = "Não é possível excluir o veículo pois existem ordens de serviço vinculadas a ele.";
                    LogDAO.registrarErro("EXCLUSAO", "Veiculo", String.valueOf(codigo), msg);
                    return ResultadoOperacaoDTO.erro(msg);
                }

                Connection connDel = BancoDados.conectar();
                int resultado = new VeiculoDAO(connDel).excluir(Integer.valueOf(codigo));
                if (resultado > 0) {
                    LogDAO.registrarSucesso("EXCLUSAO", "Veiculo", codigo,
                            "Veículo excluído: " + existente.getPlaca());
                    return ResultadoOperacaoDTO.ok("Veículo excluído com sucesso!");
                }
                return ResultadoOperacaoDTO.erro("Não foi possível excluir o veículo.");
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("EXCLUSAO", "Veiculo", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao excluir veículo: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<VeiculoDTO> buscarPorCodigo(int codigo) {
        synchronized (BancoDados.class) {
            if (codigo <= 0) {
                return ResultadoOperacaoDTO.erro("Informe um código válido.");
            }
            try {
                Connection conn = BancoDados.conectar();
                VeiculoDTO v = new VeiculoDAO(conn).buscarPorChave(Integer.valueOf(codigo));
                if (v == null) {
                    return ResultadoOperacaoDTO.erro("Nenhum veículo encontrado com o código " + codigo + ".");
                }
                return ResultadoOperacaoDTO.ok("Veículo encontrado.", v);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CODIGO", "Veiculo", String.valueOf(codigo), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar veículo: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<VeiculoDTO> buscarPorPlaca(String placa) {
        synchronized (BancoDados.class) {
            if (estaVazio(placa)) {
                return ResultadoOperacaoDTO.erro("Informe a placa para busca.");
            }
            try {
                Connection conn = BancoDados.conectar();
                VeiculoDTO v = new VeiculoDAO(conn).buscarPorPlaca(placa.trim().toUpperCase());
                if (v == null) {
                    return ResultadoOperacaoDTO.erro("Nenhum veículo encontrado com a placa " + placa.toUpperCase() + ".");
                }
                return ResultadoOperacaoDTO.ok("Veículo encontrado.", v);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_PLACA", "Veiculo", placa, "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar veículo por placa: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<List<VeiculoDTO>> buscarPorCpfProprietario(String cpf) {
        synchronized (BancoDados.class) {
            if (estaVazio(cpf)) {
                return ResultadoOperacaoDTO.erro("Informe o CPF do proprietário.");
            }
            try {
                Connection conn = BancoDados.conectar();
                List<VeiculoDTO> lista = new VeiculoDAO(conn).buscarPorCpfProprietario(cpf.trim());
                if (lista.isEmpty()) {
                    return ResultadoOperacaoDTO.erro("Nenhum veículo encontrado para o CPF informado.");
                }
                return ResultadoOperacaoDTO.ok("Veículos encontrados.", lista);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("BUSCAR_POR_CPF", "Veiculo", cpf, "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao buscar veículos por CPF: " + e.getMessage());
            }
        }
    }

    public ResultadoOperacaoDTO<List<VeiculoDTO>> listarPorCliente(int codigoCliente) {
        synchronized (BancoDados.class) {
            if (codigoCliente <= 0) {
                return ResultadoOperacaoDTO.erro("Selecione um cliente válido.");
            }
            try {
                Connection conn = BancoDados.conectar();
                List<VeiculoDTO> lista = new VeiculoDAO(conn).buscarPorCliente(codigoCliente);
                if (lista.isEmpty()) {
                    return ResultadoOperacaoDTO.erro("Este cliente não possui veículos cadastrados.");
                }
                return ResultadoOperacaoDTO.ok("Veículos do cliente listados.", lista);
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR_POR_CLIENTE", "Veiculo", String.valueOf(codigoCliente), "Erro de banco de dados: " + e.getMessage());
                return ResultadoOperacaoDTO.erro("Erro ao listar veículos do cliente: " + e.getMessage());
            }
        }
    }

    public List<VeiculoDTO> listarTodos() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                return new VeiculoDAO(conn).buscarTodos();
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("LISTAR", "Veiculo", "-", "Erro ao listar veículos: " + e.getMessage());
                return new ArrayList<VeiculoDTO>();
            }
        }
    }

    private String validarCampos(VeiculoDTO veiculo) {
        if (veiculo == null) {
            return "Dados do veículo não informados.";
        }
        if (veiculo.getCliente() == null || veiculo.getCliente().getCodigo() <= 0) {
            return "Selecione um cliente proprietário.";
        }
        if (estaVazio(veiculo.getPlaca())) {
            return "O campo Placa é obrigatório.";
        }
        if (estaVazio(veiculo.getMarca())) {
            return "O campo Marca é obrigatório.";
        }
        if (estaVazio(veiculo.getModelo())) {
            return "O campo Modelo é obrigatório.";
        }
        int anoMaximo = Year.now().getValue() + 1;
        if (veiculo.getAnoFabricacao() < 1900 || veiculo.getAnoFabricacao() > anoMaximo) {
            return "Ano de fabricação inválido (informe entre 1900 e " + anoMaximo + ").";
        }
        if (estaVazio(veiculo.getCor())) {
            return "O campo Cor é obrigatório.";
        }
        if (veiculo.getQuilometragemAtual() < 0) {
            return "A quilometragem atual não pode ser negativa.";
        }
        return null;
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
