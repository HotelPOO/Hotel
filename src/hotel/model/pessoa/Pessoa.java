package hotel.model.pessoa;

import java.io.Serializable;

/**
 * Classe abstrata base para representar pessoas no sistema.
 * Serve como molde para Hospede, Fincopnário e Gerente.
 */
public abstract class Pessoa implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String cpf;
    private String email;
    private String telefone;

    // Contrutor Padrão (vazio)
    public Pessoa() {}

    // Contrutor Essencial (apenas os campos obrigatórios)
    public Pessoa(String nome, String cpf) {
        this.nome = nome;
        this.cpf = cpf;
    }

    // Construtor Completo
    public Pessoa(String nome, String cpf, String email, String telefone) {
        this(nome, cpf);
        this.email = email;
        this.telefone = telefone;
    }

    // --- GETTERS AND SETTERS ---

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    // Método abstrato que torna obrigatória a implementação de uma formatação de dados em String
    public abstract String getDadosFormatados();

    @Override
    public String toString() {
        return getDadosFormatados();
    }
}
