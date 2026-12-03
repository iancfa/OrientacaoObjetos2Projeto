package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SobreWindow extends JDialog {
    public SobreWindow(Frame dono) {
        super(dono, "Sobre o Sistema", true);
        setResizable(true);

        JPanel raiz = new JPanel(new BorderLayout(14, 14));
        raiz.setBackground(TemaOficina.FUNDO_PRINCIPAL);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel card = TemaOficina.criarCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titulo = new JLabel("Sistema de Gestão de Oficina Mecânica");
        titulo.setFont(TemaOficina.FONTE_TITULO);
        titulo.setForeground(TemaOficina.COR_PRIMARIA);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(titulo, gbc);

        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridy = 1;
        card.add(TemaOficina.criarLabelCampo("UTFPR - Campus Ponta Grossa  |  Tecnologia em ADS (3º Período)"), gbc);

        gbc.gridy = 2;
        card.add(TemaOficina.criarLabelCampo("Disciplina: Orientação a Objetos 2"), gbc);

        gbc.gridy = 3;
        card.add(TemaOficina.criarLabelCampo("Arquitetura em Camadas: GUI  ->  Service  ->  DAO  ->  MySQL / XAMPP"), gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(4, 0, 2, 0);
        card.add(TemaOficina.criarLabelCampo("Recursos: Java Swing + FlatLaf Dark, JDBC, Threads, Enums, Logs e XLS"), gbc);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        JButton btnFechar = TemaOficina.criarBotaoPrimario("Fechar");
        btnFechar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        rodape.add(btnFechar);

        raiz.add(card, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);

        pack();
        int largura = Math.max(getWidth() + 30, 620);
        int altura = Math.max(getHeight() + 16, 290);
        setMinimumSize(new Dimension(560, 270));
        setSize(largura, altura);
        setLocationRelativeTo(dono);
    }
}
