import hotel.exception.CapacidadeExcedidaException;
import hotel.exception.QuartoOcupadoException;
import hotel.model.*;
import hotel.service.GerenciadorAcomodacoes;

public class Main {
    public static void main(String[] args) {
        GerenciadorAcomodacoes gerenciador = new GerenciadorAcomodacoes(10);

        System.out.println("=== 1. CADASTRANDO ACOMODAÇÕES NO VETOR ===");
        gerenciador.cadastrarAcomodacao(new QuartoStandard(101, 2, 150.00));
        gerenciador.cadastrarAcomodacao(new QuartoPremium(201, 3, 250.00));
        gerenciador.cadastrarAcomodacao(new SuiteMaster(301, 2, 400.00, 120.00));
        gerenciador.cadastrarAcomodacao(new ChaleFamiliar(401, 6, 300.00, 50.00));

        // Tentativa de cadastrar número duplicado (deve retornar false)
        boolean duplicado = gerenciador.cadastrarAcomodacao(new QuartoStandard(101, 2, 180.00));
        System.out.println("Permitiu cadastrar quarto 101 duplicado? " + duplicado);

        System.out.println("\n=== 2. LISTAGEM INICIAL (POLIMORFISMO NA DIÁRIA) ===");
        for (Acomodacao a : gerenciador.listarTodas()) {
            System.out.println(a);
        }

        System.out.println("\n=== 3. TESTANDO CHECK-IN E EXCEÇÕES ===");
        try {
            // Check-in válido no Chalé 401 com 5 hóspedes (3 extras além dos 2 inclusos)
            gerenciador.realizarCheckIn(401, 5);
            System.out.println("Check-in no Chalé 401 realizado! Nova diária com extras: R$ "
                    + String.format("%.2f", gerenciador.buscarPorNumero(401).calcularValorDiaria()));

            // Tentativa de reservar o mesmo Chalé 401 já ocupado -> deve lançar QuartoOcupadoException
            gerenciador.realizarCheckIn(401, 2);
        } catch (QuartoOcupadoException | CapacidadeExcedidaException e) {
            System.out.println("Exceção capturada com sucesso: " + e.getMessage());
        }

        try {
            // Tentativa de colocar 4 pessoas no Quarto Standard 101 (máx 2) -> CapacidadeExcedidaException
            gerenciador.realizarCheckIn(101, 4);
        } catch (QuartoOcupadoException | CapacidadeExcedidaException e) {
            System.out.println("Exceção capturada com sucesso: " + e.getMessage());
        }

        System.out.println("\n=== 4. TESTANDO CHECK-OUT E FATURAMENTO (COM IMPOSTO DE 5%) ===");
        // Chalé 401: base 300 + (3 extras * 50) = 450/dia. Em 3 dias = 1350 + 5% imposto (67,50) = 1417,50
        double totalChale = gerenciador.realizarCheckOut(401, 3);
        System.out.println("Total a pagar Chalé 401 (3 diárias + imposto): R$ " + String.format("%.2f", totalChale));
        System.out.println("Chalé 401 ficou disponível após check-out? " + gerenciador.buscarPorNumero(401).isDisponivel());

        System.out.println("\n=== 5. TESTANDO REAJUSTE (GERENTE) E REMOÇÃO NO VETOR ===");
        gerenciador.atualizarValorBase(101, 180.00);
        System.out.println("Novo valor do Quarto 101: R$ " + gerenciador.buscarPorNumero(101).getValorBase());

        gerenciador.removerAcomodacao(201);
        System.out.println("Total de quartos após remover o 201: " + gerenciador.getQuantidade());
        for (Acomodacao a : gerenciador.listarTodas()) {
            System.out.println(a);
        }
    }
}