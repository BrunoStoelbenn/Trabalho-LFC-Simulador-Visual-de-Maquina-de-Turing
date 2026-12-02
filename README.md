# Simulador Visual de Máquina de Turing

![Java 17+](https://img.shields.io/badge/Java-17%2B-orange) ![Interface Swing](https://img.shields.io/badge/Interface-Swing-blue) ![Licença MIT](https://img.shields.io/badge/Licen%C3%A7a-MIT-green)

Simulador desktop desenvolvido em Java para a disciplina de **Linguagens Formais e Compiladores**, do curso de Ciência da Computação da Universidade de Santa Cruz do Sul (UNISC). O projeto apresenta, de forma interativa, a execução de uma Máquina de Turing determinística, permitindo configurar sua definição formal, acompanhar a manipulação dos símbolos na fita e observar as condições de parada.

O núcleo computacional é independente da interface gráfica e interpreta as regras fornecidas pelo usuário. A linguagem `0ⁿ1ⁿ` é utilizada como exemplo inicial, e não como uma restrição fixa do simulador.

## Sumário

- [Objetivos](#objetivos)
- [Fundamentação teórica](#fundamentação-teórica)
- [Stack tecnológica](#stack-tecnológica)
- [Funcionalidades](#funcionalidades)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Arquitetura e implementação](#arquitetura-e-implementação)
- [Validações e condições de parada](#validações-e-condições-de-parada)
- [Como executar](#como-executar)
- [Como utilizar](#como-utilizar)
- [Máquina de exemplo](#máquina-de-exemplo)
- [Testes e resultados](#testes-e-resultados)
- [Complexidade e limitações](#complexidade-e-limitações)
- [Integrantes](#integrantes)
- [Referências e licença](#referências-e-licença)

## Objetivos

O objetivo geral é implementar um simulador que permita relacionar a definição matemática da Máquina de Turing com sua execução computacional. Especificamente, o projeto busca:

- Representar estados, alfabetos, função de transição, fita e cabeçote por estruturas de dados em Java.
- Validar a consistência da definição e da cadeia de entrada antes da execução.
- Executar transições determinísticas, mantendo o estado atual e o conteúdo da fita.
- Visualizar a evolução da computação por meio de uma interface gráfica e de um histórico de passos.
- Permitir a experimentação de diferentes definições de máquinas sem alterar o motor de execução.

## Fundamentação teórica

A Máquina de Turing, proposta por Alan Turing em 1936, é um modelo abstrato de computação baseado em uma fita de memória, um cabeçote de leitura e escrita, um conjunto finito de estados e uma função de transição. A cada passo, a máquina consulta o estado atual e o símbolo sob o cabeçote para determinar a operação seguinte.

Adota-se a representação de sete componentes:

```text
M = (Q, Σ, Γ, δ, q0, qaceita, qrejeita)
```

| Componente | Significado | Representação no código |
| --- | --- | --- |
| `Q` | Conjunto finito de estados | `Set<String> estados` |
| `Σ` | Alfabeto de entrada | `Set<String> entrada` |
| `Γ` | Alfabeto da fita | `Set<String> alfabetoFita` |
| `δ` | Função de transição | `Map<Chave, Transicao> tabela` |
| `q0` | Estado inicial | `String inicial` |
| `qaceita` | Estado de aceitação | `String aceitacao` |
| `qrejeita` | Estado de rejeição | `String rejeicao` |

O símbolo branco é um elemento distinguido de `Γ`, informado separadamente na interface. O alfabeto de entrada está contido no alfabeto da fita, e o branco não pertence ao alfabeto de entrada. Os estados de aceitação e rejeição são distintos e não possuem transições de saída.

A implementação trabalha com uma única fita bidirecional e uma função de transição determinística **parcial**:

```text
δ: (Q − {qaceita, qrejeita}) × Γ ⇀ Q × Γ × {D, E}
δ(q, a) = (p, b, d)
```

A notação indica que, no estado `q` e ao ler o símbolo `a`, a máquina escreve `b`, move o cabeçote na direção `d` e assume o estado `p`. A função é parcial porque pode não existir uma regra para determinado par de estado e símbolo. O determinismo exige que exista, no máximo, uma transição para cada par.

O simulador permite estudar conceitos de reconhecimento de linguagens, decidibilidade, memória e complexidade. Uma máquina que termina para todas as palavras de seu alfabeto, aceitando ou rejeitando, é uma decisora; nem toda definição cadastrável neste projeto possui essa propriedade.

## Stack tecnológica

| Tecnologia ou recurso | Aplicação |
| --- | --- |
| **Java (JDK 17 ou superior)** | Linguagem de implementação do núcleo e da interface. |
| **Java Swing (`javax.swing`)** | Interface desktop, campos de entrada, botões, áreas de texto, painéis, controles e temporizador. |
| **Java AWT (`java.awt`)** | Layouts, fontes, cores e dimensões dos componentes. |
| **Java Collections Framework (`java.util`)** | `HashMap`, `HashSet`, `ArrayList`, `Map`, `Set`, `List` e operações com vetores. |
| **Recursos da linguagem Java** | `record`, `enum`, encapsulamento, composição, expressões lambda, text blocks e tratamento de exceções. |
| **Expressões regulares** | Separação de símbolos por espaços em branco e de transições por linhas. |
| **Git** | Controle de versão, com `.gitignore` para arquivos `.class`. |

O projeto utiliza apenas recursos do JDK. Não exige bibliotecas de terceiros, Maven, Gradle, banco de dados, servidor web ou conexão com a internet para executar.

## Funcionalidades

- Configuração dos estados, alfabetos, símbolo branco, estado inicial e estados finais.
- Edição das regras de transição e da cadeia de entrada, incluindo a palavra vazia.
- Validação de símbolos, estados, direções, formato das regras e transições duplicadas.
- Execução de uma transição por vez, execução contínua com velocidade ajustável e execução em lotes de até 1.000 passos.
- Visualização de 11 células da fita ao redor do cabeçote, com destaque para a posição atual.
- Exibição do estado atual, número de passos, situação e detalhes da última transição.
- Histórico textual das transições executadas.
- Reinicialização da máquina, restauração do exemplo e limpeza da configuração.

## Estrutura do projeto

```text
.
├── src/
│   ├── Fita.java
│   ├── MaquinaTuring.java
│   ├── Simulador.java
│   └── Tela.java
├── out/
│   ├── Fita.class
│   ├── MaquinaTuring.class
│   ├── MaquinaTuring$Chave.class
│   ├── MaquinaTuring$Situacao.class
│   ├── MaquinaTuring$Transicao.class
│   ├── Simulador.class
│   ├── Simulador$1.class
│   └── Tela.class
├── .gitignore
├── LICENSE
└── README.md
```

| Arquivo/pasta | Responsabilidade |
| --- | --- |
| [`src/Fita.java`](src/Fita.java) | Representa a memória, o símbolo branco e a posição do cabeçote; realiza leitura, escrita e movimentação. |
| [`src/MaquinaTuring.java`](src/MaquinaTuring.java) | Valida a definição, armazena as transições, executa o algoritmo e determina a situação da máquina. |
| [`src/Simulador.java`](src/Simulador.java) | Constrói a interface, interpreta os campos, controla a execução e apresenta a fita e o histórico. |
| [`src/Tela.java`](src/Tela.java) | Ponto de entrada alternativo que delega a inicialização a `Simulador.main()`. |
| `out/` | Contém o bytecode Java gerado pela compilação. Pode ser recriada a partir dos fontes. |
| `.gitignore` | Configura o Git para ignorar arquivos `*.class` não rastreados. |
| [`LICENSE`](LICENSE) | Licença MIT do projeto. |
| `README.md` | Documentação técnica e instruções de utilização. |

## Arquitetura e implementação

A arquitetura é orientada a objetos, com separação entre apresentação, processamento e memória. O núcleo não depende de componentes gráficos; é a interface que solicita operações à máquina.

```mermaid
flowchart LR
    A["Tela.java"] --> B["Simulador.java"]
    B -->|"Configura e solicita passos"| C["MaquinaTuring.java"]
    C -->|"Lê, escreve e move"| D["Fita.java"]
    C -.->|"Estado, situação e última regra"| B
    D -.->|"Símbolos e posição"| B
```

### 1. Representação da fita (`Fita.java`)

A fita é uma sequência lógica de células indexadas por números inteiros. Em vez de reservar um array de tamanho fixo, utiliza-se uma representação esparsa:

```java
private final Map<Long, String> celulas = new HashMap<>();
private final String branco;
private long cabecote;
```

- A chave `Long` representa a posição da célula, inclusive posições negativas.
- O valor `String` representa o símbolo armazenado.
- O cabeçote é inicializado em zero, e a cadeia ocupa as posições de `0` até seu último índice.
- A referência `final` impede substituir o mapa, mas permite alterar seu conteúdo.

Por exemplo, a cadeia `0 0 1 1` gera as associações `0 → "0"`, `1 → "0"`, `2 → "1"` e `3 → "1"`. As demais posições são interpretadas como brancas, sem precisar existir no mapa.

**Leitura:**

```java
public String ler(long posicao) {
    return celulas.getOrDefault(posicao, branco);
}

public String ler() {
    return ler(cabecote);
}
```

`getOrDefault()` retorna o símbolo associado à posição ou o branco caso a chave não exista. O método sem parâmetros lê a célula sob o cabeçote; a sobrecarga com parâmetro permite à interface consultar outras células sem mover o cabeçote.

**Escrita e movimentação:**

```java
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
```

A escrita de um símbolo não branco insere ou substitui o valor da posição atual. A escrita do branco remove a associação, economizando memória. O movimento altera apenas a posição do cabeçote, e não a localização dos símbolos. As direções são validadas pelo construtor da máquina antes de chegarem a esse método.

### 2. Motor computacional (`MaquinaTuring.java`)

A função de transição é implementada por outro `HashMap`. A chave combina o estado de origem e o símbolo lido, e o valor contém a regra completa:

```java
public record Transicao(String origem, String ler, String destino,
                        String escrever, char direcao) {}
private record Chave(String estado, String simbolo) {}

private final Map<Chave, Transicao> tabela = new HashMap<>();
```

Os `records` fornecem automaticamente métodos de acesso e de igualdade, além de `hashCode()`, permitindo que chaves com os mesmos componentes sejam reconhecidas durante a busca.

A inserção com `putIfAbsent()` identifica regras duplicadas para uma mesma chave e lança uma exceção, garantindo o determinismo sem sobrescrever silenciosamente uma transição existente.

O método `passo()` concentra a execução de uma transição:

```java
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
```

A execução segue esta sequência: ler o símbolo atual, localizar a transição pela chave composta, escrever na célula lida, mover o cabeçote, atualizar o estado, incrementar o contador e verificar a situação da nova configuração. A escrita deve preceder a movimentação para que a alteração ocorra na célula correta.

Uma chamada de `passo()` realiza uma única transição quando a máquina está apta a continuar. Se já estiver em condição de parada, não realiza alterações.

### 3. Interface e controle (`Simulador.java`)

A interface é desenvolvida com Swing e AWT. Os campos de definição são componentes `JTextField`, e as transições e o histórico são apresentados em `JTextArea`.

| Método/recurso | Função |
| --- | --- |
| `elementos()` | Separa texto por espaços em branco em um vetor de símbolos; campo vazio gera vetor vazio. |
| `conjunto()` | Converte os estados e alfabetos em `HashSet`, eliminando duplicidades. |
| `lerRegras()` | Separa as linhas, verifica o formato e cria objetos `Transicao` em uma lista. |
| `carregar()` | Interrompe a animação, constrói a máquina com os dados atuais, captura erros e reinicia a visualização. |
| `avancar(int limite)` | Solicita até `limite` transições, gera o histórico e atualiza a interface. |
| `atualizar()` | Exibe os indicadores e detalhes da última regra ou da condição de parada. |
| `desenharFita()` | Mostra as 11 células entre os deslocamentos −5 e +5 em relação ao cabeçote. |
| `Timer` | Solicita um passo por evento periódico na execução contínua. |
| `DocumentListener` | Invalida a máquina carregada quando o usuário modifica sua definição ou entrada. |
| `preencherExemplo()` | Restaura a configuração padrão e a carrega automaticamente. |

O temporizador inicia com intervalo de 450 ms, ajustável entre 80 e 1.200 ms. A alteração da velocidade não modifica as regras de transição. A criação da janela ocorre na thread de eventos do Swing por meio de `SwingUtilities.invokeLater()`.

### 4. Estruturas de dados e armazenamento

| Estrutura | Informação armazenada | Justificativa |
| --- | --- | --- |
| `HashMap<Long, String>` | Posição → símbolo da fita | Acesso por posição lógica e representação esparsa. |
| `HashMap<Chave, Transicao>` | (Estado, símbolo) → regra | Consulta direta da função de transição. |
| `HashSet<String>` | Estados e alfabetos | Unicidade e verificação de pertencimento. |
| `ArrayList<Transicao>` | Regras interpretadas antes da validação | Mantém as regras recebidas para análise individual. |
| `String[]` | Cadeia de entrada | Preserva ordem e repetições dos símbolos. |
| `StringBuilder` | Registros temporários de um acionamento | Acumula texto antes de atualizar o histórico. |
| `JTextArea historico` | Transições executadas | Permite acompanhar a computação visualmente. |

A configuração corrente é mantida no conteúdo da fita, no cabeçote e no estado atual. O atributo `situacao` registra a condição operacional; `ultimaTransicao` guarda somente a última regra aplicada e `passos` contabiliza as transições. O histórico não é utilizado para escolher a próxima regra. Os dados de execução são mantidos em memória, sem persistência em banco de dados ou arquivos externos.

## Validações e condições de parada

Antes de executar a máquina, `lerRegras()` verifica o formato textual e o construtor de `MaquinaTuring` verifica a consistência da definição:

| Validação | Critério |
| --- | --- |
| Formato da regra | Exatamente cinco campos, com direção de um caractere. |
| Alfabetos | `Γ` contém `Σ` e o branco; o branco não pertence a `Σ`. |
| Estados especiais | Inicial, aceitação e rejeição pertencem a `Q`; aceitação e rejeição são distintos. |
| Cadeia | Todos os seus símbolos pertencem ao alfabeto de entrada. |
| Estados das regras | Origem e destino estão declarados em `Q`. |
| Estados finais | Não podem ser origem de transições. |
| Símbolos das regras | Leitura e escrita pertencem ao alfabeto da fita. |
| Direção | Deve ser `D` (direita) ou `E` (esquerda). |
| Determinismo | Não pode haver duas regras para o mesmo par de estado e símbolo. |

Em caso de configuração inválida, uma `IllegalArgumentException` é capturada por `carregar()`, e a interface exibe o motivo do erro, sem liberar a execução.

O `enum Situacao` define quatro condições:

| Situação | Significado |
| --- | --- |
| `EM_EXECUCAO` | A máquina está apta a executar outra transição, mesmo se a animação estiver pausada. |
| `ACEITA` | O estado de aceitação foi alcançado. |
| `REJEITADA` | O estado explícito de rejeição foi alcançado. |
| `SEM_TRANSICAO` | Não existe regra aplicável para o par de estado e símbolo atual; a máquina para sem aceitar. |

O método `atualizarSituacao()` verifica primeiro os estados finais e, depois, a existência de uma próxima regra. Isso evita classificar incorretamente um estado final como ausência de transição.

Uma **entrada inválida** contém símbolos não permitidos e não é carregada. Uma **entrada rejeitada** pertence ao conjunto de cadeias sobre o alfabeto de entrada, mas alcança o estado de rejeição durante a computação. São conceitos distintos.

## Como executar

### Pré-requisitos

- JDK 17 ou superior, com `java` e `javac` disponíveis no `PATH`.
- Ambiente desktop com suporte à interface gráfica do Java.
- Código-fonte do projeto, obtido pelo download ou clone do repositório.

Verifique a instalação do Java:

```bash
java -version
javac -version
```

### Compilação e execução

Abra o terminal na raiz do projeto (diretório que contém `src/`):

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Simulador
```

Se o terminal não expandir `src/*.java`, informe os arquivos explicitamente:

```bash
javac -encoding UTF-8 -d out src/Fita.java src/MaquinaTuring.java src/Simulador.java src/Tela.java
java -cp out Simulador
```

Também é possível iniciar a aplicação com `java -cp out Tela` após a compilação. Em uma IDE Java, execute o método `main()` da classe `Simulador` ou `Tela` com o JDK configurado.

## Como utilizar

1. Abra o simulador. A máquina de exemplo será carregada automaticamente.
2. Edite os estados, alfabetos, símbolo branco e estados especiais no painel de definição, se necessário.
3. Informe uma regra por linha, no formato `origem leitura destino escrita direção`.
4. Informe a cadeia de teste, separando cada símbolo por espaços.
5. Clique em **Carregar / reiniciar** para validar a configuração e criar a fita.
6. Selecione um modo de execução e acompanhe a fita, o cabeçote, o estado e o histórico.

> Na configuração padrão, digite `0 0 1 1`, e não `0011`. Como os símbolos são separados por espaços em branco, `0011` seria interpretado como um único símbolo. Para testar a palavra vazia, deixe o campo da cadeia vazio; não digite `ε` ou `_`.

| Controle | Comportamento |
| --- | --- |
| Carregar / reiniciar | Cria uma nova máquina a partir dos campos atuais e limpa o histórico. |
| Próximo passo | Executa uma transição. |
| Executar / Pausar | Inicia ou interrompe a animação periódica. |
| Até 1.000 passos | Executa um lote limitado de transições, interrompendo antes se houver condição de parada. |
| Velocidade | Ajusta o intervalo entre os eventos do temporizador. |
| Restaurar exemplo | Preenche os campos com a máquina de exemplo e a carrega. |
| Limpar tudo | Descarta a máquina e esvazia os campos e o histórico. |

Após qualquer edição nos campos, carregue novamente para aplicar as alterações. O limite de 1.000 passos é por lote, não por execução completa.

## Máquina de exemplo

A definição padrão reconhece a linguagem `L = {0ⁿ1ⁿ | n ≥ 0}`: palavras com `n` zeros seguidos de `n` uns, incluindo a palavra vazia. Trata-se de uma linguagem livre de contexto e não regular, que também pode ser descrita pela gramática `S → 0S1 | ε`. O simulador recebe a **definição da máquina**, não uma gramática textual a ser convertida automaticamente.

### Configuração padrão

| Campo | Valor |
| --- | --- |
| Estados | `inicio busca volta confere aceita rejeita` |
| Alfabeto de entrada | `0 1` |
| Alfabeto da fita | `0 1 X Y _` |
| Branco | `_` |
| Inicial | `inicio` |
| Aceitação | `aceita` |
| Rejeição | `rejeita` |
| Cadeia de exemplo | `0 0 1 1` |

### Regras de transição

O bloco abaixo pode ser copiado para o campo de transições da interface. Ele reproduz as 18 regras originais de `REGRAS_EXEMPLO` em `Simulador.java`.

```text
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
```

| Estado | Responsabilidade |
| --- | --- |
| `inicio` | Ignora zeros marcados e seleciona o próximo zero não processado. |
| `busca` | Procura o um correspondente, marca-o e inicia o retorno; rejeita se chegar ao branco sem encontrá-lo. |
| `volta` | Retorna ao branco à esquerda e reposiciona o cabeçote no início. |
| `confere` | Verifica se, após os zeros marcados, restam somente uns marcados até o branco final. |
| `aceita` | Encerra a computação com aceitação. |
| `rejeita` | Encerra a computação com rejeição. |

### Estratégia de reconhecimento

A máquina usa a própria fita como memória do pareamento: substitui um zero por `X` e o um correspondente por `Y`. Em seguida, retorna ao início e repete o procedimento. Quando não existem mais zeros a processar, verifica a região de uns marcados. A aceitação exige que nenhum símbolo não processado tenha sobrado e que a ordem da palavra seja correta.

Não existe uma variável Java específica para contar zeros e uns. As marcações na fita, em conjunto com os estados e as regras, determinam o resultado.

### Exemplo de execução: `0 0 1 1`

| Passo | Estado após a transição | Fita (posições 0 a 3) | Cabeçote | Descrição |
| ---: | --- | --- | ---: | --- |
| 0 | `inicio` | `0011` | 0 | Configuração inicial. |
| 1 | `busca` | `X011` | 1 | Marca o primeiro zero. |
| 2 | `busca` | `X011` | 2 | Avança até o primeiro um. |
| 3 | `volta` | `X0Y1` | 1 | Marca o primeiro um. |
| 6 | `inicio` | `X0Y1` | 0 | Retorna ao início. |
| 8 | `busca` | `XXY1` | 2 | Marca o segundo zero. |
| 10 | `volta` | `XXYY` | 2 | Marca o segundo um. |
| 14 | `inicio` | `XXYY` | 0 | Retorna ao início. |
| 17 | `confere` | `XXYY` | 3 | Inicia a conferência. |
| 19 | `aceita` | `XXYY` | 5 | Encontra o branco final e aceita. |

A tabela destaca configurações intermediárias; não lista todas as transições. O histórico da interface registra cada uma delas, no formato:

```text
1   (inicio, 0) → (busca, X, D)
2   (busca, 0) → (busca, 0, D)
3   (busca, 1) → (volta, Y, E)
```

Para uma entrada correta com `n` pares, depois de `k` ciclos completos, a fita tem a forma `Xᵏ0ⁿ⁻ᵏYᵏ1ⁿ⁻ᵏ`. Cada ciclo completo marca um novo par, e a conferência final garante a ausência de símbolos não marcados. Como a região percorrida é finita e cada ciclo processa um novo zero, essa máquina de exemplo termina para todas as palavras binárias.

## Testes e resultados

Os seguintes resultados foram verificados diretamente no núcleo Java com as regras originais do exemplo. Para reproduzir manualmente, restaure o exemplo, altere a cadeia, recarregue e execute.

| Entrada na interface | Resultado | Passos | Motivo |
| --- | --- | ---: | --- |
| Campo vazio (`ε`) | `ACEITA` | 1 | Caso `n = 0`. |
| `0 1` | `ACEITA` | 7 | Um par na ordem correta. |
| `0 0 1 1` | `ACEITA` | 19 | Dois pares na ordem correta. |
| `0 0 0 1 1 1` | `ACEITA` | 37 | Três pares na ordem correta. |
| `0 0 1` | `REJEITADA` | 10 | Falta um correspondente. |
| `0 1 1` | `REJEITADA` | 7 | Sobra um símbolo não marcado. |
| `0 1 0 1` | `REJEITADA` | 7 | Os zeros e uns estão fora da ordem exigida. |
| `1 0` | `REJEITADA` | 1 | Começa com um sem zero correspondente. |
| `2` | Definição/entrada inválida | — | Símbolo fora do alfabeto de entrada. |

Também foram verificadas duas condições de configuração: uma regra duplicada gera `IllegalArgumentException`, e uma máquina sem regras com entrada `0` inicia em `SEM_TRANSICAO`, com zero passos.

Como verificação adicional realizada durante a preparação desta documentação, o código foi compilado com `javac --release 17` e um programa auxiliar externo ao repositório executou todas as **8.191 palavras binárias de comprimento de 0 a 12**. Foram obtidas 7 aceitações e 8.184 rejeições, sem divergências em relação à linguagem esperada. Esse teste foi realizado diretamente sobre o núcleo, sem abrir a janela Swing. O ZIP original não contém uma suíte automatizada de testes versionada; a verificação finita não substitui a argumentação teórica de correção.

## Complexidade e limitações

### Complexidade

- As consultas e alterações nos `HashMap` possuem custo esperado/amortizado constante em condições usuais de hashing, considerando símbolos e nomes de estados de tamanho limitado. Isso permite que uma transição do núcleo tenha custo médio `O(1)`.
- Para a máquina de exemplo, as buscas e os retornos sucessivos fazem o tempo crescer quadraticamente. Uma palavra aceita com `n` pares exige exatamente `3n² + 3n + 1` transições; portanto, o tempo é `Θ(n²)` para essas entradas.
- A fita desse exemplo utiliza espaço `O(n)`, pois não precisa criar células não brancas além da região da entrada. A memória adicional da interface e do histórico cresce conforme a execução; não deve ser confundida com a complexidade espacial da fita isolada.

### Limitações

- A fita teoricamente ilimitada é simulada com a memória disponível do computador e posições representáveis por `long`; não é fisicamente infinita.
- O simulador implementa uma única fita, computação determinística e movimentos à esquerda ou à direita, sem movimento estacionário.
- A função de transição pode ser parcial, e configurações válidas podem não terminar. O modo em lote e a pausa da animação controlam a execução, mas não resolvem o problema da parada nem detectam todos os laços infinitos.
- O histórico é acumulado em memória e pode crescer durante execuções longas.
- Não há persistência das máquinas e dos resultados em arquivos ou banco de dados.
- A aplicação é um simulador configurável de máquinas determinísticas; não implementa explicitamente uma Máquina de Turing Universal formal que recebe a codificação de outra máquina na própria fita.

### Possíveis trabalhos futuros

Como extensões, podem ser estudados o carregamento e a exportação de definições, a exportação do histórico, uma suíte de testes automatizados, a visualização de diagramas de estados e o suporte a outras variantes de Máquinas de Turing. Esses recursos não fazem parte da implementação atual.

## Integrantes

**Instituição:** Universidade de Santa Cruz do Sul (UNISC)  
**Curso:** Ciência da Computação  
**Disciplina:** Linguagens Formais e Compiladores  
**Professor:** Rafael Peiter

- Ana Caroline Werle de Barros
- Anna Luiza Schmitt dos Santos
- Bruno Cassiano Stoelbenn
- Geórgia Gonçalves da Rosa Leipelt
- Giovana da Costa Borges
- Igor de Souza Steffens

## Referências e licença

Referências complementares para o estudo dos conceitos e das tecnologias utilizados:

- TURING, A. M. *On Computable Numbers, with an Application to the Entscheidungsproblem*. 1936.
- SIPSER, Michael. *Introduction to the Theory of Computation*.
- HOPCROFT, John E.; MOTWANI, Rajeev; ULLMAN, Jeffrey D. *Introduction to Automata Theory, Languages, and Computation*.
- [Documentação da API Java SE 17](https://docs.oracle.com/en/java/javase/17/docs/api/index.html).
- [Documentação de HashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
- [Documentação de Swing](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/javax/swing/package-summary.html).

O projeto é distribuído sob a **licença MIT**, conforme o arquivo [`LICENSE`](LICENSE) presente no repositório.
