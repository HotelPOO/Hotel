package hotel.model.pessoa;

/**
 * Representa um hóspede no sistema do hotel.
 * Herda os atributos básicos de Pessoa e adiciona dados específicos de hospedagem.
 */
public class Hospede extends Pessoa {
    private static final long serialVersionUID = 1L;

    private int codigoHospede;
    private String endereco;

    // Construtor Padrão
    public Hospede() {}

    // Construtor Essencial
    public Hospede(String nome, String cpf, int codigoHospede) {
        super(nome, cpf);
        this.codigoHospede = codigoHospede;
    }

    // Construtor Completo
    public Hospede(String nome, String cpf, String email, String telefone, int codigoHospede, String endereco) {
        super(nome, cpf, email, telefone);
        this.codigoHospede = codigoHospede;
        this.endereco = endereco;
    }

    public int getCodigoHospede() {
        return codigoHospede;
    }

    public void setCodigoHospede(int codigoHospede) {
        this.codigoHospede = codigoHospede;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    @Override
    public String getDadosFormatados() {
        String emailStr = (getEmail() != null && !getEmail().isEmpty()) ? getEmail() : "Não informado";
        String telStr = (getTelefone() != null && !getTelefone().isEmpty()) ? getTelefone() : "Não informado";
        String endStr = (getEndereco() != null && !getEndereco().isEmpty()) ? getEndereco() : "Não informado";

        return String.format(
            "HÓSPEDE [#%d]\n" +
            "  Nome: %s\n" +
            "  CPF: %s\n" +
            "  E-mail: %s\n" +
            "  Telefone: %s\n" +
            "  Endereço: %s\n",
                codigoHospede, getNome(), getCpf(), emailStr, telStr, endStr
        );
    }
}
