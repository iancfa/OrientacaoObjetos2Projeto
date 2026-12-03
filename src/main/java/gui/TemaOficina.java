package gui;

import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.MaskFormatter;

public class TemaOficina {
    public static final Color FUNDO_PRINCIPAL = new Color(24, 26, 32);
    public static final Color FUNDO_SIDEBAR = new Color(18, 20, 25);
    public static final Color FUNDO_CARD = new Color(33, 37, 45);
    public static final Color FUNDO_INPUT = new Color(27, 30, 38);
    public static final Color BORDA_SUTIL = new Color(54, 60, 72);

    public static final Color TEXTO_PRINCIPAL = new Color(236, 240, 247);
    public static final Color TEXTO_SECUNDARIO = new Color(156, 165, 180);

    public static final Color COR_PRIMARIA = new Color(79, 140, 255);
    public static final Color COR_SUCESSO = new Color(39, 174, 96);
    public static final Color COR_ALERTA = new Color(230, 154, 24);
    public static final Color COR_PERIGO = new Color(214, 69, 69);
    public static final Color COR_SECUNDARIA = new Color(62, 69, 82);

    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONTE_PADRAO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONTE_NEGRITO = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONTE_MONO = new Font("Monospaced", Font.PLAIN, 12);

    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void aplicarTemaEscuro() {
        try {
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("TabbedPane.showTabSeparators", false);
            UIManager.put("TabbedPane.tabHeight", 36);
            UIManager.put("Table.rowHeight", 30);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("defaultFont", FONTE_PADRAO);
            UIManager.put("Panel.background", FUNDO_PRINCIPAL);
            UIManager.put("OptionPane.background", FUNDO_CARD);
            UIManager.put("OptionPane.messageForeground", TEXTO_PRINCIPAL);

            FlatDarkLaf.setup();
        } catch (Exception e) {
            System.err.println("Aviso ao configurar tema FlatDarkLaf: " + e.getMessage());
        }
    }

    public static JPanel criarCard() {
        JPanel card = new JPanel();
        card.setBackground(FUNDO_CARD);
        Border externa = BorderFactory.createLineBorder(BORDA_SUTIL, 1, true);
        Border interna = BorderFactory.createEmptyBorder(14, 16, 14, 16);
        card.setBorder(BorderFactory.createCompoundBorder(externa, interna));
        return card;
    }

    public static JLabel criarTituloSecao(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FONTE_SUBTITULO);
        label.setForeground(TEXTO_PRINCIPAL);
        return label;
    }

    public static JLabel criarLabelCampo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FONTE_PADRAO);
        label.setForeground(TEXTO_SECUNDARIO);
        return label;
    }

    public static JTextField criarCampoTexto(int colunas) {
        JTextField campo = new JTextField(colunas);
        campo.setFont(FONTE_PADRAO);
        campo.setBackground(FUNDO_INPUT);
        campo.setForeground(TEXTO_PRINCIPAL);
        campo.setCaretColor(TEXTO_PRINCIPAL);
        Dimension pref = new Dimension(campo.getPreferredSize().width, 32);
        campo.setPreferredSize(pref);
        campo.setMinimumSize(new Dimension(60, 32));
        return campo;
    }

    public static JFormattedTextField criarCampoMascarado(String mascara, int larguraPreferida, String dica) {
        JFormattedTextField campo;
        try {
            MaskFormatter formatter = new MaskFormatter(mascara);
            formatter.setPlaceholderCharacter('_');
            formatter.setAllowsInvalid(false);
            formatter.setOverwriteMode(true);
            campo = new JFormattedTextField(formatter);
        } catch (ParseException e) {
            campo = new JFormattedTextField();
        }
        campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
        campo.setFont(FONTE_PADRAO);
        campo.setBackground(FUNDO_INPUT);
        campo.setForeground(TEXTO_PRINCIPAL);
        campo.setCaretColor(TEXTO_PRINCIPAL);
        campo.setPreferredSize(new Dimension(larguraPreferida, 32));
        campo.setMinimumSize(new Dimension(Math.min(larguraPreferida, 65), 32));
        if (dica != null && !dica.isEmpty()) {
            campo.setToolTipText(dica);
        }
        return campo;
    }

    public static JFormattedTextField criarCampoData() {
        return criarCampoMascarado("##/##/####", 105, "Data no formato dd/MM/yyyy");
    }

    public static JFormattedTextField criarCampoHora() {
        return criarCampoMascarado("##:##", 70, "Horário no formato HH:mm");
    }

    public static JFormattedTextField criarCampoCpf() {
        return criarCampoMascarado("###.###.###-##", 130, "CPF no formato 000.000.000-00");
    }

    public static JFormattedTextField criarCampoTelefone() {
        return criarCampoMascarado("(##) #####-####", 140, "Telefone no formato (00) 00000-0000");
    }

    public static JFormattedTextField criarCampoAno() {
        return criarCampoMascarado("####", 80, "Ano com 4 dígitos (ex: 2022)");
    }

    public static JPanel criarParDataHora(JFormattedTextField campoData, JFormattedTextField campoHora) {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 6);
        painel.add(campoData, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 0, 6);
        painel.add(criarLabelCampo("Hora:"), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        painel.add(campoHora, gbc);

        return painel;
    }

    public static void limparCampoMascarado(JFormattedTextField campo) {
        campo.setValue(null);
        campo.setText("");
    }

    public static boolean campoMascaradoVazio(JFormattedTextField campo) {
        String texto = campo.getText();
        if (texto == null) {
            return true;
        }
        String apenasDigitos = texto.replaceAll("[^0-9]", "");
        return apenasDigitos.isEmpty();
    }

    public static boolean campoMascaradoIncompleto(JFormattedTextField campo) {
        String texto = campo.getText();
        return texto != null && texto.contains("_") && !campoMascaradoVazio(campo);
    }

    public static JTextField criarCampoSomenteLeitura(int colunas) {
        JTextField campo = criarCampoTexto(colunas);
        campo.setEditable(false);
        campo.setFocusable(false);
        campo.setBackground(new Color(40, 44, 54));
        campo.setForeground(TEXTO_SECUNDARIO);
        return campo;
    }

    public static JTextArea criarAreaTexto(int linhas, int colunas) {
        JTextArea area = new JTextArea(linhas, colunas);
        area.setFont(FONTE_PADRAO);
        area.setBackground(FUNDO_INPUT);
        area.setForeground(TEXTO_PRINCIPAL);
        area.setCaretColor(TEXTO_PRINCIPAL);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    public static void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(FONTE_PADRAO);
        combo.setBackground(FUNDO_INPUT);
        combo.setForeground(TEXTO_PRINCIPAL);
        combo.setPreferredSize(new Dimension(Math.max(combo.getPreferredSize().width, 130), 32));
        combo.setMinimumSize(new Dimension(100, 32));
    }

    public static JButton criarBotaoPrimario(String texto) {
        return criarBotaoColorido(texto, COR_PRIMARIA, Color.WHITE);
    }

    public static JButton criarBotaoSucesso(String texto) {
        return criarBotaoColorido(texto, COR_SUCESSO, Color.WHITE);
    }

    public static JButton criarBotaoAlerta(String texto) {
        return criarBotaoColorido(texto, COR_ALERTA, Color.WHITE);
    }

    public static JButton criarBotaoPerigo(String texto) {
        return criarBotaoColorido(texto, COR_PERIGO, Color.WHITE);
    }

    public static JButton criarBotaoSecundario(String texto) {
        return criarBotaoColorido(texto, COR_SECUNDARIA, TEXTO_PRINCIPAL);
    }

    private static JButton criarBotaoColorido(String texto, Color fundo, Color frente) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_NEGRITO);
        botao.setBackground(fundo);
        botao.setForeground(frente);
        botao.setFocusPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setMargin(new Insets(7, 14, 7, 14));
        return botao;
    }

    public static JButton criarBotaoMenuLateral(String texto, String tipoIcone) {
        JButton botao = new JButton(texto, criarIconeVetor(tipoIcone, TEXTO_SECUNDARIO));
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setIconTextGap(12);
        botao.setFont(FONTE_PADRAO);
        botao.setForeground(TEXTO_SECUNDARIO);
        botao.setBackground(FUNDO_SIDEBAR);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setPreferredSize(new Dimension(225, 40));
        botao.setMinimumSize(new Dimension(225, 40));
        botao.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 12));
        return botao;
    }

    public static void marcarBotaoMenuAtivo(JButton botao, String tipoIcone, boolean ativo) {
        if (ativo) {
            botao.setBackground(new Color(38, 48, 68));
            botao.setForeground(Color.WHITE);
            botao.setFont(FONTE_NEGRITO);
            botao.setIcon(criarIconeVetor(tipoIcone, COR_PRIMARIA));
        } else {
            botao.setBackground(FUNDO_SIDEBAR);
            botao.setForeground(TEXTO_SECUNDARIO);
            botao.setFont(FONTE_PADRAO);
            botao.setIcon(criarIconeVetor(tipoIcone, TEXTO_SECUNDARIO));
        }
    }

    public static DefaultTableModel criarModeloTabelaSomenteLeitura(String[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable criarTabelaPadrao(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setFont(FONTE_PADRAO);
        tabela.setRowHeight(30);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.setBackground(FUNDO_INPUT);
        tabela.setForeground(TEXTO_PRINCIPAL);
        tabela.setSelectionBackground(new Color(55, 86, 145));
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setGridColor(new Color(45, 50, 60));

        JTableHeader header = tabela.getTableHeader();
        header.setFont(FONTE_NEGRITO);
        header.setBackground(new Color(28, 32, 40));
        header.setForeground(TEXTO_SECUNDARIO);
        header.setReorderingAllowed(false);
        return tabela;
    }

    public static JScrollPane criarScrollPadrao(Component componente) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(BorderFactory.createLineBorder(BORDA_SUTIL, 1));
        scroll.getViewport().setBackground(FUNDO_INPUT);
        return scroll;
    }

    public static void mostrarSucesso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, formatarMensagemDialogo(mensagem), "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarErro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, formatarMensagemDialogo(mensagem), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarAviso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, formatarMensagemDialogo(mensagem), "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private static Object formatarMensagemDialogo(String mensagem) {
        if (mensagem == null) {
            return "";
        }
        if (mensagem.length() <= 75 && !mensagem.contains("\n")) {
            return mensagem;
        }
        JTextArea area = new JTextArea(mensagem);
        area.setFont(FONTE_PADRAO);
        area.setForeground(TEXTO_PRINCIPAL);
        area.setBackground(FUNDO_CARD);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setColumns(42);
        area.setRows(Math.min(10, Math.max(3, (mensagem.length() / 42) + 2)));
        area.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FUNDO_CARD);
        return scroll;
    }

    public static boolean confirmar(Component pai, String mensagem, String titulo) {
        int resposta = JOptionPane.showConfirmDialog(
                pai,
                mensagem,
                titulo,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return resposta == JOptionPane.YES_OPTION;
    }

    public static LocalDate converterData(String texto) {
        if (texto == null || texto.trim().isEmpty() || texto.contains("_")) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalTime converterHora(String texto) {
        if (texto == null || texto.trim().isEmpty() || texto.contains("_")) {
            return null;
        }
        try {
            return LocalTime.parse(texto.trim(), FORMATO_HORA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalDateTime combinarDataEHora(String dataTexto, String horaTexto) {
        LocalDate data = converterData(dataTexto);
        LocalTime hora = converterHora(horaTexto);
        if (data == null || hora == null) {
            return null;
        }
        return LocalDateTime.of(data, hora);
    }

    public static Integer converterInteiro(String texto) {
        if (texto == null || texto.trim().isEmpty() || texto.contains("_")) {
            return null;
        }
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static BigDecimal converterDecimal(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            String normalizado = texto.trim().replace("R$", "").replace(" ", "").replace(",", ".");
            return new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String formatarData(LocalDate data) {
        return data != null ? data.format(FORMATO_DATA) : "-";
    }

    public static String formatarHora(LocalDateTime dataHora) {
        return dataHora != null ? dataHora.format(FORMATO_HORA) : "00:00";
    }

    public static String formatarDataHora(LocalDateTime dataHora) {
        return dataHora != null ? dataHora.format(FORMATO_DATA_HORA) : "-";
    }

    public static String formatarMoeda(BigDecimal valor) {
        if (valor == null) {
            return "R$ 0,00";
        }
        return "R$ " + String.format("%.2f", valor.doubleValue()).replace(".", ",");
    }

    public static Icon criarIconeVetor(final String tipo, final Color cor) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                if ("cliente".equals(tipo)) {
                    g2.drawOval(x + 5, y + 2, 6, 6);
                    g2.drawArc(x + 2, y + 9, 12, 8, 0, 180);
                } else if ("veiculo".equals(tipo)) {
                    g2.drawRoundRect(x + 2, y + 6, 12, 6, 3, 3);
                    g2.drawLine(x + 4, y + 6, x + 6, y + 3);
                    g2.drawLine(x + 6, y + 3, x + 10, y + 3);
                    g2.drawLine(x + 10, y + 3, x + 12, y + 6);
                    g2.fillOval(x + 3, y + 11, 3, 3);
                    g2.fillOval(x + 10, y + 11, 3, 3);
                } else if ("mecanico".equals(tipo)) {
                    g2.drawLine(x + 3, y + 13, x + 11, y + 5);
                    g2.drawArc(x + 9, y + 2, 5, 5, 45, 270);
                } else if ("catalogo".equals(tipo)) {
                    g2.drawRect(x + 2, y + 2, 5, 5);
                    g2.drawRect(x + 9, y + 2, 5, 5);
                    g2.drawRect(x + 2, y + 9, 5, 5);
                    g2.drawRect(x + 9, y + 9, 5, 5);
                } else if ("os".equals(tipo)) {
                    g2.drawRoundRect(x + 3, y + 2, 10, 12, 2, 2);
                    g2.drawLine(x + 5, y + 6, x + 11, y + 6);
                    g2.drawLine(x + 5, y + 9, x + 11, y + 9);
                    g2.drawLine(x + 5, y + 12, x + 9, y + 12);
                } else if ("pagamento".equals(tipo)) {
                    g2.drawRoundRect(x + 1, y + 4, 14, 9, 2, 2);
                    g2.drawLine(x + 1, y + 7, x + 15, y + 7);
                    g2.drawLine(x + 4, y + 10, x + 7, y + 10);
                } else if ("relatorio".equals(tipo)) {
                    g2.drawLine(x + 2, y + 13, x + 14, y + 13);
                    g2.fillRect(x + 3, y + 8, 2, 5);
                    g2.fillRect(x + 7, y + 5, 2, 8);
                    g2.fillRect(x + 11, y + 3, 2, 10);
                } else if ("log".equals(tipo)) {
                    g2.drawRoundRect(x + 2, y + 2, 12, 12, 2, 2);
                    g2.drawLine(x + 5, y + 6, x + 7, y + 8);
                    g2.drawLine(x + 7, y + 8, x + 5, y + 10);
                    g2.drawLine(x + 9, y + 10, x + 11, y + 10);
                } else {
                    g2.drawOval(x + 2, y + 2, 12, 12);
                    g2.drawLine(x + 8, y + 7, x + 8, y + 11);
                    g2.fillOval(x + 7, y + 4, 2, 2);
                }

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }
}
