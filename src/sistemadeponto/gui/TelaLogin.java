package sistemadeponto.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import sistemadeponto.SistemaPonto;
import sistemadeponto.exceptions.AutenticacaoException;
import sistemadeponto.interfaces.Autenticavel;

public class TelaLogin extends JFrame {

    private JTextField txtLogin;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JLabel lblMensagem;

    public TelaLogin() {
        configurarJanela();
        configurarComponentes();
    }

    private void configurarJanela() {
        setTitle("Sistema de Ponto Eletrônico — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 340);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void configurarComponentes() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(0, 0));
        painelPrincipal.setBackground(new Color(30, 30, 50));

        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelTopo.setBackground(new Color(30, 30, 50));
        painelTopo.setBorder(new EmptyBorder(24, 0, 8, 0));
        JLabel lblTitulo = new JLabel("Ponto Eletrônico");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        painelTopo.add(lblTitulo);

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBackground(new Color(245, 245, 250));
        painelForm.setBorder(new EmptyBorder(20, 36, 20, 36));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel lblLogin = new JLabel("Login");
        lblLogin.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(lblLogin, gbc);

        txtLogin = new JTextField();
        txtLogin.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtLogin.setPreferredSize(new Dimension(280, 32));
        gbc.gridy = 1;
        painelForm.add(txtLogin, gbc);

        JLabel lblSenha = new JLabel("Senha");
        lblSenha.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridy = 2;
        painelForm.add(lblSenha, gbc);

        txtSenha = new JPasswordField();
        txtSenha.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtSenha.setPreferredSize(new Dimension(280, 32));
        gbc.gridy = 3;
        painelForm.add(txtSenha, gbc);

        btnEntrar = new JButton("Entrar");
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnEntrar.setBackground(new Color(30, 30, 50));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        btnEntrar.setPreferredSize(new Dimension(280, 36));
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 4;
        gbc.insets = new Insets(14, 0, 4, 0);
        painelForm.add(btnEntrar, gbc);

        lblMensagem = new JLabel(" ");
        lblMensagem.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMensagem.setForeground(Color.RED);
        lblMensagem.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        painelForm.add(lblMensagem, gbc);

        painelPrincipal.add(painelTopo, BorderLayout.NORTH);
        painelPrincipal.add(painelForm, BorderLayout.CENTER);
        setContentPane(painelPrincipal);

        btnEntrar.addActionListener(e -> realizarLogin());
        txtSenha.addActionListener(e -> realizarLogin());
        txtLogin.addActionListener(e -> txtSenha.requestFocus());
    }

    private void realizarLogin() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());
        try {
            Autenticavel usuario = SistemaPonto.getInstance()
                    .getAutenticacaoService().login(login, senha);
            dispose();
            new TelaPrincipal(usuario).setVisible(true);
        } catch (AutenticacaoException ex) {
            lblMensagem.setText(ex.getMessage());
            txtSenha.setText("");
            txtSenha.requestFocus();
        }
    }
}
