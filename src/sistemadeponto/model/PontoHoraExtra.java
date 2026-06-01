package sistemadeponto.model;

import java.time.LocalDate;

public class PontoHoraExtra extends RegistroPonto {

    private static final long serialVersionUID = 7L;

    private double percentualAdicional;
    private static final double HORAS_NORMAIS = 8.0;

    public PontoHoraExtra(String matriculaFuncionario, LocalDate data, double percentualAdicional) {
        super(matriculaFuncionario, data);
        this.percentualAdicional = percentualAdicional;
    }

    @Override
    public double calcularHoras() {
        double total = calcularHorasBrutas();
        double normais = Math.min(total, HORAS_NORMAIS);
        double extras = Math.max(0, total - HORAS_NORMAIS);
        return normais + extras * (1.0 + percentualAdicional / 100.0);
    }

    @Override
    public String getTipo() {
        return "Hora Extra (" + (int) percentualAdicional + "%)";
    }

    public double getPercentualAdicional() { return percentualAdicional; }
    public void setPercentualAdicional(double percentualAdicional) {
        this.percentualAdicional = percentualAdicional;
    }
}
