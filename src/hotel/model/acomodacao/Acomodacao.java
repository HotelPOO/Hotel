package hotel.model.acomodacao;

import hotel.exception.CapacidadeExcedidaException;
import hotel.exception.QuartoOcupadoException;
import hotel.interfaces.Reservavel;
import hotel.interfaces.Taxavel;
import java.io.Serializable;

public abstract class Acomodacao implements Reservavel, Taxavel, Serializable {
    private static final long serialVersionUID = 1L;
    private int numero;
    private int capacidadeMaxima;
    private double valorBase;
    private boolean ocupado;
    private int hospedesAtuais;

    public Acomodacao(int numero, int capacidadeMaxima, double valorBase) {
        this.numero = numero;
        this.capacidadeMaxima = capacidadeMaxima;
        this.valorBase = valorBase;
        this.ocupado = false;
        this.hospedesAtuais = 0;
    }

    public abstract double calcularValorDiaria();


    public double calcularValorTotalEstadia(int quantidadeDias) {
        double subtotal = calcularValorDiaria() * quantidadeDias;
        double imposto = calcularImposto(quantidadeDias);
        return subtotal + imposto;
    }

    @Override
    public double calcularImposto(int quantidadeDias) {
        return (calcularValorDiaria() * quantidadeDias) * 0.05;
    }

    @Override
    public boolean isDisponivel() {
        return !this.ocupado;
    }

    @Override
    public void reservar(int quantidadeHospedes) throws QuartoOcupadoException, CapacidadeExcedidaException {
        if (this.ocupado) {
            throw new QuartoOcupadoException("A acomodação nº " + this.numero + " já está ocupada.");
        }
        if (quantidadeHospedes <= 0 || quantidadeHospedes > this.capacidadeMaxima) {
            throw new CapacidadeExcedidaException(
                    "Quantidade de hóspedes (" + quantidadeHospedes + ") inválida ou acima do limite ("
                            + this.capacidadeMaxima + ") para o quarto nº " + this.numero + "."
            );
        }
        this.hospedesAtuais = quantidadeHospedes;
        this.ocupado = true;
    }

    @Override
    public void liberar() {
        this.ocupado = false;
        this.hospedesAtuais = 0;
    }

    public int getNumero() {
        return numero;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public double getValorBase() {
        return valorBase;
    }

    public void setValorBase(double valorBase) {
        if (valorBase > 0) {
            this.valorBase = valorBase;
        }
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public int getHospedesAtuais() {
        return hospedesAtuais;
    }

    @Override
    public String toString() {
        String status = ocupado ? "Ocupado (" + hospedesAtuais + " hóspedes)" : "Disponível";
        return "Quarto " + numero + " | Cap. Máx: " + capacidadeMaxima
                + " | Diária: R$ " + String.format("%.2f", calcularValorDiaria())
                + " | Status: " + status;
    }
}