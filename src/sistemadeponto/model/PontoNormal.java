package sistemadeponto.model;

import java.time.LocalDate;

public class PontoNormal extends RegistroPonto {

    private static final long serialVersionUID = 6L;

    public PontoNormal(String matriculaFuncionario, LocalDate data) {
        super(matriculaFuncionario, data);
    }

    @Override
    public double calcularHoras() {
        return calcularHorasBrutas();
    }

    @Override
    public String getTipo() {
        return "Normal";
    }
}
