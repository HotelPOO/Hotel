package hotel.util;

import hotel.model.pessoa.Pessoa;
import java.io.*;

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
            redimensionar();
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

}
