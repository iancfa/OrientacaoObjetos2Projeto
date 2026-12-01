package gui;

import dto.OrdemServicoDTO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import service.SistemaService;
import threads.MonitoramentoOSListener;
import threads.MonitoramentoOSThread;
import threads.RelogioListener;
import threads.RelogioThread;

public class PrincipalWindow extends JFrame {
    private static final String CARD_CLIENTES = "CLIENTES";
    private static final String CARD_VEICULOS = "VEICULOS";
    private static final String CARD_MECANICOS = "MECANICOS";
    private static final String CARD_SERVICOS_PECAS = "SERVICOS_PECAS";
    private static final String CARD_OS = "OS";
    private static final String CARD_PAGAMENTOS = "PAGAMENTOS";
    private static final String CARD_RELATORIOS = "RELATORIOS";
    private static final String CARD_LOGS = "LOGS";

    private CardLayout cardLayout;
    private JPanel painelConteudo;
    private JLabel lblTituloTela;
    private JLabel lblRelogio;
    private JButton btnAlertaAtraso;

    private ClienteWindow clienteWindow;
    private VeiculoWindow veiculoWindow;
    private MecanicoWindow mecanicoWindow;
    private ServicoPecaWindow servicoPecaWindow;
    private OrdemServicoWindow ordemServicoWindow;
    private PagamentoWindow pagamentoWindow;
    private RelatorioWindow relatorioWindow;
    private LogWindow logWindow;

    private final Map<String, JButton> botoesMenu;
    private final Map<String, String> iconesMenu;
    private List<OrdemServicoDTO> ordensAtrasadasAtuais;

    private final SistemaService sistemaService;
    private RelogioThread relogioThread;
    private MonitoramentoOSThread monitoramentoOSThread;

    public PrincipalWindow() {
        this.sistemaService = new SistemaService();
        this.botoesMenu = new LinkedHashMap<String, JButton>();
        this.iconesMenu = new LinkedHashMap<String, String>();
        this.ordensAtrasadasAtuais = new ArrayList<OrdemServicoDTO>();

        configurarJanela();
        verificarConexaoInicial();
        montarInterface();
        iniciarThreads();
        selecionarTela(CARD_CLIENTES, "Gestão de Clientes");
    }

    private void configurarJanela() {
        setTitle("Oficina Pro — Sistema de Gestão de Oficina Mecânica");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                encerrarAplicacao();
            }
        });
    }

    private void verificarConexaoInicial() {
        boolean conectado = sistemaService.testarConexaoBancoDados();
        if (!conectado) {
            TemaOficina.mostrarErro(
                    this,
                    "Não foi possível conectar ao banco de dados MySQL/XAMPP.\n"
                            + "Verifique se o XAMPP está ativo e se ./resources/database.properties está configurado corretamente."
            );
        }
    }

    private void montarInterface() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(TemaOficina.FUNDO_PRINCIPAL);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(TemaOficina.FUNDO_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setMinimumSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, TemaOficina.BORDA_SUTIL));

        JPanel brand = new JPanel(new BorderLayout(0, 4));
        brand.setBackground(TemaOficina.FUNDO_SIDEBAR);
        brand.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 14));

        JLabel lblLogo = new JLabel("OFICINA PRO");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblSubLogo = new JLabel("Gestão Mecânica • UTFPR");
        lblSubLogo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSubLogo.setForeground(TemaOficina.TEXTO_SECUNDARIO);

        brand.add(lblLogo, BorderLayout.NORTH);
        brand.add(lblSubLogo, BorderLayout.SOUTH);

        JPanel listaMenu = new JPanel(new GridBagLayout());
        listaMenu.setBackground(TemaOficina.FUNDO_SIDEBAR);
        listaMenu.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        GridBagConstraints gbcMenu = new GridBagConstraints();
        gbcMenu.gridx = 0;
        gbcMenu.weightx = 1.0;
        gbcMenu.fill = GridBagConstraints.HORIZONTAL;
        gbcMenu.anchor = GridBagConstraints.NORTHWEST;
        gbcMenu.insets = new Insets(2, 0, 2, 0);

        int linhaMenu = 0;
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_CLIENTES, "Clientes", "Gestão de Clientes", "cliente");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_VEICULOS, "Veículos", "Gestão de Veículos", "veiculo");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_MECANICOS, "Mecânicos", "Gestão de Mecânicos", "mecanico");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_SERVICOS_PECAS, "Serviços e Peças", "Catálogo de Serviços e Peças", "catalogo");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_OS, "Ordens de Serviço", "Ordens de Serviço", "os");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_PAGAMENTOS, "Pagamentos", "Controle de Pagamentos", "pagamento");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_RELATORIOS, "Relatórios (XLS)", "Relatórios Gerenciais e Exportação XLS", "relatorio");
        adicionarItemMenu(listaMenu, gbcMenu, linhaMenu++, CARD_LOGS, "Logs do Sistema", "Auditoria e Logs em Disco", "log");

        JPanel espacador = new JPanel();
        espacador.setOpaque(false);
        gbcMenu.gridy = linhaMenu;
        gbcMenu.weighty = 1.0;
        gbcMenu.fill = GridBagConstraints.BOTH;
        listaMenu.add(espacador, gbcMenu);

        JPanel rodapeSidebar = new JPanel(new BorderLayout());
        rodapeSidebar.setBackground(TemaOficina.FUNDO_SIDEBAR);
        rodapeSidebar.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));

        JButton btnSobre = TemaOficina.criarBotaoMenuLateral("Sobre o Sistema", "sobre");
        btnSobre.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SobreWindow sobre = new SobreWindow(PrincipalWindow.this);
                sobre.setVisible(true);
            }
        });
        rodapeSidebar.add(btnSobre, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(listaMenu, BorderLayout.CENTER);
        sidebar.add(rodapeSidebar, BorderLayout.SOUTH);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(TemaOficina.FUNDO_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaOficina.BORDA_SUTIL),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        lblTituloTela = new JLabel("Gestão de Clientes");
        lblTituloTela.setFont(TemaOficina.FONTE_TITULO);
        lblTituloTela.setForeground(TemaOficina.TEXTO_PRINCIPAL);

        JPanel ladoDireito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        ladoDireito.setOpaque(false);

        btnAlertaAtraso = new JButton("Monitoramento OS: Em dia");
        btnAlertaAtraso.setFont(TemaOficina.FONTE_NEGRITO);
        btnAlertaAtraso.setBackground(new Color(30, 82, 54));
        btnAlertaAtraso.setForeground(new Color(195, 250, 215));
        btnAlertaAtraso.setFocusPainted(false);
        btnAlertaAtraso.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAlertaAtraso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exibirDetalhesOrdensAtrasadas();
            }
        });

        lblRelogio = new JLabel("--/--/---- --:--:--");
        lblRelogio.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblRelogio.setForeground(TemaOficina.COR_PRIMARIA);
        lblRelogio.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaOficina.BORDA_SUTIL, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        ladoDireito.add(btnAlertaAtraso);
        ladoDireito.add(lblRelogio);

        header.add(lblTituloTela, BorderLayout.CENTER);
        header.add(ladoDireito, BorderLayout.EAST);

        cardLayout = new CardLayout();
        painelConteudo = new JPanel(cardLayout);
        painelConteudo.setBackground(TemaOficina.FUNDO_PRINCIPAL);

        clienteWindow = new ClienteWindow();
        veiculoWindow = new VeiculoWindow();
        mecanicoWindow = new MecanicoWindow();
        servicoPecaWindow = new ServicoPecaWindow();
        ordemServicoWindow = new OrdemServicoWindow();
        pagamentoWindow = new PagamentoWindow();
        relatorioWindow = new RelatorioWindow();
        logWindow = new LogWindow();

        painelConteudo.add(clienteWindow, CARD_CLIENTES);
        painelConteudo.add(veiculoWindow, CARD_VEICULOS);
        painelConteudo.add(mecanicoWindow, CARD_MECANICOS);
        painelConteudo.add(servicoPecaWindow, CARD_SERVICOS_PECAS);
        painelConteudo.add(ordemServicoWindow, CARD_OS);
        painelConteudo.add(pagamentoWindow, CARD_PAGAMENTOS);
        painelConteudo.add(relatorioWindow, CARD_RELATORIOS);
        painelConteudo.add(logWindow, CARD_LOGS);

        JPanel centroDireito = new JPanel(new BorderLayout());
        centroDireito.setBackground(TemaOficina.FUNDO_PRINCIPAL);
        centroDireito.add(header, BorderLayout.NORTH);
        centroDireito.add(painelConteudo, BorderLayout.CENTER);

        raiz.add(sidebar, BorderLayout.WEST);
        raiz.add(centroDireito, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private void adicionarItemMenu(JPanel listaMenu, GridBagConstraints gbc, int linha,
                                   final String cardKey, String rotuloBotao, final String tituloHeader, String tipoIcone) {
        JButton botao = TemaOficina.criarBotaoMenuLateral(rotuloBotao, tipoIcone);
        botao.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selecionarTela(cardKey, tituloHeader);
            }
        });
        botoesMenu.put(cardKey, botao);
        iconesMenu.put(cardKey, tipoIcone);
        gbc.gridy = linha;
        listaMenu.add(botao, gbc);
    }

    private void selecionarTela(String cardKey, String tituloHeader) {
        for (Map.Entry<String, JButton> entry : botoesMenu.entrySet()) {
            String key = entry.getKey();
            boolean ativo = key.equals(cardKey);
            TemaOficina.marcarBotaoMenuAtivo(entry.getValue(), iconesMenu.get(key), ativo);
        }

        lblTituloTela.setText(tituloHeader);
        cardLayout.show(painelConteudo, cardKey);

        if (CARD_CLIENTES.equals(cardKey)) {
            clienteWindow.atualizarDados();
        } else if (CARD_VEICULOS.equals(cardKey)) {
            veiculoWindow.atualizarDados();
        } else if (CARD_MECANICOS.equals(cardKey)) {
            mecanicoWindow.atualizarDados();
        } else if (CARD_SERVICOS_PECAS.equals(cardKey)) {
            servicoPecaWindow.atualizarDados();
        } else if (CARD_OS.equals(cardKey)) {
            ordemServicoWindow.atualizarDados();
        } else if (CARD_PAGAMENTOS.equals(cardKey)) {
            pagamentoWindow.atualizarDados();
        } else if (CARD_RELATORIOS.equals(cardKey)) {
            relatorioWindow.atualizarDados();
        } else if (CARD_LOGS.equals(cardKey)) {
            logWindow.atualizarDados();
        }
    }

    private void iniciarThreads() {
        relogioThread = new RelogioThread(new RelogioListener() {
            @Override
            public void aoAtualizarHorario(final String dataHoraFormatada) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        lblRelogio.setText(dataHoraFormatada);
                    }
                });
            }
        });
        relogioThread.start();

        monitoramentoOSThread = new MonitoramentoOSThread(new MonitoramentoOSListener() {
            @Override
            public void aoAtualizarOrdensAtrasadas(final List<OrdemServicoDTO> ordensAtrasadas) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        atualizarIndicadorAtraso(ordensAtrasadas);
                    }
                });
            }
        }, 5000L);
        monitoramentoOSThread.start();
    }

    private void atualizarIndicadorAtraso(List<OrdemServicoDTO> atrasadas) {
        this.ordensAtrasadasAtuais = atrasadas != null ? atrasadas : new ArrayList<OrdemServicoDTO>();
        int qtd = this.ordensAtrasadasAtuais.size();
        if (qtd == 0) {
            btnAlertaAtraso.setText("Monitoramento OS: Em dia");
            btnAlertaAtraso.setBackground(new Color(30, 82, 54));
            btnAlertaAtraso.setForeground(new Color(195, 250, 215));
        } else {
            btnAlertaAtraso.setText("ALERTA: " + qtd + " OS em atraso (Ver)");
            btnAlertaAtraso.setBackground(TemaOficina.COR_PERIGO);
            btnAlertaAtraso.setForeground(Color.WHITE);
        }
    }

    private void exibirDetalhesOrdensAtrasadas() {
        if (ordensAtrasadasAtuais.isEmpty()) {
            TemaOficina.mostrarSucesso(this, "Nenhuma ordem de serviço em andamento ultrapassou o tempo estimado.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Ordens de Serviço que ultrapassaram o tempo estimado:\n\n");
        for (OrdemServicoDTO os : ordensAtrasadasAtuais) {
            sb.append("• OS #").append(os.getCodigo())
                    .append(" | Placa: ").append(os.getVeiculo().getPlaca())
                    .append(" | Cliente: ").append(os.getCliente().getNomeCompleto())
                    .append(" | Situação: ").append(os.getSituacao().getDescricao())
                    .append(" | Estimado: ").append(os.getTempoEstimadoTotalMinutos()).append(" min")
                    .append(" | Decorrido: ").append(os.getMinutosDecorridos()).append(" min\n");
        }
        TemaOficina.mostrarAviso(this, sb.toString());
    }

    private void encerrarAplicacao() {
        if (relogioThread != null) {
            relogioThread.encerrar();
        }
        if (monitoramentoOSThread != null) {
            monitoramentoOSThread.encerrar();
        }
        sistemaService.encerrarConexaoBancoDados();
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        TemaOficina.aplicarTemaEscuro();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                PrincipalWindow janela = new PrincipalWindow();
                janela.setVisible(true);
            }
        });
    }
}
