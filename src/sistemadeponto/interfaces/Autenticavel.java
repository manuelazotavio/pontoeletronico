/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package sistemadeponto.interfaces;


/**
 *
 * @author CG3038947
 */
public interface Autenticavel {
    boolean autenticar(String login, String senha);
    
    String getLogin();
    
    default boolean estaAutenticado(){
        return false;
    }
}
