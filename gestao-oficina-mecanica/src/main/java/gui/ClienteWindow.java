package gui;

import dto.ClienteDTO;
import dto.ResultadoOperacaoDTO;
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
import service.ClienteService;

public class ClienteWindow extends JPanel {
    private final ClienteService clienteService;

    private JTextField txtCodigo;
    private JTextField txtNome;
    private JFormattedTextField txtCpf;
    private JFormattedTextField txtTelefone;
    private JTextField txtEmail;
    private JFormattedTextField txtDataNascimento;

    private JComboBox<String> cmbTipoBusca;
    private JTextField txtBusca;

    private JTable tabelaClientes;
    private DefaultTableModel modeloTabela;

    public ClienteWindow() {
        this.clienteService = new ClienteService();
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        inicializarComponentes();
        carregarTabelaTodos();
    }

    private void inicializarComponentes() {
        JPanel cardFormulario = TemaOficina.criarCard();
        cardFormulario.setLayout(new BorderLayout(10, 10));
        cardFormulario.add(TemaOficina.criarTituloSecao("Cadastro e Edição de Clientes"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtCodigo = TemaOficina.criarCampoSomenteLeitura(8);
        txtNome = TemaOficina.criarCampoTexto(24);
        txtCpf = TemaOficina.criarCampoCpf();
        txtTelefone = TemaOficina.criarCampoTelefone();
        txtEmail = TemaOficina.criarCampoTexto(22);
        txtDataNascimento = TemaOficina.criarCampoData();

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
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Nascimento*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.30; grade.add(txtDataNascimento, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("E-mail*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 5; grade.add(txtEmail, gbc);
        gbc.gridwidth = 1;

        cardFormulario.add(grade, BorderLayout.CENTER);

        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        barraAcoes.setOpaque(false);

        JButton btnCadastrar = TemaOficina.criarBotaoSucesso("Cadastrar");
        JButton btnAtualizar = TemaOficina.criarBotaoPrimario("Atualizar");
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
        barraAcoes.add(btnAtualizar);
        barraAcoes.add(btnCadastrar);
        cardFormulario.add(barraAcoes, BorderLayout.SOUTH);

        JPanel cardLista = TemaOficina.criarCard();
        cardLista.setLayout(new BorderLayout(10, 10));

        JPanel painelTopoLista = new JPanel(new GridBagLayout());
        painelTopoLista.setOpaque(false);
        GridBagConstraints bGbc = new GridBagConstraints();
        bGbc.insets = new Insets(3, 4, 3, 4);
        bGbc.anchor = GridBagConstraints.WEST;
        bGbc.fill = GridBagConstraints.HORIZONTAL;

        cmbTipoBusca = new JComboBox<String>(new String[] {"CPF", "Código"});
        TemaOficina.estilizarCombo(cmbTipoBusca);
        txtBusca = TemaOficina.criarCampoTexto(16);
        JButton btnBuscar = TemaOficina.criarBotaoPrimario("Buscar");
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
        painelTopoLista.add(TemaOficina.criarTituloSecao("Consulta de Clientes"), bGbc);
        bGbc.gridwidth = 1;

        bGbc.gridy = 1;
        bGbc.gridx = 0; bGbc.weightx = 0; painelTopoLista.add(TemaOficina.criarLabelCampo("Buscar por:"), bGbc);
        bGbc.gridx = 1; bGbc.weightx = 0; painelTopoLista.add(cmbTipoBusca, bGbc);
        bGbc.gridx = 2; bGbc.weightx = 1.0; painelTopoLista.add(txtBusca, bGbc);
        bGbc.gridx = 3; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.NONE; painelTopoLista.add(btnBuscar, bGbc);
        bGbc.gridx = 4; bGbc.weightx = 0; painelTopoLista.add(btnListarTodos, bGbc);

        String[] colunas = new String[] {"Código", "Nome Completo", "CPF", "Telefone", "E-mail", "Data Nascimento"};
        modeloTabela = TemaOficina.criarModeloTabelaSomenteLeitura(colunas);
        tabelaClientes = TemaOficina.criarTabelaPadrao(modeloTabela);
        tabelaClientes.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    preencherFormularioDaSelecao();
                }
            }
        });

        cardLista.add(painelTopoLista, BorderLayout.NORTH);
        cardLista.add(TemaOficina.criarScrollPadrao(tabelaClientes), BorderLayout.CENTER);

        add(cardFormulario, BorderLayout.NORTH);
        add(cardLista, BorderLayout.CENTER);
    }

    public void atualizarDados() {
        carregarTabelaTodos();
    }

    private ClienteDTO lerFormulario() {
        if (TemaOficina.campoMascaradoIncompleto(txtCpf)) {
            TemaOficina.mostrarErro(this, "Informe o CPF completo no formato 000.000.000-00.");
            return null;
        }
        if (TemaOficina.campoMascaradoIncompleto(txtTelefone)) {
            TemaOficina.mostrarErro(this, "Informe o telefone completo no formato (00) 00000-0000.");
            return null;
        }
        if (TemaOficina.campoMascaradoIncompleto(txtDataNascimento)) {
            TemaOficina.mostrarErro(this, "Informe a data de nascimento completa no formato dd/MM/yyyy.");
            return null;
        }

        ClienteDTO c = new ClienteDTO();
        Integer cod = TemaOficina.converterInteiro(txtCodigo.getText());
        if (cod != null) {
            c.setCodigo(cod.intValue());
        }
        c.setNomeCompleto(txtNome.getText().trim());
        c.setCpf(TemaOficina.campoMascaradoVazio(txtCpf) ? "" : txtCpf.getText().trim());
        c.setTelefone(TemaOficina.campoMascaradoVazio(txtTelefone) ? "" : txtTelefone.getText().trim());
        c.setEmail(txtEmail.getText().trim());

        if (!TemaOficina.campoMascaradoVazio(txtDataNascimento)) {
            LocalDate data = TemaOficina.converterData(txtDataNascimento.getText());
            if (data == null) {
                TemaOficina.mostrarErro(this, "Data de nascimento inválida. Verifique dia, mês e ano.");
                return null;
            }
            c.setDataNascimento(data);
        }
        return c;
    }

    private void acaoCadastrar() {
        ClienteDTO cliente = lerFormulario();
        if (cliente == null) {
            return;
        }
        ResultadoOperacaoDTO<ClienteDTO> resultado = clienteService.cadastrar(cliente);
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
            TemaOficina.mostrarAviso(this, "Selecione um cliente na tabela para atualizar.");
            return;
        }
        ClienteDTO cliente = lerFormulario();
        if (cliente == null) {
            return;
        }
        ResultadoOperacaoDTO<ClienteDTO> resultado = clienteService.atualizar(cliente);
        if (resultado.isSucesso()) {
            TemaOficina.mostrarSucesso(this, resultado.getMensagem());
            carregarTabelaTodos();
        } else {
            TemaOficina.mostrarErro(this, resultado.getMensagem());
        }
    }

    private void acaoExcluir() {
        Integer codigo = TemaOficina.converterInteiro(txtCodigo.getText());
        if (codigo == null || codigo.intValue() <= 0) {
            TemaOficina.mostrarAviso(this, "Selecione um cliente na tabela para excluir.");
            return;
        }
        boolean confirmado = TemaOficina.confirmar(
                this,
                "Tem certeza que deseja excluir o cliente código " + codigo + " (" + txtNome.getText() + ")?",
                "Confirmar Exclusão"
        );
        if (!confirmado) {
            return;
        }
        ResultadoOperacaoDTO<Void> resultado = clienteService.excluir(codigo.intValue());
        if (resultado.isSucesso()) {
            TemaOficina.mostrarSucesso(this, resultado.getMensagem());
            limparFormulario();
            carregarTabelaTodos();
        } else {
            TemaOficina.mostrarErro(this, resultado.getMensagem());
        }
    }

    private void acaoBuscar() {
        String termo = txtBusca.getText().trim();
        if (termo.isEmpty()) {
            TemaOficina.mostrarAviso(this, "Informe um valor para busca.");
            return;
        }
        String tipo = (String) cmbTipoBusca.getSelectedItem();
        ResultadoOperacaoDTO<ClienteDTO> resultado;
        if ("Código".equals(tipo)) {
            Integer cod = TemaOficina.converterInteiro(termo);
            if (cod == null) {
                TemaOficina.mostrarErro(this, "Informe um código numérico válido.");
                return;
            }
            resultado = clienteService.buscarPorCodigo(cod.intValue());
        } else {
            resultado = clienteService.buscarPorCpf(termo);
        }

        modeloTabela.setRowCount(0);
        if (resultado.isSucesso() && resultado.getDados() != null) {
            adicionarLinhaTabela(resultado.getDados());
            tabelaClientes.setRowSelectionInterval(0, 0);
        } else {
            TemaOficina.mostrarAviso(this, resultado.getMensagem());
        }
    }

    private void carregarTabelaTodos() {
        modeloTabela.setRowCount(0);
        List<ClienteDTO> clientes = clienteService.listarTodos();
        for (ClienteDTO c : clientes) {
            adicionarLinhaTabela(c);
        }
    }

    private void adicionarLinhaTabela(ClienteDTO c) {
        modeloTabela.addRow(new Object[] {
            c.getCodigo(),
            c.getNomeCompleto(),
            c.getCpf(),
            c.getTelefone(),
            c.getEmail(),
            TemaOficina.formatarData(c.getDataNascimento())
        });
    }

    private void preencherFormularioDaSelecao() {
        int linha = tabelaClientes.getSelectedRow();
        if (linha < 0) {
            return;
        }
        txtCodigo.setText(String.valueOf(modeloTabela.getValueAt(linha, 0)));
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtCpf.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtTelefone.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        txtEmail.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
        String dt = String.valueOf(modeloTabela.getValueAt(linha, 5));
        if ("-".equals(dt)) {
            TemaOficina.limparCampoMascarado(txtDataNascimento);
        } else {
            txtDataNascimento.setText(dt);
        }
    }

    private void limparFormulario() {
        txtCodigo.setText("");
        txtNome.setText("");
        TemaOficina.limparCampoMascarado(txtCpf);
        TemaOficina.limparCampoMascarado(txtTelefone);
        txtEmail.setText("");
        TemaOficina.limparCampoMascarado(txtDataNascimento);
        tabelaClientes.clearSelection();
    }
}
