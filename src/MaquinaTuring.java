import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MaquinaTuring {
    private Map<String, Transicao> delta = new HashMap<>(); // tabela de transições
    private Set<String> estadosFinais;
    private Fita fita;
    private String estadoAtual;
    private String status = "EXECUTANDO"; // EXECUTANDO, ACEITA ou REJEITA
    private int passos = 0;

    public MaquinaTuring(Fita fita, String estadoInicial, Set<String> estadosFinais) {
        this.fita = fita;
        this.estadoAtual = estadoInicial;
        this.estadosFinais = estadosFinais;
        if (estadosFinais.contains(estadoInicial)) {
            status = "ACEITA";
        }
    }

    // δ(estado, símbolo) = (próximo estado, símbolo a escrever, direção)
    public void adicionarTransicao(String estado, String simbolo,
                                   String proximo, String escreve, char direcao) {
        delta.put(estado + "," + simbolo, new Transicao(proximo, escreve, direcao));
    }

    // O algoritmo: executa UM passo e devolve o texto da transição aplicada
    public String passo() {
        if (!status.equals("EXECUTANDO")) {
            return "A máquina já parou: " + status;
        }

        String simbolo = fita.ler();                                // 1. lê
        Transicao t = delta.get(estadoAtual + "," + simbolo);       // 2. consulta δ

        if (t == null) {                                            // sem transição: rejeita
            status = "REJEITA";
            return "δ(" + estadoAtual + ", " + simbolo + ") não existe → REJEITA";
        }

        String texto = "δ(" + estadoAtual + ", " + simbolo + ") = ("
                + t.proximoEstado + ", " + t.escrever + ", " + t.direcao + ")";

        fita.escrever(t.escrever);                                  // 3. escreve
        if (t.direcao == 'D') {                                     // 4. move
            fita.moverDireita();
        } else {
            fita.moverEsquerda();
        }
        estadoAtual = t.proximoEstado;                              // 5. muda de estado
        passos++;

        if (estadosFinais.contains(estadoAtual)) {
            status = "ACEITA";
        }
        return texto;
    }

    // Mostra a fita com o estado antes da célula sob o cabeçote. Ex.: X [q1] 0 1 1
    public String configuracao() {
        List<String> c = fita.getCelulas();
        String s = "";
        for (int i = 0; i < c.size(); i++) {
            if (i == fita.getCabecote()) {
                s += "[" + estadoAtual + "] ";
            }
            s += c.get(i) + " ";
        }
        return s.trim();
    }

    public String getStatus() { return status; }
    public int getPassos() { return passos; }
    public String getEstadoAtual() { return estadoAtual; }
}
