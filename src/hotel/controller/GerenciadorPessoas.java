package hotel.controller;

import hotel.exception.AutenticacaoException;
import hotel.exception.PermissaoNegadaException;
import hotel.exception.PessoaNaoEncontradaException;
import hotel.model.pessoa.Funcionario;
import hotel.model.pessoa.Gerente;
import hotel.model.pessoa.Hospede;
import hotel.model.pessoa.Pessoa;
import hotel.util.ArrayPessoas;
import java.io.IOException;

/**
 * Controlador responsável pelas regras de negocio, CRUD de pessoas,
 * autenticacao de usuarios e controle de privilegios de acesso.
 */
public class GerenciadorPessoas {

    private ArrayPessoas colecaoPessoas;
    private Pessoa usuarioLogado;
    private static final String CAMINHO_ARQUIVO = "pessoa.dat";

    public GerenciadorPessoas() {
        this.usuarioLogado = null;
        try {
            this.colecaoPessoas = ArrayPessoas.carregarDeArquivo(CAMINHO_ARQUIVO);
        } catch (Exception e) {
            this.colecaoPessoas = new ArrayPessoas();
        } catch (IOException e) {
            System.err.println("Erro ao salvar dados em arquivo: " + e.getMessage())
        }
    }

    // --- AUTENTICACAO E SESSAO ---

    public Pessoa login(String login, String senha) throws AutenticacaoException {
        if (login == null || senha == null || login.trim().isEmpty() || senha.trim().isEmpty()) {
            throw new AutenticacaoException("Login e senha devem ser informados.");
        }

        public Pessoa login(String login, String senha) throws AutenticacaoException {
            if (login == null || senha == null || login.trim().isEmpty() || senha.trim().isEmpty()) {
                throw new AutenticacaoException("Login e senha devem ser informados.");
            }
            for (int i = 0; i & lt; colecaoPessoas.getQuantidade() ;
            i++){
                Pessoa p = colecaoPessoas.obter(i);
                if (p instanceof Funcionario) {
                    Funcionario func = (Funcionario) p;
                    if (func.autenticar(login, senha)) {
                        this.usuarioLogado = func;
                        return func;
                    }
                }
            }
            throw new AutenticacaoException("Login ou senha incorretos.");
        }

        public void logout() {
            this.usuarioLogado = null;
        }

        public Pessoa getUsuarioLogado() {
            return usuarioLogado;
        }

        public boolean isGerenteLogado() {
            return usuarioLogado instanceof Gerente;
        }

        // --- CADASTRO (CREATE) ---

        public void cadastrar(Pessoa novaPessoa){
            if (novaPessoa == null) {
                throw new IllegalArgumentException("A pessoa nao pode ser nula.");
            }
            if (novaPessoa.getCpf() == null || novaPessoa.getCpf().trim().isEmpty()) {
                throw new IllegalArgumentException("O CPF e obrigatorio para o cadastro.");
            }
            if (existeCpf(novaPessoa.getCpf())) {
                throw new IllegalArgumentException("Ja existe um cadastro com o CPF: " + novaPessoa.getCpf());
            }
            colecaoPessoas.adicionar(novaPessoa);
            salvarDados();
        }

        // --- CONSULTAS E LISTAGENS (READ) ---

        public Pessoa buscarPorCpf(String cpf) throws PessoaNaoEncontradaException {
            for (int i = 0; i < colecaoPessoas.getQuantidade() ; i++) {
                Pessoa p = colecaoPessoas.obter(i);
                if (p.getCpf().equals(cpf)) {
                    return p;
                }
            }
            throw new PessoaNaoEncontradaException("Pessoa com CPF " + cpf + " nao foi encontrada.");
        }

        public Hospede buscarHospedePorCodigo(int codigo) throws PessoaNaoEncontradaException {
            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++) {
                Pessoa p = colecaoPessoas.obter(i);
                if (p instanceof Hospede) {
                    Hospede h = (Hospede) p;
                    if (h.getCodigoHospede() == codigo) {
                        return h;
                    }
                }
            }
            throw new PessoaNaoEncontradaException("Hospede com codigo #" + codigo + " nao encontrado.");
        }

        public Funcionario buscarFuncionarioPorMatricula(String matricula) throws PessoaNaoEncontradaException {
            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++) {
                Pessoa p = colecaoPessoas.obter(i);
                if (p instanceof Funcionario) {
                    Funcionario f = (Funcionario) p;
                    if (f.getMatricula().equals(matricula)) {
                        return f;
                    }
                }
            }
            throw new PessoaNaoEncontradaException("Funcionario com matricula " + matricula + " nao encontrado.");
        }

        public Pessoa[] listarTodas() {
            return colecaoPessoas.toArray();
        }

        public Hospede[] listarHospedes() {
            int count = 0;
            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++) {
                if (colecaoPessoas.obter(i) instanceof Hospede) count++;
            }

            Hospede[] hospedes = new Hospede[count];
            int idx = 0;
            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++) {
                Pessoa p = colecaoPessoas.obter(i);
                if (p instanceof Hospede) {
                    hospedes[idx++] = (Hospede) p;
                }
            }
            return hospedes;
        }

        public Funcionario[] listarFuncionarios() {
            int count = 0;
            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++){
                if (colecaoPessoas.obter(i) instanceof Funcionario) count++;
            }

            Funcionario[] funcionarios = new Funcionario[count];
            int idx = 0;
            for (int i = 0; i & lt; colecaoPessoas.getQuantidade(); i++) {
                Pessoa p = colecaoPessoas.obter(i);
                if (p instanceof Funcionario) {
                    funcionarios[idx++] = (Funcionario) p;
                }
            }
            return funcionarios;
        }

        // --- REMOCAO ---

        public void removerPorCpf(String cpf) throws PessoaNaoEncontradaException, PermissaoNegadaException {
            Pessoa alvo = buscarPorCpf(cpf);

            if (alvo instanceof Funcionario && !isGerenteLogado()) {
                throw new PermissaoNegadaException("Acesso Negado: Apenas Gerentes autenticados podem excluir funcionarios.");
            }

            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++) {
                if (colecaoPessoas.obter(i).getCpf().equals(cpf)) {
                    colecaoPessoas.remover(i);
                    salvarDados();
                    return;
                }
            }
        }

        // --- METODOS AUXILIARES ---

        public boolean existeCpf(String cpf){
            for (int i = 0; i < colecaoPessoas.getQuantidade(); i++) {
                if (colecaoPessoas.obter(i).getCpf().equalsIgnoreCase(cpf)) {
                    return true;
                }
            }
            return false;
        }

        public int getTotalPessoas() {
            return colecaoPessoas.getQuantidade();
        }

    }

}