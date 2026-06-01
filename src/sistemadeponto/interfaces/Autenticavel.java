package sistemadeponto.interfaces;

public interface Autenticavel {
    boolean autenticar(String login, String senha);
    String getLogin();
    boolean estaAutenticado();
}
