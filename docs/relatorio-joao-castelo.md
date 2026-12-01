# Chain of Responsibility no encaminhamento de pacientes do MediClinic

Aluno: João Castelo. Equipe: João Mota, Júlio César, João Paulo e João Castelo.
Grupo: número a informar. Data de entrega: a informar.
Padrão implementado: Chain of Responsibility.
Segundo padrão analisado: Memento, implementado por João Mota (commit `0f22045`).

## Problema identificado

Na base do MediClinic, `EncaminhamentoService.encaminhar(Paciente)` apenas
imprimia `[Service] Encaminhando paciente: ...`. O próprio código trazia o
comentário `TODO alunos: criar abstração Handler e cadeia configurável`. Não
existia no modelo nenhum tipo de encaminhamento, nenhum setor decidia se
tomava conta da solicitação e nenhuma regra determinava o destino: triagem,
clínico geral ou especialista. Toda solicitação recebia o mesmo tratamento,
independentemente de sua natureza.

## Justificativa

Chain of Responsibility permite que uma solicitação percorra uma cadeia de
handlers, cada um decidindo atendê-la ou repassá-la ao próximo. O problema do
MediClinic tem exatamente essa forma: uma solicitação de encaminhamento deve
passar por setores ordenados (triagem, depois clínico geral, depois
especialista) até que um deles declare competência para atendê-la. O padrão
mantém cada setor responsável apenas por sua própria regra de aceitação,
sem conhecer os demais nem o restante da cadeia, e permite que a sequência
seja montada em um único ponto (`EncaminhamentoService`). O tipo de
encaminhamento ficou em um enum separado do modelo `Paciente`, evitando
alterar uma classe de dados alheia ao padrão.

## Estrutura da solução

Arquivos criados ou modificados por este padrão:

| Papel                 | Arquivo ou classe                                                            | Responsabilidade                                                    |
| --------------------- | ---------------------------------------------------------------------------- | ------------------------------------------------------------------- |
| Tipo de solicitação   | `src/br/edu/clinica/model/TipoEncaminhamento.java`                           | Enum `TRIAGEM`, `CLINICO_GERAL`, `ESPECIALISTA`, `NAO_CLASSIFICADO` |
| Solicitação           | `src/br/edu/clinica/model/SolicitacaoEncaminhamento.java`                    | Record imutável com paciente e tipo, rejeita nulos                  |
| Handler base          | `src/br/edu/clinica/service/EncaminhamentoHandler.java`                      | Template method: atende ou repassa ao próximo                       |
| Handlers concretos    | `TriagemHandler`, `ClinicoGeralHandler`, `EspecialistaHandler`               | Implementam `podeAtender`/`atender` para seu tipo                   |
| Montagem e integração | `EncaminhamentoService.java`, `AtendimentoController.java`                   | Constroem a cadeia e demonstram os quatro cenários                  |
| Testes                | `tests/br/edu/clinica/EncaminhamentoChainTest.java`, `scripts/verificar.ps1` | Seis cenários automatizados incluídos no modo Test                  |

O núcleo do padrão está em `EncaminhamentoHandler.encaminhar`, que é `final`
para impedir que subclasses burlem a regra de delegação:

```java
public final void encaminhar(SolicitacaoEncaminhamento solicitacao) {
    Objects.requireNonNull(solicitacao, "Solicitacao obrigatoria");
    if (podeAtender(solicitacao)) {
        atender(solicitacao);
    } else if (proximo != null) {
        proximo.encaminhar(solicitacao);
    } else {
        System.out.println("[Chain] Nenhum handler atendeu o tipo " + solicitacao.tipo());
    }
}
```

Cada handler concreto só declara sua competência e sua ação. Por exemplo,
`TriagemHandler`:

```java
@Override
protected boolean podeAtender(SolicitacaoEncaminhamento solicitacao) {
    return solicitacao.tipo() == TipoEncaminhamento.TRIAGEM;
}

@Override
protected void atender(SolicitacaoEncaminhamento solicitacao) {
    System.out.println("[Chain] Triagem atendeu: " + solicitacao.paciente().getNome());
}
```

`SolicitacaoEncaminhamento` é um `record` imutável que valida as entradas na
compact constructor, de modo que paciente ou tipo nulos falham antes de
entrar na cadeia:

```java
public record SolicitacaoEncaminhamento(Paciente paciente, TipoEncaminhamento tipo) {
    public SolicitacaoEncaminhamento {
        Objects.requireNonNull(paciente, "Paciente obrigatorio");
        Objects.requireNonNull(tipo, "Tipo de encaminhamento obrigatorio");
    }
}
```

`EncaminhamentoService` é o único ponto que conhece a ordem da cadeia e a
monta no construtor:

```java
var triagem = new TriagemHandler();
var clinicoGeral = new ClinicoGeralHandler();
var especialista = new EspecialistaHandler();

triagem.definirProximo(clinicoGeral);
clinicoGeral.definirProximo(especialista);
this.cadeia = triagem;
```

O último handler (`EspecialistaHandler`) não recebe sucessor, então uma
solicitação sem correspondente termina na mensagem de fallback em vez de
falhar silenciosamente.

## Funcionamento

Cenário de execução: `AtendimentoController.encaminharPaciente()` cria o
paciente fictício "Bruno" e submete quatro solicitações — uma para cada valor
de `TipoEncaminhamento`. Na demonstração integrada (`Modo Run`), a saída da
seção é:

```text
== Chain of Responsibility — Encaminhamento ==
[Chain] Triagem atendeu: Bruno
[Chain] Clinico geral atendeu: Bruno
[Chain] Especialista atendeu: Bruno
[Chain] Nenhum handler atendeu o tipo NAO_CLASSIFICADO
```

As três primeiras linhas mostram a solicitação atravessando a cadeia até o
handler competente (uma `CLINICO_GERAL` passa por `TriagemHandler`, que a
repassa, e é atendida pelo segundo handler); a última mostra o fallback para
o tipo sem correspondente.

Verificação automatizada: `tests/br/edu/clinica/EncaminhamentoChainTest.java`
contém seis cenários — atendimento pela triagem, passagem até o clínico geral,
passagem até o especialista, ausência de handler para `NAO_CLASSIFICADO` e
rejeição de paciente e tipo nulos. O teste captura `System.out` para
confirmar que nenhum handler indevido atendeu. Executado na raiz `av3`, com
JDK 21 no PATH:

```powershell
powershell -NoProfile -File scripts/verificar.ps1 -Modo Test
```

Resultado real obtido: compilação com `--release 17`, UTF-8, `-Xlint:all` e
`-Werror` sem warnings, `10 testes aprovados` do Memento e `6 testes de
Chain of Responsibility aprovados`.

## Avaliação crítica

Benefícios: cada setor passa a ter uma regra de aceitação explícita e
isolada; adicionar um novo destino exige criar um handler e registrá-lo na
cadeia, sem alterar os handlers existentes nem o modelo `Paciente`; a ordem
de decisão fica explícita em um único ponto; e a ausência de correspondente é
tratada de forma visível em vez de silenciosa.

Limitações: a ordem e o conjunto de handlers ficam fixos na construção de
`EncaminhamentoService`, sem configuração em tempo de execução; o
encadeamento usa recursão, o que é adequado à cadeia curta do exemplo, mas
dependeria de iteração em cadeias muito longas; a correspondência é por enum
fixo, então um novo tipo de encaminhamento exige novo valor no enum e novo
handler; e os handlers escrevem diretamente em `System.out`, sem usar o
`ConsoleView` nem registrar o histórico de quem atendeu.

O que mudou em relação à solução anterior: antes, `encaminhar(Paciente)`
descaracterizava qualquer noção de destino e apenas exibia o nome do paciente.
Agora a assinatura recebe o tipo de solicitação, existe uma cadeia real de
decisão e a saída demonstra qual setor assumiu cada caso.

## Análise de outro padrão: Memento

### Propósito e problema resolvido

Memento, implementado por João Mota, resolve o problema de preservar e
restaurar estados anteriores de um objeto sem violar seu encapsulamento. No
MediClinic, motivou a separação do prontuário em três papéis: o
`Prontuario` (Originator) é o único que conhece o conteúdo do texto, o
`Prontuario.Snapshot` (Memento) é um estado imutável e opaco, e o
`HistoricoProntuario` (Caretaker) guarda os snapshots em uma pilha sem ler
seu conteúdo, permitindo o "desfazer" da última edição.

### Componentes centrais

Em `src/br/edu/clinica/model/Prontuario.java`, o Originator cria e restaura
snapshots e rejeita snapshots de outro prontuário pela identidade privada:

```java
public Snapshot salvar() {
    return new Snapshot(identidade, texto);
}

public void restaurar(Snapshot snapshot) {
    Objects.requireNonNull(snapshot, "Snapshot obrigatorio");
    if (snapshot.origem != identidade) {
        throw new IllegalArgumentException("Snapshot pertence a outro prontuario");
    }
    texto = snapshot.texto;
}
```

O Memento é uma classe estática aninhada com campos privados e finais e
construtor privado — o Caretaker pode guardá-lo, mas não inspecioná-lo:

```java
public static final class Snapshot {
    private final Object origem;
    private final String texto;

    private Snapshot(Object origem, String texto) {
        this.origem = origem;
        this.texto = texto;
    }
}
```

Em `src/br/edu/clinica/service/HistoricoProntuario.java`, o Caretaker salva o
estado anterior antes de cada escrita e só remove o snapshot após restaurar
com sucesso:

```java
public void escrever(String texto) {
    Objects.requireNonNull(texto, "Texto obrigatorio");
    versoes.push(prontuario.salvar());
    prontuario.escrever(texto);
}

public boolean desfazer() {
    if (versoes.isEmpty()) { return false; }
    prontuario.restaurar(versoes.peek());
    versoes.pop();
    return true;
}
```

`ProntuarioService` integra os dois e `AtendimentoController.historicoProntuario`
demonstra o fluxo; `tests/br/edu/clinica/ProntuarioMementoTest.java` cobre dez
cenários, incluindo restauração até o estado inicial e rejeição de snapshot
alheio.

### Situação em que o padrão não seria adequado

Memento é inadequado quando o estado a preservar é grande ou caro de copiar:
cada edição gera um snapshot completo, então um prontuário com anexos,
imagens ou histórico extenso multiplicaria o consumo de memória por versão.
Também não se aplica quando se precisa de ramificação de desfazer/refazer ou
repetição de comandos — nesse caso, Command com histórico de operações seria
mais adequado, pois registra a intenção em vez de fotografar o estado. Por
fim, em contextos que exigem trilha de auditoria, restaurar estados antigos
não pode apagar o registro de que a alteração ocorreu; seria necessário um
modelo de eventos imutável, e não snapshots restauráveis.

## Referência da implementação

Projeto-base fornecido no enunciado:
[MediClinic](https://github.com/viniciusjlc/projeto-padroes-comportamentais), commit
`a6a0186d7808bdcaf7b8f97da6e4fd651bae8c1e`.
