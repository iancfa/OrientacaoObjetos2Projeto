package gui;

import dto.MecanicoDTO;
import dto.ResultadoOperacaoDTO;
import enums.SituacaoMecanico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import service.MecanicoService;

public class MecanicoWindow extends JPanel {
    private final MecanicoService mecanicoService;

    private JTextField txtCodigo;
    private JTextField txtNome;
    private JFormattedTextField txtCpf;
    private JFormattedTextField txtTelefone;
    private JTextField txtEspecialidade;
    private JFormattedTextField txtDataContratacao;
    private JComboBox<SituacaoMecanico> cmbSituacao;

    private JComboBox<String> cmbTipoBusca;
    private JTextField txtBusca;

    private JTable tabelaMecanicos;
    private DefaultTableModel modeloTabela;

    public MecanicoWindow() {
        this.mecanicoService = new MecanicoService();
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        inicializarComponentes();
        carregarTabelaTodos();
    }

    private void inicializarComponentes() {
        JPanel cardForm = TemaOficina.criarCard();
        cardForm.setLayout(new BorderLayout(10, 10));
        cardForm.add(TemaOficina.criarTituloSecao("Cadastro e Gestão de Mecânicos"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtCodigo = TemaOficina.criarCampoSomenteLeitura(8);
        txtNome = TemaOficina.criarCampoTexto(22);
        txtCpf = TemaOficina.criarCampoCpf();
        txtTelefone = TemaOficina.criarCampoTelefone();
        txtEspecialidade = TemaOficina.criarCampoTexto(18);
        txtDataContratacao = TemaOficina.criarCampoData();
        cmbSituacao = new JComboBox<SituacaoMecanico>(SituacaoMecanico.values());
        TemaOficina.estilizarCombo(cmbSituacao);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Código:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; grade.add(txtCodigo, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Nome Completo*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8; gbc.gridwidth = 3; grade.add(txtNome, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("CPF*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35; grade.add(txtCpf, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Telefone*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; grade.add(txtTelefone, gbc);
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Contratação*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.30; grade.add(txtDataContratacao, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Especialidade*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65; gbc.gridwidth = 3; grade.add(txtEspecialidade, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Situação:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.35; grade.add(cmbSituacao, gbc);

        cardForm.add(grade, BorderLayout.CENTER);

        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        barraAcoes.setOpaque(false);

        JButton btnCadastrar = TemaOficina.criarBotaoSucesso("Cadastrar");
        JButton btnAtualizar = TemaOficina.criarBotaoPrimario("Atualizar");
        JButton btnAlternarSituacao = TemaOficina.criarBotaoAlerta("Ativar / Desativar");
        JButton btnExcluir = TemaOficina.criarBotaoPerigo("Excluir");
        JButton btnLimpar = TemaOficina.criarBotaoSecundario("Limpar");

        btnCadastrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoCadastrar();
            }
        });
        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAtualizar();
            }
        });
        btnAlternarSituacao.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoAlternarSituacao();
            }
        });
        btnExcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoExcluir();
            }
        });
        btnLimpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limparFormulario();
            }
        });

        barraAcoes.add(btnLimpar);
        barraAcoes.add(btnExcluir);
        barraAcoes.add(btnAlternarSituacao);
        barraAcoes.add(btnAtualizar);
        barraAcoes.add(btnCadastrar);
        cardForm.add(barraAcoes, BorderLayout.SOUTH);

        JPanel cardLista = TemaOficina.criarCard();
        cardLista.setLayout(new BorderLayout(10, 10));

        JPanel painelTopoLista = new JPanel(new GridBagLayout());
        painelTopoLista.setOpaque(false);
        GridBagConstraints bGbc = new GridBagConstraints();
        bGbc.insets = new Insets(3, 4, 3, 4);
        bGbc.anchor = GridBagConstraints.WEST;
        bGbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTipoBusca = new JComboBox<String>(new String[] {"Especialidade", "Nome", "CPF", "Código"});
        TemaOficina.estilizarCombo(cmbTipoBusca);
        txtBusca = TemaOficina.criarCampoTexto(16);
        JButton btnBuscar = TemaOficina.criarBotaoPrimario("Buscar / Filtrar");
        JButton btnListarTodos = TemaOficina.criarBotaoSecundario("Listar Todos");

        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoBuscar();
            }
        });
        btnListarTodos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtBusca.setText("");
                carregarTabelaTodos();
            }
        });

        bGbc.gridy = 0;
        bGbc.gridx = 0; bGbc.gridwidth = 5; bGbc.weightx = 1.0;
        painelTopoLista.add(TemaOficina.criarTituloSecao("Consulta de Mecânicos"), bGbc);
        bGbc.gridwidth = 1;

        bGbc.gridy = 1;
        bGbc.gridx = 0; bGbc.weightx = 0; painelTopoLista.add(TemaOficina.criarLabelCampo("Filtrar por:"), bGbc);
        bGbc.gridx = 1; bGbc.weightx = 0; painelTopoLista.add(cmbTipoBusca, bGbc);
        bGbc.gridx = 2; bGbc.weightx = 1.0; painelTopoLista.add(txtBusca, bGbc);
        bGbc.gridx = 3; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.NONE; painelTopoLista.add(btnBuscar, bGbc);
        bGbc.gridx = 4; bGbc.weightx = 0; painelTopoLista.add(btnListarTodos, bGbc);

        String[] colunas = new String[] {"Código", "Nome Completo", "CPF", "Telefone", "Especialidade", "Contratação", "Situação"};
        modeloTabela = TemaOficina.criarModeloTabelaSomenteLeitura(colunas);
        tabelaMecanicos = TemaOficina.criarTabelaPadrao(modeloTabela);
        tabelaMecanicos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    preencherFormularioDaSelecao();
                }
            }
        });

        cardLista.add(painelTopoLista, BorderLayout.NORTH);
        cardLista.add(TemaOficina.criarScrollPadrao(tabelaMecanicos), BorderLayout.CENTER);

        add(cardForm, BorderLayout.NORTH);
        add(cardLista, BorderLayout.CENTER);
    }

    public void atualizarDados() {
        carregarTabelaTodos();
    }

    private MecanicoDTO lerFormulario() {
        if (TemaOficina.campoMascaradoIncompleto(txtCpf)) {
            TemaOficina.mostrarErro(this, "Informe o CPF completo no formato 000.000.000-00.");
            return null;
        }
        if (TemaOficina.campoMascaradoIncompleto(txtTelefone)) {
            TemaOficina.mostrarErro(this, "Informe o telefone completo no formato (00) 00000-0000.");
            return null;
        }
        if (TemaOficina.campoMascaradoIncompleto(txtDataContratacao)) {
            TemaOficina.mostrarErro(this, "Informe a data de contratação completa no formato dd/MM/yyyy.");
            return null;
        }

        MecanicoDTO m = new MecanicoDTO();
        Integer cod = TemaOficina.converterInteiro(txtCodigo.getText());
        if (cod != null) {
            m.setCodigo(cod.intValue());
        }
        m.setNomeCompleto(txtNome.getText().trim());
        m.setCpf(TemaOficina.campoMascaradoVazio(txtCpf) ? "" : txtCpf.getText().trim());
        m.setTelefone(TemaOficina.campoMascaradoVazio(txtTelefone) ? "" : txtTelefone.getText().trim());
        m.setEspecialidade(txtEspecialidade.getText().trim());
        m.setSituacao((SituacaoMecanico) cmbSituacao.getSelectedItem());

        if (!TemaOficina.campoMascaradoVazio(txtDataContratacao)) {
            LocalDate dt = TemaOficina.converterData(txtDataContratacao.getText());
            if (dt == null) {
                TemaOficina.mostrarErro(this, "Data de contratação inválida. Verifique dia, mês e ano.");
                return null;
            }
            m.setDataContratacao(dt);
        }
        return m;
    }

    private void acaoCadastrar() {
        MecanicoDTO mecanico = lerFormulario();
        if (mecanico == null) {
            return;
        }
        ResultadoOperacaoDTO<MecanicoDTO> resultado = mecanicoService.cadastrar(mecanico);
        if (resultado.isSucesso()) {
            TemaOficina.mostrarSucesso(this, resultado.getMensagem());
            limparFormulario();
            carregarTabelaTodos();
        } else {
            TemaOficina.mostrarErro(this, resultado.getMensagem());
        }
    }

    private void acaoAtualizar() {
        Integer codigo = TemaOficina.converterInteiro(txtCodigo.getText());
        if (codigo == null || codigo.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um mecânico na tabela para atualizar.");
            return;
        }
        MecanicoDTO mecanico = lerFormulario();
        if (mecanico == null) {
            return;
        }
        ResultadoOperacaoDTO<MecanicoDTO> resultado = mecanicoService.atualizar(mecanico);
        if (resultado.isSucesso()) {
            TemaOficina.mostrarSucesso(this, resultado.getMensagem());
            carregarTabelaTodos();
        } else {
            TemaOficina.mostrarErro(this, resultado.getMensagem());
        }
    }

    private void acaoAlternarSituacao() {
        Integer codigo = TemaOficina.converterInteiro(txtCodigo.getText());
        if (codigo == null || codigo.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um mecânico na tabela.");
            return;
        }
        SituacaoMecanico atual = (SituacaoMecanico) cmbSituacao.getSelectedItem();
        SituacaoMecanico nova = (atual == SituacaoMecanico.ATIVO) ? SituacaoMecanico.INATIVO : SituacaoMecanico.ATIVO;
        ResultadoOperacaoDTO<Void> res = mecanicoService.alterarSituacao(codigo.intValue(), nova);
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            cmbSituacao.setSelectedItem(nova);
            carregarTabelaTodos();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoExcluir() {
        Integer codigo = TemaOficina.converterInteiro(txtCodigo.getText());
        if (codigo == null || codigo.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um mecânico na tabela para excluir.");
            return;
        }
        boolean confirmado = TemaOficina.confirmar(
                this,
                "Deseja excluir o mecânico código " + codigo + " (" + txtNome.getText() + ")?",
                "Confirmar Exclusão"
        );
        if (!confirmado) {
            return;
        }
        ResultadoOperacaoDTO<Void> res = mecanicoService.excluir(codigo.intValue());
        if (res.isSucesso()) {
            TemaOficina.mostrarSucesso(this, res.getMensagem());
            limparFormulario();
            carregarTabelaTodos();
        } else {
            TemaOficina.mostrarErro(this, res.getMensagem());
        }
    }

    private void acaoBuscar() {
        String termo = txtBusca.getText().trim();
        if (termo.isEmpty()) {
            TemaOficina.mostrarAviso(this, "Informe um termo para busca ou filtro.");
            return;
        }
        String tipo = (String) cmbTipoBusca.getSelectedItem();
        modeloTabela.setRowCount(0);

        if ("Código".equals(tipo)) {
            Integer cod = TemaOficina.converterInteiro(termo);
            if (cod == null) {
                TemaOficina.mostrarErro(this, "Informe um código numérico válido.");
                return;
            }
            ResultadoOperacaoDTO<MecanicoDTO> res = mecanicoService.buscarPorCodigo(cod.intValue());
            if (res.isSucesso() && res.getDados() != null) {
                adicionarLinhaTabela(res.getDados());
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        } else if ("CPF".equals(tipo)) {
            ResultadoOperacaoDTO<MecanicoDTO> res = mecanicoService.buscarPorCpf(termo);
            if (res.isSucesso() && res.getDados() != null) {
                adicionarLinhaTabela(res.getDados());
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        } else if ("Nome".equals(tipo)) {
            ResultadoOperacaoDTO<List<MecanicoDTO>> res = mecanicoService.buscarPorNome(termo);
            if (res.isSucesso() && res.getDados() != null) {
                for (MecanicoDTO m : res.getDados()) {
                    adicionarLinhaTabela(m);
                }
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        } else {
            ResultadoOperacaoDTO<List<MecanicoDTO>> res = mecanicoService.filtrarPorEspecialidade(termo);
            if (res.isSucesso() && res.getDados() != null) {
                for (MecanicoDTO m : res.getDados()) {
                    adicionarLinhaTabela(m);
                }
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        }
    }

    private void carregarTabelaTodos() {
        modeloTabela.setRowCount(0);
        List<MecanicoDTO> lista = mecanicoService.listarTodos();
        for (MecanicoDTO m : lista) {
            adicionarLinhaTabela(m);
        }
    }

    private void adicionarLinhaTabela(MecanicoDTO m) {
        modeloTabela.addRow(new Object[] {
            m.getCodigo(),
            m.getNomeCompleto(),
            m.getCpf(),
            m.getTelefone(),
            m.getEspecialidade(),
            TemaOficina.formatarData(m.getDataContratacao()),
            m.getSituacao().name()
        });
    }

    private void preencherFormularioDaSelecao() {
        int linha = tabelaMecanicos.getSelectedRow();
        if (linha < 0) {
            return;
        }
        txtCodigo.setText(String.valueOf(modeloTabela.getValueAt(linha, 0)));
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtCpf.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtTelefone.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        txtEspecialidade.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
        String dt = String.valueOf(modeloTabela.getValueAt(linha, 5));
        if ("-".equals(dt)) {
            TemaOficina.limparCampoMascarado(txtDataContratacao);
        } else {
            txtDataContratacao.setText(dt);
        }
        String sit = String.valueOf(modeloTabela.getValueAt(linha, 6));
        cmbSituacao.setSelectedItem(SituacaoMecanico.valueOf(sit));
    }

    private void limparFormulario() {
        txtCodigo.setText("");
        txtNome.setText("");
        TemaOficina.limparCampoMascarado(txtCpf);
        TemaOficina.limparCampoMascarado(txtTelefone);
        txtEspecialidade.setText("");
        TemaOficina.limparCampoMascarado(txtDataContratacao);
        cmbSituacao.setSelectedItem(SituacaoMecanico.ATIVO);
        tabelaMecanicos.clearSelection();
    }
}
