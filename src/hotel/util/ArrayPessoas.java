package hotel.util;

import hotel.model.pessoa.Pessoa;
import java.io.*;

/**
 * Estrutura de dados customizada para encapsular o vetor nativo de Pessoa[].
 */
public class ArrayPessoas implements Serializable {
    private static final long serialVersionUID = 1L;

    private Pessoa[] elementos;
    private int quantidade;

    private static final int CAPACIDADE_PADRAO = 50;

    // Inicializador Padrão
    public ArrayPessoas() {
        this(CAPACIDADE_PADRAO);
    }

    public ArrayPessoas(int capacidadeInicial) {
        if (capacidadeInicial <= 0) {
            capacidadeInicial = CAPACIDADE_PADRAO;
        }
        this.elementos = new Pessoa[capacidadeInicial];
        this.quantidade = 0;
    }

    // --- REDIMENSIONAMENTO DINÂMICO ---

    private void redimencionar() {
        int novoTamanho = elementos.length * 2;
        Pessoa[] novoVetor = new Pessoa[novoTamanho];
        System.arraycopy(elementos, 0, novoVetor, 0, elementos.length);
        this.elementos = novoVetor;
    }

    private void encolher() {
        int novoTamanho = elementos.length / 2;
        Pessoa[] novoVetor = new Pessoa[novoTamanho];
        System.arraycopy(elementos, 0, novoVetor, 0, quantidade);
        this.elementos = novoVetor;
    }

    // --- OPERAÇÕES DO VETOR ---

    public void adicionar(Pessoa pessoa) {
        if (quantidade == elementos.length) {
            redimencionar();
        }
        elementos[quantidade] = pessoa;
        quantidade++;
    }

    public Pessoa obter(int i) {
        if (i < 0 || i >= quantidade) {
            throw new IndexOutOfBoundsException("Índice inválido: " + i);
        }
        return elementos[i];
    }

    public boolean remover(int index) {
        if (index < 0 || index >= quantidade) {
            return false;
        }

        // Desloca elementos para a esquerda para preencher a lacuna
        for (int i = index; i < quantidade -1; i++) {
            elementos[i] = elementos[i + 1];
        }
        elementos[quantidade - 1] = null;
        quantidade--;

        // Encolhimento inteligente: se a ocupação cair para 25% ou menos, reduz pela metade
        if (quantidade > 0 && quantidade <= elementos.length / 4 && elementos.length / 2 >= CAPACIDADE_PADRAO) {
            encolher();
        }

        return true;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public int getCapacidadeAtual() {
        return elementos.length;
    }

    public Pessoa[] toArray() {
        Pessoa[] copia = new Pessoa[quantidade];
        System.arraycopy(elementos, 0, copia, 0, quantidade);
        return copia;
    }

    // --- PERSISTENCIA EM ARQUIVO (SERIALIZACAO) ---

    public void salvarEmArquivo(String caminhoArquivo) throws IOException {
        File arq = new File(caminhoArquivo);
        if (arq.getParentFile() != null) {
            arq.getParentFile().mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(arq))) {
            out.writeObject(this);
        }
    }

    public static ArrayPessoas carregarDeArquivo(String caminhoArquivo) throws IOException, ClassNotFoundException {
        File arq = new File(caminhoArquivo);
        if (!arq.exists()) {
            return new ArrayPessoas();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arq))) {
            return (ArrayPessoas) in.readObject();
        }
    }

}
