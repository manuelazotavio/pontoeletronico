/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemadeponto;

import sistemadeponto.interfaces.Autenticavel;

/**
 *
 * @author CG3038947
 */
public class Funcionario extends Pessoa implements Autenticavel {

    private String matricula;
    private Integer salario;
    private String login;
    private String senha;
    private boolean autenticado;

    public Funcionario(String matricula, Integer salario, String login, String senha, boolean autenticado, String nome, Integer cpf, String email, Integer telefone) {
        super(nome, cpf, email, telefone);
        this.matricula = matricula;
        this.salario = salario;
        this.login = login;
        this.senha = senha;
        this.autenticado = autenticado;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Integer getSalario() {
        return salario;
    }

    public void setSalario(Integer salario) {
        this.salario = salario;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public boolean isAutenticado() {
        return autenticado;
    }

    public void setAutenticado(boolean autenticado) {
        this.autenticado = autenticado;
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
    public String getLogin() {
        return this.login;
    }
    
    @Override
    public boolean estaAutenticado() {
        return this.autenticado;
    }
    
    public void logout() {
        this.autenticado = false;
    }
    
    @Override
    public void exibirDados() {
        System.out.println("Matrícula: " + matricula);
        System.out.println("Nome: " + getNome());
    }
    
}
