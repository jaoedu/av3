# Memento no histórico de prontuário do MediClinic

Aluno: João Mota. Equipe: João Mota, Júlio César, João Paulo e João Castelo.
Grupo: número a informar. Padrão implementado: Memento.
Segundo padrão analisado: pendente de definição e implementação por um colega.

## Problema identificado

O MediClinic permite substituir o texto do prontuário e desfazer a última edição.
Na base, `ProntuarioService` acumula três responsabilidades: manter o texto,
guardar versões como `Deque<String>` e escrever mensagens no console. Embora
essa pilha já restaure o texto anterior, não há separação explícita entre quem
possui o estado e quem gerencia seu histórico. Além disso, o serviço aceita
texto nulo, permitindo um estado inválido.

## Justificativa

Memento permite capturar um estado para restaurá-lo posteriormente preservando
o encapsulamento do objeto de origem. É adequado ao problema de desfazer uma
edição de texto. O histórico precisa guardar uma versão, mas não precisa conhecer
seus campos. A solução mantém as chamadas públicas `escrever(String)` e
`desfazer()` do serviço, preservando a integração com o controlador existente.

## Estrutura da solução

`src/br/edu/clinica/model/Prontuario.java` representa o Originator. Ele controla
o texto, valida novas escritas e implementa criação e restauração de versões.
Seu método de criação captura o estado atual:

```java
public Snapshot salvar() {
    return new Snapshot(identidade, texto);
}
```

A classe estática aninhada `Prontuario.Snapshot` é o Memento. Seus campos são
privados e finais, seu construtor é privado e não há getters ou setters. Como
`String` é imutável, edições posteriores não alteram o texto já capturado.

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

Cada prontuário possui um objeto de identidade privado. Na restauração, o
Originator rejeita snapshots nulos ou criados por outro prontuário antes de
alterar o texto. A identidade não contém dados do paciente e não concede acesso
ao conteúdo do snapshot.

`src/br/edu/clinica/service/HistoricoProntuario.java` representa o Caretaker.
Ele mantém uma referência ao prontuário e uma pilha de snapshots opacos. A
validação acontece antes de salvar, para que uma escrita rejeitada não acrescente
uma versão indevida:

```java
public void escrever(String texto) {
    Objects.requireNonNull(texto, "Texto obrigatorio");
    versoes.push(prontuario.salvar());
    prontuario.escrever(texto);
}
```

O desfazer verifica a pilha e pede ao próprio prontuário que restaure a versão.
Somente após a restauração remove o snapshot:

```java
public boolean desfazer() {
    if (versoes.isEmpty()) { return false; }
    prontuario.restaurar(versoes.peek());
    versoes.pop();
    return true;
}
```

`src/br/edu/clinica/service/ProntuarioService.java` integra os objetos e mantém
as mensagens do exemplo original. `getTextoAtual()` permite observar o estado
nos testes sem expor o conteúdo dos snapshots. A demonstração continua em
`AtendimentoController.historicoProntuario()`, chamada por `ClinicaMain`.

## Funcionamento e verificação

Estado inicial: texto vazio e histórico vazio. Ao escrever Entrada 1, o histórico
guarda um snapshot vazio. Ao escrever Entrada 2, guarda um snapshot de Entrada 1.
Desfazer restaura Entrada 1. Outro desfazer restaura o texto vazio. Quando a pilha
fica vazia, desfazer não altera o estado.

Na raiz `av3`, com JDK no PATH, executar:

```powershell
powershell -NoProfile -File scripts/verificar.ps1 -Modo Test
powershell -NoProfile -File scripts/verificar.ps1 -Modo Run
```

`tests/br/edu/clinica/ProntuarioMementoTest.java` contém dez cenários automatizados:
restauração até o estado inicial, rejeição de texto nulo sem alterar histórico,
edição após desfazer, independência dos snapshots, rejeição de snapshots de
outro prontuário, rejeição de snapshot nulo, histórico vazio, isolamento entre
serviços, edição com texto vazio e exigência de prontuário no Caretaker.
Os dez passaram; a demonstração integrada também executou. O registro do ciclo
vermelho e verde e dos comandos está em `docs/validacao.md`.

## Avaliação crítica

A solução torna explícitos os três papéis do Memento e permite mudar a estrutura
interna do prontuário sem ensinar ao histórico como copiar cada campo. O serviço
fica responsável pela integração e o Caretaker pela ordem das versões. A
identidade de origem impede restauração acidental entre prontuários distintos.

O custo é a introdução de novas classes em um exemplo que originalmente só
guardava uma String. O histórico cresce com as edições e não tem limite de
memória. Não há refazer, persistência, histórico compartilhado ou proteção para
concorrência. Alterar diretamente o Originator sem passar pelo Caretaker não
registra uma edição; por isso, no fluxo da aplicação, o serviço encapsula ambos.

Esse desfazer é adequado a um rascunho didático em memória. Um registro clínico
oficial requer políticas de autoria, integridade e auditoria que esta atividade
não implementa. A solução não deve ser usada para apagar eventos de uma trilha
de auditoria.

## Análise de outro padrão

Esta seção ainda depende da escolha e do código real de outro integrante.
Após a implementação do colega, registrar o padrão e o responsável, seu
propósito no MediClinic, arquivos/classes e trechos relevantes, além de um
cenário no qual ele seria inadequado e a justificativa. Os placeholders herdados
da base não comprovam a implementação exigida pela Parte 3.

## Referência da implementação

Projeto-base fornecido no enunciado:
[MediClinic](https://github.com/viniciusjlc/projeto-padroes-comportamentais), commit
`a6a0186d7808bdcaf7b8f97da6e4fd651bae8c1e`.
