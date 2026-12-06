package hotel.controller;

import hotel.exception.AutenticacaoException;
import hotel.exception.PermissaoNegadaException;
import hotel.exception.PessoaNaoEncontradaException;
import hotel.model.pessoa.Funcionario;
import hotel.model.pessoa.Gerente;
import hotel.model.pessoa.Hospede;
import hotel.model.pessoa.Pessoa;

/**
 * Controlador responsável pelo armazenamento em vetor de objetos, CRUD de pessoas
 * e controle de autenticação e privilégios.
 */
public class GerenciadorPessoas {

    private Pessoa[] pessoas;
    private int totalPessoas;
    private Pessoa usuarioLogado;

}