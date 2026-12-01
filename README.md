# Simulador Visual de Máquina de Turing

Trabalho da disciplina de Linguagens Formais e Compiladores (UNISC).

## Integrantes

- Ana Caroline Werle de Barros
- Anna Luiza Schmitt dos Santos
- Bruno Cassiano Stoelbenn
- Geórgia Gonçalves da Rosa Leipelt
- Giovana da Costa Borges
- Igor de Souza Steffens

## Funcionalidades previstas

- Entrada do alfabeto, símbolo branco, transições e cadeia.
- Validações semânticas (símbolos fora do alfabeto, branco inválido e transições não-determinísticas).
- Execução passo a passo com visualização da fita e do cabeçote.

## Como executar

Requer JDK 17 ou superior. Na raiz do projeto, execute:

```powershell
javac -encoding UTF-8 -d out src/*.java
java -cp out Simulador
```

Separe estados e símbolos por espaços. Deixe o campo da cadeia vazio para
testar a palavra vazia. Informe uma transição por linha na ordem
`origem leitura destino escrita direção`, com `D` para direita e `E` para
esquerda. Clique em **Carregar / reiniciar** e depois em **Executar passo**.

A fita se estende nas duas direções. A entrada começa na posição 0 e as
demais posições começam em branco. Ao alcançar um estado final, a máquina
aceita ou rejeita. Em um estado sem regra aplicável, ela para sem aceitar
e a interface indica a ausência da transição. O histórico registra as transições aplicadas. Use **Executar até 1.000 passos**
para avançar em lote. Se atingir o limite, a máquina pode continuar a partir
da configuração atual.

A máquina de exemplo reconhece a linguagem 0ⁿ1ⁿ para n ≥ 0.
Teste `0 0 1 1`, `0 0 1` e a cadeia vazia.
