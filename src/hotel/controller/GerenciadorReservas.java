package hotel.controller;

import hotel.exception.CapacidadeExcedidaException;
import hotel.exception.DataInvalidaException;
import hotel.exception.QuartoOcupadoException;
import hotel.model.acomodacao.Acomodacao;
import hotel.model.reserva.Reserva;

import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GerenciadorReservas {

    private Reserva[] reservas;
    private int indice;
    private GerenciadorAcomodacoes gerAcomodacoes;
    private final String ARQUIVO_DADOS = "dados/reservas.dat";

    public GerenciadorReservas(int tamanhoMaximo, GerenciadorAcomodacoes gerAcomodacoes) {
        this.reservas = new Reserva[tamanhoMaximo];
        this.indice = 0;
        this.gerAcomodacoes = gerAcomodacoes;
        carregarDados();
    }

    private void salvarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            oos.writeObject(reservas);
            oos.writeInt(indice);
        } catch (IOException e) {
            System.err.println("Aviso: Não foi possível salvar o histórico de reservas: " + e.getMessage());
        }
    }

    private void carregarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            Reserva[] carregadas = (Reserva[]) ois.readObject();
            int indiceSalvo = ois.readInt();
            if (carregadas != null && carregadas.length <= this.reservas.length) {
                this.reservas = carregadas;
                this.indice = indiceSalvo;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Aviso: Iniciando repositório de reservas vazio (" + e.getMessage() + ")");
        }
    }

    public boolean verificarDisponibilidade(Acomodacao acomodacao, LocalDate inicio, LocalDate fim) {
        if (acomodacao == null) return false;

        Acomodacao atual = (gerAcomodacoes != null)
                ? gerAcomodacoes.buscarPorNumero(acomodacao.getNumero())
                : acomodacao;
        Acomodacao alvo = (atual != null) ? atual : acomodacao;

        for (int i = 0; i < indice; i++) {
            Reserva r = reservas[i];
            if (r != null && r.isAtiva() && r.getAcomodacao().getNumero() == alvo.getNumero()) {
                boolean conflito = inicio.isBefore(r.getDataCheckOut()) && fim.isAfter(r.getDataCheckIn());
                if (conflito) {
                    return false;
                }
            }
        }
        return true;
    }

    public void inserirReserva(Reserva novaReserva)
            throws DataInvalidaException, CapacidadeExcedidaException, QuartoOcupadoException {

        if (novaReserva.getDataCheckOut().isBefore(novaReserva.getDataCheckIn()) ||
            novaReserva.getDataCheckOut().isEqual(novaReserva.getDataCheckIn())) {
            throw new DataInvalidaException("A data de check-out deve ser posterior à data de check-in.");
        }

        if (novaReserva.getQuantidadeHospedes() <= 0 ||
            novaReserva.getQuantidadeHospedes() > novaReserva.getAcomodacao().getCapacidadeMaxima()) {
            throw new CapacidadeExcedidaException("Quantidade de hóspedes inválida ou acima da capacidade máxima da acomodação.");
        }

        if (!verificarDisponibilidade(novaReserva.getAcomodacao(), novaReserva.getDataCheckIn(), novaReserva.getDataCheckOut())) {
            throw new QuartoOcupadoException("A acomodação já possui reserva ativa para o período solicitado.");
        }

        if (indice < reservas.length) {
            reservas[indice] = novaReserva;
            indice++;
            salvarDados();
        } else {
            throw new RuntimeException("Limite máximo de armazenamento de reservas atingido.");
        }
    }

    public Reserva procurarReserva(int idReserva) {
        for (int i = 0; i < indice; i++) {
            if (reservas[i] != null && reservas[i].getId() == idReserva) {
                return reservas[i];
            }
        }
        return null;
    }

    public void alterarReserva(int idReserva, LocalDate novoInicio, LocalDate novoFim, int novosHospedes)
            throws DataInvalidaException, CapacidadeExcedidaException, QuartoOcupadoException {

        Reserva r = procurarReserva(idReserva);
        if (r != null && r.isAtiva()) {
            if (novoFim.isBefore(novoInicio) || novoFim.isEqual(novoInicio)) {
                throw new DataInvalidaException("Datas inválidas para alteração.");
            }
            if (novosHospedes <= 0 || novosHospedes > r.getAcomodacao().getCapacidadeMaxima()) {
                throw new CapacidadeExcedidaException("Quantidade de hóspedes inválida ou acima da capacidade máxima.");
            }

            r.setAtiva(false);
            boolean disponivel = verificarDisponibilidade(r.getAcomodacao(), novoInicio, novoFim);
            r.setAtiva(true);

            if (!disponivel) {
                throw new QuartoOcupadoException("Acomodação indisponível nas novas datas.");
            }

            r.setDataCheckIn(novoInicio);
            r.setDataCheckOut(novoFim);
            r.setQuantidadeHospedes(novosHospedes);
            salvarDados();
        }
    }

    public void cancelarReserva(int idReserva) {
        Reserva r = procurarReserva(idReserva);
        if (r != null && r.isAtiva()) {
            r.setAtiva(false);
            if (r.isCheckInRealizado() && gerAcomodacoes != null) {
                gerAcomodacoes.liberarQuarto(r.getAcomodacao().getNumero());
            }
            r.setCheckInRealizado(false);
            salvarDados();
        }
    }

    public void realizarCheckIn(int idReserva) throws QuartoOcupadoException, CapacidadeExcedidaException {
        Reserva r = procurarReserva(idReserva);
        if (r != null && r.isAtiva() && !r.isCheckInRealizado()) {
            if (gerAcomodacoes != null) {
                gerAcomodacoes.ocuparQuarto(r.getAcomodacao().getNumero(), r.getQuantidadeHospedes());
            } else {
                r.getAcomodacao().reservar(r.getQuantidadeHospedes());
            }
            r.setCheckInRealizado(true);
            salvarDados();
        }
    }

    public double realizarCheckOut(int idReserva) {
        Reserva r = procurarReserva(idReserva);
        if (r != null && r.isCheckInRealizado()) {
            long dias = ChronoUnit.DAYS.between(r.getDataCheckIn(), r.getDataCheckOut());
            int qtdDias = (dias <= 0) ? 1 : (int) dias;

            Acomodacao acomodacao = (gerAcomodacoes != null)
                    ? gerAcomodacoes.buscarPorNumero(r.getAcomodacao().getNumero())
                    : r.getAcomodacao();
            if (acomodacao == null) {
                acomodacao = r.getAcomodacao();
            }

            double valorFinal = acomodacao.calcularValorTotalEstadia(qtdDias);

            if (gerAcomodacoes != null) {
                gerAcomodacoes.liberarQuarto(acomodacao.getNumero());
            } else {
                acomodacao.liberar();
            }

            r.setCheckInRealizado(false);
            r.setAtiva(false);
            r.setValorTotalPago(valorFinal);
            salvarDados();

            return valorFinal;
        }
        return 0.0;
    }

    public Reserva[] listarTodas() {
        return reservas;
    }

}
