import java.util.HashMap;
import java.util.Map;

public final class Fita {
    private final Map<Long, String> celulas = new HashMap<>();
    private final String branco;
    private long cabecote;

    public Fita(String[] cadeia, String branco) {
        this.branco = branco;
        for (int i = 0; i < cadeia.length; i++) {
            celulas.put((long) i, cadeia[i]);
        }
    }

    public String ler(long posicao) {
        return celulas.getOrDefault(posicao, branco);
    }

    public String ler() {
        return ler(cabecote);
    }

    void escrever(String simbolo) {
        if (branco.equals(simbolo)) {
            celulas.remove(cabecote);
        } else {
            celulas.put(cabecote, simbolo);
        }
    }

    void mover(char direcao) {
        cabecote += direcao == 'D' ? 1 : -1;
    }

    public long getCabecote() {
        return cabecote;
    }
}
