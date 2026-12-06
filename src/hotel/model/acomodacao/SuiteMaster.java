package hotel.model.acomodacao;

public class SuiteMaster extends Acomodacao {

    private double taxaLuxoSpa;

    public SuiteMaster(int numero, int capacidadeMaxima, double valorBase, double taxaLuxoSpa) {
        super(numero, capacidadeMaxima, valorBase);
        this.taxaLuxoSpa = taxaLuxoSpa;
    }

    @Override
    public double calcularValorDiaria() {
        return getValorBase() + this.taxaLuxoSpa;
    }

    public double getTaxaLuxoSpa() {
        return taxaLuxoSpa;
    }

    public void setTaxaLuxoSpa(double taxaLuxoSpa) {
        if (taxaLuxoSpa >= 0) {
            this.taxaLuxoSpa = taxaLuxoSpa;
        }
    }

    @Override
    public String toString() {
        return "[Suíte Master] " + super.toString() + " | Taxa Spa: R$ " + String.format("%.2f", taxaLuxoSpa);
    }
}