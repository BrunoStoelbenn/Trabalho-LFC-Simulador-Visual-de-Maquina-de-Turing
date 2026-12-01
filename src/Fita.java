import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Fita {
    private List<String> celulas = new ArrayList<>();
    private String branco;
    private int cabecote = 0;

    public Fita(String[] cadeia, Set<String> alfabetoEntrada,
                Set<String> alfabetoFita, String branco) {

        // Ação semântica 1: o branco está no alfabeto da fita e fora do de entrada
        if (!alfabetoFita.contains(branco) || alfabetoEntrada.contains(branco)) {
            throw new IllegalArgumentException(
                "Erro Semântico: o branco '" + branco +
                "' deve pertencer ao alfabeto da fita e não ao de entrada.");
        }
        // Ação semântica 2: alfabeto de entrada contido no da fita
        if (!alfabetoFita.containsAll(alfabetoEntrada)) {
            throw new IllegalArgumentException(
                "Erro Semântico: o alfabeto de entrada deve estar contido no da fita.");
        }
        // Ação semântica 3: todos os símbolos da cadeia estão no alfabeto de entrada
        for (int i = 0; i < cadeia.length; i++) {
            if (!alfabetoEntrada.contains(cadeia[i])) {
                throw new IllegalArgumentException(
                    "Erro Semântico: o símbolo '" + cadeia[i] + "' (posição " + i +
                    ") não pertence ao alfabeto de entrada.");
            }
            celulas.add(cadeia[i]);
        }

        this.branco = branco;
        if (celulas.isEmpty()) {
            celulas.add(branco); // cadeia vazia
        }
    }

    public String ler() {
        return celulas.get(cabecote);
    }

    public void escrever(String simbolo) {
        celulas.set(cabecote, simbolo);
    }

    public void moverDireita() {
        if (cabecote == celulas.size() - 1) {
            celulas.add(branco); // a fita cresce: é "infinita" à direita
        }
        cabecote++;
    }

    public void moverEsquerda() {
        if (cabecote > 0) {
            cabecote--;
        }
    }

    public List<String> getCelulas() {
        return celulas;
    }

    public int getCabecote() {
        return cabecote;
    }
}
