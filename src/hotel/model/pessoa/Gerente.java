package hotel.model.pessoa;

/**
 * Representa um Gerente do hotel.
 * Herda todos os atributos e comportamentos de Funcionário,
 * adicionando seotr de responsabilidade e bonificação salarial.
 */
public class Gerente extends Funcionario {
    private static final long serialVersionUID = 1L;

    private String setor;
    private double bonificacao;

    // Construtor Padrão
    public Gerente() {}

    // Contrutor Essencial
    public Gerente(String nome, String cpf, String matricula, String login, String senha, double salario, String setor) {
        super(nome, cpf, matricula, login, senha, salario);
        this.setor = setor;
        this.bonificacao = 0.0;
    }

    // Construtor Completo
    public Gerente(String nome, String cpf, String matricula, String login, String senha, double salario, String setor, double bonificacao) {
        super(nome, cpf, matricula, login, senha, salario);
        this.setor = setor;
        this.bonificacao = bonificacao;
    }

    // --- GETTERS E SETTERS ---

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public double getBonificacao() {
        return bonificacao;
    }
    public void setBonificacao(double bonificacao) {
        this.bonificacao = bonificacao;
    }

    // --- MÉTODO DE NEGÓCIO ---

    public double getSalarioTotal() {
        return getSalario() + bonificacao;
    }

    // --- IMPLEMENTAÇÃO DO MÉTODO ABSTRATO ---

    @Override
    public String getDadosFormatados() {
        String emailStr = (getEmail() != null && !getEmail().isEmpty()) ? getEmail() : "Não informado";
        String telStr = (getTelefone() != null && !getTelefone().isEmpty()) ? getTelefone() : "Não informado";
        String setorStr = (setor != null && !setor.isEmpty()) ? setor : "Geral";
        return String.format(
                "GERENTE [Matrícula: %s | Setor: %s]\n" +
                        "  Nome: %s\n" +
                        "  CPF: %s\n" +
                        "  E-mail: %s\n" +
                        "  Telefone: %s\n" +
                        "  Login: %s\n" +
                        "  Salário Base: R$ %.2f\n" +
                        "  Bonificação: R$ %.2f" +
                        "  Salário Total: R$ %.2f",
                getMatricula(), setorStr, getNome(), getCpf(), emailStr, telStr, getLogin(), getSalario(), bonificacao, getSalarioTotal()
        );
    }

}
