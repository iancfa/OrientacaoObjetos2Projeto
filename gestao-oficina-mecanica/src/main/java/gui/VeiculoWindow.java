package gui;

import dto.ClienteDTO;
import dto.ResultadoOperacaoDTO;
import dto.VeiculoDTO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
import service.VeiculoService;

public class VeiculoWindow extends JPanel {
    private final VeiculoService veiculoService;
    private final ClienteService clienteService;

    private JTextField txtCodigo;
    private JComboBox<ClienteDTO> cmbProprietario;
    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JFormattedTextField txtAno;
    private JTextField txtCor;
    private JTextField txtQuilometragem;

    private JComboBox<String> cmbTipoBusca;
    private JTextField txtBusca;
    private JComboBox<ClienteDTO> cmbFiltroCliente;

    private JTable tabelaVeiculos;
    private DefaultTableModel modeloTabela;

    public VeiculoWindow() {
        this.veiculoService = new VeiculoService();
        this.clienteService = new ClienteService();
        setLayout(new BorderLayout(12, 12));
        setBackground(TemaOficina.FUNDO_PRINCIPAL);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        inicializarComponentes();
        atualizarDados();
    }

    private void inicializarComponentes() {
        JPanel cardForm = TemaOficina.criarCard();
        cardForm.setLayout(new BorderLayout(10, 10));
        cardForm.add(TemaOficina.criarTituloSecao("Cadastro e Edição de Veículos"), BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtCodigo = TemaOficina.criarCampoSomenteLeitura(8);
        cmbProprietario = new JComboBox<ClienteDTO>();
        TemaOficina.estilizarCombo(cmbProprietario);
        txtPlaca = TemaOficina.criarCampoTexto(10);
        txtMarca = TemaOficina.criarCampoTexto(14);
        txtModelo = TemaOficina.criarCampoTexto(16);
        txtAno = TemaOficina.criarCampoAno();
        txtCor = TemaOficina.criarCampoTexto(12);
        txtQuilometragem = TemaOficina.criarCampoTexto(10);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Código:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; grade.add(txtCodigo, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Proprietário*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8; gbc.gridwidth = 3; grade.add(cmbProprietario, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Placa*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3; grade.add(txtPlaca, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Marca*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; grade.add(txtMarca, gbc);
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Modelo*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.35; grade.add(txtModelo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Ano*:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3; grade.add(txtAno, gbc);
        gbc.gridx = 2; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Cor*:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; grade.add(txtCor, gbc);
        gbc.gridx = 4; gbc.weightx = 0; grade.add(TemaOficina.criarLabelCampo("Quilometragem*:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.35; grade.add(txtQuilometragem, gbc);

        cardForm.add(grade, BorderLayout.CENTER);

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
        cardForm.add(barraAcoes, BorderLayout.SOUTH);

        JPanel cardLista = TemaOficina.criarCard();
        cardLista.setLayout(new BorderLayout(10, 10));

        JPanel painelBuscas = new JPanel(new GridBagLayout());
        painelBuscas.setOpaque(false);
        GridBagConstraints bGbc = new GridBagConstraints();
        bGbc.insets = new Insets(2, 4, 2, 4);
        bGbc.anchor = GridBagConstraints.WEST;

        cmbTipoBusca = new JComboBox<String>(new String[] {"Placa", "Código", "CPF do Proprietário"});
        TemaOficina.estilizarCombo(cmbTipoBusca);
        txtBusca = TemaOficina.criarCampoTexto(14);
        JButton btnBuscar = TemaOficina.criarBotaoPrimario("Buscar");
        JButton btnListarTodos = TemaOficina.criarBotaoSecundario("Listar Todos");

        cmbFiltroCliente = new JComboBox<ClienteDTO>();
        TemaOficina.estilizarCombo(cmbFiltroCliente);
        JButton btnFiltrarCliente = TemaOficina.criarBotaoSecundario("Listar do Cliente");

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
        btnFiltrarCliente.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acaoListarDoCliente();
            }
        });

        bGbc.gridy = 0;
        bGbc.gridx = 0; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.NONE; painelBuscas.add(TemaOficina.criarLabelCampo("Buscar por:"), bGbc);
        bGbc.gridx = 1; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.HORIZONTAL; painelBuscas.add(cmbTipoBusca, bGbc);
        bGbc.gridx = 2; bGbc.weightx = 1.0; bGbc.fill = GridBagConstraints.HORIZONTAL; painelBuscas.add(txtBusca, bGbc);
        bGbc.gridx = 3; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.NONE; painelBuscas.add(btnBuscar, bGbc);
        bGbc.gridx = 4; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.NONE; painelBuscas.add(btnListarTodos, bGbc);

        bGbc.gridy = 1;
        bGbc.gridx = 0; bGbc.weightx = 0; bGbc.fill = GridBagConstraints.NONE; painelBuscas.add(TemaOficina.criarLabelCampo("Por Cliente:"), bGbc);
        bGbc.gridx = 1; bGbc.gridwidth = 2; bGbc.weightx = 1.0; bGbc.fill = GridBagConstraints.HORIZONTAL; painelBuscas.add(cmbFiltroCliente, bGbc);
        bGbc.gridwidth = 1; bGbc.fill = GridBagConstraints.NONE;
        bGbc.gridx = 3; bGbc.gridwidth = 2; bGbc.weightx = 0; painelBuscas.add(btnFiltrarCliente, bGbc);

        String[] colunas = new String[] {
            "Código", "Placa", "Marca", "Modelo", "Ano", "Cor", "KM", "Proprietário", "CPF Prop.", "Telefone Prop."
        };
        modeloTabela = TemaOficina.criarModeloTabelaSomenteLeitura(colunas);
        tabelaVeiculos = TemaOficina.criarTabelaPadrao(modeloTabela);
        tabelaVeiculos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    preencherFormularioDaSelecao();
                }
            }
        });

        cardLista.add(painelBuscas, BorderLayout.NORTH);
        cardLista.add(TemaOficina.criarScrollPadrao(tabelaVeiculos), BorderLayout.CENTER);

        add(cardForm, BorderLayout.NORTH);
        add(cardLista, BorderLayout.CENTER);
    }

    public void atualizarDados() {
        carregarCombosClientes();
        carregarTabelaTodos();
    }

    private void carregarCombosClientes() {
        cmbProprietario.removeAllItems();
        cmbFiltroCliente.removeAllItems();
        List<ClienteDTO> clientes = clienteService.listarTodos();
        for (ClienteDTO c : clientes) {
            cmbProprietario.addItem(c);
            cmbFiltroCliente.addItem(c);
        }
    }

    private VeiculoDTO lerFormulario() {
        ClienteDTO proprietario = (ClienteDTO) cmbProprietario.getSelectedItem();
        if (proprietario == null) {
            TemaOficina.mostrarErro(this, "Cadastre e selecione um cliente proprietário primeiro.");
            return null;
        }
        Integer ano = TemaOficina.converterInteiro(txtAno.getText());
        if (ano == null) {
            TemaOficina.mostrarErro(this, "Informe um ano de fabricação numérico válido.");
            return null;
        }
        Integer km = TemaOficina.converterInteiro(txtQuilometragem.getText());
        if (km == null) {
            TemaOficina.mostrarErro(this, "Informe uma quilometragem numérica válida.");
            return null;
        }

        VeiculoDTO v = new VeiculoDTO();
        Integer cod = TemaOficina.converterInteiro(txtCodigo.getText());
        if (cod != null) {
            v.setCodigo(cod.intValue());
        }
        v.setCliente(proprietario);
        v.setPlaca(txtPlaca.getText().trim());
        v.setMarca(txtMarca.getText().trim());
        v.setModelo(txtModelo.getText().trim());
        v.setAnoFabricacao(ano.intValue());
        v.setCor(txtCor.getText().trim());
        v.setQuilometragemAtual(km.intValue());
        return v;
    }

    private void acaoCadastrar() {
        VeiculoDTO veiculo = lerFormulario();
        if (veiculo == null) {
            return;
        }
        ResultadoOperacaoDTO<VeiculoDTO> resultado = veiculoService.cadastrar(veiculo);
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
            TemaOficina.mostrarAviso(this, "Selecione um veículo na tabela para atualizar.");
            return;
        }
        VeiculoDTO veiculo = lerFormulario();
        if (veiculo == null) {
            return;
        }
        ResultadoOperacaoDTO<VeiculoDTO> resultado = veiculoService.atualizar(veiculo);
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
            TemaOficina.mostrarAviso(this, "Selecione um veículo na tabela para excluir.");
            return;
        }
        boolean confirmado = TemaOficina.confirmar(
                this,
                "Tem certeza que deseja excluir o veículo placa " + txtPlaca.getText() + " (código " + codigo + ")?",
                "Confirmar Exclusão"
        );
        if (!confirmado) {
            return;
        }
        ResultadoOperacaoDTO<Void> resultado = veiculoService.excluir(codigo.intValue());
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
        modeloTabela.setRowCount(0);

        if ("Código".equals(tipo)) {
            Integer cod = TemaOficina.converterInteiro(termo);
            if (cod == null) {
                TemaOficina.mostrarErro(this, "Informe um código numérico válido.");
                return;
            }
            ResultadoOperacaoDTO<VeiculoDTO> res = veiculoService.buscarPorCodigo(cod.intValue());
            if (res.isSucesso() && res.getDados() != null) {
                adicionarLinhaTabela(res.getDados());
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        } else if ("Placa".equals(tipo)) {
            ResultadoOperacaoDTO<VeiculoDTO> res = veiculoService.buscarPorPlaca(termo);
            if (res.isSucesso() && res.getDados() != null) {
                adicionarLinhaTabela(res.getDados());
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        } else {
            ResultadoOperacaoDTO<List<VeiculoDTO>> res = veiculoService.buscarPorCpfProprietario(termo);
            if (res.isSucesso() && res.getDados() != null) {
                for (VeiculoDTO v : res.getDados()) {
                    adicionarLinhaTabela(v);
                }
            } else {
                TemaOficina.mostrarAviso(this, res.getMensagem());
            }
        }
    }

    private void acaoListarDoCliente() {
        ClienteDTO cliente = (ClienteDTO) cmbFiltroCliente.getSelectedItem();
        if (cliente == null) {
            TemaOficina.mostrarAviso(this, "Selecione um cliente.");
            return;
        }
        modeloTabela.setRowCount(0);
        ResultadoOperacaoDTO<List<VeiculoDTO>> res = veiculoService.listarPorCliente(cliente.getCodigo());
        if (res.isSucesso() && res.getDados() != null) {
            for (VeiculoDTO v : res.getDados()) {
                adicionarLinhaTabela(v);
            }
        } else {
            TemaOficina.mostrarAviso(this, res.getMensagem());
        }
    }

    private void carregarTabelaTodos() {
        modeloTabela.setRowCount(0);
        List<VeiculoDTO> lista = veiculoService.listarTodos();
        for (VeiculoDTO v : lista) {
            adicionarLinhaTabela(v);
        }
    }

    private void adicionarLinhaTabela(VeiculoDTO v) {
        modeloTabela.addRow(new Object[] {
            v.getCodigo(),
            v.getPlaca(),
            v.getMarca(),
            v.getModelo(),
            v.getAnoFabricacao(),
            v.getCor(),
            v.getQuilometragemAtual(),
            v.getCliente().getNomeCompleto(),
            v.getCliente().getCpf(),
            v.getCliente().getTelefone()
        });
    }

    private void preencherFormularioDaSelecao() {
        int linha = tabelaVeiculos.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int codigo = Integer.parseInt(String.valueOf(modeloTabela.getValueAt(linha, 0)));
        ResultadoOperacaoDTO<VeiculoDTO> res = veiculoService.buscarPorCodigo(codigo);
        if (!res.isSucesso() || res.getDados() == null) {
            return;
        }
        VeiculoDTO v = res.getDados();
        txtCodigo.setText(String.valueOf(v.getCodigo()));
        txtPlaca.setText(v.getPlaca());
        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtAno.setText(String.valueOf(v.getAnoFabricacao()));
        txtCor.setText(v.getCor());
        txtQuilometragem.setText(String.valueOf(v.getQuilometragemAtual()));

        for (int i = 0; i < cmbProprietario.getItemCount(); i++) {
            ClienteDTO item = cmbProprietario.getItemAt(i);
            if (item != null && item.getCodigo() == v.getCliente().getCodigo()) {
                cmbProprietario.setSelectedIndex(i);
                break;
            }
        }
    }

    private void limparFormulario() {
        txtCodigo.setText("");
        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        TemaOficina.limparCampoMascarado(txtAno);
        txtCor.setText("");
        txtQuilometragem.setText("");
        tabelaVeiculos.clearSelection();
    }
}
