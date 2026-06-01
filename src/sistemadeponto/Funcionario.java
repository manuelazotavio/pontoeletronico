package sistemadeponto;

import sistemadeponto.interfaces.Autenticavel;

public class Funcionario extends Pessoa implements Autenticavel {

    private static final long serialVersionUID = 2L;

    private String matricula;
    private double salario;
    private String cargo;
    private String login;
    private String senha;
    private boolean autenticado;

    public Funcionario(String matricula, double salario, String cargo,
            String login, String senha,
            String nome, String cpf, String email, String telefone) {
        super(nome, cpf, email, telefone);
        this.matricula = matricula;
        this.salario = salario;
        this.cargo = cargo;
        this.login = login;
        this.senha = senha;
        this.autenticado = false;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public void setSenha(String senha) { this.senha = senha; }

    public void setLogin(String login) { this.login = login; }

    @Override
    public boolean autenticar(String login, String senha) {
        if (this.login.equals(login) && this.senha.equals(senha)) {
            this.autenticado = true;
            return true;
        }
        return false;
    }

    @Override
    public String getLogin() { return this.login; }

    @Override
    public boolean estaAutenticado() { return this.autenticado; }

    public void logout() { this.autenticado = false; }

    @Override
    public String exibirDados() {
        return "Matrícula: " + matricula + " | Nome: " + getNome() + " | Cargo: " + cargo;
    }

    @Override
    public String toString() {
        return getNome() + " [" + matricula + "]";
    }
}
