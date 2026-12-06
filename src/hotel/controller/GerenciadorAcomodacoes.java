package hotel.service;

import hotel.exception.CapacidadeExcedidaException;
import hotel.exception.QuartoOcupadoException;
import hotel.model.acomodacao.Acomodacao;
import java.io.*;


public class GerenciadorAcomodacoes {

    private Acomodacao[] acomodacoes;
    private int quantidade;
    private static final String ARQUIVO_DADOS = "dados/acomodacoes.dat";
    // capacidade para até 30 quartos
    public GerenciadorAcomodacoes() {
        this(30);
    }

    // Construtor parametrizado
    public GerenciadorAcomodacoes(int capacidadeMaxima) {
        this.acomodacoes = new Acomodacao[capacidadeMaxima];
        this.quantidade = 0;
        carregarDados();
    }

    // Cadastra uma nova acomodação no vetor (impede número duplicado e vetor cheio)
    public boolean cadastrarAcomodacao(Acomodacao nova) {
        if (nova == null || this.quantidade >= this.acomodacoes.length) {
            return false;
        }
        if (buscarPorNumero(nova.getNumero()) != null) {
            return false; // Já existe um quarto com esse número
        }
        this.acomodacoes[this.quantidade] = nova;
        this.quantidade++;
        salvarDados();
        return true;
    }

    // Busca uma acomodação específica pelo número
    public Acomodacao buscarPorNumero(int numero) {
        for (int i = 0; i < this.quantidade; i++) {
            if (this.acomodacoes[i].getNumero() == numero) {
                return this.acomodacoes[i];
            }
        }
        return null;
    }

    // Retorna um vetor apenas com os quartos cadastrados (evita posições null na GUI)
    public Acomodacao[] listarTodas() {
        Acomodacao[] lista = new Acomodacao[this.quantidade];
        for (int i = 0; i < this.quantidade; i++) {
            lista[i] = this.acomodacoes[i];
        }
        return lista;
    }

    // Retorna apenas os quartos disponiveis para reserva
    public Acomodacao[] listarDisponiveis() {
        int contDisponiveis = 0;
        for (int i = 0; i < this.quantidade; i++) {
            if (this.acomodacoes[i].isDisponivel()) {
                contDisponiveis++;
            }
        }

        Acomodacao[] disponiveis = new Acomodacao[contDisponiveis];
        int index = 0;
        for (int i = 0; i < this.quantidade; i++) {
            if (this.acomodacoes[i].isDisponivel()) {
                disponiveis[index++] = this.acomodacoes[i];
            }
        }
        return disponiveis;
    }

    // Reajusta o valor base da diária (uso exclusivo do Gerente na GUI)
    public boolean atualizarValorBase(int numero, double novoValorBase) {
        Acomodacao quarto = buscarPorNumero(numero);
        if (quarto != null && novoValorBase > 0) {
            quarto.setValorBase(novoValorBase);
            salvarDados();
            return true;
        }
        return false;
    }

    // Remove um quarto do vetor (se não estiver ocupado) e reorganiza as posições
    public boolean removerAcomodacao(int numero) {
        for (int i = 0; i < this.quantidade; i++) {
            if (this.acomodacoes[i].getNumero() == numero) {
                if (this.acomodacoes[i].isOcupado()) {
                    return false; // Não permite excluir quarto com hóspede ativo
                }
                // Desloca os elementos seguintes para a esquerda para não deixar buraco no vetor
                for (int j = i; j < this.quantidade - 1; j++) {
                    this.acomodacoes[j] = this.acomodacoes[j + 1];
                }
                this.acomodacoes[this.quantidade - 1] = null;
                this.quantidade--;
                salvarDados();
                return true;
            }
        }
        return false;
    }

    // CHECK-IN: Ocupa o quarto e valida capacidade/disponibilidade
    public void realizarCheckIn(int numeroQuarto, int quantidadeHospedes)
            throws QuartoOcupadoException, CapacidadeExcedidaException {
        Acomodacao quarto = buscarPorNumero(numeroQuarto);
        if (quarto != null) {
            quarto.reservar(quantidadeHospedes);
            salvarDados();
        }
    }

    //  CHECK-OUT: Calcula o valor total polimórfico + imposto e libera o quarto
    public double realizarCheckOut(int numeroQuarto, int quantidadeDias) {
        Acomodacao quarto = buscarPorNumero(numeroQuarto);
        if (quarto != null && quarto.isOcupado() && quantidadeDias > 0) {
            double valorTotal = quarto.calcularValorTotalEstadia(quantidadeDias);
            quarto.liberar();
            salvarDados();
            return valorTotal;
        }
        return 0.0;
    }

    public int getQuantidade() {
        return quantidade;
    }
    private void salvarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            oos.writeObject(listarTodas());
        } catch (IOException e) {
            System.err.println("Erro ao gravar acomodações: " + e.getMessage());
        }
    }

    private void carregarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            Acomodacao[] salvas = (Acomodacao[]) ois.readObject();
            int limite = Math.min(salvas.length, this.acomodacoes.length);
            for (int i = 0; i < limite; i++) {
                this.acomodacoes[i] = salvas[i];
            }
            this.quantidade = limite;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar acomodações: " + e.getMessage());
        }
    }
}