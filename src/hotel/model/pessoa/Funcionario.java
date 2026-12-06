package hotel.model.pessoa;

import hotel.util.CriptografiaUtil;

/**
 * Representa um funcionário do hotel.
 * Herda os atributos básicos de Pessoa e adiciona credenciais de acesso,
 * matrícula e dados salariais.
 */
public class Funcionario extends Pessoa {
    private static final long serialVersionUID = 1L;

    private String matricula;
    private String login;
    private String senha;
    private double salario;

    // Construtor Padrão
    public Funcionario() {}

    // Construtor Essencial
    public Funcionario(String nome, String cpf, String matricula, String login, String senha, double salario) {
        super(nome, cpf);
        this.matricula = matricula;
        this.login = login;
        this.senha = CriptografiaUtil.hashSenha(senha);
        this.salario = salario;
    }

    public Funcionario(String nome, String cpf, String email, String telefone, String matricula, String login, String senha, double salario) {
        super(nome, cpf, email, telefone);
        this.matricula = matricula;
        this.login = login;
        this.senha = CriptografiaUtil.hashSenha(senha);
        this.salario = salario;
        }

    // --- GETTERS E SETTERS ---

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    // --- MÉTODO DE NEGÓCIO ---

    /**
     * Valida se as credenciais informadas coincidem com as do funcionário.
     */
    public boolean autenticar(String login, String senha) {
        if (this.login == null || this.senha == null) {
            return false;
        }
        String senhaHash = CriptografiaUtil.hashSenha(senha);
        return this.login.equals(login) && this.senha.equals(senhaHash);
    }

    // --- IMPLEMENTAÇÃO DO MÉTODO ABSTRATO ---

    @Override
    public String getDadosFormatados() {
        String emailStr = (getEmail() != null && !getEmail().isEmpty()) ? getEmail() : "Não informado";
        String telStr = (getTelefone() != null && !getTelefone().isEmpty()) ? getTelefone() : "Não informado";

        return String.format(
            "FUNCIONÁRIO [Matrícula: %s]\n" +
            "  Nome: %s\n" +
            "  CPF: %s\n" +
            "  E-mail: %s\n" +
            "  Telefone: %s\n" +
            "  Login: %s\n" +
            "  Salário: R$ %.2f",
                matricula, getNome(), getCpf(), emailStr, telStr, login, salario
        );
    }
}
