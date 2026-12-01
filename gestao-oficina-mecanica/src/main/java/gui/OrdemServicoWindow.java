package gui;

import dto.ClienteDTO;
import dto.HistoricoSituacaoOSDTO;
import dto.ItemPecaOSDTO;
import dto.ItemServicoOSDTO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PecaDTO;
import dto.ResultadoOperacaoDTO;
import dto.ServicoDTO;
import dto.VeiculoDTO;
import enums.SituacaoOS;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import service.ClienteService;
import service.MecanicoService;
import service.OrdemServicoService;
import service.PecaService;
import service.ServicoService;
import service.VeiculoService;

public class OrdemServicoWindow extends JPanel {
    private final OrdemServicoService osService;
    private final ClienteService clienteService;
    private final VeiculoService veiculoService;
    private final ServicoService servicoService;
    private final PecaService pecaService;
    private final MecanicoService mecanicoService;

    private JTabbedPane abasOS;

    private JComboBox<ClienteDTO> cmbClienteAbertura;
    private JComboBox<VeiculoDTO> cmbVeiculoAbertura;
    private JFormattedTextField txtDataEntrada;
    private JFormattedTextField txtHoraEntrada;
    private JTextField txtKmEntrada;
    private JTextArea txtProblema;
    private JTextField txtDiagnostico;
    private JTextField txtObservacoes;
    private JComboBox<String> cmbFiltroSituacao;
    private JTable tabelaOS;
    private DefaultTableModel modeloOS;

    private int codigoOSAtual = -1;
    private JLabel lblResumoCodigo;
    private JLabel lblResumoClienteVeiculo;
    private JLabel lblResumoSituacao;
    private JLabel lblResumoTempo;
    private JLabel lblResumoValor;

    private JComboBox<ServicoDTO> cmbServicoAdd;
    private JTable tabelaItensServico;
    private DefaultTableModel modeloItensServico;

    private JComboBox<PecaDTO> cmbPecaAdd;
    private JTextField txtQtdPecaAdd;
    private JTable tabelaItensPeca;
    private DefaultTableModel modeloItensPeca;

    private JComboBox<MecanicoDTO> cmbMecanicoAdd;
    private JTable tabelaMecanicosOS;
    private DefaultTableModel modeloMecanicosOS;

    private JComboBox<SituacaoOS> cmbNovaSituacao;
    private JTextField txtObsSituacao;
    private JTable tabelaHistorico;
    private DefaultTableModel modeloHistorico;

    public OrdemServicoWindow() {
        this.osService = new OrdemServicoService();
        this.clienteService = new ClienteService();
        this.veiculoService = new VeiculoService();
        this.servicoService = new ServicoService();
        this.pecaService = new PecaService();
        this.mecanicoService = new MecanicoService();

        setLayout(new BorderLayout(10, 10));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        abasOS = new JTabbedPane();
        abasOS.setFont(TemaOficina.FONTE_NEGRITO);
        abasOS.addTab("1. Abrir e Listar Ordens de Serviço", criarAbaAberturaELista());
        abasOS.addTab("2. Gerenciar OS (Itens, Situação e Cancelamento)", criarAbaDetalhesOS());

        add(abasOS, BorderLayout.CENTER);
        atualizarDados();
    }

    private JPanel criarAbaAberturaELista() {
        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBackground(TemaOficina.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JPanel cardAbertura = TemaOficina.criarCard();
        cardAbertura.setLayout(new BorderLayout(8, 8));
        cardAbertura.add(TemaOficina.criarTituloSecao("Abertura de Nova Ordem de Serviço"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cmbClienteAbertura = new JComboBox<ClienteDTO>();
        TemaOficina.estilizarCombo(cmbClienteAbertura);
        cmbVeiculoAbertura = new JComboBox<VeiculoDTO>();
        TemaOficina.estilizarCombo(cmbVeiculoAbertura);

        cmbClienteAbertura.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarVeiculosDoClienteSelecionado();
            }
        });

        txtDataEntrada = TemaOficina.criarCampoData();
        txtHoraEntrada = TemaOficina.criarCampoHora();
        preencherDataHoraAtualEntrada();

        txtKmEntrada = TemaOficina.criarCampoTexto(10);
        txtDiagnostico = TemaOficina.criarCampoTexto(22);
        txtObservacoes = TemaOficina.criarCampoTexto(22);
        txtProblema = TemaOficina.criarAreaTexto(2, 30);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Cliente*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5; grade.add(cmbClienteAbertura, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Veículo*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; grade.add(cmbVeiculoAbertura, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Data Entrada*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5; grade.add(TemaOficina.criarParDataHora(txtDataEntrada, txtHoraEntrada), gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Quilometragem*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; grade.add(txtKmEntrada, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Problemas Relatados*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 3;
        grade.add(TemaOficina.criarScrollPadrao(txtProblema), gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 3;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Diagnóstico Inicial:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5; grade.add(txtDiagnostico, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Observações:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; grade.add(txtObservacoes, gbc);

        cardAbertura.add(grade, BorderLayout.CENTER);

        JPanel acoesAbertura = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        acoesAbertura.setOpaque(false);
        JButton btnAgora = TemaOficina.criarBotaoSecundario("Horário Atual");
        JButton btnAbrirOS = TemaOficina.criarBotaoSucesso("Abrir Ordem de Serviço");

        btnAgora.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                preencherDataHoraAtualEntrada();
            }
        });
        btnAbrirOS.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAbrirOS();
            }
        });

        acoesAbertura.add(btnAgora);
        acoesAbertura.add(btnAbrirOS);
        cardAbertura.add(acoesAbertura, BorderLayout.SOUTH);

        JPanel cardLista = TemaOficina.criarCard();
        cardLista.setLayout(new BorderLayout(8, 8));

        JPanel topoLista = new JPanel(new GridBagLayout());
        topoLista.setOpaque(false);
        GridBagConstraints lGbc = new GridBagConstraints();
        lGbc.insets = new Insets(2, 4, 2, 4);
        lGbc.anchor = GridBagConstraints.WEST;

        cmbFiltroSituacao = new JComboBox<String>(new String[] {
            "TODAS", "ABERTA", "EM_EXECUCAO", "AGUARDANDO_PECAS", "CONCLUIDA", "CANCELADA"
        });
        TemaOficina.estilizarCombo(cmbFiltroSituacao);
        JButton btnFiltrar = TemaOficina.criarBotaoSecundario("Filtrar");
        JButton btnGerenciar = TemaOficina.criarBotaoPrimario("Gerenciar OS Selecionada");

        btnFiltrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarTabelaOS();
            }
        });
        btnGerenciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirOSSelecionadaParaGerenciamento();
            }
        });

        lGbc.gridy = 0;
        lGbc.gridx = 0; lGbc.weightx = 1.0; lGbc.fill = GridBagConstraints.HORIZONTAL;
        topoLista.add(TemaOficina.criarTituloSecao("Ordens de Serviço Cadastradas"), lGbc);

        lGbc.gridx = 1; lGbc.weightx = 0; lGbc.fill = GridBagConstraints.NONE;
        topoLista.add(TemaOficina.criarLabelCampo("Situação:"), lGbc);
        lGbc.gridx = 2; lGbc.weightx = 0; lGbc.fill = GridBagConstraints.HORIZONTAL;
        topoLista.add(cmbFiltroSituacao, lGbc);
        lGbc.gridx = 3; lGbc.weightx = 0; lGbc.fill = GridBagConstraints.NONE;
        topoLista.add(btnFiltrar, lGbc);
        lGbc.gridx = 4; lGbc.weightx = 0;
        topoLista.add(btnGerenciar, lGbc);

        String[] cols = new String[] {
            "Cód. OS", "Entrada", "Cliente", "Veículo", "Placa", "Situação", "Tempo Est. (min)", "Valor Total"
        };
        modeloOS = TemaOficina.criarModeloTabelaSomenteLeitura(cols);
        tabelaOS = TemaOficina.criarTabelaPadrao(modeloOS);
        tabelaOS.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirOSSelecionadaParaGerenciamento();
                }
            }
        });

        cardLista.add(topoLista, BorderLayout.NORTH);
        cardLista.add(TemaOficina.criarScrollPadrao(tabelaOS), BorderLayout.CENTER);

        painel.add(cardAbertura, BorderLayout.NORTH);
        painel.add(cardLista, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaDetalhesOS() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBackground(TemaOficina.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JPanel cardResumo = TemaOficina.criarCard();
        cardResumo.setLayout(new GridBagLayout());
        GridBagConstraints rgbc = new GridBagConstraints();
        rgbc.insets = new Insets(3, 6, 3, 6);
        rgbc.fill = GridBagConstraints.HORIZONTAL;
        rgbc.anchor = GridBagConstraints.WEST;

        lblResumoCodigo = new JLabel("Nenhuma OS selecionada");
        lblResumoCodigo.setFont(TemaOficina.FONTE_TITULO);
        lblResumoCodigo.setForeground(TemaOficina.COR_PRIMARIA);

        lblResumoClienteVeiculo = TemaOficina.criarLabelCampo("Cliente / Veículo: -");
        lblResumoSituacao = new JLabel("Situação: -");
        lblResumoSituacao.setFont(TemaOficina.FONTE_SUBTITULO);
        lblResumoSituacao.setForeground(TemaOficina.COR_ALERTA);

        lblResumoTempo = TemaOficina.criarLabelCampo("Tempo estimado total: 0 min");
        lblResumoValor = new JLabel("Total Estimado: R$ 0,00");
        lblResumoValor.setFont(TemaOficina.FONTE_SUBTITULO);
        lblResumoValor.setForeground(TemaOficina.COR_SUCESSO);

        JPanel botoesTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        botoesTopo.setOpaque(false);
        JButton btnCancelarOS = TemaOficina.criarBotaoPerigo("Cancelar OS");
        btnCancelarOS.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoCancelarOS();
            }
        });
        botoesTopo.add(btnCancelarOS);

        rgbc.gridy = 0;
        rgbc.gridx = 0; rgbc.weightx = 0.45; cardResumo.add(lblResumoCodigo, rgbc);
        rgbc.gridx = 1; rgbc.weightx = 0.35; cardResumo.add(lblResumoSituacao, rgbc);
        rgbc.gridx = 2; rgbc.weightx = 0.20; cardResumo.add(botoesTopo, rgbc);

        rgbc.gridy = 1;
        rgbc.gridx = 0; rgbc.gridwidth = 2; rgbc.weightx = 0.80; cardResumo.add(lblResumoClienteVeiculo, rgbc);
        rgbc.gridwidth = 1;
        rgbc.gridx = 2; rgbc.weightx = 0.20; cardResumo.add(lblResumoValor, rgbc);

        rgbc.gridy = 2;
        rgbc.gridx = 0; rgbc.gridwidth = 3; rgbc.weightx = 1.0; cardResumo.add(lblResumoTempo, rgbc);

        JTabbedPane subAbas = new JTabbedPane();
        subAbas.setFont(TemaOficina.FONTE_NEGRITO);
        subAbas.addTab("Serviços da OS", criarSubAbaServicosOS());
        subAbas.addTab("Peças da OS", criarSubAbaPecasOS());
        subAbas.addTab("Mecânicos Atribuídos", criarSubAbaMecanicosOS());
        subAbas.addTab("Andamento e Histórico de Situação", criarSubAbaSituacaoOS());

        painel.add(cardResumo, BorderLayout.NORTH);
        painel.add(subAbas, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarSubAbaServicosOS() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(8, 8));

        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        cmbServicoAdd = new JComboBox<ServicoDTO>();
        TemaOficina.estilizarCombo(cmbServicoAdd);
        JButton btnAdd = TemaOficina.criarBotaoSucesso("Adicionar Serviço à OS");
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAdicionarServico();
            }
        });

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(TemaOficina.criarLabelCampo("Serviço Ativo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        barra.add(cmbServicoAdd, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(btnAdd, gbc);

        modeloItensServico = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Cód. Item", "Serviço", "Valor Cobrado", "Tempo Est. (min)"});
        tabelaItensServico = TemaOficina.criarTabelaPadrao(modeloItensServico);

        card.add(barra, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabelaItensServico), BorderLayout.CENTER);
        return card;
    }

    private JPanel criarSubAbaPecasOS() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(8, 8));

        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        cmbPecaAdd = new JComboBox<PecaDTO>();
        TemaOficina.estilizarCombo(cmbPecaAdd);
        txtQtdPecaAdd = TemaOficina.criarCampoTexto(5);
        txtQtdPecaAdd.setPreferredSize(new Dimension(65, 32));
        txtQtdPecaAdd.setMinimumSize(new Dimension(55, 32));
        txtQtdPecaAdd.setText("1");
        JButton btnAdd = TemaOficina.criarBotaoSucesso("Adicionar e Reservar Peça");
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAdicionarPeca();
            }
        });

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(TemaOficina.criarLabelCampo("Peça:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        barra.add(cmbPecaAdd, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(TemaOficina.criarLabelCampo("Qtd:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(txtQtdPecaAdd, gbc);
        gbc.gridx = 4; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(btnAdd, gbc);

        modeloItensPeca = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Cód. Item", "Peça", "Quantidade", "Preço Unitário", "Subtotal"});
        tabelaItensPeca = TemaOficina.criarTabelaPadrao(modeloItensPeca);

        card.add(barra, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabelaItensPeca), BorderLayout.CENTER);
        return card;
    }

    private JPanel criarSubAbaMecanicosOS() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(8, 8));

        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        cmbMecanicoAdd = new JComboBox<MecanicoDTO>();
        TemaOficina.estilizarCombo(cmbMecanicoAdd);
        JButton btnAdd = TemaOficina.criarBotaoSucesso("Atribuir Mecânico");
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAtribuirMecanico();
            }
        });

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(TemaOficina.criarLabelCampo("Mecânico Ativo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        barra.add(cmbMecanicoAdd, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(btnAdd, gbc);

        modeloMecanicosOS = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Código", "Nome Completo", "Especialidade", "Telefone", "Situação"});
        tabelaMecanicosOS = TemaOficina.criarTabelaPadrao(modeloMecanicosOS);

        card.add(barra, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabelaMecanicosOS), BorderLayout.CENTER);
        return card;
    }

    private JPanel criarSubAbaSituacaoOS() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(8, 8));

        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        cmbNovaSituacao = new JComboBox<SituacaoOS>(new SituacaoOS[] {
            SituacaoOS.ABERTA, SituacaoOS.EM_EXECUCAO, SituacaoOS.AGUARDANDO_PECAS, SituacaoOS.CONCLUIDA
        });
        TemaOficina.estilizarCombo(cmbNovaSituacao);
        txtObsSituacao = TemaOficina.criarCampoTexto(18);
        JButton btnAtualizarSit = TemaOficina.criarBotaoPrimario("Atualizar Situação");
        btnAtualizarSit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAtualizarSituacao();
            }
        });

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(TemaOficina.criarLabelCampo("Nova Situação:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.20; gbc.fill = GridBagConstraints.HORIZONTAL;
        barra.add(cmbNovaSituacao, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(TemaOficina.criarLabelCampo("Observação:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.80; gbc.fill = GridBagConstraints.HORIZONTAL;
        barra.add(txtObsSituacao, gbc);
        gbc.gridx = 4; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        barra.add(btnAtualizarSit, gbc);

        modeloHistorico = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Data / Hora", "Situação Anterior", "Nova Situação", "Observação"});
        tabelaHistorico = TemaOficina.criarTabelaPadrao(modeloHistorico);

        card.add(barra, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabelaHistorico), BorderLayout.CENTER);
        return card;
    }

    private void preencherDataHoraAtualEntrada() {
        LocalDateTime agora = LocalDateTime.now();
        txtDataEntrada.setText(TemaOficina.formatarData(agora.toLocalDate()));
        txtHoraEntrada.setText(TemaOficina.formatarHora(agora));
    }

    public void atualizarDados() {
        carregarCombosBase();
        carregarTabelaOS();
        if (codigoOSAtual > 0) {
            carregarDetalhesOS(codigoOSAtual);
        }
    }

    private void carregarCombosBase() {
        cmbClienteAbertura.removeAllItems();
        List<ClienteDTO> clientes = clienteService.listarTodos();
        for (ClienteDTO c : clientes) {
            cmbClienteAbertura.addItem(c);
        }
        carregarVeiculosDoClienteSelecionado();
        carregarCombosItensOS();
    }

    private void carregarCombosItensOS() {
        cmbServicoAdd.removeAllItems();
        for (ServicoDTO s : servicoService.listarAtivos()) {
            cmbServicoAdd.addItem(s);
        }

        cmbPecaAdd.removeAllItems();
        for (PecaDTO p : pecaService.listarTodos()) {
            cmbPecaAdd.addItem(p);
        }

        cmbMecanicoAdd.removeAllItems();
        for (MecanicoDTO m : mecanicoService.listarAtivos()) {
            cmbMecanicoAdd.addItem(m);
        }
    }

    private void carregarVeiculosDoClienteSelecionado() {
        cmbVeiculoAbertura.removeAllItems();
        ClienteDTO cliente = (ClienteDTO) cmbClienteAbertura.getSelectedItem();
        if (cliente == null) {
            return;
        }
        ResultadoOperacaoDTO<List<VeiculoDTO>> res = veiculoService.listarPorCliente(cliente.getCodigo());
        if (res.isSucesso() && res.getDados() != null) {
            for (VeiculoDTO v : res.getDados()) {
                cmbVeiculoAbertura.addItem(v);
            }
        }
    }

    private void acaoAbrirOS() {
        ClienteDTO cliente = (ClienteDTO) cmbClienteAbertura.getSelectedItem();
        VeiculoDTO veiculo = (VeiculoDTO) cmbVeiculoAbertura.getSelectedItem();
        if (cliente == null || veiculo == null) {
            TemaOficina.mostrarErro(this, "Selecione um cliente e um de seus veículos cadastrados.");
            return;
        }
        LocalDateTime dataEntrada = TemaOficina.combinarDataEHora(txtDataEntrada.getText(), txtHoraEntrada.getText());
        if (dataEntrada == null) {
            TemaOficina.mostrarErro(this, "Data ou horário de entrada inválidos. Preencha corretamente (dd/MM/yyyy e HH:mm).");
            return;
        }
        Integer km = TemaOficina.converterInteiro(txtKmEntrada.getText());
        if (km == null) {
            TemaOficina.mostrarErro(this, "Informe uma quilometragem numérica válida.");
            return;
        }

        OrdemServicoDTO os = new OrdemServicoDTO();
        os.setCliente(cliente);
        os.setVeiculo(veiculo);
        os.setDataEntrada(dataEntrada);
        os.setQuilometragemVeiculo(km.intValue());
        os.setDescricaoProblema(txtProblema.getText().trim());
        os.setDiagnosticoInicial(txtDiagnostico.getText().trim());
        os.setObservacoes(txtObservacoes.getText().trim());

        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.abrirOrdemServico(os);
        if (res.isSucesso() && res.getDados() != null) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            txtKmEntrada.setText("");
            txtProblema.setText("");
            txtDiagnostico.setText("");
            txtObservacoes.setText("");
            preencherDataHoraAtualEntrada();
            carregarTabelaOS();
            carregarDetalhesOS(res.getDados().getCodigo());
            abasOS.setSelectedIndex(1);
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void carregarTabelaOS() {
        modeloOS.setRowCount(0);
        String filtro = (String) cmbFiltroSituacao.getSelectedItem();
        List<OrdemServicoDTO> ordens;
        if (filtro == null || "TODAS".equals(filtro)) {
            ordens = osService.listarTodas();
        } else {
            ordens = osService.listarPorSituacao(SituacaoOS.valueOf(filtro));
        }

        for (OrdemServicoDTO os : ordens) {
            modeloOS.addRow(new Object[] {
                os.getCodigo(),
                TemaOficina.formatarDataHora(os.getDataEntrada()),
                os.getCliente().getNomeCompleto(),
                (os.getVeiculo().getMarca() + " " + os.getVeiculo().getModelo()),
                os.getVeiculo().getPlaca(),
                os.getSituacao().getDescricao(),
                os.getTempoEstimadoTotalMinutos(),
                TemaOficina.formatarMoeda(os.getValorTotalEstimado())
            });
        }
    }

    private void abrirOSSelecionadaParaGerenciamento() {
        int linha = tabelaOS.getSelectedRow();
        if (linha < 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma ordem de serviço na tabela.");
            return;
        }
        int codOS = Integer.parseInt(String.valueOf(modeloOS.getValueAt(linha, 0)));
        carregarDetalhesOS(codOS);
        abasOS.setSelectedIndex(1);
    }

    private void carregarDetalhesOS(int codigoOS) {
        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.buscarPorCodigo(codigoOS);
        if (!res.isSucesso() || res.getDados() == null) {
            return;
        }
        OrdemServicoDTO os = res.getDados();
        this.codigoOSAtual = os.getCodigo();
        carregarCombosItensOS();

        lblResumoCodigo.setText("Ordem de Serviço #" + os.getCodigo());
        lblResumoClienteVeiculo.setText("Cliente: " + os.getCliente().getNomeCompleto() + "  |  Veículo: "
                + (os.getVeiculo().getMarca() + " " + os.getVeiculo().getModelo()) + " (" + os.getVeiculo().getPlaca() + ")");
        lblResumoSituacao.setText("Situação: " + os.getSituacao().getDescricao());
        if (os.getSituacao() == SituacaoOS.CONCLUIDA) {
            lblResumoSituacao.setForeground(TemaOficina.COR_SUCESSO);
        } else if (os.getSituacao() == SituacaoOS.CANCELADA) {
            lblResumoSituacao.setForeground(TemaOficina.COR_PERIGO);
        } else {
            lblResumoSituacao.setForeground(TemaOficina.COR_ALERTA);
        }

        lblResumoTempo.setText("Tempo estimado total: " + os.getTempoEstimadoTotalMinutos() + " min");
        lblResumoValor.setText("Total Estimado: " + TemaOficina.formatarMoeda(os.getValorTotalEstimado()));

        modeloItensServico.setRowCount(0);
        for (ItemServicoOSDTO item : os.getServicos()) {
            modeloItensServico.addRow(new Object[] {
                item.getCodigo(),
                item.getServico().getNome(),
                TemaOficina.formatarMoeda(item.getValorCobrado()),
                item.getTempoEstimadoMinutos()
            });
        }

        modeloItensPeca.setRowCount(0);
        for (ItemPecaOSDTO item : os.getPecas()) {
            modeloItensPeca.addRow(new Object[] {
                item.getCodigo(),
                item.getPeca().getNome(),
                item.getQuantidade(),
                TemaOficina.formatarMoeda(item.getPrecoUnitarioCobrado()),
                TemaOficina.formatarMoeda(item.getSubtotal())
            });
        }

        modeloMecanicosOS.setRowCount(0);
        for (MecanicoDTO m : os.getMecanicos()) {
            modeloMecanicosOS.addRow(new Object[] {
                m.getCodigo(),
                m.getNomeCompleto(),
                m.getEspecialidade(),
                m.getTelefone(),
                m.getSituacao().name()
            });
        }

        modeloHistorico.setRowCount(0);
        for (HistoricoSituacaoOSDTO h : os.getHistoricoSituacoes()) {
            String ant = h.getSituacaoAnterior() != null ? h.getSituacaoAnterior().getDescricao() : "-";
            modeloHistorico.addRow(new Object[] {
                TemaOficina.formatarDataHora(h.getDataHoraAlteracao()),
                ant,
                h.getSituacaoNova().getDescricao(),
                h.getObservacao() != null ? h.getObservacao() : ""
            });
        }
    }

    private void acaoAdicionarServico() {
        if (codigoOSAtual <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma OS primeiro na aba 1.");
            return;
        }
        ServicoDTO servico = (ServicoDTO) cmbServicoAdd.getSelectedItem();
        if (servico == null) {
            TemaOficina.mostrarAviso(this, "Nenhum serviço ativo disponível.");
            return;
        }
        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.adicionarServico(codigoOSAtual, servico.getCodigo());
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            carregarDetalhesOS(codigoOSAtual);
            carregarTabelaOS();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoAdicionarPeca() {
        if (codigoOSAtual <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma OS primeiro na aba 1.");
            return;
        }
        PecaDTO peca = (PecaDTO) cmbPecaAdd.getSelectedItem();
        if (peca == null) {
            TemaOficina.mostrarAviso(this, "Nenhuma peça cadastrada.");
            return;
        }
        Integer qtd = TemaOficina.converterInteiro(txtQtdPecaAdd.getText());
        if (qtd == null || qtd.intValue() <= 0) {
            TemaOficina.mostrarErro(this, "Informe uma quantidade numérica maior que zero.");
            return;
        }
        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.adicionarPeca(codigoOSAtual, peca.getCodigo(), qtd.intValue());
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            txtQtdPecaAdd.setText("1");
            carregarDetalhesOS(codigoOSAtual);
            carregarTabelaOS();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoAtribuirMecanico() {
        if (codigoOSAtual <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma OS primeiro na aba 1.");
            return;
        }
        MecanicoDTO mecanico = (MecanicoDTO) cmbMecanicoAdd.getSelectedItem();
        if (mecanico == null) {
            TemaOficina.mostrarAviso(this, "Nenhum mecânico ativo disponível.");
            return;
        }
        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.atribuirMecanico(codigoOSAtual, mecanico.getCodigo());
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            carregarDetalhesOS(codigoOSAtual);
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoAtualizarSituacao() {
        if (codigoOSAtual <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma OS primeiro na aba 1.");
            return;
        }
        SituacaoOS nova = (SituacaoOS) cmbNovaSituacao.getSelectedItem();
        String obs = txtObsSituacao.getText().trim();
        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.atualizarSituacao(codigoOSAtual, nova, obs);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            txtObsSituacao.setText("");
            carregarDetalhesOS(codigoOSAtual);
            carregarTabelaOS();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoCancelarOS() {
        if (codigoOSAtual <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma OS primeiro na aba 1.");
            return;
        }
        boolean confirmado = TemaOficina.confirmar(
                this,
                "Deseja realmente cancelar a Ordem de Serviço #" + codigoOSAtual
                        + "? As peças reservadas para ela serão liberadas.",
                "Confirmar Cancelamento"
        );
        if (!confirmado) {
            return;
        }
        String motivo = JOptionPane.showInputDialog(this, "Informe o motivo do cancelamento:", "Motivo do Cancelamento", JOptionPane.QUESTION_MESSAGE);
        if (motivo == null) {
            return;
        }
        ResultadoOperacaoDTO<OrdemServicoDTO> res = osService.cancelarOrdemServico(codigoOSAtual, motivo);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            carregarDetalhesOS(codigoOSAtual);
            carregarTabelaOS();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }
}
