package service;

import dao.BancoDados;
import dao.LogDAO;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class SistemaService {

    public boolean testarConexaoBancoDados() {
        synchronized (BancoDados.class) {
            try {
                Connection conn = BancoDados.conectar();
                if (conn != null) {
                    BancoDados.desconectar();
                    return true;
                }
                return false;
            } catch (SQLException | IOException e) {
                LogDAO.registrarErro("CONECTAR", "BancoDados", "-", "Erro ao conectar ao banco de dados: " + e.getMessage());
                return false;
            }
        }
    }

    public void encerrarConexaoBancoDados() {
        synchronized (BancoDados.class) {
            try {
                BancoDados.desconectar();
            } catch (SQLException e) {
                LogDAO.registrarErro("DESCONECTAR", "BancoDados", "-", "Erro ao desconectar do banco de dados: " + e.getMessage());
            }
        }
    }
}
