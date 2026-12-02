param([ValidateSet('Build', 'Test', 'Run')][string]$Modo = 'Test')
$ErrorActionPreference = 'Stop'
$raizProjeto = Split-Path -Parent $PSScriptRoot
$saida = Join-Path $raizProjeto 'out'
New-Item -ItemType Directory -Force -Path $saida | Out-Null
$fontes = @(Get-ChildItem (Join-Path $raizProjeto 'src') -Recurse -Filter '*.java' | ForEach-Object FullName)
if ($Modo -eq 'Test') {
    $fontes += @(Get-ChildItem (Join-Path $raizProjeto 'tests') -Recurse -Filter '*.java' | ForEach-Object FullName)
}
& javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d $saida @fontes
if ($LASTEXITCODE -ne 0) { throw 'Compilacao falhou' }
if ($Modo -eq 'Test') {
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.ProntuarioMementoTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes Memento falharam' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.RelatorioTemplateTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes Template Method falharam' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.EncaminhamentoChainTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes de Chain of Responsibility falharam' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.ExpressaoQuantidadeTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes ExpressaoQuantidadeTest falharam' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.ExpressaoIntervaloTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes ExpressaoIntervaloTest falharam' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.ExpressaoDuracaoTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes ExpressaoDuracaoTest falharam' }
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.PrescricaoInterpreterTest
    if ($LASTEXITCODE -ne 0) { throw 'Testes PrescricaoInterpreterTest falharam' }
} elseif ($Modo -eq 'Run') {
    & java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $saida br.edu.clinica.main.ClinicaMain
    if ($LASTEXITCODE -ne 0) { throw 'Execucao falhou' }
}
