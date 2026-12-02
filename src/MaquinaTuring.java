import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Máquina de Turing determinística com estados de aceitação e de rejeição.
 * Valida a definição no construtor e executa um passo por vez.
 */
public final class MaquinaTuring {
    /** Situação atual da execução da máquina. */
    public enum Situacao { EM_EXECUCAO, ACEITA, REJEITADA, SEM_TRANSICAO }

    /** Regra δ(origem, ler) = (destino, escrever, direcao), com direção 'D' ou 'E'. */
    public record Transicao(String origem, String ler, String destino, String escrever, char direcao) {}
    /** Par (estado, símbolo lido) usado para buscar a transição na tabela. */
    private record Chave(String estado, String simbolo) {}

    private final Map<Chave, Transicao> tabela = new HashMap<>();
    private final String aceitacao;
    private final String rejeicao;
    private final Fita fita;
    private String estado;
    private long passos;
    private Situacao situacao;
    private Transicao ultimaTransicao;

    /**
     * Cria a máquina a partir da sua definição formal e da cadeia de entrada.
     * Verifica se os alfabetos, os estados, a cadeia e as transições são consistentes
     * (e se a máquina é determinística), lançando IllegalArgumentException caso não sejam.
     * Em seguida monta a fita, coloca a máquina no estado inicial e calcula a situação inicial.
     */
    public MaquinaTuring(Set<String> estados, Set<String> entrada, Set<String> alfabetoFita,
                         String branco, String inicial, String aceitacao, String rejeicao,
                         List<Transicao> regras, String[] cadeia) {
        if (!alfabetoFita.containsAll(entrada) || !alfabetoFita.contains(branco) || entrada.contains(branco)) {
            throw new IllegalArgumentException("O alfabeto da fita deve conter o alfabeto de entrada e o branco. O branco deve estar fora do alfabeto de entrada.");
        }
        if (!estados.contains(inicial) || !estados.contains(aceitacao) || !estados.contains(rejeicao)
                || aceitacao.equals(rejeicao)) {
            throw new IllegalArgumentException("Declare os estados inicial, de aceitação e de rejeição. Os dois estados finais devem ser distintos.");
        }
        for (String simbolo : cadeia) {
            if (!entrada.contains(simbolo)) {
                throw new IllegalArgumentException("Símbolo fora do alfabeto de entrada: " + simbolo);
            }
        }
        for (Transicao regra : regras) {
            if (!estados.contains(regra.origem()) || !estados.contains(regra.destino())) {
                throw new IllegalArgumentException("Estado não declarado na transição " + regra);
            }
            if (aceitacao.equals(regra.origem()) || rejeicao.equals(regra.origem())) {
                throw new IllegalArgumentException("Um estado final não pode ter transições de saída: " + regra.origem());
            }
            if (!alfabetoFita.contains(regra.ler()) || !alfabetoFita.contains(regra.escrever())
                    || (regra.direcao() != 'D' && regra.direcao() != 'E')) {
                throw new IllegalArgumentException("Símbolo ou direção inválida na transição " + regra);
            }
            if (tabela.putIfAbsent(new Chave(regra.origem(), regra.ler()), regra) != null) {
                throw new IllegalArgumentException("Transição duplicada para (" + regra.origem() + ", " + regra.ler() + ").");
            }
        }

        this.aceitacao = aceitacao;
        this.rejeicao = rejeicao;
        fita = new Fita(cadeia, branco);
        estado = inicial;
        atualizarSituacao();
    }

    /**
     * Recalcula a situação da máquina: aceita, rejeitada, parada por falta de
     * transição para (estado, símbolo lido) ou ainda em execução.
     */
    private void atualizarSituacao() {
        if (aceitacao.equals(estado)) {
            situacao = Situacao.ACEITA;
        } else if (rejeicao.equals(estado)) {
            situacao = Situacao.REJEITADA;
        } else if (!tabela.containsKey(new Chave(estado, fita.ler()))) {
            situacao = Situacao.SEM_TRANSICAO;
        } else {
            situacao = Situacao.EM_EXECUCAO;
        }
    }

    /**
     * Executa um único passo: aplica a transição correspondente ao estado atual e ao
     * símbolo sob o cabeçote (escreve, move o cabeçote e troca de estado).
     * Se a máquina já parou, nada é feito. Retorna a situação após o passo.
     */
    public Situacao passo() {
        if (situacao == Situacao.EM_EXECUCAO) {
            ultimaTransicao = tabela.get(new Chave(estado, fita.ler()));
            fita.escrever(ultimaTransicao.escrever());
            fita.mover(ultimaTransicao.direcao());
            estado = ultimaTransicao.destino();
            passos++;
            atualizarSituacao();
        }
        return situacao;
    }

    /** Retorna a fita da máquina. */
    public Fita getFita() { return fita; }
    /** Retorna o estado atual. */
    public String getEstado() { return estado; }
    /** Retorna quantos passos já foram executados. */
    public long getPassos() { return passos; }
    /** Retorna a situação atual da execução. */
    public Situacao getSituacao() { return situacao; }
    /** Retorna a última transição aplicada (null se nenhum passo foi executado). */
    public Transicao getUltimaTransicao() { return ultimaTransicao; }
}
