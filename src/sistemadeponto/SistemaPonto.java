package sistemadeponto;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import sistemadeponto.model.RegistroPonto;
import sistemadeponto.service.AutenticacaoService;
import sistemadeponto.service.FuncionarioService;
import sistemadeponto.service.GerenciamentoPonto;
import sistemadeponto.service.PersistenciaService;

public class SistemaPonto {

    private static SistemaPonto instance;

    private final FuncionarioService funcionarioService;
    private final GerenciamentoPonto gerenciamentoPonto;
    private final PersistenciaService persistenciaService;
    private final AutenticacaoService autenticacaoService;
    private final Administrador administrador;

    private SistemaPonto() {
        persistenciaService = new PersistenciaService();
        funcionarioService = new FuncionarioService();
        gerenciamentoPonto = new GerenciamentoPonto();
        administrador = new Administrador("Administrador", "00000000000",
                "admin@sistema.com", "0000000000", "admin", "admin123");
        autenticacaoService = new AutenticacaoService(funcionarioService, administrador);
        carregarDados();
    }

    public static synchronized SistemaPonto getInstance() {
        if (instance == null) {
            instance = new SistemaPonto();
        }
        return instance;
    }

    private void carregarDados() {
        try {
            ArrayList<Funcionario> fs = persistenciaService.carregarFuncionarios();
            funcionarioService.setFuncionarios(fs);
            ArrayList<RegistroPonto> rs = persistenciaService.carregarRegistros();
            gerenciamentoPonto.setRegistros(rs);
        } catch (Exception e) {
            // nenhum dado salvo ainda, começa com listas vazias
        }
    }

    public void salvarDados() {
        try {
            persistenciaService.salvarFuncionarios(funcionarioService.listarTodos());
            persistenciaService.salvarRegistros(gerenciamentoPonto.listarTodos());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao salvar dados: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public FuncionarioService getFuncionarioService() { return funcionarioService; }
    public GerenciamentoPonto getGerenciamentoPonto() { return gerenciamentoPonto; }
    public PersistenciaService getPersistenciaService() { return persistenciaService; }
    public AutenticacaoService getAutenticacaoService() { return autenticacaoService; }
    public Administrador getAdministrador() { return administrador; }
}
