package gui;

import dto.PecaDTO;
import dto.ResultadoOperacaoDTO;
import dto.ServicoDTO;
import enums.SituacaoServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import service.PecaService;
import service.ServicoService;

public class ServicoPecaWindow extends JPanel {
    private final ServicoService servicoService;
    private final PecaService pecaService;

    private JTextField txtServCodigo;
    private JTextField txtServNome;
    private JTextField txtServDescricao;
    private JTextField txtServValor;
    private JTextField txtServTempo;
    private JComboBox<SituacaoServico> cmbServSituacao;
    private JTable tabelaServicos;
    private DefaultTableModel modeloServicos;

    private JTextField txtPecaCodigo;
    private JTextField txtPecaNome;
    private JTextField txtPecaDescricao;
    private JTextField txtPecaFabricante;
    private JTextField txtPecaPreco;
    private JTextField txtPecaQuantidade;
    private JTable tabelaPecas;
    private DefaultTableModel modeloPecas;

    public ServicoPecaWindow() {
        this.servicoService = new ServicoService();
        this.pecaService = new PecaService();

        setLayout(new BorderLayout(10, 10));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(TemaOficina.FONTE_NEGRITO);
        abas.addTab("Serviços da Oficina", criarAbaServicos());
        abas.addTab("Estoque de Peças", criarAbaPecas());

        add(abas, BorderLayout.CENTER);
        atualizarDados();
    }

    private JPanel criarAbaServicos() {
        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBackground(TemaOficina.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));

        JPanel cardForm = TemaOficina.criarCard();
        cardForm.setLayout(new BorderLayout(10, 10));
        cardForm.add(TemaOficina.criarTituloSecao("Cadastro e Atualização de Serviços"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtServCodigo = TemaOficina.criarCampoSomenteLeitura(8);
        txtServNome = TemaOficina.criarCampoTexto(20);
        txtServDescricao = TemaOficina.criarCampoTexto(28);
        txtServValor = TemaOficina.criarCampoTexto(10);
        txtServTempo = TemaOficina.criarCampoTexto(10);
        cmbServSituacao = new JComboBox<SituacaoServico>(SituacaoServico.values());
        TemaOficina.estilizarCombo(cmbServSituacao);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Código:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; grade.add(txtServCodigo, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Nome*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8; gbc.gridwidth = 3; grade.add(txtServNome, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Descrição*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 5; grade.add(txtServDescricao, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Mão de Obra (R$)*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3; grade.add(txtServValor, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Tempo Estimado (min)*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; grade.add(txtServTempo, gbc);
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Situação:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.35; grade.add(cmbServSituacao, gbc);

        cardForm.add(grade, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        acoes.setOpaque(false);

        JButton btnCadastrar = TemaOficina.criarBotaoSucesso("Cadastrar");
        JButton btnAtualizar = TemaOficina.criarBotaoPrimario("Atualizar");
        JButton btnAlternar = TemaOficina.criarBotaoAlerta("Ativar / Desativar");
        JButton btnExcluir = TemaOficina.criarBotaoPerigo("Excluir");
        JButton btnLimpar = TemaOficina.criarBotaoSecundario("Limpar");

        btnCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoCadastrarServico();
            }
        });
        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAtualizarServico();
            }
        });
        btnAlternar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAlternarServico();
            }
        });
        btnExcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExcluirServico();
            }
        });
        btnLimpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limparFormularioServico();
            }
        });

        acoes.add(btnLimpar);
        acoes.add(btnExcluir);
        acoes.add(btnAlternar);
        acoes.add(btnAtualizar);
        acoes.add(btnCadastrar);
        cardForm.add(acoes, BorderLayout.SOUTH);

        JPanel cardTabela = TemaOficina.criarCard();
        cardTabela.setLayout(new BorderLayout(8, 8));

        JPanel topoTabela = new JPanel(new BorderLayout());
        topoTabela.setOpaque(false);
        topoTabela.add(TemaOficina.criarTituloSecao("Serviços Cadastrados"), BorderLayout.WEST);
        JButton btnRecarregar = TemaOficina.criarBotaoSecundario("Atualizar Lista");
        btnRecarregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarServicos();
            }
        });
        topoTabela.add(btnRecarregar, BorderLayout.EAST);

        String[] cols = new String[] {"Código", "Nome", "Descrição", "Mão de Obra", "Tempo (min)", "Situação"};
        modeloServicos = TemaOficina.criarModeloTabelaSomenteLeitura(cols);
        tabelaServicos = TemaOficina.criarTabelaPadrao(modeloServicos);
        tabelaServicos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    preencherServicoSelecionado();
                }
            }
        });

        cardTabela.add(topoTabela, BorderLayout.NORTH);
        cardTabela.add(TemaOficina.criarScrollPadrao(tabelaServicos), BorderLayout.CENTER);

        painel.add(cardForm, BorderLayout.NORTH);
        painel.add(cardTabela, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaPecas() {
        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBackground(TemaOficina.FUNDO_PRINCIPAL);
        painel.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));

        JPanel cardForm = TemaOficina.criarCard();
        cardForm.setLayout(new BorderLayout(10, 10));
        cardForm.add(TemaOficina.criarTituloSecao("Cadastro e Controle de Peças"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtPecaCodigo = TemaOficina.criarCampoSomenteLeitura(8);
        txtPecaNome = TemaOficina.criarCampoTexto(20);
        txtPecaDescricao = TemaOficina.criarCampoTexto(28);
        txtPecaFabricante = TemaOficina.criarCampoTexto(16);
        txtPecaPreco = TemaOficina.criarCampoTexto(10);
        txtPecaQuantidade = TemaOficina.criarCampoTexto(10);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Código:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; grade.add(txtPecaCodigo, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Nome*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8; gbc.gridwidth = 3; grade.add(txtPecaNome, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Descrição*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 5; grade.add(txtPecaDescricao, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Fabricante*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.4; grade.add(txtPecaFabricante, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Preço Unit. (R$)*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.3; grade.add(txtPecaPreco, gbc);
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Qtd. Disponível*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.3; grade.add(txtPecaQuantidade, gbc);

        cardForm.add(grade, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        acoes.setOpaque(false);

        JButton btnCadastrar = TemaOficina.criarBotaoSucesso("Cadastrar");
        JButton btnAtualizar = TemaOficina.criarBotaoPrimario("Atualizar");
        JButton btnExcluir = TemaOficina.criarBotaoPerigo("Excluir");
        JButton btnLimpar = TemaOficina.criarBotaoSecundario("Limpar");

        btnCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoCadastrarPeca();
            }
        });
        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAtualizarPeca();
            }
        });
        btnExcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExcluirPeca();
            }
        });
        btnLimpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limparFormularioPeca();
            }
        });

        acoes.add(btnLimpar);
        acoes.add(btnExcluir);
        acoes.add(btnAtualizar);
        acoes.add(btnCadastrar);
        cardForm.add(acoes, BorderLayout.SOUTH);

        JPanel cardTabela = TemaOficina.criarCard();
        cardTabela.setLayout(new BorderLayout(8, 8));

        JPanel topoTabela = new JPanel(new BorderLayout());
        topoTabela.setOpaque(false);
        topoTabela.add(TemaOficina.criarTituloSecao("Peças em Estoque"), BorderLayout.WEST);
        JButton btnRecarregar = TemaOficina.criarBotaoSecundario("Atualizar Lista");
        btnRecarregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarPecas();
            }
        });
        topoTabela.add(btnRecarregar, BorderLayout.EAST);

        String[] cols = new String[] {
            "Código", "Nome", "Descrição", "Fabricante", "Preço Unit.", "Qtd. Total", "Reservada (OS)", "Livre"
        };
        modeloPecas = TemaOficina.criarModeloTabelaSomenteLeitura(cols);
        tabelaPecas = TemaOficina.criarTabelaPadrao(modeloPecas);
        tabelaPecas.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    preencherPecaSelecionada();
                }
            }
        });

        cardTabela.add(topoTabela, BorderLayout.NORTH);
        cardTabela.add(TemaOficina.criarScrollPadrao(tabelaPecas), BorderLayout.CENTER);

        painel.add(cardForm, BorderLayout.NORTH);
        painel.add(cardTabela, BorderLayout.CENTER);
        return painel;
    }

    public void atualizarDados() {
        carregarServicos();
        carregarPecas();
    }

    private ServicoDTO lerFormularioServico() {
        BigDecimal valor = TemaOficina.converterDecimal(txtServValor.getText());
        if (valor == null) {
            TemaOficina.mostrarErro(this, "Informe um valor de mão de obra numérico válido.");
            return null;
        }
        Integer tempo = TemaOficina.converterInteiro(txtServTempo.getText());
        if (tempo == null) {
            TemaOficina.mostrarErro(this, "Informe o tempo estimado em minutos (número inteiro).");
            return null;
        }
        ServicoDTO s = new ServicoDTO();
        Integer cod = TemaOficina.converterInteiro(txtServCodigo.getText());
        if (cod != null) {
            s.setCodigo(cod.intValue());
        }
        s.setNome(txtServNome.getText().trim());
        s.setDescricao(txtServDescricao.getText().trim());
        s.setValorMaoObra(valor);
        s.setTempoEstimadoMinutos(tempo.intValue());
        s.setSituacao((SituacaoServico) cmbServSituacao.getSelectedItem());
        return s;
    }

    private void acaoCadastrarServico() {
        ServicoDTO servico = lerFormularioServico();
        if (servico == null) {
            return;
        }
        ResultadoOperacaoDTO<ServicoDTO> res = servicoService.cadastrar(servico);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            limparFormularioServico();
            carregarServicos();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoAtualizarServico() {
        Integer cod = TemaOficina.converterInteiro(txtServCodigo.getText());
        if (cod == null || cod.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um serviço na tabela para atualizar.");
            return;
        }
        ServicoDTO servico = lerFormularioServico();
        if (servico == null) {
            return;
        }
        ResultadoOperacaoDTO<ServicoDTO> res = servicoService.atualizar(servico);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            carregarServicos();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoAlternarServico() {
        Integer cod = TemaOficina.converterInteiro(txtServCodigo.getText());
        if (cod == null || cod.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um serviço na tabela.");
            return;
        }
        SituacaoServico atual = (SituacaoServico) cmbServSituacao.getSelectedItem();
        SituacaoServico nova = (atual == SituacaoServico.ATIVO) ? SituacaoServico.INATIVO : SituacaoServico.ATIVO;
        ResultadoOperacaoDTO<Void> res = servicoService.alterarSituacao(cod.intValue(), nova);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            cmbServSituacao.setSelectedItem(nova);
            carregarServicos();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoExcluirServico() {
        Integer cod = TemaOficina.converterInteiro(txtServCodigo.getText());
        if (cod == null || cod.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um serviço na tabela para excluir.");
            return;
        }
        if (!TemaOficina.confirmar(this, "Confirma a exclusão do serviço código " + cod + "?", "Confirmar Exclusão")) {
            return;
        }
        ResultadoOperacaoDTO<Void> res = servicoService.excluir(cod.intValue());
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            limparFormularioServico();
            carregarServicos();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void carregarServicos() {
        modeloServicos.setRowCount(0);
        List<ServicoDTO> lista = servicoService.listarTodos();
        for (ServicoDTO s : lista) {
            modeloServicos.addRow(new Object[] {
                s.getCodigo(),
                s.getNome(),
                s.getDescricao(),
                TemaOficina.formatarMoeda(s.getValorMaoObra()),
                s.getTempoEstimadoMinutos(),
                s.getSituacao().name()
            });
        }
    }

    private void preencherServicoSelecionado() {
        int linha = tabelaServicos.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int cod = Integer.parseInt(String.valueOf(modeloServicos.getValueAt(linha, 0)));
        ResultadoOperacaoDTO<ServicoDTO> res = servicoService.buscarPorCodigo(cod);
        if (!res.isSucesso() || res.getDados() == null) {
            return;
        }
        ServicoDTO s = res.getDados();
        txtServCodigo.setText(String.valueOf(s.getCodigo()));
        txtServNome.setText(s.getNome());
        txtServDescricao.setText(s.getDescricao());
        txtServValor.setText(s.getValorMaoObra().toString());
        txtServTempo.setText(String.valueOf(s.getTempoEstimadoMinutos()));
        cmbServSituacao.setSelectedItem(s.getSituacao());
    }

    private void limparFormularioServico() {
        txtServCodigo.setText("");
        txtServNome.setText("");
        txtServDescricao.setText("");
        txtServValor.setText("");
        txtServTempo.setText("");
        cmbServSituacao.setSelectedItem(SituacaoServico.ATIVO);
        tabelaServicos.clearSelection();
    }

    private PecaDTO lerFormularioPeca() {
        BigDecimal preco = TemaOficina.converterDecimal(txtPecaPreco.getText());
        if (preco == null) {
            TemaOficina.mostrarErro(this, "Informe um preço unitário numérico válido.");
            return null;
        }
        Integer qtd = TemaOficina.converterInteiro(txtPecaQuantidade.getText());
        if (qtd == null) {
            TemaOficina.mostrarErro(this, "Informe uma quantidade numérica inteira válida.");
            return null;
        }
        PecaDTO p = new PecaDTO();
        Integer cod = TemaOficina.converterInteiro(txtPecaCodigo.getText());
        if (cod != null) {
            p.setCodigo(cod.intValue());
        }
        p.setNome(txtPecaNome.getText().trim());
        p.setDescricao(txtPecaDescricao.getText().trim());
        p.setFabricante(txtPecaFabricante.getText().trim());
        p.setPrecoUnitario(preco);
        p.setQuantidadeDisponivel(qtd.intValue());
        return p;
    }

    private void acaoCadastrarPeca() {
        PecaDTO peca = lerFormularioPeca();
        if (peca == null) {
            return;
        }
        ResultadoOperacaoDTO<PecaDTO> res = pecaService.cadastrar(peca);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            limparFormularioPeca();
            carregarPecas();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoAtualizarPeca() {
        Integer cod = TemaOficina.converterInteiro(txtPecaCodigo.getText());
        if (cod == null || cod.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma peça na tabela para atualizar.");
            return;
        }
        PecaDTO peca = lerFormularioPeca();
        if (peca == null) {
            return;
        }
        ResultadoOperacaoDTO<PecaDTO> res = pecaService.atualizar(peca);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            carregarPecas();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoExcluirPeca() {
        Integer cod = TemaOficina.converterInteiro(txtPecaCodigo.getText());
        if (cod == null || cod.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione uma peça na tabela para excluir.");
            return;
        }
        if (!TemaOficina.confirmar(this, "Confirma a exclusão da peça código " + cod + "?", "Confirmar Exclusão")) {
            return;
        }
        ResultadoOperacaoDTO<Void> res = pecaService.excluir(cod.intValue());
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            limparFormularioPeca();
            carregarPecas();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void carregarPecas() {
        modeloPecas.setRowCount(0);
        List<PecaDTO> lista = pecaService.listarTodos();
        for (PecaDTO p : lista) {
            modeloPecas.addRow(new Object[] {
                p.getCodigo(),
                p.getNome(),
                p.getDescricao(),
                p.getFabricante(),
                TemaOficina.formatarMoeda(p.getPrecoUnitario()),
                p.getQuantidadeDisponivel(),
                p.getQuantidadeReservada(),
                p.getQuantidadeLivre()
            });
        }
    }

    private void preencherPecaSelecionada() {
        int linha = tabelaPecas.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int cod = Integer.parseInt(String.valueOf(modeloPecas.getValueAt(linha, 0)));
        ResultadoOperacaoDTO<PecaDTO> res = pecaService.buscarPorCodigo(cod);
        if (!res.isSucesso() || res.getDados() == null) {
            return;
        }
        PecaDTO p = res.getDados();
        txtPecaCodigo.setText(String.valueOf(p.getCodigo()));
        txtPecaNome.setText(p.getNome());
        txtPecaDescricao.setText(p.getDescricao());
        txtPecaFabricante.setText(p.getFabricante());
        txtPecaPreco.setText(p.getPrecoUnitario().toString());
        txtPecaQuantidade.setText(String.valueOf(p.getQuantidadeDisponivel()));
    }

    private void limparFormularioPeca() {
        txtPecaCodigo.setText("");
        txtPecaNome.setText("");
        txtPecaDescricao.setText("");
        txtPecaFabricante.setText("");
        txtPecaPreco.setText("");
        txtPecaQuantidade.setText("");
        tabelaPecas.clearSelection();
    }
}
