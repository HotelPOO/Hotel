package hotel.model.acomodacao;

public class QuartoStandard extends Acomodacao {

    public QuartoStandard(int numero, int capacidadeMaxima, double valorBase) {
        super(numero, capacidadeMaxima, valorBase);
    }

    @Override
    public double calcularValorDiaria() {
        return getValorBase();
    }

    @Override
    public String toString() {
        return "[Quarto Standard] " + super.toString();
    }
}