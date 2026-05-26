/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemadeponto;

/**
 *
 * @author CG3038947
 */
public class Administrador extends Pessoa {
    
    private boolean admin;

    public Administrador(boolean admin, String nome, Integer cpf, String email, Integer telefone) {
        super(nome, cpf, email, telefone);
        this.admin = admin;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
    
    
    
}
