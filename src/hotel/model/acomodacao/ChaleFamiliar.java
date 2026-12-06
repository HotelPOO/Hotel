package hotel.model.acomodacao;

public class ChaleFamiliar extends Acomodacao {

    private double taxaPorHospedeExtra;

    public ChaleFamiliar(int numero, int capacidadeMaxima, double valorBase, double taxaPorHospedeExtra) {
        super(numero, capacidadeMaxima, valorBase);
        this.taxaPorHospedeExtra = taxaPorHospedeExtra;
    }

    @Override
    public double calcularValorDiaria() {
        int hospedesAdicionais = Math.max(0, getHospedesAtuais() - 2);
        return getValorBase() + (hospedesAdicionais * this.taxaPorHospedeExtra);
    }

    public double getTaxaPorHospedeExtra() {
        return taxaPorHospedeExtra;
    }

    public void setTaxaPorHospedeExtra(double taxaPorHospedeExtra) {
        if (taxaPorHospedeExtra >= 0) {
            this.taxaPorHospedeExtra = taxaPorHospedeExtra;
        }
    }

    @Override
    public String toString() {
        return "[Chalé Familiar] " + super.toString() + " | Extra/Hóspede: R$ " + String.format("%.2f", taxaPorHospedeExtra);
    }
}