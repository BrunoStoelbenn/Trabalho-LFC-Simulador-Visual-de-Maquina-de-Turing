import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/** Interface gráfica (Swing) para definir uma máquina de Turing e executá-la passo a passo ou animada. */
public final class Simulador {
    /** Transições do exemplo: máquina que reconhece a linguagem 0^n 1^n (n >= 0). */
    private static final String REGRAS_EXEMPLO = """
            inicio X inicio X D
            inicio 0 busca X D
            inicio Y confere Y D
            inicio 1 rejeita 1 D
            inicio _ aceita _ D
            busca 0 busca 0 D
            busca Y busca Y D
            busca 1 volta Y E
            busca _ rejeita _ D
            volta 0 volta 0 E
            volta 1 volta 1 E
            volta X volta X E
            volta Y volta Y E
            volta _ inicio _ D
            confere Y confere Y D
            confere 0 rejeita 0 D
            confere 1 rejeita 1 D
            confere _ aceita _ D
            """;

    private static final Color ERRO = new Color(166, 42, 35);
    private static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);

    private final JTextField estados = criarCampoTexto("inicio busca volta confere aceita rejeita");
    private final JTextField entrada = criarCampoTexto("0 1");
    private final JTextField alfabeto = criarCampoTexto("0 1 X Y _");
    private final JTextField branco = criarCampoTexto("_");
    private final JTextField inicial = criarCampoTexto("inicio");
    private final JTextField aceita = criarCampoTexto("aceita");
    private final JTextField rejeita = criarCampoTexto("rejeita");
    private final JTextField cadeia = criarCampoTexto("0 0 1 1");

    private final JTextArea historico = new JTextArea();
    private final JTextArea regras = new JTextArea(REGRAS_EXEMPLO, 12, 24);
    private final JLabel lblEstado = rotulo("—");
    private final JLabel lblPassos = rotulo("0");
    private final JLabel lblSituacao = rotulo("Aguardando carregamento");
    private final JLabel lblCabecote = rotulo("Cabeçote: —");
    private final JTextArea mensagem = new JTextArea(2, 1);
    private final JButton btnPasso = botao("Próximo passo");
    private final JButton btnPlayPause = botao("Executar");
    private final JButton btnLote = botao("Até 1.000 passos");
    private final JSlider sliderVelocidade = new JSlider(80, 1200, 450);
    private final JPanel painelCelulas = new JPanel(new GridLayout(1, 11));

    private MaquinaTuring maquina;
    /** Timer da execução automática: a cada disparo avança um passo. */
    private final Timer timerAnimacao = new Timer(450, e -> avancar(1));

    /** Cria um campo de texto com fonte monoespaçada e o texto inicial informado. */
    private static JTextField criarCampoTexto(String texto) {
        JTextField campo = new JTextField(texto, 1);
        campo.setFont(MONO);
        return campo;
    }

    /** Cria um rótulo com HTML desativado (o texto digitado pelo usuário é mostrado literalmente). */
    private static JLabel rotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.putClientProperty("html.disable", true);
        return rotulo;
    }

    /** Cria um rótulo em negrito, usado como título de seção. */
    private static JLabel titulo(String texto) {
        JLabel rotulo = rotulo(texto);
        rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD));
        return rotulo;
    }

    /** Cria um botão com margens internas padronizadas. */
    private static JButton botao(String texto) {
        JButton botao = new JButton(texto);
        botao.setMargin(new Insets(4, 10, 4, 10));
        return botao;
    }

    /** Cria um painel transparente que organiza componentes lado a lado, alinhados à esquerda. */
    private static JPanel linha() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        painel.setOpaque(false);
        return painel;
    }

    /** Agrupa um componente com um rótulo acima dele (nome do campo). */
    private static JPanel campo(String nome, JComponent componente) {
        JPanel grupo = new JPanel(new BorderLayout(0, 3));
        grupo.setOpaque(false);
        JLabel rotulo = rotulo(nome);
        rotulo.setLabelFor(componente);
        grupo.add(rotulo, BorderLayout.NORTH);
        grupo.add(componente, BorderLayout.CENTER);
        return grupo;
    }

    /** Configura a área de texto (fonte e margens) e a coloca dentro de uma barra de rolagem. */
    private static JScrollPane editor(JTextArea area) {
        area.setFont(MONO);
        area.setMargin(new Insets(7, 9, 7, 9));
        return new JScrollPane(area);
    }

    /** Divide o texto em elementos separados por espaços (vetor vazio se o texto estiver em branco). */
    private static String[] elementos(String texto) {
        return texto.isBlank() ? new String[0] : texto.strip().split("\\p{javaWhitespace}+");
    }

    /** Converte o conteúdo de um campo de texto em um conjunto de símbolos/estados. */
    private static Set<String> conjunto(JTextField campo) {
        return new HashSet<>(Arrays.asList(elementos(campo.getText())));
    }

    /**
     * Lê as transições digitadas, uma por linha, no formato "origem leitura destino escrita direção".
     * Linhas vazias são ignoradas; linhas mal formatadas geram IllegalArgumentException.
     */
    private List<MaquinaTuring.Transicao> lerRegras() {
        List<MaquinaTuring.Transicao> resultado = new ArrayList<>();
        String[] linhas = regras.getText().split("\\R");
        for (int i = 0; i < linhas.length; i++) {
            String[] partes = elementos(linhas[i]);
            if (partes.length == 0) {
                continue;
            }
            if (partes.length != 5 || partes[4].length() != 1) {
                throw new IllegalArgumentException("Formato inválido na linha " + (i + 1) + " das transições.");
            }
            resultado.add(new MaquinaTuring.Transicao(
                    partes[0], partes[1], partes[2], partes[3], partes[4].charAt(0)));
        }
        return resultado;
    }

    /** Para a execução automática e volta o texto do botão para "Executar". */
    private void pararAnimacao() {
        timerAnimacao.stop();
        btnPlayPause.setText("Executar");
    }

    /** Indica se existe uma máquina carregada que ainda não parou. */
    private boolean podeExecutar() {
        return maquina != null && maquina.getSituacao() == MaquinaTuring.Situacao.EM_EXECUCAO;
    }

    /** Habilita ou desabilita os botões de execução e o controle de velocidade conforme a máquina pode continuar. */
    private void atualizarControles() {
        boolean habilitado = podeExecutar();
        btnPasso.setEnabled(habilitado);
        btnPlayPause.setEnabled(habilitado);
        btnLote.setEnabled(habilitado);
        sliderVelocidade.setEnabled(habilitado);
        if (!habilitado) {
            pararAnimacao();
        }
    }

    /** Mostra um texto na área de mensagens com a cor indicada. */
    private void mostrarMensagem(String texto, Color cor) {
        mensagem.setForeground(cor);
        mensagem.setText(texto);
        mensagem.setCaretPosition(0);
    }

    /** Descarta a máquina atual e volta a tela ao estado inicial, exibindo a mensagem informada. */
    private void descarregar(String texto) {
        pararAnimacao();
        maquina = null;
        historico.setText("");
        lblEstado.setText("—");
        lblEstado.setToolTipText(null);
        lblPassos.setText("0");
        lblCabecote.setText("Cabeçote: —");
        lblSituacao.setText("Aguardando carregamento");
        lblSituacao.setForeground(UIManager.getColor("Label.foreground"));
        mostrarMensagem(texto, UIManager.getColor("Label.foreground"));
        desenharFita();
        atualizarControles();
    }

    /**
     * Cria a máquina a partir dos campos preenchidos e mostra o estado inicial.
     * Se a definição for inválida, descarta a máquina e exibe o erro em vermelho.
     */
    private void carregar() {
        pararAnimacao();
        try {
            maquina = new MaquinaTuring(
                    conjunto(estados), conjunto(entrada), conjunto(alfabeto),
                    branco.getText().strip(), inicial.getText().strip(),
                    aceita.getText().strip(), rejeita.getText().strip(),
                    lerRegras(), elementos(cadeia.getText()));
            historico.setText("");
            atualizar(false);
        } catch (IllegalArgumentException erro) {
            descarregar("");
            lblSituacao.setText("Definição inválida");
            lblSituacao.setForeground(ERRO);
            mostrarMensagem(erro.getMessage(), ERRO);
        }
    }

    /**
     * Atualiza os indicadores (estado, passos, cabeçote, situação), a mensagem explicando
     * a última transição, o desenho da fita e os controles. Se limiteAtingido for true,
     * avisa que o limite de 1.000 passos foi alcançado.
     */
    private void atualizar(boolean limiteAtingido) {
        lblEstado.setText(maquina.getEstado());
        lblEstado.setToolTipText(maquina.getEstado());
        lblPassos.setText(Long.toString(maquina.getPassos()));
        Fita fita = maquina.getFita();
        lblCabecote.setText("Cabeçote: " + fita.getCabecote());

        var situacao = maquina.getSituacao();
        lblSituacao.setText(switch (situacao) {
            case EM_EXECUCAO -> timerAnimacao.isRunning() ? "Em execução" : "Pronta para avançar";
            case ACEITA -> "Cadeia aceita";
            case REJEITADA -> "Cadeia rejeitada";
            case SEM_TRANSICAO -> "Parada sem transição";
        });
        lblSituacao.setForeground(switch (situacao) {
            case EM_EXECUCAO, ACEITA -> UIManager.getColor("Label.foreground");
            case REJEITADA, SEM_TRANSICAO -> ERRO;
        });

        var regra = maquina.getUltimaTransicao();
        String detalhe = regra == null ? "Símbolo sob o cabeçote: " + fita.ler() + "."
                : "Em %s, leu %s, escreveu %s, moveu para a %s e entrou em %s."
                        .formatted(regra.origem(), regra.ler(), regra.escrever(),
                                regra.direcao() == 'D' ? "direita" : "esquerda", regra.destino());
        if (situacao == MaquinaTuring.Situacao.SEM_TRANSICAO) {
            detalhe = "Não há regra para (%s, %s).".formatted(maquina.getEstado(), fita.ler());
        }
        if (limiteAtingido) {
            detalhe = "Limite de 1.000 passos atingido. A execução pode continuar. " + detalhe;
        }
        mostrarMensagem(detalhe, UIManager.getColor("Label.foreground"));
        desenharFita();
        atualizarControles();
    }

    /**
     * Desenha as 11 células da fita centradas no cabeçote (5 de cada lado), mostrando
     * a posição e o símbolo de cada uma. A célula sob o cabeçote fica destacada.
     */
    private void desenharFita() {
        painelCelulas.removeAll();
        Fita fita = maquina == null ? null : maquina.getFita();
        long centro = fita == null ? 0 : fita.getCabecote();
        Color borda = UIManager.getColor("Separator.foreground");
        Color fundoSelecao = historico.getSelectionColor();
        Color textoSelecao = historico.getSelectedTextColor();
        for (int deslocamento = -5; deslocamento <= 5; deslocamento++) {
            long posicao = centro + deslocamento;
            boolean ativa = fita != null && deslocamento == 0;
            JPanel celula = new JPanel(new BorderLayout(0, 4));
            celula.setBackground(ativa ? fundoSelecao : historico.getBackground());
            celula.setBorder(new CompoundBorder(
                    new MatteBorder(1, deslocamento == -5 ? 1 : 0, 1, 1, borda),
                    new EmptyBorder(4, 2, 4, 2)));

            JLabel indice = rotulo(fita == null ? " " : Long.toString(posicao));
            indice.setHorizontalAlignment(SwingConstants.CENTER);
            indice.setFont(MONO.deriveFont(11f));
            if (ativa) {
                indice.setForeground(textoSelecao);
            }

            String valor = fita == null ? " " : fita.ler(posicao);
            JLabel simbolo = rotulo(valor);
            simbolo.setHorizontalAlignment(SwingConstants.CENTER);
            simbolo.setToolTipText(fita == null ? null : "Posição " + posicao + ": " + valor);
            simbolo.setFont(MONO.deriveFont(Font.BOLD, 17f));
            if (ativa) {
                simbolo.setForeground(textoSelecao);
            }

            celula.add(indice, BorderLayout.NORTH);
            celula.add(simbolo, BorderLayout.CENTER);
            painelCelulas.add(celula);
        }
        painelCelulas.revalidate();
        painelCelulas.repaint();
    }

    /**
     * Executa até "limite" passos (parando antes se a máquina terminar), registra cada
     * transição aplicada no histórico e atualiza a tela.
     */
    private void avancar(int limite) {
        if (!podeExecutar()) {
            return;
        }
        StringBuilder registro = new StringBuilder();
        for (int i = 0; i < limite && podeExecutar(); i++) {
            maquina.passo();
            var regra = maquina.getUltimaTransicao();
            registro.append("%d   (%s, %s) → (%s, %s, %c)%n".formatted(
                    maquina.getPassos(), regra.origem(), regra.ler(),
                    regra.destino(), regra.escrever(), regra.direcao()));
        }
        boolean limiteAtingido = limite > 1 && podeExecutar();
        if (limiteAtingido) {
            registro.append("Limite de 1.000 passos atingido.\n");
        }
        historico.append(registro.toString());
        historico.setCaretPosition(historico.getDocument().getLength());
        atualizar(limiteAtingido);
    }

    /** Preenche todos os campos com a máquina de exemplo (0^n 1^n) e a carrega. */
    private void preencherExemplo() {
        estados.setText("inicio busca volta confere aceita rejeita");
        entrada.setText("0 1");
        alfabeto.setText("0 1 X Y _");
        branco.setText("_");
        inicial.setText("inicio");
        aceita.setText("aceita");
        rejeita.setText("rejeita");
        cadeia.setText("0 0 1 1");
        regras.setText(REGRAS_EXEMPLO);
        regras.setCaretPosition(0);
        carregar();
    }

    /**
     * Monta todos os componentes da janela: painel de definição (campos e transições),
     * painel de execução (cadeia, fita, indicadores, controles e histórico) e as ações dos botões.
     * Também carrega o exemplo inicial.
     */
    private JPanel montarInterface() {
        List<JTextComponent> editores = List.of(estados, entrada, alfabeto, branco,
                inicial, aceita, rejeita, cadeia, regras);
        DocumentListener alteracao = new DocumentListener() {
            // Se a configuração for editada com uma máquina carregada, descarta essa máquina
            private void invalidar() {
                if (maquina != null) {
                    descarregar("Configuração alterada. Use Carregar / reiniciar para aplicar.");
                }
            }

            @Override public void insertUpdate(DocumentEvent evento) { invalidar(); }
            @Override public void removeUpdate(DocumentEvent evento) { invalidar(); }
            @Override public void changedUpdate(DocumentEvent evento) { invalidar(); }
        };
        editores.forEach(editor -> editor.getDocument().addDocumentListener(alteracao));

        // Ações dos botões
        JButton btnCarregar = botao("Carregar / reiniciar");
        JButton btnExemplo = botao("Restaurar exemplo");
        JButton btnLimpar = botao("Limpar tudo");
        cadeia.addActionListener(e -> carregar());
        btnCarregar.addActionListener(e -> carregar());
        btnExemplo.addActionListener(e -> preencherExemplo());
        // Limpar tudo: descarta a máquina e apaga todos os campos
        btnLimpar.addActionListener(e -> {
            descarregar("Preencha a definição ou restaure o exemplo.");
            editores.forEach(editor -> editor.setText(""));
            estados.requestFocusInWindow();
        });
        // Próximo passo: executa uma única transição
        btnPasso.addActionListener(e -> {
            pararAnimacao();
            avancar(1);
        });
        // Executar/Pausar: liga ou desliga a execução automática
        btnPlayPause.addActionListener(e -> {
            if (timerAnimacao.isRunning()) {
                pararAnimacao();
            } else if (podeExecutar()) {
                timerAnimacao.setInitialDelay(sliderVelocidade.getValue());
                timerAnimacao.start();
                btnPlayPause.setText("Pausar");
            }
            atualizar(false);
        });
        // Até 1.000 passos: executa de uma vez, com limite para evitar laço infinito
        btnLote.addActionListener(e -> {
            pararAnimacao();
            avancar(1000);
        });
        // Controle de velocidade da execução automática (invertido: para a direita = mais rápido)
        sliderVelocidade.setOpaque(false);
        sliderVelocidade.setInverted(true);
        sliderVelocidade.setPreferredSize(new Dimension(92, 24));
        sliderVelocidade.setToolTipText("Arraste para a direita para acelerar");
        sliderVelocidade.addChangeListener(e -> timerAnimacao.setDelay(sliderVelocidade.getValue()));

        // Painel da esquerda: definição da máquina
        JPanel campos = new JPanel();
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.setOpaque(false);
        adicionarLinha(campos, titulo("Definição da máquina"), 7);
        adicionarLinha(campos, campo("Estados", estados), 7);
        adicionarLinha(campos, campo("Alfabeto de entrada", entrada), 7);
        adicionarLinha(campos, campo("Alfabeto da fita", alfabeto), 7);
        JPanel finais = new JPanel(new GridLayout(2, 2, 9, 7));
        finais.setOpaque(false);
        finais.add(campo("Símbolo branco", branco));
        finais.add(campo("Estado inicial", inicial));
        finais.add(campo("Aceitação", aceita));
        finais.add(campo("Rejeição", rejeita));
        adicionarLinha(campos, finais, 0);

        JPanel definicao = new JPanel(new BorderLayout(0, 12));
        definicao.setBorder(new EmptyBorder(0, 0, 0, 8));
        definicao.add(campos, BorderLayout.NORTH);
        JPanel transicoes = new JPanel(new BorderLayout(0, 4));
        transicoes.setOpaque(false);
        transicoes.add(titulo("Transições"), BorderLayout.NORTH);
        JLabel formato = rotulo("origem  leitura  destino  escrita  D/E");
        formato.setFont(MONO.deriveFont(12f));
        formato.setLabelFor(regras);
        transicoes.add(campoPainel(formato, editor(regras)), BorderLayout.CENTER);
        definicao.add(transicoes, BorderLayout.CENTER);
        JPanel acoes = linha();
        acoes.add(btnExemplo);
        acoes.add(btnLimpar);
        definicao.add(acoes, BorderLayout.SOUTH);

        // Painel da direita: entrada, fita, indicadores, controles e histórico
        JPanel entradaTeste = campo("Cadeia de entrada", cadeia);
        entradaTeste.add(btnCarregar, BorderLayout.EAST);
        cadeia.setToolTipText("Separe os símbolos por espaços. Vazio testa a palavra vazia.");

        JPanel execucao = new JPanel();
        execucao.setLayout(new BoxLayout(execucao, BoxLayout.Y_AXIS));
        adicionarLinha(execucao, entradaTeste, 10);

        JPanel cabecalhoFita = new JPanel(new BorderLayout());
        cabecalhoFita.setOpaque(false);
        cabecalhoFita.add(titulo("Fita"), BorderLayout.WEST);
        cabecalhoFita.add(lblCabecote, BorderLayout.EAST);
        adicionarLinha(execucao, cabecalhoFita, 6);
        painelCelulas.setPreferredSize(new Dimension(1, 52));
        adicionarLinha(execucao, painelCelulas, 8);

        JPanel indicadores = new JPanel(new GridLayout(1, 3, 10, 0));
        indicadores.setOpaque(false);
        indicadores.add(campo("Estado atual", lblEstado));
        indicadores.add(campo("Passos", lblPassos));
        indicadores.add(campo("Situação", lblSituacao));
        lblEstado.setFont(MONO.deriveFont(Font.BOLD));
        lblPassos.setFont(MONO.deriveFont(Font.BOLD));
        lblSituacao.setFont(lblSituacao.getFont().deriveFont(Font.BOLD));
        adicionarLinha(execucao, indicadores, 8);

        mensagem.setFont(UIManager.getFont("Label.font"));
        mensagem.setBackground(execucao.getBackground());
        mensagem.setEditable(false);
        mensagem.setLineWrap(true);
        mensagem.setWrapStyleWord(true);
        JScrollPane scrollMensagem = new JScrollPane(mensagem,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMensagem.setBorder(BorderFactory.createEmptyBorder());
        adicionarLinha(execucao, scrollMensagem, 5);

        JPanel controles = linha();
        controles.add(btnPasso);
        controles.add(btnPlayPause);
        controles.add(btnLote);
        JLabel velocidade = rotulo("Velocidade");
        velocidade.setLabelFor(sliderVelocidade);
        controles.add(velocidade);
        controles.add(sliderVelocidade);
        adicionarLinha(execucao, controles, 8);

        historico.setEditable(false);
        JPanel simulacao = new JPanel(new BorderLayout(0, 8));
        simulacao.setBorder(new EmptyBorder(0, 8, 0, 0));
        simulacao.add(execucao, BorderLayout.NORTH);
        simulacao.add(campo("Histórico de passos", editor(historico)), BorderLayout.CENTER);

        JSplitPane bancada = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, definicao, simulacao);
        bancada.setBorder(null);
        bancada.setDividerSize(6);
        bancada.setDividerLocation(350);
        definicao.setMinimumSize(new Dimension(285, 0));
        simulacao.setMinimumSize(new Dimension(580, 0));

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBorder(new EmptyBorder(10, 10, 10, 10));
        raiz.add(bancada, BorderLayout.CENTER);
        preencherExemplo();
        return raiz;
    }

    /** Coloca um rótulo acima de um componente em um painel transparente. */
    private static JPanel campoPainel(JLabel rotulo, JComponent conteudo) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.setOpaque(false);
        painel.add(rotulo, BorderLayout.NORTH);
        painel.add(conteudo, BorderLayout.CENTER);
        return painel;
    }

    /** Adiciona o componente como uma linha do painel vertical, seguido de um espaço de "espaco" pixels. */
    private static void adicionarLinha(JPanel painel, JComponent componente, int espaco) {
        componente.setAlignmentX(Component.LEFT_ALIGNMENT);
        componente.setMaximumSize(new Dimension(Integer.MAX_VALUE, componente.getPreferredSize().height));
        painel.add(componente);
        painel.add(Box.createVerticalStrut(espaco));
    }

    /** Aplica a aparência do sistema operacional, cria a janela principal e a exibe. */
    private void abrir() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // O Swing mantém sua aparência padrão se a aparência do sistema estiver indisponível.
        }

        JFrame janela = new JFrame("Simulador de Máquina de Turing");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setContentPane(montarInterface());
        janela.setMinimumSize(new Dimension(950, 620));
        janela.setSize(1070, 650);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }

    /** Ponto de entrada: abre a interface na thread de eventos do Swing. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Simulador().abrir());
    }
}
