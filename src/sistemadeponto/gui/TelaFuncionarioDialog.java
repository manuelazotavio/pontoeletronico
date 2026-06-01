package sistemadeponto.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import sistemadeponto.Funcionario;
import sistemadeponto.Gestor;
import sistemadeponto.SistemaPonto;
import sistemadeponto.exceptions.FuncionarioNaoEncontradoException;

public class TelaFuncionarioDialog extends JDialog {

    private final Funcionario funcionarioParaEditar;
    private boolean salvo = false;

    private JTextField txtMatricula;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextField txtCargo;
    private JTextField txtLogin;
    private JPasswordField txtSenha;
    private JTextField txtSalario;
    private JCheckBox chkGestor;
    private JTextField txtDepartamento;

    public TelaFuncionarioDialog(JFrame pai, Funcionario funcionarioParaEditar) {
        super(pai, funcionarioParaEditar == null ? "Novo Funcionário" : "Editar Funcionário", true);
        this.funcionarioParaEditar = funcionarioParaEditar;
        configurarJanela();
        configurarComponentes();
        if (funcionarioParaEditar != null) {
            preencherCampos();
        }
    }

    private void configurarJanela() {
        setSize(460, 520);
        setLocationRelativeTo(getOwner());
        setResizable(false);
    }

    private void configurarComponentes() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(new EmptyBorder(16, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        txtMatricula = criarCampo(painel, gbc, "Matrícula:", 0);
        txtNome = criarCampo(painel, gbc, "Nome completo:", 1);
        txtCpf = criarCampo(painel, gbc, "CPF:", 2);
        txtEmail = criarCampo(painel, gbc, "E-mail:", 3);
        txtTelefone = criarCampo(painel, gbc, "Telefone:", 4);
        txtCargo = criarCampo(painel, gbc, "Cargo:", 5);
        txtLogin = criarCampo(painel, gbc, "Login:", 6);

        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.3;
        painel.add(new JLabel("Senha:"), gbc);
        txtSenha = new JPasswordField();
        txtSenha.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.weightx = 0.7;
        painel.add(txtSenha, gbc);

        txtSalario = criarCampo(painel, gbc, "Salário (R$):", 8);

        chkGestor = new JCheckBox("É Gestor");
        chkGestor.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        painel.add(chkGestor, gbc);

        gbc.gridwidth = 1;
        txtDepartamento = criarCampo(painel, gbc, "Departamento:", 10);
        txtDepartamento.setEnabled(false);

        chkGestor.addActionListener(e -> txtDepartamento.setEnabled(chkGestor.isSelected()));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        btnSalvar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSalvar.setBackground(new Color(40, 140, 70));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);
        btnCancelar.setFont(new Font("SansSerif", Font.PLAIN, 13));
        painelBotoes.add(btnCancelar);
        painelBotoes.add(btnSalvar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(painel, BorderLayout.CENTER);
        getContentPane().add(painelBotoes, BorderLayout.SOUTH);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());

        if (funcionarioParaEditar != null) {
            txtMatricula.setEditable(false);
            txtLogin.setEditable(false);
        }
    }

    private JTextField criarCampo(JPanel painel, GridBagConstraints gbc, String rotulo, int linha) {
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = linha; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        painel.add(lbl, gbc);
        JTextField campo = new JTextField();
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.weightx = 0.7;
        painel.add(campo, gbc);
        return campo;
    }

    private void preencherCampos() {
        txtMatricula.setText(funcionarioParaEditar.getMatricula());
        txtNome.setText(funcionarioParaEditar.getNome());
        txtCpf.setText(funcionarioParaEditar.getCpf());
        txtEmail.setText(funcionarioParaEditar.getEmail());
        txtTelefone.setText(funcionarioParaEditar.getTelefone());
        txtCargo.setText(funcionarioParaEditar.getCargo());
        txtLogin.setText(funcionarioParaEditar.getLogin());
        txtSalario.setText(String.valueOf(funcionarioParaEditar.getSalario()));
        if (funcionarioParaEditar instanceof Gestor) {
            chkGestor.setSelected(true);
            txtDepartamento.setEnabled(true);
            txtDepartamento.setText(((Gestor) funcionarioParaEditar).getDepartamento());
        }
    }

    private void salvar() {
        String matricula = txtMatricula.getText().trim();
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        String email = txtEmail.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String cargo = txtCargo.getText().trim();
        String login = txtLogin.getText().trim();
        String senhaStr = new String(txtSenha.getPassword());
        String salarioStr = txtSalario.getText().trim();

        if (matricula.isEmpty() || nome.isEmpty() || login.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Matrícula, nome e login são obrigatórios.",
                    "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double salario = 0;
        try {
            if (!salarioStr.isEmpty()) {
                salario = Double.parseDouble(salarioStr.replace(",", "."));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salário inválido.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SistemaPonto sistema = SistemaPonto.getInstance();

        if (funcionarioParaEditar == null) {
            if (sistema.getFuncionarioService().matriculaExiste(matricula)) {
                JOptionPane.showMessageDialog(this, "Matrícula já cadastrada.", "Validação", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (senhaStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Senha é obrigatória para novo funcionário.", "Validação", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Funcionario novo;
            if (chkGestor.isSelected()) {
                String depto = txtDepartamento.getText().trim();
                novo = new Gestor(matricula, salario, depto, login, senhaStr, nome, cpf, email, telefone);
            } else {
                novo = new Funcionario(matricula, salario, cargo, login, senhaStr, nome, cpf, email, telefone);
            }
            sistema.getFuncionarioService().cadastrar(novo);
        } else {
            try {
                sistema.getFuncionarioService().editar(matricula, nome, email, telefone, salario, cargo);
                if (funcionarioParaEditar instanceof Gestor && chkGestor.isSelected()) {
                    ((Gestor) funcionarioParaEditar).setDepartamento(txtDepartamento.getText().trim());
                }
                if (!senhaStr.isEmpty()) {
                    funcionarioParaEditar.setSenha(senhaStr);
                }
            } catch (FuncionarioNaoEncontradoException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        salvo = true;
        dispose();
    }

    public boolean isSalvo() { return salvo; }
}
