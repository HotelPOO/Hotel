package hotel.model.reserva;

import hotel.model.acomodacao.Acomodacao;
import hotel.model.pessoa.Hospede;
import java.io.Serializable;
import java.time.LocalDate;

public class Reserva implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Hospede hospede;
    private Acomodacao acomodacao;
    private LocalDate dataCheckIn;
    private LocalDate dataCheckOut;
    private int quantidadeHospedes;
    private boolean ativa;
    private boolean checkInRealizado;
    private double valorTotalPago;

    public Reserva(int id, Hospede hospede, Acomodacao acomodacao, 
                   LocalDate dataCheckIn, LocalDate dataCheckOut, int quantidadeHospedes) {
        this.id = id;
        this.hospede = hospede;
        this.acomodacao = acomodacao;
        this.dataCheckIn = dataCheckIn;
        this.dataCheckOut = dataCheckOut;
        this.quantidadeHospedes = quantidadeHospedes;
        this.ativa = true;
        this.checkInRealizado = false;
        this.valorTotalPago = 0.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Hospede getHospede() { return hospede; }
    public void setHospede(Hospede hospede) { this.hospede = hospede; }

    public Acomodacao getAcomodacao() { return acomodacao; }
    public void setAcomodacao(Acomodacao acomodacao) { this.acomodacao = acomodacao; }

    public LocalDate getDataCheckIn() { return dataCheckIn; }
    public void setDataCheckIn(LocalDate dataCheckIn) { this.dataCheckIn = dataCheckIn; }

    public LocalDate getDataCheckOut() { return dataCheckOut; }
    public void setDataCheckOut(LocalDate dataCheckOut) { this.dataCheckOut = dataCheckOut; }

    public int getQuantidadeHospedes() { return quantidadeHospedes; }
    public void setQuantidadeHospedes(int quantidadeHospedes) { this.quantidadeHospedes = quantidadeHospedes; }

    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public boolean isCheckInRealizado() { return checkInRealizado; }
    public void setCheckInRealizado(boolean checkInRealizado) { this.checkInRealizado = checkInRealizado; }

    public double getValorTotalPago() { return valorTotalPago; }
    public void setValorTotalPago(double valorTotalPago) { this.valorTotalPago = valorTotalPago; }

    @Override
    public String toString() {
        String status = checkInRealizado ? "[HOSPEDADO]" : "[RESERVADO]";
        return String.format("Reserva #%d %s - Quarto %d | Hóspede: %s (%s a %s)",
                id, status, acomodacao.getNumero(), hospede.getNome(), dataCheckIn, dataCheckOut);
    }
}
