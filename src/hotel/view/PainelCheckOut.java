package hotel.view;

import hotel.controller.GerenciadorAcomodacoes;
import hotel.controller.GerenciadorPessoas;
import hotel.controller.GerenciadorReservas;
import hotel.exception.CapacidadeExcedidaException;
import hotel.exception.DataInvalidaException;
import hotel.exception.PessoaNaoEncontradaException;
import hotel.exception.QuartoOcupadoException;
import hotel.interfaces.Taxavel;
import hotel.model.acomodacao.Acomodacao;
import hotel.model.pessoa.Hospede;
import hotel.model.pessoa.Pessoa;
import hotel.model.reserva.Reserva;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class PainelCheckOut extends JPanel {

    private GerenciadorPessoas gerPessoas;
    private GerenciadorAcomodacoes gerAcomodacoes;
    private GerenciadorReservas gerReservas;

    private JTextField txtIdReserva, txtCpfHospede, txtNumQuarto, txtCheckIn, txtCheckOut, txtQtdHospedes;
    private JLabel lblPreviaTarifa;

    private DefaultListModel<Reserva> listModelReservas;
    private JList<Reserva> listaReservas;
    private JTextArea areaFaturamentoCheckOut;

    public PainelCheckOut(GerenciadorPessoas gerPessoas, GerenciadorAcomodacoes gerAcomodacoes, GerenciadorReservas gerReservas) {
        this.gerPessoas = gerPessoas;
        this.gerAcomodacoes = gerAcomodacoes;
        this.gerReservas = gerReservas;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        montarFormularioReservaNorte();
        montarListaReservasCentro();
        montarPainelFaturamentoLeste();
        montarBotoesOperacaoSul();
        atualizarListaReservas();
    }

    private void montarFormularioReservaNorte() {
        JPanel painelSuperior = new JPanel(new BorderLayout(5, 5));
        painelSuperior.setBorder(BorderFactory.createTitledBorder("Solicitação / Alteração de Reserva"));

        JPanel gridCampos = new JPanel(new GridLayout(3, 4, 8, 6));
        txtIdReserva = new JTextField();
        txtCpfHospede = new JTextField();
        txtNumQuarto = new JTextField();
        txtCheckIn = new JTextField("2026-12-10");
        txtCheckOut = new JTextField("2026-12-15");
        txtQtdHospedes = new JTextField("2");

        gridCampos.add(new JLabel("Código Reserva:"));
        gridCampos.add(txtIdReserva);
        gridCampos.add(new JLabel("CPF do Hóspede:"));
        gridCampos.add(txtCpfHospede);

        gridCampos.add(new JLabel("Nº Acomodação:"));
        gridCampos.add(txtNumQuarto);
        gridCampos.add(new JLabel("Qtd. Hóspedes:"));
        gridCampos.add(txtQtdHospedes);

        gridCampos.add(new JLabel("Check-in (AAAA-MM-DD):"));
        gridCampos.add(txtCheckIn);
        gridCampos.add(new JLabel("Check-out (AAAA-MM-DD):"));
        gridCampos.add(txtCheckOut);

        JPanel painelPrevia = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimular = new JButton("Simular Tarifa Dinâmica");
        lblPreviaTarifa = new JLabel("Previsão Estimada (c/ taxas): R$ 0,00");
        lblPreviaTarifa.setForeground(new Color(0, 102, 51));
        lblPreviaTarifa.setFont(new Font("SansSerif", Font.BOLD, 13));

        btnSimular.addActionListener(e -> calcularPreviaDinamica());
        painelPrevia.add(btnSimular);
        painelPrevia.add(lblPreviaTarifa);

        painelSuperior.add(gridCampos, BorderLayout.CENTER);
        painelSuperior.add(painelPrevia, BorderLayout.SOUTH);
        add(painelSuperior, BorderLayout.NORTH);
    }

    private void montarListaReservasCentro() {
        listModelReservas = new DefaultListModel<>();
        listaReservas = new JList<>(listModelReservas);
        listaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        listaReservas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Reserva sel = listaReservas.getSelectedValue();
                atualizarResumoLateral(sel);
                preencherCamposParaEdicao(sel);
            }
        });

        JScrollPane scroll = new JScrollPane(listaReservas);
        scroll.setBorder(BorderFactory.createTitledBorder("Reservas Ativas e Hospedagens"));
        add(scroll, BorderLayout.CENTER);
    }

    private void montarPainelFaturamentoLeste() {
        JPanel painelLeste = new JPanel(new BorderLayout());
        painelLeste.setPreferredSize(new Dimension(320, 0));
        painelLeste.setBorder(BorderFactory.createTitledBorder("Painel de Faturamento & Check-out"));

        areaFaturamentoCheckOut = new JTextArea();
        areaFaturamentoCheckOut.setEditable(false);
        areaFaturamentoCheckOut.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaFaturamentoCheckOut.setText("Selecione uma reserva na lista\npara visualizar o extrato,\nalterar ou faturar Check-out.");

        painelLeste.add(new JScrollPane(areaFaturamentoCheckOut), BorderLayout.CENTER);
        add(painelLeste, BorderLayout.EAST);
    }

    private void montarBotoesOperacaoSul() {
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));

        JButton btnConfirmarReserva = new JButton("Confirmar Reserva");
        JButton btnAlterarReserva = new JButton("Alterar Reserva");
        JButton btnCheckIn = new JButton("Efetivar Check-in");
        JButton btnCheckOut = new JButton("Consolidar Check-out");
        JButton btnCancelar = new JButton("Cancelar Reserva");

        btnConfirmarReserva.addActionListener(e -> confirmarReserva());
        btnAlterarReserva.addActionListener(e -> alterarReservaSelecionada());
        btnCheckIn.addActionListener(e -> executarCheckIn());
        btnCheckOut.addActionListener(e -> executarCheckOut());
        btnCancelar.addActionListener(e -> cancelarReserva());

        painelBotoes.add(btnConfirmarReserva);
        painelBotoes.add(btnAlterarReserva);
        painelBotoes.add(btnCheckIn);
        painelBotoes.add(btnCheckOut);
        painelBotoes.add(btnCancelar);

        add(painelBotoes, BorderLayout.SOUTH);
    }

    private void preencherCamposParaEdicao(Reserva r) {
        if (r == null) return;
        txtIdReserva.setText(String.valueOf(r.getId()));
        txtCpfHospede.setText(r.getHospede().getCpf());
        txtNumQuarto.setText(String.valueOf(r.getAcomodacao().getNumero()));
        txtCheckIn.setText(r.getDataCheckIn().toString());
        txtCheckOut.setText(r.getDataCheckOut().toString());
        txtQtdHospedes.setText(String.valueOf(r.getQuantidadeHospedes()));
    }

    private void calcularPreviaDinamica() {
        try {
            int numQuarto = Integer.parseInt(txtNumQuarto.getText().trim());
            LocalDate in = LocalDate.parse(txtCheckIn.getText().trim());
            LocalDate out = LocalDate.parse(txtCheckOut.getText().trim());

            Acomodacao acomodacao = gerAcomodacoes.buscarPorNumero(numQuarto);
            if (acomodacao == null) {
                JOptionPane.showMessageDialog(this, "Acomodação não encontrada.");
                return;
            }

            long dias = ChronoUnit.DAYS.between(in, out);
            if (dias <= 0) {
                JOptionPane.showMessageDialog(this, "Check-out deve ser posterior ao Check-in.");
                return;
            }

            int qtdDias = (int) dias;
            double subtotal = acomodacao.calcularValorDiaria() * qtdDias;
            double imposto = (acomodacao instanceof Taxavel) ? ((Taxavel) acomodacao).calcularImposto(qtdDias) : 0.0;
            double total = subtotal + imposto;

            lblPreviaTarifa.setText(String.format("Previsão (%d diárias + impostos): R$ %.2f", qtdDias, total));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Verifique os dados informados para simulação.", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void confirmarReserva() {
        try {
            int id = Integer.parseInt(txtIdReserva.getText().trim());
            String cpf = txtCpfHospede.getText().trim();
            int numQuarto = Integer.parseInt(txtNumQuarto.getText().trim());
            int hospedes = Integer.parseInt(txtQtdHospedes.getText().trim());
            LocalDate checkIn = LocalDate.parse(txtCheckIn.getText().trim());
            LocalDate checkOut = LocalDate.parse(txtCheckOut.getText().trim());

            Hospede hospede = null;
            try {
                Pessoa pessoaEncontrada = gerPessoas.buscarPorCpf(cpf);
                if (pessoaEncontrada instanceof Hospede) {
                    hospede = (Hospede) pessoaEncontrada;
                }
            } catch (PessoaNaoEncontradaException ignored) {
                hospede = null;
            }

            Acomodacao acomodacao = gerAcomodacoes.buscarPorNumero(numQuarto);

            if (hospede == null || acomodacao == null) {
                JOptionPane.showMessageDialog(this, "Hóspede ou Acomodação não cadastrados.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Reserva nova = new Reserva(id, hospede, acomodacao, checkIn, checkOut, hospedes);
            gerReservas.inserirReserva(nova);

            atualizarListaReservas();
            JOptionPane.showMessageDialog(this, "Reserva #" + id + " confirmada com sucesso!");

        } catch (DataInvalidaException | CapacidadeExcedidaException | QuartoOcupadoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio Violada", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro nos dados informados: " + ex.getMessage(), "Erro", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void alterarReservaSelecionada() {
        Reserva selecionada = listaReservas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma reserva na lista para alterar.");
            return;
        }
        try {
            LocalDate novoIn = LocalDate.parse(txtCheckIn.getText().trim());
            LocalDate novoOut = LocalDate.parse(txtCheckOut.getText().trim());
            int novosHospedes = Integer.parseInt(txtQtdHospedes.getText().trim());

            gerReservas.alterarReserva(selecionada.getId(), novoIn, novoOut, novosHospedes);
            atualizarListaReservas();
            atualizarResumoLateral(gerReservas.procurarReserva(selecionada.getId()));
            JOptionPane.showMessageDialog(this, "Reserva #" + selecionada.getId() + " alterada com sucesso!");

        } catch (DataInvalidaException | CapacidadeExcedidaException | QuartoOcupadoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao Alterar Reserva", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifique as datas (AAAA-MM-DD) e a quantidade de hóspedes.", "Entrada Inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void executarCheckIn() {
        Reserva selecionada = listaReservas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma reserva na lista.");
            return;
        }
        try {
            gerReservas.realizarCheckIn(selecionada.getId());
            atualizarListaReservas();
            atualizarResumoLateral(gerReservas.procurarReserva(selecionada.getId()));
            JOptionPane.showMessageDialog(this, "Check-in realizado! Acomodação " + selecionada.getAcomodacao().getNumero() + " agora está OCUPADA.");
        } catch (QuartoOcupadoException | CapacidadeExcedidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no Check-in", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void executarCheckOut() {
        Reserva selecionada = listaReservas.getSelectedValue();
        if (selecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma hospedagem ativa na lista.");
            return;
        }
        double valorFinal = gerReservas.realizarCheckOut(selecionada.getId());
        if (valorFinal > 0) {
            areaFaturamentoCheckOut.setText(
                    "====================================\n" +
                            "      RECIBO DE FATURAMENTO         \n" +
                            "====================================\n" +
                            "Reserva #: " + selecionada.getId() + "\n" +
                            "Hóspede: " + selecionada.getHospede().getNome() + "\n" +
                            "Acomodação: " + selecionada.getAcomodacao().getNumero() +
                            " (" + selecionada.getAcomodacao().getClass().getSimpleName() + ")\n" +
                            "Período: " + selecionada.getDataCheckIn() + " a " + selecionada.getDataCheckOut() + "\n" +
                            "------------------------------------\n" +
                            String.format("TOTAL CONSOLIDADO: R$ %.2f\n", valorFinal) +
                            "Status da Acomodação: LIBERADA\n" +
                            "===================================="
            );
            atualizarListaReservas();
            JOptionPane.showMessageDialog(this, String.format("Check-out concluído! Total faturado: R$ %.2f", valorFinal));
        } else {
            JOptionPane.showMessageDialog(this, "É necessário realizar o Check-in antes do Check-out.", "Operação Inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cancelarReserva() {
        Reserva selecionada = listaReservas.getSelectedValue();
        if (selecionada != null) {
            int confirm = JOptionPane.showConfirmDialog(this, "Deseja cancelar a reserva #" + selecionada.getId() + "?", "Confirmar Cancelamento", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                gerReservas.cancelarReserva(selecionada.getId());
                atualizarListaReservas();
                areaFaturamentoCheckOut.setText("Reserva cancelada.");
            }
        }
    }

    private void atualizarResumoLateral(Reserva r) {
        if (r == null) return;
        areaFaturamentoCheckOut.setText(
                "--- DADOS DA RESERVA ---\n" +
                        "Código: #" + r.getId() + "\n" +
                        "Hóspede: " + r.getHospede().getNome() + "\n" +
                        "Acomodação: " + r.getAcomodacao().getNumero() + " (" + r.getAcomodacao().getClass().getSimpleName() + ")\n" +
                        "Check-in: " + r.getDataCheckIn() + "\n" +
                        "Check-out: " + r.getDataCheckOut() + "\n" +
                        "Hóspedes: " + r.getQuantidadeHospedes() + "\n" +
                        "Status: " + (r.isCheckInRealizado() ? "EM HOSPEDAGEM" : "AGUARDANDO ENTRADA")
        );
    }

    public void atualizarListaReservas() {
        listModelReservas.clear();
        for (Reserva r : gerReservas.listarTodas()) {
            if (r != null && r.isAtiva()) {
                listModelReservas.addElement(r);
            }
        }
    }
}
