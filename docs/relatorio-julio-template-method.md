# AV3 — Padrões Comportamentais: Template Method

Aluno: Júlio César (completar nome para entrega)  
Grupo: 10  
Padrão implementado: Template Method  
Padrão analisado: Memento — João Mota  
Data de entrega: 02/12/2026

> Rascunho técnico para revisão individual. As alterações foram propostas com auxílio de IA; o aluno deve revisar o código, validar a integração e explicar a solução antes da entrega. Não representa comprovação de autoria individual nem execução da suíte completa.

## 1. Problema identificado

No MediClinic, o arquivo original `src/br/edu/clinica/service/RelatorioService.java` possuía o método `gerarRelatorioConsulta()`, que apenas imprimia uma mensagem indicando a geração de relatório. O próprio comentário indicava a necessidade de criar um esqueleto com cabeçalho, corpo e rodapé, com subclasses para consulta e prescrição. O sistema ainda não possuía uma estrutura reutilizável para esses relatórios. Criar cada tipo de relatório de maneira independente poderia causar repetição e inconsistência na ordem das etapas.

## 2. Justificativa

O Template Method define, em uma superclasse, a sequência de um algoritmo e permite que subclasses especializem etapas específicas. Neste caso, todos os relatórios devem possuir as mesmas etapas, mas o conteúdo depende do tipo de registro. A herança e a sobrescrita do método abstrato permitem essa variação sem duplicar o esqueleto. O método final impede que subclasses alterem a sequência definida.

## 3. Estrutura da solução

Os arquivos de serviço abaixo estão em `src/br/edu/clinica/service/`.

| Classe | Papel |
| --- | --- |
| RelatorioTemplate | Classe abstrata que fixa a sequência da geração |
| RelatorioConsulta | Classe concreta que monta o corpo com os dados do modelo Consulta |
| RelatorioPrescricao | Classe concreta que monta o corpo com o texto do modelo Prescricao |
| RelatorioService | Integra as classes ao serviço existente |
| RelatorioController | Cliente que demonstra ambos os tipos de relatório no console; localizado em `src/br/edu/clinica/controller/` |

Trecho de `RelatorioTemplate.java`:

```java
public final String gerar() {
    return cabecalho() + "\n" + corpo() + "\n" + rodape();
}

protected abstract String corpo();
```

O método `gerar()` é público e final. O cabeçalho e o rodapé são métodos privados compartilhados. O corpo é protegido e abstrato, portanto cada classe concreta fornece sua implementação.

Trecho de `RelatorioPrescricao.java`:

```java
@Override
protected String corpo() {
    return "Tipo: Prescrição\nDescrição: " + prescricao.getTextoPadronizado();
}
```

A classe RelatorioConsulta segue o mesmo contrato e usa os getters de Consulta para nome do paciente, nome do médico, data e estado. Os modelos existentes foram preservados. Não há interface adicional, pois a classe abstrata já estabelece o contrato.

## 4. Funcionamento e validação

Ao executar `ClinicaMain`, o controlador chama `RelatorioService`, que cria o relatório concreto e invoca `gerar()`. O método monta as três partes em ordem. A demonstração emprega somente dados fictícios.

Exemplo esperado para prescrição:

```text
=== MediClinic | Relatório ===
Tipo: Prescrição
Descrição: Exemplo acadêmico
=== Fim do relatório ===
```

Para reproduzir em um clone, usar JDK 21 na raiz:

```sh
mkdir -p out
find src tests -name '*.java' -print0 | xargs -0 javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out
java -cp out br.edu.clinica.RelatorioTemplateTest
java -cp out br.edu.clinica.ProntuarioMementoTest
java -cp out br.edu.clinica.main.ClinicaMain
```

No Windows, usar `powershell -NoProfile -File scripts/verificar.ps1 -Modo Test`.

A classe `tests/br/edu/clinica/RelatorioTemplateTest.java` verifica:
1. Relatório de consulta completo, com conteúdo e ordem exatos.
2. Relatório de prescrição completo, com conteúdo e ordem exatos.
3. Uma nova subclasse preserva a estrutura definida.
4. Entradas nulas para consulta e prescrição são rejeitadas.

Resultado observado em validação isolada com OpenJDK 21 e alvo Java 17: os quatro testes focados passaram, com compilação `-Xlint:all -Werror`. A clonagem integral não estava disponível no ambiente de validação; a execução completa do projeto, a suíte do Memento e o script PowerShell ainda devem ser verificados pelo aluno antes da entrega.

## 5. Avaliação crítica

A solução centraliza a ordem das etapas, reduz a possibilidade de duplicação futura e facilita a inclusão de novos tipos de relatório. A estrutura fixa torna o resultado previsível. Antes, o serviço apenas apresentava uma mensagem; agora, há conteúdo real baseado nos modelos existentes e testes do formato.

Como limitação, o padrão depende de herança. Se cada relatório exigisse uma sequência muito diferente, a superclasse poderia se tornar rígida; composição ou Strategy poderiam ser mais adequados. O exemplo gera texto para console, sem persistência, exportação, autorização de acesso ou validação clínica completa. A rejeição de entradas nulas cobre os objetos principais, não todos os campos internos. Não é adequado a dados clínicos reais.

## 6. Análise do Memento de João Mota

### Propósito e problema

O Memento captura o estado interno de um objeto para restaurá-lo posteriormente sem expor seus detalhes ao objeto que administra o histórico. No MediClinic, permite desfazer alterações no texto do prontuário.

### Componentes reais

- `src/br/edu/clinica/model/Prontuario.java`: Originator. Mantém o texto e fornece `salvar()` e `restaurar()`. A classe interna estática `Snapshot` é o Memento; seus campos são privados e finais, e a identidade impede restaurar snapshots de outro prontuário.
- `src/br/edu/clinica/service/HistoricoProntuario.java`: Caretaker. Mantém uma pilha `Deque<Prontuario.Snapshot>` e coordena o desfazer sem acessar o conteúdo do snapshot.
- `src/br/edu/clinica/service/ProntuarioService.java`: integra o histórico ao serviço de prontuário.
- `src/br/edu/clinica/controller/AtendimentoController.java`: demonstra a escrita de duas entradas e a restauração da primeira.

Trecho de HistoricoProntuario:

```java
public boolean desfazer() {
    if (versoes.isEmpty()) { return false; }
    prontuario.restaurar(versoes.peek());
    versoes.pop();
    return true;
}
```

Antes de escrever um texto, o histórico salva o estado atual com `versoes.push(prontuario.salvar())`. Ao desfazer, restaura o último snapshot e o remove da pilha. Isso mantém a ordem inversa das alterações e preserva o encapsulamento. A suíte `ProntuarioMementoTest.java` contém dez cenários, incluindo restauração do estado vazio e rejeição de snapshot de outro prontuário.

### Quando não utilizar

O Memento não é uma boa escolha isolada para uma trilha de auditoria clínica obrigatória, persistente e imutável: o histórico atual é volátil, guarda versões na memória e remove snapshots ao desfazer. Para auditoria, seriam necessários registros persistentes, controles de acesso e mecanismos apropriados de rastreabilidade. Também não é ideal para versões muito grandes sem estratégia de armazenamento.

## Referências

- Repositório coletivo: https://github.com/jaoedu/av3
- Base do professor: https://github.com/viniciusjlc/projeto-padroes-comportamentais
- Enunciado AV3 — Padrões Comportamentais.
- Arquivos de implementação e testes citados nas seções acima.
