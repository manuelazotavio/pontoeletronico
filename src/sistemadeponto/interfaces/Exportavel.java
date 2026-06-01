package sistemadeponto.interfaces;

import java.io.IOException;

public interface Exportavel {
    void exportar(String caminho) throws IOException;
}
