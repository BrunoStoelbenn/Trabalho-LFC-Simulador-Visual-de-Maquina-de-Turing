import java.util.Arrays;
import java.util.Set;

public class Fita {
    private String[] fita;
    private String branco;
    private int cabecote;

    public Fita(
            String[] cadeia,
            Set<String> alfabetoEntrada, 
            Set<String> alfabetoFita,
            String branco,
            int tamanhoFita) {

        // Ação semântica 1: símbolo branco precisa estar no alfabeto da fita e fora do alfabeto de entrada
        if (!alfabetoFita.contains(branco) || alfabetoEntrada.contains(branco)) {
            throw new IllegalArgumentException(
                "Erro Semântico: O símbolo branco '" + branco +
                "' deve pertencer ao alfabeto da fita e não ao alfabeto de entrada."
            );
        }

        // Ação semântica 2: todos os símbolos da cadeia devem pertencer ao alfabeto de entrada
        for (int i = 0; i < cadeia.length; i++) {
            if (!alfabetoEntrada.contains(cadeia[i])) {
                throw new IllegalArgumentException(
                    "Erro Semântico: O símbolo '" + cadeia[i] +
                    "' na posição " + i + " não pertence ao alfabeto de entrada definido."
                );
            }
        }

        this.branco = branco;
        this.fita = new String[Math.max(tamanhoFita, cadeia.length + 10)];
        Arrays.fill(this.fita, branco);

        // Posiciona a cadeia na fita a partir do índice 0
        for (int i = 0; i < cadeia.length; i++) {
            this.fita[i] = cadeia[i];
        }

        this.cabecote = 0;
    }

    public String ler() {
        return fita[cabecote];
    }

    public void escrever(String simbolo) {
        fita[cabecote] = simbolo;
    }

    public void moverDireita() {
        if (cabecote + 1 < fita.length) {
            cabecote++;
        }
    }

    public void moverEsquerda() {
        if (cabecote - 1 >= 0) {
            cabecote--;
        }
    }

    public String[] getFita() {
        return fita;
    }

    public int getCabecote() {
        return cabecote;
    }
}