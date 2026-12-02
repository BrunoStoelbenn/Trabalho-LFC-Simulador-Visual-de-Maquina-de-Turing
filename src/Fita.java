import java.util.HashMap;
import java.util.Map;

/**
 * Fita infinita (nos dois sentidos) da máquina de Turing.
 * Só guarda as células que não contêm o símbolo branco.
 */
public final class Fita {
    private final Map<Long, String> celulas = new HashMap<>();
    private final String branco;
    private long cabecote;

    /**
     * Cria a fita colocando a cadeia de entrada a partir da posição 0,
     * com o cabeçote posicionado sobre o primeiro símbolo.
     */
    public Fita(String[] cadeia, String branco) {
        this.branco = branco;
        for (int i = 0; i < cadeia.length; i++) {
            celulas.put((long) i, cadeia[i]);
        }
    }

    /** Retorna o símbolo da posição informada (ou o branco, se a célula estiver vazia). */
    public String ler(long posicao) {
        return celulas.getOrDefault(posicao, branco);
    }

    /** Retorna o símbolo que está sob o cabeçote. */
    public String ler() {
        return ler(cabecote);
    }

    /**
     * Escreve um símbolo na célula sob o cabeçote.
     * Escrever o branco remove a célula do mapa, mantendo a fita compacta.
     */
    void escrever(String simbolo) {
        if (branco.equals(simbolo)) {
            celulas.remove(cabecote);
        } else {
            celulas.put(cabecote, simbolo);
        }
    }

    /** Move o cabeçote uma célula: 'D' para a direita, qualquer outro valor ('E') para a esquerda. */
    void mover(char direcao) {
        cabecote += direcao == 'D' ? 1 : -1;
    }

    /** Retorna a posição atual do cabeçote. */
    public long getCabecote() {
        return cabecote;
    }
}
