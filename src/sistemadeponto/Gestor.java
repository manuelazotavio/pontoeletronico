/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemadeponto;

import java.util.ArrayList;

/**
 *
 * @author CG3038947
 */
public class Gestor extends Funcionario {
    
    private ArrayList<Funcionario> equipe;
    private String departamento;
    private int tentativasLogin;
    private static final int MAX_TENTATIVAS = 3;
    private boolean bloqueado;

    public Gestor(ArrayList<Funcionario> equipe, String departamento, int tentativasLogin, boolean bloqueado, String matricula, Integer salario, String login, String senha, boolean autenticado, String nome, Integer cpf, String email, Integer telefone) {
        super(matricula, salario, login, senha, autenticado, nome, cpf, email, telefone);
        this.equipe = equipe;
        this.departamento = departamento;
        this.tentativasLogin = tentativasLogin;
        this.bloqueado = bloqueado;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public int getTentativasLogin() {
        return tentativasLogin;
    }

    public void setTentativasLogin(int tentativasLogin) {
        this.tentativasLogin = tentativasLogin;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }
    

    public ArrayList<Funcionario> getEquipe() {
        return equipe;
    }

    public void setEquipe(ArrayList<Funcionario> equipe) {
        this.equipe = equipe;
    }

   
    @Override
    public void exibirDados() {
        System.out.println("Departamento: " + getMatricula());
        System.out.println("Nome: " + getNome());
    }
    
    
}
