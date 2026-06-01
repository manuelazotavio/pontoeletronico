package sistemadeponto.service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import sistemadeponto.Funcionario;
import sistemadeponto.interfaces.Exportavel;
import sistemadeponto.model.RegistroPonto;

public class PersistenciaService implements Exportavel {

    private static final String DIR = "dados" + File.separator;
    private static final String ARQUIVO_FUNCIONARIOS = DIR + "funcionarios.dat";
    private static final String ARQUIVO_REGISTROS = DIR + "registros.dat";

    public PersistenciaService() {
        new File(DIR).mkdirs();
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Funcionario> carregarFuncionarios() throws IOException, ClassNotFoundException {
        File arquivo = new File(ARQUIVO_FUNCIONARIOS);
        if (!arquivo.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (ArrayList<Funcionario>) ois.readObject();
        }
    }

    public void salvarFuncionarios(ArrayList<Funcionario> funcionarios) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_FUNCIONARIOS))) {
            oos.writeObject(funcionarios);
        }
    }

    @SuppressWarnings("unchecked")
    public ArrayList<RegistroPonto> carregarRegistros() throws IOException, ClassNotFoundException {
        File arquivo = new File(ARQUIVO_REGISTROS);
        if (!arquivo.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (ArrayList<RegistroPonto>) ois.readObject();
        }
    }

    public void salvarRegistros(ArrayList<RegistroPonto> registros) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_REGISTROS))) {
            oos.writeObject(registros);
        }
    }

    @Override
    public void exportar(String caminho) throws IOException {
        new File(caminho).getParentFile().mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho))) {
            pw.println("=== Sistema de Ponto Eletrônico ===");
            pw.println("Exportado em: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            pw.println("Arquivo gerado com sucesso.");
        }
    }
}
