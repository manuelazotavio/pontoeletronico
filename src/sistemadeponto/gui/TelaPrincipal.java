package sistemadeponto.gui;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import sistemadeponto.*;
import sistemadeponto.exceptions.FuncionarioNaoEncontradoException;
import sistemadeponto.exceptions.HorarioInvalidoException;
import sistemadeponto.interfaces.Autenticavel;
import sistemadeponto.model.RegistroPonto;
import sistemadeponto.service.FuncionarioService;
import sistemadeponto.service.GerenciamentoPonto;

public class TelaPrincipal extends JFrame {

    private final Autenticavel usuarioLogado;
    private final SistemaPonto sistema;
    private JTabbedPane abas;

    private DefaultTableModel modeloFuncionarios;
    private JTable tabelaFuncionarios;
    private JTextField txtBuscarFuncionario;

    private DefaultTableModel modeloPontos;
    private JTable tabelaPontos;
    private JTextField txtFiltroMatricula;

    private JLabel lblStatusBatida;
    private JLabel lblUltimaBatida;
    private JLabel lblTotalHoje;
    private DefaultTableModel modeloBatidasHoje;

    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TelaPrincipal(Autenticavel usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        this.sistema = SistemaPonto.getInstance();
        configurarJanela();
        configurarComponentes();
    }

    private void configurarJanela() {
        setTitle("Sistema de Ponto Eletrônico");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(750, 520));
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                sair();
            }
        });
    }

    private void configurarComponentes() {
        JPanel painelRaiz = new JPanel(new BorderLayout());
        painelRaiz.add(criarPainelTopo(), BorderLayout.NORTH);

        abas = new JTabbedPane();
        abas.setFont(new Font("SansSerif", Font.PLAIN, 13));

        if (usuarioLogado instanceof Administrador) {
            abas.addTab("Funcionários", criarAbaFuncionarios());
        }

        abas.addTab("Registrar Ponto", criarAbaRegistrarPonto());
        abas.addTab("Relatório de Pontos", criarAbaRelatorio());

        painelRaiz.add(abas, BorderLayout.CENTER);
        setContentPane(painelRaiz);
    }

    private JPanel criarPainelTopo() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(30, 30, 50));
        painel.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel lblBemVindo = new JLabel("Bem-vindo(a), " + obterNomeUsuario());
        lblBemVindo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblBemVindo.setForeground(Color.WHITE);

        JLabel lblPerfil = new JLabel(obterPerfilUsuario());
        lblPerfil.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPerfil.setForeground(new Color(180, 180, 220));

        JPanel painelInfo = new JPanel(new GridLayout(2, 1));
        painelInfo.setOpaque(false);
        painelInfo.add(lblBemVindo);
        painelInfo.add(lblPerfil);

        JButton btnSair = new JButton("Sair");
        btnSair.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSair.setBackground(new Color(200, 60, 60));
        btnSair.setForeground(Color.WHITE);
        btnSair.setFocusPainted(false);
        btnSair.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSair.addActionListener(e -> sair());

        painel.add(painelInfo, BorderLayout.WEST);
        painel.add(btnSair, BorderLayout.EAST);
        return painel;
    }

    private String obterNomeUsuario() {
        if (usuarioLogado instanceof Pessoa) return ((Pessoa) usuarioLogado).getNome();
        return usuarioLogado.getLogin();
    }

    private String obterPerfilUsuario() {
        if (usuarioLogado instanceof Administrador) return "Perfil: Administrador";
        if (usuarioLogado instanceof Gestor) return "Perfil: Gestor";
        if (usuarioLogado instanceof Funcionario) return "Perfil: Funcionário";
        return "";
    }

    private JPanel criarAbaFuncionarios() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtBuscarFuncionario = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnLimpar = new JButton("Listar Todos");
        painelBusca.add(new JLabel("Buscar por nome:"));
        painelBusca.add(txtBuscarFuncionario);
        painelBusca.add(btnBuscar);
        painelBusca.add(btnLimpar);

        String[] colunas = {"Matrícula", "Nome", "Cargo", "E-mail", "Telefone", "Salário"};
        modeloFuncionarios = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaFuncionarios = new JTable(modeloFuncionarios);
        tabelaFuncionarios.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabelaFuncionarios.setRowHeight(24);
        tabelaFuncionarios.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabelaFuncionarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnNovo = new JButton("Novo Funcionário");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        estilizarBotao(btnNovo, new Color(40, 140, 70));
        estilizarBotao(btnEditar, new Color(50, 100, 200));
        estilizarBotao(btnExcluir, new Color(200, 60, 60));
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);

        painel.add(painelBusca, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaFuncionarios), BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);

        carregarTabelaFuncionarios(sistema.getFuncionarioService().listarTodos());

        btnNovo.addActionListener(e -> abrirDialogFuncionario(null));
        btnEditar.addActionListener(e -> editarFuncionarioSelecionado());
        btnExcluir.addActionListener(e -> excluirFuncionarioSelecionado());
        btnBuscar.addActionListener(e -> buscarFuncionarios());
        txtBuscarFuncionario.addActionListener(e -> buscarFuncionarios());
        btnLimpar.addActionListener(e -> {
            txtBuscarFuncionario.setText("");
            carregarTabelaFuncionarios(sistema.getFuncionarioService().listarTodos());
        });

        return painel;
    }

    private void carregarTabelaFuncionarios(ArrayList<Funcionario> lista) {
        modeloFuncionarios.setRowCount(0);
        for (Funcionario f : lista) {
            modeloFuncionarios.addRow(new Object[]{
                f.getMatricula(), f.getNome(), f.getCargo(),
                f.getEmail(), f.getTelefone(),
                String.format("R$ %.2f", f.getSalario())
            });
        }
    }

    private void buscarFuncionarios() {
        String termo = txtBuscarFuncionario.getText().trim();
        if (termo.isEmpty()) {
            carregarTabelaFuncionarios(sistema.getFuncionarioService().listarTodos());
        } else {
            carregarTabelaFuncionarios(sistema.getFuncionarioService().buscarPorNome(termo));
        }
    }

    private void abrirDialogFuncionario(Funcionario f) {
        TelaFuncionarioDialog dialog = new TelaFuncionarioDialog(this, f);
        dialog.setVisible(true);
        if (dialog.isSalvo()) {
            carregarTabelaFuncionarios(sistema.getFuncionarioService().listarTodos());
            sistema.salvarDados();
        }
    }

    private void editarFuncionarioSelecionado() {
        int linha = tabelaFuncionarios.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um funcionário para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String matricula = (String) modeloFuncionarios.getValueAt(linha, 0);
        try {
            abrirDialogFuncionario(sistema.getFuncionarioService().buscarPorMatricula(matricula));
        } catch (FuncionarioNaoEncontradoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirFuncionarioSelecionado() {
        int linha = tabelaFuncionarios.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um funcionário para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nome = (String) modeloFuncionarios.getValueAt(linha, 1);
        String matricula = (String) modeloFuncionarios.getValueAt(linha, 0);
        int conf = JOptionPane.showConfirmDialog(this, "Confirmar exclusão de " + nome + "?",
                "Confirmação", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            sistema.getFuncionarioService().excluir(matricula);
            carregarTabelaFuncionarios(sistema.getFuncionarioService().listarTodos());
            sistema.salvarDados();
        } catch (FuncionarioNaoEncontradoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel criarAbaRegistrarPonto() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel painelStatus = new JPanel(new GridLayout(3, 1, 4, 4));
        painelStatus.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(30, 30, 50)),
                "Status de Hoje", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12)));

        lblStatusBatida = new JLabel("—");
        lblStatusBatida.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblUltimaBatida = new JLabel("Última batida: —");
        lblUltimaBatida.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblTotalHoje = new JLabel("Total trabalhado hoje: 0,0h");
        lblTotalHoje.setFont(new Font("SansSerif", Font.PLAIN, 13));
        painelStatus.add(lblStatusBatida);
        painelStatus.add(lblUltimaBatida);
        painelStatus.add(lblTotalHoje);

        String[] colsBatidas = {"#", "Horário", "Tipo"};
        modeloBatidasHoje = new DefaultTableModel(colsBatidas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelaBatidasHoje = new JTable(modeloBatidasHoje);
        tabelaBatidasHoje.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabelaBatidasHoje.setRowHeight(24);
        tabelaBatidasHoje.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabelaBatidasHoje.getColumnModel().getColumn(0).setMaxWidth(30);
        tabelaBatidasHoje.getColumnModel().getColumn(1).setPreferredWidth(80);
        JScrollPane scrollBatidas = new JScrollPane(tabelaBatidasHoje);
        scrollBatidas.setPreferredSize(new Dimension(0, 180));

        JPanel painelAcao = new JPanel(new GridBagLayout());
        painelAcao.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(30, 30, 50)),
                "Registrar Batida", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        boolean isAdmin = usuarioLogado instanceof Administrador;

        JTextField txtMatriculaAdmin = new JTextField(10);
        if (isAdmin) {
            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
            painelAcao.add(new JLabel("Matrícula:"), gbc);
            txtMatriculaAdmin.setFont(new Font("SansSerif", Font.PLAIN, 13));
            gbc.gridx = 1; gbc.weightx = 1;
            painelAcao.add(txtMatriculaAdmin, gbc);
        }

        JButton btnAgora = new JButton("Bater Ponto AGORA");
        estilizarBotao(btnAgora, new Color(30, 30, 50));
        btnAgora.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnAgora.setPreferredSize(new Dimension(0, 42));
        gbc.gridx = 0; gbc.gridy = isAdmin ? 1 : 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 8, 10, 8);
        painelAcao.add(btnAgora, gbc);

        JPanel painelCentro = new JPanel(new BorderLayout(0, 10));
        painelCentro.add(scrollBatidas, BorderLayout.CENTER);
        painelCentro.add(painelAcao, BorderLayout.SOUTH);

        painel.add(painelStatus, BorderLayout.NORTH);
        painel.add(painelCentro, BorderLayout.CENTER);

        String matriculaUsuario = (usuarioLogado instanceof Funcionario)
                ? ((Funcionario) usuarioLogado).getMatricula() : "";

        atualizarStatusPonto(matriculaUsuario);

        btnAgora.addActionListener(e -> {
            String mat = isAdmin ? txtMatriculaAdmin.getText().trim() : matriculaUsuario;
            if (mat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe a matrícula.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            executarBatida(mat, LocalDate.now(), LocalTime.now().withSecond(0).withNano(0));
        });

        return painel;
    }

    private void executarBatida(String matricula, LocalDate data, LocalTime hora) {
        try {
            if (!(usuarioLogado instanceof Administrador)) {
                sistema.getFuncionarioService().buscarPorMatricula(matricula);
            }
            sistema.getGerenciamentoPonto().registrarBatida(matricula, data, hora);
            sistema.salvarDados();
            atualizarStatusPonto(matricula);
            atualizarTabelaRelatorio();
        } catch (HorarioInvalidoException | FuncionarioNaoEncontradoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarStatusPonto(String matricula) {
        if (matricula == null || matricula.isEmpty()) return;
        RegistroPonto registro = sistema.getGerenciamentoPonto()
                .buscarRegistroDodia(matricula, LocalDate.now());

        modeloBatidasHoje.setRowCount(0);
        String[] tiposLabel = {"Entrada", "Saída", "Retorno", "Saída", "Retorno", "Saída", "Retorno", "Saída"};

        if (registro == null || registro.getBatidas().isEmpty()) {
            lblStatusBatida.setText("Fora do trabalho");
            lblStatusBatida.setForeground(new Color(150, 150, 150));
            lblUltimaBatida.setText("Última batida: —");
            lblTotalHoje.setText("Total trabalhado hoje: 0,0h");
        } else {
            ArrayList<LocalTime> batidas = registro.getBatidas();
            for (int i = 0; i < batidas.size(); i++) {
                String tipo = i < tiposLabel.length ? tiposLabel[i] : (i % 2 == 0 ? "Entrada" : "Saída");
                modeloBatidasHoje.addRow(new Object[]{i + 1, batidas.get(i).format(FMT_HORA), tipo});
            }
            LocalTime ultima = registro.getUltimaBatida();
            lblUltimaBatida.setText("Última batida: " + ultima.format(FMT_HORA));
            lblTotalHoje.setText(String.format("Total trabalhado hoje: %.1fh", registro.calcularHoras()));

            if (registro.isAberto()) {
                lblStatusBatida.setText("Trabalhando");
                lblStatusBatida.setForeground(new Color(30, 140, 70));
            } else {
                lblStatusBatida.setText("Fora do trabalho");
                lblStatusBatida.setForeground(new Color(150, 80, 20));
            }
        }
    }

    private JPanel criarAbaRelatorio() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtFiltroMatricula = new JTextField(15);
        JButton btnFiltrar = new JButton("Filtrar");
        JButton btnTodos = new JButton("Todos");
        JButton btnExcluir = new JButton("Excluir Selecionado");
        estilizarBotao(btnExcluir, new Color(200, 60, 60));
        painelFiltro.add(new JLabel("Matrícula:"));
        painelFiltro.add(txtFiltroMatricula);
        painelFiltro.add(btnFiltrar);
        painelFiltro.add(btnTodos);
        painelFiltro.add(btnExcluir);

        String[] colunas = {"#", "Matrícula", "Nome", "Data", "Tipo", "Batidas", "Total Horas"};
        modeloPontos = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaPontos = new JTable(modeloPontos);
        tabelaPontos.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelaPontos.setRowHeight(26);
        tabelaPontos.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabelaPontos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaPontos.getColumnModel().getColumn(0).setMaxWidth(40);
        tabelaPontos.getColumnModel().getColumn(5).setPreferredWidth(360);

        painel.add(painelFiltro, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaPontos), BorderLayout.CENTER);

        if (usuarioLogado instanceof Funcionario) {
            String mat = ((Funcionario) usuarioLogado).getMatricula();
            txtFiltroMatricula.setText(mat);
            txtFiltroMatricula.setEditable(false);
            btnTodos.setEnabled(false);
            carregarTabelaPontos(mat);
        } else {
            carregarTabelaTodosPontos();
        }

        btnFiltrar.addActionListener(e -> {
            String mat = txtFiltroMatricula.getText().trim();
            if (mat.isEmpty()) carregarTabelaTodosPontos();
            else carregarTabelaPontos(mat);
        });
        txtFiltroMatricula.addActionListener(e -> btnFiltrar.doClick());
        btnTodos.addActionListener(e -> {
            txtFiltroMatricula.setText("");
            carregarTabelaTodosPontos();
        });
        btnExcluir.addActionListener(e -> excluirPontoSelecionado());

        return painel;
    }

    private void carregarTabelaPontos(String matricula) {
        modeloPontos.setRowCount(0);
        ArrayList<RegistroPonto> todos = sistema.getGerenciamentoPonto().listarTodos();
        for (int i = 0; i < todos.size(); i++) {
            RegistroPonto r = todos.get(i);
            if (r.getMatriculaFuncionario().equals(matricula)) {
                modeloPontos.addRow(criarLinhaTabela(i, r));
            }
        }
    }

    private void carregarTabelaTodosPontos() {
        modeloPontos.setRowCount(0);
        ArrayList<RegistroPonto> todos = sistema.getGerenciamentoPonto().listarTodos();
        for (int i = 0; i < todos.size(); i++) {
            modeloPontos.addRow(criarLinhaTabela(i, todos.get(i)));
        }
    }

    private Object[] criarLinhaTabela(int index, RegistroPonto r) {
        String nome = "";
        try {
            nome = sistema.getFuncionarioService()
                    .buscarPorMatricula(r.getMatriculaFuncionario()).getNome();
        } catch (FuncionarioNaoEncontradoException ex) {
            nome = r.getMatriculaFuncionario();
        }
        return new Object[]{
            index,
            r.getMatriculaFuncionario(),
            nome,
            r.getData().format(FMT_DATA),
            r.getTipo(),
            r.formatarBatidas(),
            String.format("%.1f", r.calcularHoras())
        };
    }

    private void atualizarTabelaRelatorio() {
        String filtro = txtFiltroMatricula != null ? txtFiltroMatricula.getText().trim() : "";
        if (filtro.isEmpty()) carregarTabelaTodosPontos();
        else carregarTabelaPontos(filtro);
    }

    private void excluirPontoSelecionado() {
        int linha = tabelaPontos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um registro para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int indexReal = (int) modeloPontos.getValueAt(linha, 0);
        int conf = JOptionPane.showConfirmDialog(this, "Confirmar exclusão deste registro de ponto?",
                "Confirmação", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            sistema.getGerenciamentoPonto().excluir(indexReal);
            sistema.salvarDados();
            atualizarTabelaRelatorio();
            if (usuarioLogado instanceof Funcionario) {
                atualizarStatusPonto(((Funcionario) usuarioLogado).getMatricula());
            }
        } catch (IndexOutOfBoundsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void estilizarBotao(JButton btn, Color cor) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void sair() {
        int conf = JOptionPane.showConfirmDialog(this, "Deseja salvar e sair?",
                "Sair", JOptionPane.YES_NO_CANCEL_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            sistema.salvarDados();
            sistema.getAutenticacaoService().logout();
            dispose();
            new TelaLogin().setVisible(true);
        } else if (conf == JOptionPane.NO_OPTION) {
            sistema.getAutenticacaoService().logout();
            dispose();
            new TelaLogin().setVisible(true);
        }
    }
}
