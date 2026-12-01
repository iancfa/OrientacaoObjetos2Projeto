package service;

import dao.LogDAO;
import java.io.File;

public class LogService {
    public String lerConteudoLog() {
        return LogDAO.lerConteudoLog();
    }

    public File obterArquivoLog() {
        return LogDAO.obterArquivoLog();
    }

    public String obterCaminhoAbsolutoLog() {
        return LogDAO.obterArquivoLog().getAbsolutePath();
    }
}
