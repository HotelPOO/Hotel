package hotel.view;

import hotel.controller.GerenciadorAcomodacoes;
import hotel.controller.GerenciadorPessoas;
import hotel.controller.GerenciadorReservas;
import hotel.model.pessoa.Funcionario;
import hotel.model.pessoa.Pessoa;

import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame {

    private GerenciadorPessoas gerPessoas;
    private GerenciadorAcomodacoes gerAcomodacoes;
    private GerenciadorReservas gerReservas;

    private JTextField txtLogin;
    private JPasswordField txtSenha;

    public TelaLogin(GerenciadorPessoas gerPessoas, GerenciadorAcomodacoes gerAcomodacoes, GerenciadorReservas gerReservas) {
        super("Login - Sistema de Gestão Hoteleira");
        this.gerPessoas = gerPessoas;
        this.gerAcomodacoes = gerAcomodacoes;
        this.gerReservas = gerReservas;

        configurarJanela();
        montarComponentes();
    }

    private void configurarJanela() {
        setSize(380, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void montarComponentes() {
        JLabel lblTitulo = new JLabel("Acesso ao Sistema do Hotel", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel painelCampos = new JPanel(new GridLayout(2, 2, 8, 8));
        painelCampos.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        txtLogin = new JTextField();
        txtSenha = new JPasswordField();

        painelCampos.add(new JLabel("Usuário (Login):"));
        painelCampos.add(txtLogin);
        painelCampos.add(new JLabel("Senha:"));
        painelCampos.add(txtSenha);

        add(painelCampos, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnEntrar = new JButton("Entrar");
        JButton btnSair = new JButton("Sair");

        getRootPane().setDefaultButton(btnEntrar);

        btnEntrar.addActionListener(e -> autenticar());
        btnSair.addActionListener(e -> System.exit(0));

        painelBotoes.add(btnEntrar);
        painelBotoes.add(btnSair);

        add(painelBotoes, BorderLayout.SOUTH);
    }

    private void autenticar() {
        String loginDigitado = txtLogin.getText().trim();
        String senhaDigitada = new String(txtSenha.getPassword());

        if (loginDigitado.isEmpty() || senhaDigitada.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o login e a senha.", "Campos Vazios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Pessoa usuarioAutenticado = gerPessoas.login(loginDigitado, senhaDigitada);
            if (usuarioAutenticado instanceof Funcionario) {
                dispose();
                new TelaPrincipal(usuarioAutenticado, gerPessoas, gerAcomodacoes, gerReservas).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Acesso restrito a funcionários cadastrados.", "Falha na Autenticação", JOptionPane.ERROR_MESSAGE);
                txtSenha.setText("");
                txtLogin.requestFocus();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Autenticação", JOptionPane.ERROR_MESSAGE);
            txtSenha.setText("");
            txtLogin.requestFocus();
        }
    }
}
