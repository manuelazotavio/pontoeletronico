package sistemadeponto.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import sistemadeponto.exceptions.HorarioInvalidoException;
import sistemadeponto.model.PontoHoraExtra;
import sistemadeponto.model.PontoNormal;
import sistemadeponto.model.RegistroPonto;

public class GerenciamentoPonto {

    private ArrayList<RegistroPonto> registros;

    public GerenciamentoPonto() {
        this.registros = new ArrayList<>();
    }

    public RegistroPonto obterOuCriarRegistro(String matricula, LocalDate data) {
        for (RegistroPonto r : registros) {
            if (r.getMatriculaFuncionario().equals(matricula) && r.getData().equals(data)) {
                return r;
            }
        }
        RegistroPonto novo = new PontoNormal(matricula, data);
        registros.add(novo);
        return novo;
    }

    public void registrarBatida(String matricula, LocalDate data, LocalTime hora)
            throws HorarioInvalidoException {
        if (hora == null) {
            throw new HorarioInvalidoException("Horário da batida não pode ser nulo.");
        }
        RegistroPonto registro = obterOuCriarRegistro(matricula, data);
        registro.registrarBatida(hora);
    }

    public void registrarBatidaAgora(String matricula) throws HorarioInvalidoException {
        registrarBatida(matricula, LocalDate.now(), LocalTime.now().withSecond(0).withNano(0));
    }

    public void converterParaHoraExtra(String matricula, LocalDate data, double percentual)
            throws HorarioInvalidoException {
        RegistroPonto atual = null;
        int index = -1;
        for (int i = 0; i < registros.size(); i++) {
            RegistroPonto r = registros.get(i);
            if (r.getMatriculaFuncionario().equals(matricula) && r.getData().equals(data)) {
                atual = r;
                index = i;
                break;
            }
        }
        if (atual == null || !(atual instanceof PontoNormal)) return;
        PontoHoraExtra extra = new PontoHoraExtra(matricula, data, percentual);
        for (LocalTime batida : atual.getBatidas()) {
            extra.registrarBatida(batida);
        }
        registros.set(index, extra);
    }

    public ArrayList<RegistroPonto> buscarPorMatricula(String matricula) {
        ArrayList<RegistroPonto> resultado = new ArrayList<>();
        for (RegistroPonto r : registros) {
            if (r.getMatriculaFuncionario().equals(matricula)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public ArrayList<RegistroPonto> buscarPorData(LocalDate data) {
        ArrayList<RegistroPonto> resultado = new ArrayList<>();
        for (RegistroPonto r : registros) {
            if (r.getData().equals(data)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public RegistroPonto buscarRegistroDodia(String matricula, LocalDate data) {
        for (RegistroPonto r : registros) {
            if (r.getMatriculaFuncionario().equals(matricula) && r.getData().equals(data)) {
                return r;
            }
        }
        return null;
    }

    public void excluir(int index) {
        if (index < 0 || index >= registros.size()) {
            throw new IndexOutOfBoundsException("Índice de registro inválido.");
        }
        registros.remove(index);
    }

    public ArrayList<RegistroPonto> listarTodos() {
        return registros;
    }

    public void setRegistros(ArrayList<RegistroPonto> registros) {
        this.registros = registros;
    }
}
