package hotel.view;

import hotel.controller.GerenciadorAcomodacoes;
import hotel.controller.GerenciadorPessoas;
import hotel.model.acomodacao.*;
import hotel.model.pessoa.*;

import javax.swing.*;
import java.awt.*;

public class FormularioCRUD {

    private Pessoa usuarioLogado;
    private GerenciadorPessoas gerPessoas;
    private GerenciadorAcomodacoes gerAcomodacoes;

    public FormularioCRUD(Pessoa usuarioLogado, GerenciadorPessoas gerPessoas, GerenciadorAcomodacoes gerAcomodacoes) {
        this.usuarioLogado = usuarioLogado;
        this.gerPessoas = gerPessoas;
        this.gerAcomodacoes = gerAcomodacoes;
    }

    public JPanel criarPainelPessoas() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelForm = new JPanel(new GridLayout(4, 4, 8, 6));
        painelForm.setBorder(BorderFactory.createTitledBorder("Cadastro / Edição de Pessoas"));

        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Hóspede", "Recepcionista", "Gerente"});
        JTextField txtNome = new JTextField();
        JTextField txtCpf = new JTextField();
        JTextField txtCodigoHospede = new JTextField("1");
        JTextField txtEndereco = new JTextField();
        JTextField txtMatricula = new JTextField();
        JTextField txtLogin = new JTextField();
        JPasswordField txtSenha = new JPasswordField();
        JTextField txtSalario = new JTextField("2500.0");
        JTextField txtSetor = new JTextField("Recepção");

        Runnable atualizarCampos = () -> {
            String tipo = (String) cbTipo.getSelectedItem();
            boolean isHospede = "Hóspede".equals(tipo);
            boolean isGerente = "Gerente".equals(tipo);

            txtCodigoHospede.setEnabled(isHospede);
            txtEndereco.setEnabled(isHospede);

            txtMatricula.setEnabled(!isHospede);
            txtLogin.setEnabled(!isHospede);
            txtSenha.setEnabled(!isHospede);
            txtSalario.setEnabled(!isHospede);
            txtSetor.setEnabled(isGerente);
        };
        cbTipo.addActionListener(e -> atualizarCampos.run());
        atualizarCampos.run();

        painelForm.add(new JLabel("Perfil:"));
        painelForm.add(cbTipo);
        painelForm.add(new JLabel("Nome Completo:"));
        painelForm.add(txtNome);

        painelForm.add(new JLabel("CPF:"));
        painelForm.add(txtCpf);
        painelForm.add(new JLabel("Código Hóspede (int):"));
        painelForm.add(txtCodigoHospede);

        painelForm.add(new JLabel("Endereço (Hóspede):"));
        painelForm.add(txtEndereco);
        painelForm.add(new JLabel("Matrícula (Func./Ger.):"));
        painelForm.add(txtMatricula);

        painelForm.add(new JLabel("Login / Senha:"));
        JPanel painelCredenciais = new JPanel(new GridLayout(1, 2, 4, 0));
        painelCredenciais.add(txtLogin);
        painelCredenciais.add(txtSenha);
        painelForm.add(painelCredenciais);

        painelForm.add(new JLabel("Salário / Setor (Ger.):"));
        JPanel painelCargo = new JPanel(new GridLayout(1, 2, 4, 0));
        painelCargo.add(txtSalario);
        painelCargo.add(txtSetor);
        painelForm.add(painelCargo);

        painel.add(painelForm, BorderLayout.NORTH);

        DefaultListModel<Pessoa> listModel = new DefaultListModel<>();
        JList<Pessoa> listaPessoas = new JList<>(listModel);
        listaPessoas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(listaPessoas);
        scroll.setBorder(BorderFactory.createTitledBorder("Hóspedes e Funcionários Cadastrados"));
        painel.add(scroll, BorderLayout.CENTER);

        JPanel painelDetalhes = new JPanel(new GridLayout(5, 1, 5, 5));
        painelDetalhes.setPreferredSize(new Dimension(270, 0));
        painelDetalhes.setBorder(BorderFactory.createTitledBorder("Detalhes do Registro"));
        JLabel lblNome = new JLabel("Nome: -");
        JLabel lblCpf = new JLabel("CPF: -");
        JLabel lblPerfil = new JLabel("Perfil: -");
        JLabel lblExtra = new JLabel("Info: -");
        painelDetalhes.add(lblNome);
        painelDetalhes.add(lblCpf);
        painelDetalhes.add(lblPerfil);
        painelDetalhes.add(lblExtra);
        painel.add(painelDetalhes, BorderLayout.EAST);

        listaPessoas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Pessoa p = listaPessoas.getSelectedValue();
                if (p != null) {
                    lblNome.setText("Nome: " + p.getNome());
                    lblCpf.setText("CPF: " + p.getCpf());
                    lblPerfil.setText("Perfil: " + p.getClass().getSimpleName());
                    if (p instanceof Hospede) {
                        Hospede h = (Hospede) p;
                        lblExtra.setText("Cód. #" + h.getCodigoHospede() + " | " + (h.getEndereco() != null ? h.getEndereco() : "-"));
                    } else if (p instanceof Funcionario) {
                        Funcionario f = (Funcionario) p;
                        lblExtra.setText("Matrícula: " + f.getMatricula() + " | Login: " + f.getLogin());
                    }
                }
            }
        });

        Runnable recarregarLista = () -> {
            listModel.clear();
            for (Pessoa p : gerPessoas.listarTodas()) {
                if (p != null) listModel.addElement(p);
            }
        };
        recarregarLista.run();

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnEditar = new JButton("Editar Nome");
        JButton btnRemover = new JButton("Remover");

        btnCadastrar.addActionListener(e -> {
            try {
                String tipo = (String) cbTipo.getSelectedItem();
                String nome = txtNome.getText().trim();
                String cpf = txtCpf.getText().trim();

                if (!"Hóspede".equals(tipo) && !(usuarioLogado instanceof Gerente)) {
                    JOptionPane.showMessageDialog(painel, "Acesso negado: apenas Gerentes cadastram funcionários.", "RN03", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Pessoa nova;
                if ("Hóspede".equals(tipo)) {
                    int codigo = Integer.parseInt(txtCodigoHospede.getText().trim());
                    String endereco = txtEndereco.getText().trim();
                    Hospede h = new Hospede(nome, cpf, codigo);
                    if (!endereco.isEmpty()) {
                        h.setEndereco(endereco);
                    }
                    nova = h;
                } else {
                    String matricula = txtMatricula.getText().trim();
                    String login = txtLogin.getText().trim();
                    String senha = new String(txtSenha.getPassword());
                    double salario = Double.parseDouble(txtSalario.getText().trim());

                    if ("Gerente".equals(tipo)) {
                        String setor = txtSetor.getText().trim();
                        nova = new Gerente(nome, cpf, matricula, login, senha, salario, setor);
                    } else {
                        nova = new Funcionario(nome, cpf, matricula, login, senha, salario);
                    }
                }

                gerPessoas.cadastrar(nova);
                recarregarLista.run();
                txtNome.setText("");
                txtCpf.setText("");
                txtEndereco.setText("");
                txtMatricula.setText("");
                txtLogin.setText("");
                txtSenha.setText("");
                JOptionPane.showMessageDialog(painel, tipo + " cadastrado(a) com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(painel, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEditar.addActionListener(e -> {
            Pessoa sel = listaPessoas.getSelectedValue();
            if (sel != null) {
                String novoNome = JOptionPane.showInputDialog(painel, "Novo nome:", sel.getNome());
                if (novoNome != null && !novoNome.trim().isEmpty()) {
                    sel.setNome(novoNome.trim());
                    gerPessoas.salvarDados();
                    recarregarLista.run();
                }
            }
        });

        btnRemover.addActionListener(e -> {
            Pessoa sel = listaPessoas.getSelectedValue();
            if (sel == null) return;
            if (sel instanceof Funcionario && !(usuarioLogado instanceof Gerente)) {
                JOptionPane.showMessageDialog(painel, "Acesso negado: apenas Gerentes excluem funcionários.", "RN03", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (usuarioLogado != null && sel.getCpf().equals(usuarioLogado.getCpf())) {
                JOptionPane.showMessageDialog(painel, "Não é possível remover o próprio usuário logado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                gerPessoas.removerPorCpf(sel.getCpf());
                recarregarLista.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(painel, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnRemover);
        painel.add(painelBotoes, BorderLayout.SOUTH);

        return painel;
    }

    public JPanel criarPainelAcomodacoes() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelForm = new JPanel(new GridLayout(3, 4, 8, 8));
        painelForm.setBorder(BorderFactory.createTitledBorder("Cadastro / Edição de Acomodação"));

        JTextField txtNumero = new JTextField();
        JTextField txtCapacidade = new JTextField();
        JTextField txtValorBase = new JTextField();
        JComboBox<String> cbTipoQuarto = new JComboBox<>(new String[]{"QuartoStandard", "QuartoPremium", "SuiteMaster", "ChaleFamiliar"});
        JTextField txtTaxaExtra = new JTextField("0.0");

        Runnable atualizarCampoTaxa = () -> {
            String tipo = (String) cbTipoQuarto.getSelectedItem();
            boolean precisaTaxa = "SuiteMaster".equals(tipo) || "ChaleFamiliar".equals(tipo);
            txtTaxaExtra.setEnabled(precisaTaxa);
            if (!precisaTaxa) {
                txtTaxaExtra.setText("0.0");
            }
        };
        cbTipoQuarto.addActionListener(e -> atualizarCampoTaxa.run());
        atualizarCampoTaxa.run();

        painelForm.add(new JLabel("Número do Quarto:"));
        painelForm.add(txtNumero);
        painelForm.add(new JLabel("Categoria:"));
        painelForm.add(cbTipoQuarto);

        painelForm.add(new JLabel("Capacidade Máx.:"));
        painelForm.add(txtCapacidade);
        painelForm.add(new JLabel("Valor Base (R$):"));
        painelForm.add(txtValorBase);

        painelForm.add(new JLabel("Taxa Spa / Extra Hóspede:"));
        painelForm.add(txtTaxaExtra);
        painelForm.add(new JLabel(""));
        painelForm.add(new JLabel(""));

        painel.add(painelForm, BorderLayout.NORTH);

        DefaultListModel<Acomodacao> listModel = new DefaultListModel<>();
        JList<Acomodacao> listaAcomodacoes = new JList<>(listModel);
        listaAcomodacoes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(listaAcomodacoes);
        scroll.setBorder(BorderFactory.createTitledBorder("Acomodações Cadastradas"));
        painel.add(scroll, BorderLayout.CENTER);

        JPanel painelDetalhes = new JPanel(new GridLayout(5, 1, 5, 5));
        painelDetalhes.setPreferredSize(new Dimension(270, 0));
        painelDetalhes.setBorder(BorderFactory.createTitledBorder("Detalhes & Tarifa Polimórfica"));
        JLabel lblNum = new JLabel("Número: -");
        JLabel lblCat = new JLabel("Categoria: -");
        JLabel lblCap = new JLabel("Capacidade: -");
        JLabel lblDiaria = new JLabel("Diária Polimórfica: R$ 0,00");
        lblDiaria.setFont(new Font("SansSerif", Font.BOLD, 12));
        painelDetalhes.add(lblNum);
        painelDetalhes.add(lblCat);
        painelDetalhes.add(lblCap);
        painelDetalhes.add(lblDiaria);
        painel.add(painelDetalhes, BorderLayout.EAST);

        listaAcomodacoes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Acomodacao a = listaAcomodacoes.getSelectedValue();
                if (a != null) {
                    lblNum.setText("Número: " + a.getNumero());
                    lblCat.setText("Categoria: " + a.getClass().getSimpleName());
                    lblCap.setText("Capacidade Máx.: " + a.getCapacidadeMaxima());
                    lblDiaria.setText(String.format("Diária Polimórfica: R$ %.2f", a.calcularValorDiaria()));
                }
            }
        });

        Runnable recarregarLista = () -> {
            listModel.clear();
            for (Acomodacao a : gerAcomodacoes.listarTodas()) {
                if (a != null) listModel.addElement(a);
            }
        };
        recarregarLista.run();

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnCadastrar = new JButton("Cadastrar Quarto");
        JButton btnReajustar = new JButton("Reajustar Valor Base (Gerente)");
        JButton btnRemover = new JButton("Remover Quarto");

        btnReajustar.setEnabled(usuarioLogado instanceof Gerente);

        btnCadastrar.addActionListener(e -> {
            try {
                int numero = Integer.parseInt(txtNumero.getText().trim());
                int capacidade = Integer.parseInt(txtCapacidade.getText().trim());
                double valorBase = Double.parseDouble(txtValorBase.getText().trim());
                double taxaExtra = Double.parseDouble(txtTaxaExtra.getText().trim());
                String tipo = (String) cbTipoQuarto.getSelectedItem();

                Acomodacao nova;
                switch (tipo) {
                    case "QuartoPremium":
                        nova = new QuartoPremium(numero, capacidade, valorBase);
                        break;
                    case "SuiteMaster":
                        nova = new SuiteMaster(numero, capacidade, valorBase, taxaExtra);
                        break;
                    case "ChaleFamiliar":
                        nova = new ChaleFamiliar(numero, capacidade, valorBase, taxaExtra);
                        break;
                    default:
                        nova = new QuartoStandard(numero, capacidade, valorBase);
                        break;
                }

                if (gerAcomodacoes.cadastrarAcomodacao(nova)) {
                    recarregarLista.run();
                    JOptionPane.showMessageDialog(painel, "Acomodação cadastrada com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(painel, "Não foi possível cadastrar (número duplicado ou capacidade máxima atingida).", "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(painel, ex.getMessage(), "Erro ao Cadastrar", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnReajustar.addActionListener(e -> {
            Acomodacao sel = listaAcomodacoes.getSelectedValue();
            if (sel == null) return;
            String input = JOptionPane.showInputDialog(painel, "Novo Valor Base (R$):", sel.getValorBase());
            if (input != null) {
                try {
                    double novoValor = Double.parseDouble(input.trim());
                    if (gerAcomodacoes.atualizarValorBase(sel.getNumero(), novoValor)) {
                        recarregarLista.run();
                    } else {
                        JOptionPane.showMessageDialog(painel, "Informe um valor maior que zero.", "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(painel, "Valor inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRemover.addActionListener(e -> {
            Acomodacao sel = listaAcomodacoes.getSelectedValue();
            if (sel != null) {
                if (gerAcomodacoes.removerAcomodacao(sel.getNumero())) {
                    recarregarLista.run();
                } else {
                    JOptionPane.showMessageDialog(painel, "Não é possível remover uma acomodação ocupada.", "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnReajustar);
        painelBotoes.add(btnRemover);
        painel.add(painelBotoes, BorderLayout.SOUTH);

        return painel;
    }
}
