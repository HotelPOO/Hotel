package hotel.interfaces;

import hotel.exception.CapacidadeExcedidaException;
import hotel.exception.QuartoOcupadoException;

public interface Reservavel {

    boolean isDisponivel();

    void reservar(int quantidadeHospedes) throws QuartoOcupadoException, CapacidadeExcedidaException;

    void liberar();
}