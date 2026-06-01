package sistemadeponto.service;

import java.util.ArrayList;
import sistemadeponto.Funcionario;
import sistemadeponto.exceptions.FuncionarioNaoEncontradoException;

public class FuncionarioService {

    private ArrayList<Funcionario> funcionarios;

    public FuncionarioService() {
        this.funcionarios = new ArrayList<>();
    }

    public void cadastrar(Funcionario f) {
        funcionarios.add(f);
    }

    public Funcionario buscarPorMatricula(String matricula) throws FuncionarioNaoEncontradoException {
        for (Funcionario f : funcionarios) {
            if (f.getMatricula().equals(matricula)) {
                return f;
            }
        }
        throw new FuncionarioNaoEncontradoException("Funcionário com matrícula '" + matricula + "' não encontrado.");
    }

    public ArrayList<Funcionario> buscarPorNome(String nome) {
        ArrayList<Funcionario> resultado = new ArrayList<>();
        for (Funcionario f : funcionarios) {
            if (f.getNome().toLowerCase().contains(nome.toLowerCase())) {
                resultado.add(f);
            }
        }
        return resultado;
    }

    public void editar(String matricula, String novoNome, String novoEmail,
            String novoTelefone, double novoSalario, String novoCargo)
            throws FuncionarioNaoEncontradoException {
        Funcionario f = buscarPorMatricula(matricula);
        f.setNome(novoNome);
        f.setEmail(novoEmail);
        f.setTelefone(novoTelefone);
        f.setSalario(novoSalario);
        f.setCargo(novoCargo);
    }

    public void excluir(String matricula) throws FuncionarioNaoEncontradoException {
        Funcionario f = buscarPorMatricula(matricula);
        funcionarios.remove(f);
    }

    public ArrayList<Funcionario> listarTodos() {
        return funcionarios;
    }

    public void setFuncionarios(ArrayList<Funcionario> funcionarios) {
        this.funcionarios = funcionarios;
    }

    public boolean matriculaExiste(String matricula) {
        for (Funcionario f : funcionarios) {
            if (f.getMatricula().equals(matricula)) return true;
        }
        return false;
    }
}
