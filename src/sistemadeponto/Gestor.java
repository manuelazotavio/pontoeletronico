package sistemadeponto;

import java.util.ArrayList;
import sistemadeponto.exceptions.AdicionarFuncionarioEquipeException;

public class Gestor extends Funcionario {

    private static final long serialVersionUID = 3L;

    private String departamento;
    private ArrayList<Funcionario> equipe;
    private int tentativasLogin;
    private static final int MAX_TENTATIVAS = 3;
    private boolean bloqueado;

    public Gestor(String matricula, double salario, String departamento,
            String login, String senha,
            String nome, String cpf, String email, String telefone) {
        super(matricula, salario, "Gestor", login, senha, nome, cpf, email, telefone);
        this.departamento = departamento;
        this.equipe = new ArrayList<>();
        this.tentativasLogin = 0;
        this.bloqueado = false;
    }

    public void adicionarFuncionario(Funcionario f) throws AdicionarFuncionarioEquipeException {
        if (f == null) {
            throw new AdicionarFuncionarioEquipeException("Funcionário não pode ser nulo.");
        }
        for (Funcionario membro : equipe) {
            if (membro.getMatricula().equals(f.getMatricula())) {
                throw new AdicionarFuncionarioEquipeException("Funcionário já está na equipe.");
            }
        }
        equipe.add(f);
    }

    public void removerFuncionario(String matricula) throws AdicionarFuncionarioEquipeException {
        Funcionario alvo = null;
        for (Funcionario f : equipe) {
            if (f.getMatricula().equals(matricula)) {
                alvo = f;
                break;
            }
        }
        if (alvo == null) {
            throw new AdicionarFuncionarioEquipeException("Funcionário não encontrado na equipe.");
        }
        equipe.remove(alvo);
    }

    @Override
    public boolean autenticar(String login, String senha) {
        if (bloqueado) return false;
        boolean ok = super.autenticar(login, senha);
        if (!ok) {
            tentativasLogin++;
            if (tentativasLogin >= MAX_TENTATIVAS) {
                bloqueado = true;
            }
        } else {
            tentativasLogin = 0;
        }
        return ok;
    }

    @Override
    public String exibirDados() {
        return "Gestor: " + getNome() + " | Depto: " + departamento
                + " | Equipe: " + equipe.size() + " funcionário(s)";
    }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public ArrayList<Funcionario> getEquipe() { return equipe; }

    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }

    public int getTentativasLogin() { return tentativasLogin; }
}
