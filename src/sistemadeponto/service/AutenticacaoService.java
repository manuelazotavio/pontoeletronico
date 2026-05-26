/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemadeponto.service;

import java.util.ArrayList;
import sistemadeponto.Funcionario;
import sistemadeponto.exceptions.AutenticacaoException;
import sistemadeponto.interfaces.Autenticavel;

/**
 *
 * @author CG3038947
 */
public class AutenticacaoService {
    private ArrayList<Funcionario> funcionarios;
    private Autenticavel usuarioLogado;
    
    public AutenticacaoService(ArrayList<Funcionario> funcionarios) {
        this.funcionarios = funcionarios;
        this.usuarioLogado = null;
    }
    
    public Autenticavel login(String login, String senha) 
            throws AutenticacaoException {
        
        if (login == null || login.isBlank() || senha == null || senha.isBlank()) {
            throw new AutenticacaoException("Login e senha são obrigatórios");
        }
        
        for (Funcionario f : funcionarios) {
            if (f.autenticar(login, senha)) {
                this.usuarioLogado = f;
                return f;
            }
        }
        
        throw new AutenticacaoException("Login ou senha inválidos");
    }
    
    public void logout() {
        if (usuarioLogado instanceof Funcionario) {
            ((Funcionario) usuarioLogado).logout();
        }
        this.usuarioLogado = null;
    }
    
    public Autenticavel getUsuarioLogado() {
        return usuarioLogado;
    }
}
