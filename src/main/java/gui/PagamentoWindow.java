package gui;

import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.ResultadoOperacaoDTO;
import enums.FormaPagamento;
import enums.SituacaoOS;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import service.OrdemServicoService;
import service.PagamentoService;

public class PagamentoWindow extends JPanel {
    private final PagamentoService pagamentoService;
    private final OrdemServicoService osService;

    private JComboBox<OrdemServicoDTO> cmbOSConcluidas;
    private JLabel lblTotalDevido;
    private JLabel lblTotalPago;
    private JLabel lblSaldoPendente;

    private JTextField txtValorPago;
    private JFormattedTextField txtDataPagamento;
    private JFormattedTextField txtHoraPagamento;
    private JComboBox<FormaPagamento> cmbFormaPagamento;

    private JTable tabelaPagamentos;
    private DefaultTableModel modeloPagamentos;

    public PagamentoWindow() {
        this.pagamentoService = new PagamentoService();
        this.osService = new OrdemServicoService();

        setLayout(new BorderLayout(12, 12));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        inicializarComponentes();
        atualizarDados();
    }

    private void inicializarComponentes() {
        JPanel topo = new JPanel(new BorderLayout(10, 10));
        topo.setOpaque(false);

        JPanel cardsResumo = new JPanel(new GridLayout(1, 3, 12, 0));
        cardsResumo.setOpaque(false);

        lblTotalDevido = new JLabel("R$ 0,00");
        lblTotalDevido.setFont(TemaOficina.FONTE_TITULO);
        lblTotalDevido.setForeground(TemaOficina.TEXTO_PRINCIPAL);

        lblTotalPago = new JLabel("R$ 0,00");
        lblTotalPago.setFont(TemaOficina.FONTE_TITULO);
        lblTotalPago.setForeground(TemaOficina.COR_SUCESSO);

        lblSaldoPendente = new JLabel("R$ 0,00");
        lblSaldoPendente.setFont(TemaOficina.FONTE_TITULO);
        lblSaldoPendente.setForeground(TemaOficina.COR_ALERTA);

        cardsResumo.add(criarMiniCard("Valor Total da OS", lblTotalDevido));
        cardsResumo.add(criarMiniCard("Total Já Pago", lblTotalPago));
        cardsResumo.add(criarMiniCard("Saldo Pendente", lblSaldoPendente));

        JPanel cardForm = TemaOficina.criarCard();
        cardForm.setLayout(new BorderLayout(10, 10));
        cardForm.add(TemaOficina.criarTituloSecao("Registro de Pagamento de Ordem de Serviço Concluída"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cmbOSConcluidas = new JComboBox<OrdemServicoDTO>();
        TemaOficina.estilizarCombo(cmbOSConcluidas);
        cmbOSConcluidas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarResumoDaOSSelecionada();
            }
        });

        txtValorPago = TemaOficina.criarCampoTexto(10);
        txtDataPagamento = TemaOficina.criarCampoData();
        txtHoraPagamento = TemaOficina.criarCampoHora();
        preencherDataHoraAtualPagamento();

        cmbFormaPagamento = new JComboBox<FormaPagamento>(FormaPagamento.values());
        TemaOficina.estilizarCombo(cmbFormaPagamento);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("OS Concluída*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 5; grade.add(cmbOSConcluidas, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Valor Pago (R$)*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25; grade.add(txtValorPago, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Forma*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.30; grade.add(cmbFormaPagamento, gbc);
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Data:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.45; grade.add(TemaOficina.criarParDataHora(txtDataPagamento, txtHoraPagamento), gbc);

        cardForm.add(grade, BorderLayout.CENTER);

        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        barraAcoes.setOpaque(false);
        JButton btnAgora = TemaOficina.criarBotaoSecundario("Horário Atual");
        JButton btnRecarregar = TemaOficina.criarBotaoSecundario("Recarregar OS");
        JButton btnVerTodos = TemaOficina.criarBotaoSecundario("Ver Todos");
        JButton btnRegistrar = TemaOficina.criarBotaoSucesso("Registrar Pagamento");

        btnAgora.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                preencherDataHoraAtualPagamento();
            }
        });
        btnRecarregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarDados();
            }
        });
        btnVerTodos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarTodosPagamentos();
            }
        });
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoRegistrarPagamento();
            }
        });

        barraAcoes.add(btnAgora);
        barraAcoes.add(btnRecarregar);
        barraAcoes.add(btnVerTodos);
        barraAcoes.add(btnRegistrar);
        cardForm.add(barraAcoes, BorderLayout.SOUTH);

        topo.add(cardsResumo, BorderLayout.NORTH);
        topo.add(cardForm, BorderLayout.CENTER);

        JPanel cardLista = TemaOficina.criarCard();
        cardLista.setLayout(new BorderLayout(8, 8));
        cardLista.add(TemaOficina.criarTituloSecao("Histórico de Pagamentos"), BorderLayout.NORTH);

        String[] cols = new String[] {"Cód. Pag.", "Cód. OS", "Cliente", "Placa", "Data/Hora", "Forma Pagamento", "Valor Pago"};
        modeloPagamentos = TemaOficina.criarModeloTabelaSomenteLeitura(cols);
        tabelaPagamentos = TemaOficina.criarTabelaPadrao(modeloPagamentos);

        cardLista.add(TemaOficina.criarScrollPadrao(tabelaPagamentos), BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(cardLista, BorderLayout.CENTER);
    }

    private void preencherDataHoraAtualPagamento() {
        LocalDateTime agora = LocalDateTime.now();
        txtDataPagamento.setText(TemaOficina.formatarData(agora.toLocalDate()));
        txtHoraPagamento.setText(TemaOficina.formatarHora(agora));
    }

    private JPanel criarMiniCard(String titulo, JLabel valorLabel) {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(4, 4));
        card.add(TemaOficina.criarLabelCampo(titulo), BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        return card;
    }

    public void atualizarDados() {
        cmbOSConcluidas.removeAllItems();
        List<OrdemServicoDTO> concluidas = osService.listarPorSituacao(SituacaoOS.CONCLUIDA);
        for (OrdemServicoDTO os : concluidas) {
            cmbOSConcluidas.addItem(os);
        }
        preencherDataHoraAtualPagamento();
        atualizarResumoDaOSSelecionada();
    }

    private void atualizarResumoDaOSSelecionada() {
        OrdemServicoDTO os = (OrdemServicoDTO) cmbOSConcluidas.getSelectedItem();
        if (os == null) {
            lblTotalDevido.setText("R$ 0,00");
            lblTotalPago.setText("R$ 0,00");
            lblSaldoPendente.setText("R$ 0,00");
            carregarTodosPagamentos();
            return;
        }
        BigDecimal devido = os.getValorTotalEstimado() != null ? os.getValorTotalEstimado() : BigDecimal.ZERO;
        BigDecimal pago = pagamentoService.calcularTotalPago(os.getCodigo());
        BigDecimal saldo = pagamentoService.calcularSaldoPendente(os.getCodigo());

        lblTotalDevido.setText(TemaOficina.formatarMoeda(devido));
        lblTotalPago.setText(TemaOficina.formatarMoeda(pago));
        lblSaldoPendente.setText(TemaOficina.formatarMoeda(saldo));
        if (saldo.compareTo(BigDecimal.ZERO) == 0) {
            lblSaldoPendente.setForeground(TemaOficina.COR_SUCESSO);
        } else {
            lblSaldoPendente.setForeground(TemaOficina.COR_ALERTA);
        }

        carregarPagamentosDaOS(os.getCodigo());
    }

    private void acaoRegistrarPagamento() {
        OrdemServicoDTO os = (OrdemServicoDTO) cmbOSConcluidas.getSelectedItem();
        if (os == null) {
            TemaOficina.mostrarAviso(this, "Não há ordem de serviço concluída selecionada.");
            return;
        }
        BigDecimal valor = TemaOficina.converterDecimal(txtValorPago.getText());
        if (valor == null) {
            TemaOficina.mostrarErro(this, "Informe um valor de pagamento numérico válido.");
            return;
        }
        LocalDateTime dataPag = TemaOficina.combinarDataEHora(txtDataPagamento.getText(), txtHoraPagamento.getText());
        if (dataPag == null) {
            TemaOficina.mostrarErro(this, "Data ou horário de pagamento inválidos. Preencha corretamente (dd/MM/yyyy e HH:mm).");
            return;
        }

        PagamentoDTO pagamento = new PagamentoDTO();
        pagamento.setOrdemServico(os);
        pagamento.setValorPago(valor);
        pagamento.setDataPagamento(dataPag);
        pagamento.setFormaPagamento((FormaPagamento) cmbFormaPagamento.getSelectedItem());

        ResultadoOperacaoDTO<PagamentoDTO> res = pagamentoService.registrarPagamento(pagamento);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            txtValorPago.setText("");
            preencherDataHoraAtualPagamento();
            atualizarResumoDaOSSelecionada();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void carregarPagamentosDaOS(int codigoOS) {
        modeloPagamentos.setRowCount(0);
        List<PagamentoDTO> lista = pagamentoService.listarPorOS(codigoOS);
        for (PagamentoDTO p : lista) {
            adicionarLinha(p);
        }
    }

    private void carregarTodosPagamentos() {
        modeloPagamentos.setRowCount(0);
        List<PagamentoDTO> lista = pagamentoService.listarTodos();
        for (PagamentoDTO p : lista) {
            adicionarLinha(p);
        }
    }

    private void adicionarLinha(PagamentoDTO p) {
        modeloPagamentos.addRow(new Object[] {
            p.getCodigo(),
            p.getOrdemServico().getCodigo(),
            p.getOrdemServico().getCliente().getNomeCompleto(),
            p.getOrdemServico().getVeiculo().getPlaca(),
            TemaOficina.formatarDataHora(p.getDataPagamento()),
            p.getFormaPagamento().getDescricao(),
            TemaOficina.formatarMoeda(p.getValorPago())
        });
    }
}
