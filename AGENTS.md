# MediClinic AV3

## Papel e escopo
Implementar e explicar o Memento de João Mota, preservando os demais exemplos.
Ler este arquivo, README.md, SECURITY.md e os fontes envolvidos antes de editar.
Java puro, sem Maven, Gradle ou bibliotecas externas. A configuração herdada do
IntelliJ indica JDK 22; o código usa recursos compatíveis com Java 17. Validar com
JDK 21 e `--release 17`, sem alterar a configuração herdada do IDE.

## Mapa
- `src/br/edu/clinica/model/`: modelo e snapshots do prontuário.
- `src/br/edu/clinica/service/`: histórico e integração com o serviço existente.
- `src/br/edu/clinica/controller/`: demonstração no console.
- `tests/`: testes automatizados sem bibliotecas externas.
- `scripts/`: comandos PowerShell; `docs/`: relatório e evidências.
- Não editar `.git/`, binários ou `out/` como solução.

## Comandos na raiz av3
Pré-requisito: `java` e `javac` de um JDK 21 no PATH. Não há instalação de pacotes.
- Build e lint: `powershell -NoProfile -File scripts/verificar.ps1 -Modo Build`
- Testes: `powershell -NoProfile -File scripts/verificar.ps1 -Modo Test`
- Demonstração: `powershell -NoProfile -File scripts/verificar.ps1 -Modo Run`
- Integridade do diff: `git diff --check`
- Revisão de segurança: inspecionar o diff para dados sensíveis, entradas sem
  validação e exposição de snapshots. Não há scanner automatizado configurado.

## Código e testes
Pacotes `br.edu.clinica`, classes PascalCase, métodos camelCase e quatro espaços.
Exemplo: `public String getTexto() { return texto; }`.
Aplicar TDD: reproduzir a falha antes de implementar; executar teste focado e suíte.
Snapshots imutáveis e opacos; histórico não acessa seu conteúdo.

## Git e conclusão
Não publicar, commitar ou criar PR sem pedido. Não usar `codex` em branches/commits.
Para esta alteração, sugestão de branch: `av3-memento-joao-mota`.
Preservar histórico do projeto-base e mudanças existentes. Revisar diff, executar
build/lint, testes e demonstração e atualizar relatório antes da entrega.
Identificar honestamente padrões e análises ainda pendentes dos colegas.

## Limites
- Sempre: preservar compatibilidade; validar entradas; usar exemplos fictícios;
  informar comandos e resultados reais.
- Pedir antes: dependências, dados/esquema, autenticação, CI/CD, infraestrutura,
  publicação, envio de dados a serviços externos e ações destrutivas.
- Nunca: expor segredos ou dados clínicos reais, enfraquecer testes, atribuir aos
  alunos commits que não fizeram, alterar código gerado como solução primária.
