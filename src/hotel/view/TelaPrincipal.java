package hotel.view;

import hotel.controller.GerenciadorAcomodacoes;
import hotel.controller.GerenciadorPessoas;
import hotel.controller.GerenciadorReservas;
import hotel.model.pessoa.Gerente;
import hotel.model.pessoa.Pessoa;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    private Pessoa usuarioLogado;
    private GerenciadorPessoas gerPessoas;
    private GerenciadorAcomodacoes gerAcomodacoes;
    private GerenciadorReservas gerReservas;

    public TelaPrincipal(Pessoa usuarioLogado, GerenciadorPessoas gerPessoas,
                         GerenciadorAcomodacoes gerAcomodacoes, GerenciadorReservas gerReservas) {
        this.usuarioLogado = usuarioLogado;
        this.gerPessoas = gerPessoas;
        this.gerAcomodacoes = gerAcomodacoes;
        this.gerReservas = gerReservas;

        configurarJanela();
        inicializarComponentes();
    }

    private void configurarJanela() {
        String cargo = (usuarioLogado instanceof Gerente) ? "Gerente" : "Recepcionista";
        setTitle("Sistema Hotel - Usuário: " + usuarioLogado.getNome() + " [" + cargo + "]");
        setSize(980, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        String cargo = (usuarioLogado instanceof Gerente) ? "Gerente" : "Recepcionista";
        JLabel lblUsuario = new JLabel("Operador: " + usuarioLogado.getNome() + " (" + cargo + ")");
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnLogout = new JButton("Trocar Usuário / Sair");
        btnLogout.addActionListener(e -> {
            dispose();
            new TelaLogin(gerPessoas, gerAcomodacoes, gerReservas).setVisible(true);
        });

        painelTopo.add(lblUsuario);
        painelTopo.add(btnLogout);
        add(painelTopo, BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        FormularioCRUD crud = new FormularioCRUD(usuarioLogado, gerPessoas, gerAcomodacoes);
        PainelCheckOut painelCheckOut = new PainelCheckOut(gerPessoas, gerAcomodacoes, gerReservas);

        abas.addTab("Hóspedes & Funcionários (CRUD)", crud.criarPainelPessoas());
        abas.addTab("Acomodações & Tarifas (CRUD)", crud.criarPainelAcomodacoes());
        abas.addTab("Reservas, Check-in & Check-out", painelCheckOut);

        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() == painelCheckOut) {
                painelCheckOut.atualizarListaReservas();
            }
        });

        add(abas, BorderLayout.CENTER);
    }
}
