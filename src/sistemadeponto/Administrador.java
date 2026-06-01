package sistemadeponto;

import sistemadeponto.interfaces.Autenticavel;

public class Administrador extends Pessoa implements Autenticavel {

    private static final long serialVersionUID = 4L;

    private String login;
    private String senha;
    private boolean autenticado;

    public Administrador(String nome, String cpf, String email, String telefone,
            String login, String senha) {
        super(nome, cpf, email, telefone);
        this.login = login;
        this.senha = senha;
        this.autenticado = false;
    }

    @Override
    public boolean autenticar(String login, String senha) {
        if (this.login.equals(login) && this.senha.equals(senha)) {
            this.autenticado = true;
            return true;
        }
        return false;
    }

    @Override
    public String getLogin() { return login; }

    @Override
    public boolean estaAutenticado() { return autenticado; }

    public void logout() { this.autenticado = false; }

    @Override
    public String exibirDados() {
        return "Administrador: " + getNome();
    }

    @Override
    public String toString() {
        return getNome() + " [ADMIN]";
    }
}
