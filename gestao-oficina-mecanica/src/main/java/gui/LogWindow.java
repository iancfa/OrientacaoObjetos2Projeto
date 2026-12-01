package gui;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import service.LogService;

public class LogWindow extends JPanel {
    private final LogService logService;
    private JTextField txtCaminhoArquivo;
    private JTextArea txtConteudoLog;

    public LogWindow() {
        this.logService = new LogService();
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(10, 10));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        topo.setOpaque(false);

        JPanel linhaCabecalho = new JPanel(new BorderLayout(10, 0));
        linhaCabecalho.setOpaque(false);
        linhaCabecalho.add(TemaOficina.criarTituloSecao("Arquivo de Logs do Sistema (HU 23)"), BorderLayout.WEST);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);

        JButton btnRecarregar = TemaOficina.criarBotaoPrimario("Recarregar Log");
        JButton btnAbrirArquivo = TemaOficina.criarBotaoSecundario("Abrir Arquivo no Sistema");

        btnRecarregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarDados();
            }
        });
        btnAbrirArquivo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirArquivoNoSistema();
            }
        });

        botoes.add(btnAbrirArquivo);
        botoes.add(btnRecarregar);
        linhaCabecalho.add(botoes, BorderLayout.EAST);

        JPanel linhaCaminho = new JPanel(new BorderLayout(8, 0));
        linhaCaminho.setOpaque(false);
        linhaCaminho.add(TemaOficina.criarLabelCampo("Arquivo em disco:"), BorderLayout.WEST);

        txtCaminhoArquivo = TemaOficina.criarCampoSomenteLeitura(40);
        txtCaminhoArquivo.setFocusable(true);
        txtCaminhoArquivo.setPreferredSize(new Dimension(200, 28));
        txtCaminhoArquivo.setFont(TemaOficina.FONTE_MONO);
        linhaCaminho.add(txtCaminhoArquivo, BorderLayout.CENTER);

        topo.add(linhaCabecalho, BorderLayout.NORTH);
        topo.add(linhaCaminho, BorderLayout.SOUTH);

        txtConteudoLog = TemaOficina.criarAreaTexto(20, 80);
        txtConteudoLog.setFont(TemaOficina.FONTE_MONO);
        txtConteudoLog.setEditable(false);

        card.add(topo, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(txtConteudoLog), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        atualizarDados();
    }

    public void atualizarDados() {
        String caminho = logService.obterCaminhoAbsolutoLog();
        txtCaminhoArquivo.setText(caminho);
        txtCaminhoArquivo.setToolTipText(caminho);
        txtCaminhoArquivo.setCaretPosition(0);

        txtConteudoLog.setText(logService.lerConteudoLog());
        txtConteudoLog.setCaretPosition(txtConteudoLog.getDocument().getLength());
    }

    private void abrirArquivoNoSistema() {
        File arquivo = logService.obterArquivoLog();
        if (!arquivo.exists()) {
            TemaOficina.mostrarAviso(this, "O arquivo de log ainda não foi criado.");
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(arquivo);
            } else {
                TemaOficina.mostrarAviso(this, "Caminho do log: " + arquivo.getAbsolutePath());
            }
        } catch (IOException e) {
            TemaOficina.mostrarAviso(this, "Abra manualmente o arquivo em: " + arquivo.getAbsolutePath());
        }
    }
}
