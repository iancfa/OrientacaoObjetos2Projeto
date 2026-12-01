package gui;

import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import dto.RelatorioRankingDTO;
import dto.ResultadoOperacaoDTO;
import enums.SituacaoOS;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import service.RelatorioService;

public class RelatorioWindow extends JPanel {
    private final RelatorioService relatorioService;

    private JFormattedTextField txtOsDataIni;
    private JFormattedTextField txtOsDataFim;
    private JComboBox<String> cmbOsSituacao;
    private DefaultTableModel modeloRelOS;
    private List<OrdemServicoDTO> cacheRelOS;

    private JFormattedTextField txtFatDataIni;
    private JFormattedTextField txtFatDataFim;
    private JLabel lblTotalFaturamento;
    private DefaultTableModel modeloRelFat;
    private List<PagamentoDTO> cacheRelFat;

    private DefaultTableModel modeloRankServ;
    private List<RelatorioRankingDTO> cacheRankServ;

    private DefaultTableModel modeloRankPeca;
    private List<RelatorioRankingDTO> cacheRankPeca;

    public RelatorioWindow() {
        this.relatorioService = new RelatorioService();
        this.cacheRelOS = new ArrayList<OrdemServicoDTO>();
        this.cacheRelFat = new ArrayList<PagamentoDTO>();
        this.cacheRankServ = new ArrayList<RelatorioRankingDTO>();
        this.cacheRankPeca = new ArrayList<RelatorioRankingDTO>();

        setLayout(new BorderLayout(10, 10));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(TemaOficina.FONTE_NEGRITO);
        abas.addTab("Ordens de Serviço", criarAbaRelatorioOS());
        abas.addTab("Faturamento", criarAbaFaturamento());
        abas.addTab("Serviços Mais Realizados", criarAbaRankingServicos());
        abas.addTab("Peças Mais Utilizadas", criarAbaRankingPecas());

        add(abas, BorderLayout.CENTER);
        atualizarDados();
    }

    private JPanel criarAbaRelatorioOS() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(10, 10));

        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        txtOsDataIni = TemaOficina.criarCampoData();
        txtOsDataFim = TemaOficina.criarCampoData();
        txtOsDataIni.setText(TemaOficina.formatarData(LocalDate.now().minusDays(30)));
        txtOsDataFim.setText(TemaOficina.formatarData(LocalDate.now()));

        cmbOsSituacao = new JComboBox<String>(new String[] {
            "TODAS", "ABERTA", "EM_EXECUCAO", "AGUARDANDO_PECAS", "CONCLUIDA", "CANCELADA"
        });
        TemaOficina.estilizarCombo(cmbOsSituacao);

        JButton btnGerar = TemaOficina.criarBotaoPrimario("Gerar Relatório");
        JButton btnExportar = TemaOficina.criarBotaoSucesso("Exportar XLS");

        btnGerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoGerarRelatorioOS();
            }
        });
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExportarRelatorioOS();
            }
        });

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(TemaOficina.criarLabelCampo("De:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25; gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(txtOsDataIni, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(TemaOficina.criarLabelCampo("Até:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25; gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(txtOsDataFim, gbc);
        gbc.gridx = 4; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(TemaOficina.criarLabelCampo("Situação:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.50; gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(cmbOsSituacao, gbc);
        gbc.gridx = 6; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(btnGerar, gbc);
        gbc.gridx = 7; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(btnExportar, gbc);

        modeloRelOS = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Cód. OS", "Data Entrada", "Cliente", "Veículo", "Placa", "Situação", "Valor Total"});
        JTable tabela = TemaOficina.criarTabelaPadrao(modeloRelOS);

        card.add(filtros, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabela), BorderLayout.CENTER);
        return card;
    }

    private JPanel criarAbaFaturamento() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(10, 10));

        JPanel topo = new JPanel(new BorderLayout(8, 6));
        topo.setOpaque(false);

        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        txtFatDataIni = TemaOficina.criarCampoData();
        txtFatDataFim = TemaOficina.criarCampoData();
        txtFatDataIni.setText(TemaOficina.formatarData(LocalDate.now().minusDays(30)));
        txtFatDataFim.setText(TemaOficina.formatarData(LocalDate.now()));

        JButton btnGerar = TemaOficina.criarBotaoPrimario("Gerar Faturamento");
        JButton btnExportar = TemaOficina.criarBotaoSucesso("Exportar XLS");

        btnGerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoGerarFaturamento();
            }
        });
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExportarFaturamento();
            }
        });

        gbc.gridx = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(TemaOficina.criarLabelCampo("De:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25; gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(txtFatDataIni, gbc);
        gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(TemaOficina.criarLabelCampo("Até:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25; gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(txtFatDataFim, gbc);

        JPanel espacador = new JPanel();
        espacador.setOpaque(false);
        gbc.gridx = 4; gbc.weightx = 0.50; gbc.fill = GridBagConstraints.HORIZONTAL;
        filtros.add(espacador, gbc);

        gbc.gridx = 5; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(btnGerar, gbc);
        gbc.gridx = 6; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        filtros.add(btnExportar, gbc);

        lblTotalFaturamento = new JLabel("Faturamento no Período: R$ 0,00");
        lblTotalFaturamento.setFont(TemaOficina.FONTE_TITULO);
        lblTotalFaturamento.setForeground(TemaOficina.COR_SUCESSO);

        JPanel painelTotal = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        painelTotal.setOpaque(false);
        painelTotal.add(lblTotalFaturamento);

        topo.add(filtros, BorderLayout.NORTH);
        topo.add(painelTotal, BorderLayout.SOUTH);

        modeloRelFat = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Cód. Pag.", "Cód. OS", "Data Pagamento", "Cliente", "Placa", "Forma", "Valor Pago"});
        JTable tabela = TemaOficina.criarTabelaPadrao(modeloRelFat);

        card.add(topo, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabela), BorderLayout.CENTER);
        return card;
    }

    private JPanel criarAbaRankingServicos() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(10, 10));

        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setOpaque(false);
        barra.add(TemaOficina.criarTituloSecao("Ranking de Serviços Mais Realizados"), BorderLayout.WEST);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        JButton btnAtualizar = TemaOficina.criarBotaoPrimario("Atualizar Ranking");
        JButton btnExportar = TemaOficina.criarBotaoSucesso("Exportar XLS");

        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarRankingServicos();
            }
        });
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExportarRankingServicos();
            }
        });

        botoes.add(btnAtualizar);
        botoes.add(btnExportar);
        barra.add(botoes, BorderLayout.EAST);

        modeloRankServ = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Código", "Serviço", "Vezes Realizado", "Valor Total Gerado"});
        JTable tabela = TemaOficina.criarTabelaPadrao(modeloRankServ);

        card.add(barra, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabela), BorderLayout.CENTER);
        return card;
    }

    private JPanel criarAbaRankingPecas() {
        JPanel card = TemaOficina.criarCard();
        card.setLayout(new BorderLayout(10, 10));

        JPanel barra = new JPanel(new BorderLayout(8, 0));
        barra.setOpaque(false);
        barra.add(TemaOficina.criarTituloSecao("Ranking de Peças Mais Utilizadas"), BorderLayout.WEST);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        JButton btnAtualizar = TemaOficina.criarBotaoPrimario("Atualizar Ranking");
        JButton btnExportar = TemaOficina.criarBotaoSucesso("Exportar XLS");

        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarRankingPecas();
            }
        });
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExportarRankingPecas();
            }
        });

        botoes.add(btnAtualizar);
        botoes.add(btnExportar);
        barra.add(botoes, BorderLayout.EAST);

        modeloRankPeca = TemaOficina.criarModeloTabelaSomenteLeitura(
                new String[] {"Código", "Peça", "Quantidade Utilizada", "Valor Total Gerado"});
        JTable tabela = TemaOficina.criarTabelaPadrao(modeloRankPeca);

        card.add(barra, BorderLayout.NORTH);
        card.add(TemaOficina.criarScrollPadrao(tabela), BorderLayout.CENTER);
        return card;
    }

    public void atualizarDados() {
        acaoGerarRelatorioOS();
        acaoGerarFaturamento();
        carregarRankingServicos();
        carregarRankingPecas();
    }

    private File escolherArquivoSalvar(String nomePadrao) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Salvar Relatório em Excel (.xls)");
        chooser.setFileFilter(new FileNameExtensionFilter("Planilha Excel (*.xls)", "xls"));
        chooser.setSelectedFile(new File(nomePadrao));

        int opcao = chooser.showSaveDialog(this);
        if (opcao == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;
    }

    private void acaoGerarRelatorioOS() {
        LocalDate ini = TemaOficina.converterData(txtOsDataIni.getText());
        LocalDate fim = TemaOficina.converterData(txtOsDataFim.getText());
        if (ini == null || fim == null) {
            TemaOficina.mostrarErro(this, "Informe datas válidas no formato dd/MM/yyyy.");
            return;
        }
        String sitStr = (String) cmbOsSituacao.getSelectedItem();
        SituacaoOS situacao = (sitStr == null || "TODAS".equals(sitStr)) ? null : SituacaoOS.valueOf(sitStr);

        ResultadoOperacaoDTO<List<OrdemServicoDTO>> res = relatorioService.gerarRelatorioOrdensServico(ini, fim, situacao);
        if (!res.isSucesso()) {
            TemaOficina.mostrarErro(this, res.getMensagem());
            return;
        }
        cacheRelOS = res.getDados();
        modeloRelOS.setRowCount(0);
        for (OrdemServicoDTO os : cacheRelOS) {
            modeloRelOS.addRow(new Object[] {
                os.getCodigo(),
                TemaOficina.formatarDataHora(os.getDataEntrada()),
                os.getCliente().getNomeCompleto(),
                (os.getVeiculo().getMarca() + " " + os.getVeiculo().getModelo()),
                os.getVeiculo().getPlaca(),
                os.getSituacao().getDescricao(),
                TemaOficina.formatarMoeda(os.getValorTotalEstimado())
            });
        }
    }

    private void acaoExportarRelatorioOS() {
        if (cacheRelOS.isEmpty()) {
            TemaOficina.mostrarAviso(this, "Não há dados no relatório de OS para exportar.");
            return;
        }
        File destino = escolherArquivoSalvar("relatorio_ordens_servico.xls");
        if (destino == null) {
            return;
        }
        ResultadoOperacaoDTO<File> res = relatorioService.exportarOrdensServicoXls(destino, cacheRelOS);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoGerarFaturamento() {
        LocalDate ini = TemaOficina.converterData(txtFatDataIni.getText());
        LocalDate fim = TemaOficina.converterData(txtFatDataFim.getText());
        if (ini == null || fim == null) {
            TemaOficina.mostrarErro(this, "Informe datas válidas no formato dd/MM/yyyy.");
            return;
        }
        ResultadoOperacaoDTO<List<PagamentoDTO>> res = relatorioService.gerarRelatorioFaturamento(ini, fim);
        if (!res.isSucesso()) {
            TemaOficina.mostrarErro(this, res.getMensagem());
            return;
        }
        cacheRelFat = res.getDados();
        modeloRelFat.setRowCount(0);
        for (PagamentoDTO p : cacheRelFat) {
            modeloRelFat.addRow(new Object[] {
                p.getCodigo(),
                p.getOrdemServico().getCodigo(),
                TemaOficina.formatarDataHora(p.getDataPagamento()),
                p.getOrdemServico().getCliente().getNomeCompleto(),
                p.getOrdemServico().getVeiculo().getPlaca(),
                p.getFormaPagamento().getDescricao(),
                TemaOficina.formatarMoeda(p.getValorPago())
            });
        }
        BigDecimal total = relatorioService.calcularTotalFaturamento(cacheRelFat);
        lblTotalFaturamento.setText("Faturamento no Período: " + TemaOficina.formatarMoeda(total));
    }

    private void acaoExportarFaturamento() {
        if (cacheRelFat.isEmpty()) {
            TemaOficina.mostrarAviso(this, "Não há dados no relatório de faturamento para exportar.");
            return;
        }
        File destino = escolherArquivoSalvar("relatorio_faturamento.xls");
        if (destino == null) {
            return;
        }
        ResultadoOperacaoDTO<File> res = relatorioService.exportarFaturamentoXls(destino, cacheRelFat);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void carregarRankingServicos() {
        cacheRankServ = relatorioService.gerarRankingServicosMaisRealizados();
        modeloRankServ.setRowCount(0);
        for (RelatorioRankingDTO r : cacheRankServ) {
            modeloRankServ.addRow(new Object[] {
                r.getCodigoItem(),
                r.getNomeItem(),
                r.getQuantidadeTotal(),
                TemaOficina.formatarMoeda(r.getValorTotal())
            });
        }
    }

    private void acaoExportarRankingServicos() {
        if (cacheRankServ.isEmpty()) {
            TemaOficina.mostrarAviso(this, "Não há dados de serviços para exportar.");
            return;
        }
        File destino = escolherArquivoSalvar("relatorio_servicos_mais_realizados.xls");
        if (destino == null) {
            return;
        }
        ResultadoOperacaoDTO<File> res = relatorioService.exportarRankingXls(destino, "Servicos Mais Realizados", cacheRankServ);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void carregarRankingPecas() {
        cacheRankPeca = relatorioService.gerarRankingPecasMaisUtilizadas();
        modeloRankPeca.setRowCount(0);
        for (RelatorioRankingDTO r : cacheRankPeca) {
            modeloRankPeca.addRow(new Object[] {
                r.getCodigoItem(),
                r.getNomeItem(),
                r.getQuantidadeTotal(),
                TemaOficina.formatarMoeda(r.getValorTotal())
            });
        }
    }

    private void acaoExportarRankingPecas() {
        if (cacheRankPeca.isEmpty()) {
            TemaOficina.mostrarAviso(this, "Não há dados de peças para exportar.");
            return;
        }
        File destino = escolherArquivoSalvar("relatorio_pecas_mais_utilizadas.xls");
        if (destino == null) {
            return;
        }
        ResultadoOperacaoDTO<File> res = relatorioService.exportarRankingXls(destino, "Pecas Mais Utilizadas", cacheRankPeca);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }
}
