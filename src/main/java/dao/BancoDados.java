package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class BancoDados {

    private static Connection conn = null;

    public static synchronized Connection conectar() throws SQLException, IOException {
        if (conn == null || conn.isClosed()) {
            Properties props = carregarPropriedades();
            String url = props.getProperty("dburl");
            conn = DriverManager.getConnection(url, props);
        }
        return conn;
    }

    public static synchronized Connection desconectar() throws SQLException {
        if (conn != null) {
            conn.close();
            conn = null;
        }
        return conn;
    }

    private static Properties carregarPropriedades() throws IOException {
        FileInputStream propriedadesBanco = null;
        try {
            propriedadesBanco = new FileInputStream("./resources/database.properties");
            Properties props = new Properties();
            props.load(propriedadesBanco);
            return props;
        } finally {
            if (propriedadesBanco != null) {
                propriedadesBanco.close();
            }
        }
    }

    public static void finalizarStatement(Statement st) throws SQLException {
        if (st != null) {
            st.close();
        }
    }

    public static void finalizarResultSet(ResultSet rs) throws SQLException {
        if (rs != null) {
            rs.close();
        }
    }
}
