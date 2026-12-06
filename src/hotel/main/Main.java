package hotel.main;

import hotel.controller.GerenciadorAcomodacoes;
import hotel.controller.GerenciadorPessoas;
import hotel.controller.GerenciadorReservas;
import hotel.model.pessoa.Gerente;
import hotel.view.TelaLogin;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GerenciadorPessoas gerPessoas = new GerenciadorPessoas();
            GerenciadorAcomodacoes gerAcomodacoes = new GerenciadorAcomodacoes(30);
            GerenciadorReservas gerReservas = new GerenciadorReservas(100, gerAcomodacoes);

            if (gerPessoas.listarFuncionarios().length == 0) {
                Gerente admin = new Gerente(
                        "Administrador",
                        "00000000000",
                        "MAT001",
                        "admin",
                        "1234",
                        5000.0,
                        "Administração"
                );
                gerPessoas.cadastrar(admin);
            }

            TelaLogin telaLogin = new TelaLogin(gerPessoas, gerAcomodacoes, gerReservas);
            telaLogin.setVisible(true);
        });
    }
}