package sistemadeponto.model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import sistemadeponto.exceptions.HorarioInvalidoException;

public abstract class RegistroPonto implements Serializable {

    private static final long serialVersionUID = 5L;

    private String matriculaFuncionario;
    private LocalDate data;
    private ArrayList<LocalTime> batidas;

    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RegistroPonto(String matriculaFuncionario, LocalDate data) {
        this.matriculaFuncionario = matriculaFuncionario;
        this.data = data;
        this.batidas = new ArrayList<>();
    }

    public void registrarBatida(LocalTime hora) throws HorarioInvalidoException {
        if (hora == null) {
            throw new HorarioInvalidoException("Horário da batida não pode ser nulo.");
        }
        if (!batidas.isEmpty() && !hora.isAfter(batidas.get(batidas.size() - 1))) {
            throw new HorarioInvalidoException(
                    "Horário deve ser posterior à última batida ("
                    + batidas.get(batidas.size() - 1).format(FMT_HORA) + ").");
        }
        batidas.add(hora);
    }

    protected double calcularHorasBrutas() {
        double total = 0;
        for (int i = 0; i + 1 < batidas.size(); i += 2) {
            Duration d = Duration.between(batidas.get(i), batidas.get(i + 1));
            total += d.toMinutes() / 60.0;
        }
        return total;
    }

    public abstract double calcularHoras();
    public abstract String getTipo();

    public boolean isFechado() {
        return !batidas.isEmpty() && batidas.size() % 2 == 0;
    }

    public boolean isAberto() {
        return !batidas.isEmpty() && batidas.size() % 2 == 1;
    }

    public String getProximaAcao() {
        if (batidas.isEmpty()) return "Registrar entrada";
        if (isAberto()) return "Registrar saída";
        return "Registrar retorno";
    }

    public String formatarBatidas() {
        if (batidas.isEmpty()) return "—";
        StringBuilder sb = new StringBuilder();
        String[] labels = {"Entrada", "Saída", "Retorno", "Saída", "Retorno", "Saída", "Retorno", "Saída"};
        for (int i = 0; i < batidas.size(); i++) {
            if (i > 0) sb.append("  →  ");
            String label = i < labels.length ? labels[i] : (i % 2 == 0 ? "Entrada" : "Saída");
            sb.append(label).append(": ").append(batidas.get(i).format(FMT_HORA));
        }
        return sb.toString();
    }

    public String getMatriculaFuncionario() { return matriculaFuncionario; }
    public LocalDate getData() { return data; }
    public ArrayList<LocalTime> getBatidas() {
        if (batidas == null) batidas = new ArrayList<>();
        return batidas;
    }

    private void readObject(java.io.ObjectInputStream in)
            throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (batidas == null) batidas = new ArrayList<>();
    }

    public LocalTime getUltimaBatida() {
        return batidas.isEmpty() ? null : batidas.get(batidas.size() - 1);
    }

    @Override
    public String toString() {
        return data.format(FMT_DATA) + " | " + getTipo()
                + " | " + formatarBatidas()
                + " | Total: " + String.format("%.1fh", calcularHoras());
    }
}
