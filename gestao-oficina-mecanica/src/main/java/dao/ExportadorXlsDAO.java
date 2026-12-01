package dao;

import dto.ResultadoOperacaoDTO;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

public class ExportadorXlsDAO {
    public ResultadoOperacaoDTO<File> exportarTabelaParaXls(
            File arquivoDestino,
            String nomeAba,
            String[] cabecalhos,
            List<String[]> linhas) {
        if (arquivoDestino == null) {
            return ResultadoOperacaoDTO.erro("Arquivo de destino não informado.");
        }

        File destinoFinal = arquivoDestino;
        if (!destinoFinal.getName().toLowerCase().endsWith(".xls")) {
            destinoFinal = new File(destinoFinal.getAbsolutePath() + ".xls");
        }

        Workbook workbook = null;
        FileOutputStream outputStream = null;
        try {
            workbook = new HSSFWorkbook();
            Sheet sheet = workbook.createSheet(nomeAba != null && !nomeAba.trim().isEmpty() ? nomeAba : "Relatorio");

            CellStyle estiloCabecalho = workbook.createCellStyle();
            Font fonteCabecalho = workbook.createFont();
            fonteCabecalho.setBold(true);
            estiloCabecalho.setFont(fonteCabecalho);

            Row linhaCabecalho = sheet.createRow(0);
            for (int i = 0; i < cabecalhos.length; i++) {
                Cell celula = linhaCabecalho.createCell(i);
                celula.setCellValue(cabecalhos[i]);
                celula.setCellStyle(estiloCabecalho);
            }

            if (linhas != null) {
                int indiceLinha = 1;
                for (String[] valores : linhas) {
                    Row row = sheet.createRow(indiceLinha);
                    for (int col = 0; col < valores.length; col++) {
                        Cell cell = row.createCell(col);
                        cell.setCellValue(valores[col] != null ? valores[col] : "");
                    }
                    indiceLinha++;
                }
            }

            for (int i = 0; i < cabecalhos.length; i++) {
                sheet.autoSizeColumn(i);
            }

            File pastaPai = destinoFinal.getParentFile();
            if (pastaPai != null && !pastaPai.exists()) {
                pastaPai.mkdirs();
            }

            outputStream = new FileOutputStream(destinoFinal);
            workbook.write(outputStream);
            outputStream.flush();

            LogDAO.registrarSucesso("EXPORTAR_XLS", "Relatorio", destinoFinal.getName(),
                    "Relatório exportado para: " + destinoFinal.getAbsolutePath());
            return ResultadoOperacaoDTO.ok("Relatório exportado com sucesso para: " + destinoFinal.getAbsolutePath(), destinoFinal);

        } catch (IOException e) {
            LogDAO.registrarErro("EXPORTAR_XLS", "Relatorio", destinoFinal.getName(),
                    "Erro ao exportar arquivo XLS: " + e.getMessage());
            return ResultadoOperacaoDTO.erro("Erro ao salvar arquivo XLS: " + e.getMessage());
        } finally {
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    LogDAO.registrarErro("EXPORTAR_XLS", "Relatorio", destinoFinal.getName(),
                            "Erro ao fechar FileOutputStream: " + e.getMessage());
                }
            }
            if (workbook != null) {
                try {
                    workbook.close();
                } catch (IOException e) {
                    LogDAO.registrarErro("EXPORTAR_XLS", "Relatorio", destinoFinal.getName(),
                            "Erro ao fechar Workbook: " + e.getMessage());
                }
            }
        }
    }
}
