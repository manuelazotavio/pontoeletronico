package sistemadeponto.service;

import sistemadeponto.Administrador;
import sistemadeponto.Funcionario;
import sistemadeponto.Gestor;
import sistemadeponto.exceptions.AutenticacaoException;
import sistemadeponto.interfaces.Autenticavel;

public class AutenticacaoService {

    private FuncionarioService funcionarioService;
    private Administrador administrador;
    private Autenticavel usuarioLogado;

    public AutenticacaoService(FuncionarioService funcionarioService, Administrador administrador) {
        this.funcionarioService = funcionarioService;
        this.administrador = administrador;
        this.usuarioLogado = null;
    }

    public Autenticavel login(String login, String senha) throws AutenticacaoException {
        if (login == null || login.isBlank() || senha == null || senha.isBlank()) {
            throw new AutenticacaoException("Login e senha são obrigatórios.");
        }

        if (administrador != null && administrador.autenticar(login, senha)) {
            usuarioLogado = administrador;
            return administrador;
        }

        for (Funcionario f : funcionarioService.listarTodos()) {
            if (f instanceof Gestor) {
                Gestor g = (Gestor) f;
                if (g.isBloqueado()) continue;
            }
            if (f.autenticar(login, senha)) {
                usuarioLogado = f;
                return f;
            }
        }

        throw new AutenticacaoException("Login ou senha inválidos.");
    }

    public void logout() {
        if (usuarioLogado instanceof Funcionario) {
            ((Funcionario) usuarioLogado).logout();
        } else if (usuarioLogado instanceof Administrador) {
            ((Administrador) usuarioLogado).logout();
        }
        usuarioLogado = null;
    }

    public Autenticavel getUsuarioLogado() {
        return usuarioLogado;
    }
}
