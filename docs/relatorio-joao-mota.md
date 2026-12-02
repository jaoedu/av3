# Relatório individual — Padrão Memento no MediClinic

Aluno: João Mota. Equipe: João Mota, Júlio César, João Paulo e João Castelo.
Grupo: 10. Data de entrega: 02/12/2026. Padrão implementado: Memento.
Segundo padrão analisado: Template Method, implementado por Júlio César.

Distribuição de responsabilidades registrada no README coletivo: João Mota —
Memento; Júlio César — Template Method; João Paulo — Interpreter; João Castelo —
Chain of Responsibility. Este relatório apresenta minha implementação do
Memento e a análise do Template Method de Júlio César, conforme as Partes 2 e 3
do enunciado AV3.

## Introdução e objetivo

Este relatório apresenta a aplicação do padrão de projeto comportamental
Memento no MediClinic, um sistema acadêmico desenvolvido em Java. O objetivo
é permitir o desfazimento de alterações no texto de um prontuário, organizando
a captura, o armazenamento e a restauração de estados em responsabilidades
distintas.

O padrão Memento preserva uma versão do estado de um objeto para que ela possa
ser restaurada posteriormente. Sua característica central é manter o controle
desse estado no objeto de origem: quem armazena a versão não precisa acessar
seus dados internos. No projeto, essa ideia é aplicada a um rascunho em memória,
com exemplos fictícios.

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

Foram criados `src/br/edu/clinica/model/Prontuario.java` e
`src/br/edu/clinica/service/HistoricoProntuario.java`. A integração foi feita em
`src/br/edu/clinica/service/ProntuarioService.java`, mantendo as chamadas do
controlador `src/br/edu/clinica/controller/AtendimentoController.java`. A cobertura
está em `tests/br/edu/clinica/ProntuarioMementoTest.java`. Não foi necessária uma
interface adicional: a classe aninhada Snapshot representa o contrato de versão.

Os participantes do padrão foram distribuídos da seguinte forma:

| Participante | Classe no projeto | Responsabilidade |
| --- | --- | --- |
| Originator | `Prontuario` | Manter o texto atual e criar e restaurar versões |
| Memento | `Prontuario.Snapshot` | Preservar o texto e a identidade de origem em campos privados e imutáveis |
| Caretaker | `HistoricoProntuario` | Guardar as versões e controlar a ordem de desfazimento |

O `ProntuarioService` integra esses participantes ao fluxo já utilizado pelo
controlador. Ele não representa um quarto papel do padrão.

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

| Operação | Texto atual | Histórico, da versão mais recente à mais antiga |
| --- | --- | --- |
| Inicializar | Vazio | Sem versões |
| Escrever Entrada 1 | Entrada 1 | Vazio |
| Escrever Entrada 2 | Entrada 2 | Entrada 1; Vazio |
| Desfazer | Entrada 1 | Vazio |
| Desfazer novamente | Vazio | Sem versões |

Na tabela, “Vazio” representa um snapshot válido do texto inicial, enquanto
“Sem versões” significa que a pilha está vazia. A pilha segue a ordem LIFO:
a última versão salva é a primeira utilizada na restauração.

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
Em 02/12/2026, esses dez testes passaram novamente. A verificação utilizou uma
extração separada do commit `d350b8c` do repositório coletivo, no Windows, com
Temurin JDK 21 e compilação `--release 17 -encoding UTF-8 -Xlint:all -Werror`.
Também passaram os quatro testes do Template Method e os seis do Chain of
Responsibility, totalizando vinte cenários. A demonstração integrada terminou
sem exceções e restaurou Entrada 1 após Entrada 2 no bloco Memento. O registro
anterior do ciclo vermelho e verde está em `docs/validacao.md`.

Os comandos acima devem ser executados na versão coletiva que contém os padrões
integrados, com `java` e `javac` do JDK 21 no PATH. Não há dependências externas
de teste. A validação se limita aos cenários acadêmicos descritos, sem avaliação
clínica, concorrente ou de produção.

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

## Conclusão

A implementação atende ao objetivo de desfazer edições do texto do prontuário
por meio de versões anteriores. O `Prontuario` controla o próprio estado, o
`Snapshot` preserva uma versão imutável e o `HistoricoProntuario` administra a
pilha sem interpretar seu conteúdo. Essa separação evidencia o uso do Memento
e mantém a interface de integração utilizada pelo restante do exemplo.

O principal aprendizado é que oferecer uma operação de desfazer envolve tanto
preservar versões quanto definir quem pode criá-las e restaurá-las. Para o
escopo acadêmico, a solução demonstra esse controle e trata casos como entradas
nulas e restauração entre objetos diferentes. Recursos como refazer,
persistência e limitação do histórico permanecem fora do escopo implementado.

## Análise de outro padrão — Template Method de Júlio César

### Propósito e problema resolvido

O Template Method define a sequência de um algoritmo em uma superclasse e
permite que subclasses implementem etapas específicas. Na base do MediClinic,
`RelatorioService.gerarRelatorioConsulta()` apenas imprimia uma mensagem e
continha uma sugestão de implementação. Júlio criou uma estrutura que gera
relatórios de consulta e prescrição com a mesma ordem: cabeçalho, corpo e rodapé.
O conteúdo do corpo varia conforme o modelo, enquanto as partes comuns são
reutilizadas. Isso evita repetir a estrutura em cada tipo de relatório.

### Componentes e relações da implementação

Os arquivos de serviço citados nesta análise estão em
`src/br/edu/clinica/service/`, na revisão coletiva `d350b8c`.

| Arquivo e classe | Papel na implementação de Júlio |
| --- | --- |
| `RelatorioTemplate.java` | Superclasse abstrata que define a sequência no método final gerar() |
| `RelatorioConsulta.java` | Subclasse que fornece o corpo com paciente, médico, data e estado da consulta |
| `RelatorioPrescricao.java` | Subclasse que fornece o corpo com o texto da prescrição |
| `RelatorioService.java` | Cria o relatório concreto e chama gerar(), preservando a integração existente |

O cliente está em `src/br/edu/clinica/controller/RelatorioController.java`.
Seu método `gerarRelatorio()` demonstra os dois tipos. As subclasses usam os
modelos existentes `Consulta` e `Prescricao`; não há interface adicional.

Trechos de `RelatorioTemplate.java`:

```java
public final String gerar() {
    return cabecalho() + "\n" + corpo() + "\n" + rodape();
}

protected abstract String corpo();
```

O modificador final impede a sobrescrita de gerar(), preservando a ordem das
etapas. Cabeçalho e rodapé são métodos privados da superclasse. O método
protegido e abstrato corpo() é o ponto de variação. Em
`RelatorioPrescricao.java`, Júlio implementou esse ponto assim:

```java
@Override
protected String corpo() {
    return "Tipo: Prescrição\nDescrição: " + prescricao.getTextoPadronizado();
}
```

### Funcionamento e verificação

O controlador solicita um relatório ao serviço. Para a prescrição, o serviço
cria `RelatorioPrescricao` e chama gerar(). A superclasse concatena as três
partes, usando o corpo definido pela subclasse. A demonstração produziu:

```text
=== MediClinic | Relatório ===
Tipo: Prescrição
Descrição: Exemplo acadêmico
=== Fim do relatório ===
```

`tests/br/edu/clinica/RelatorioTemplateTest.java` verifica o conteúdo e a ordem
dos relatórios de consulta e prescrição, a inclusão de uma nova subclasse e a
rejeição de objetos nulos. Os quatro cenários passaram na execução de
02/12/2026. Podem ser reproduzidos pelo comando de testes da seção
Funcionamento e verificação. Os dez testes do Memento também passaram nessa
execução, confirmando os cenários existentes após a integração dos padrões.

### Avaliação e situação em que não seria adequado

A implementação centraliza a estrutura dos relatórios e deixa a variação de
conteúdo explícita nas subclasses. Em comparação com a base, passa a gerar
texto a partir dos modelos, em vez de apenas anunciar a geração. A principal
limitação é a dependência de herança e de uma ordem fixa. A validação dos
construtores rejeita os objetos principais nulos, mas não garante que todos os
campos internos dos modelos estejam preenchidos.

O padrão não seria uma boa escolha se o MediClinic precisasse montar relatórios
com seções opcionais, ordens diferentes e combinações definidas pelo usuário em
tempo de execução. A sequência rígida cabecalho() → corpo() → rodape() exigiria
adaptações frequentes da superclasse ou muitas subclasses. Nesse cenário,
compor o relatório com uma lista configurável de seções seria mais flexível.
Na implementação analisada, os dois relatórios compartilham a mesma sequência,
o que justifica a escolha do Template Method.

## Referência da implementação

Projeto-base fornecido no enunciado:
[MediClinic](https://github.com/viniciusjlc/projeto-padroes-comportamentais), commit
`a6a0186d7808bdcaf7b8f97da6e4fd651bae8c1e`.

Repositório coletivo: [AV3 do grupo 10](https://github.com/jaoedu/av3), revisão
`d350b8c`, consultada e executada em 02/12/2026. A análise do colega utiliza
seus arquivos de implementação e teste, identificados na seção anterior.

Enunciado: AV3 — Padrões Comportamentais, arquivo AV3.docx fornecido pelo
professor. Relatório do colega consultado:
`docs/relatorio-julio-template-method.md`.
