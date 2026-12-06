package hotel.model.acomodacao;

public class QuartoPremium extends Acomodacao {

    public QuartoPremium(int numero, int capacidadeMaxima, double valorBase) {
        super(numero, capacidadeMaxima, valorBase);
    }

    @Override
    public double calcularValorDiaria() {
        return getValorBase() * 1.10;
    }

    @Override
    public String toString() {
        return "[Quarto Premium] " + super.toString();
    }
}