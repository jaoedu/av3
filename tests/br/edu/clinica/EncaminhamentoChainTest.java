package br.edu.clinica;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.TipoEncaminhamento;
import br.edu.clinica.service.EncaminhamentoService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class EncaminhamentoChainTest {
    public static void main(String[] args) {
        testar("triagem atende solicitacao do seu tipo", () -> {
            String saida = capturar(() -> encaminhar(TipoEncaminhamento.TRIAGEM));
            contem("Triagem atendeu: Paciente Teste", saida);
            naoContem("Clinico geral atendeu", saida);
        });
        testar("solicitacao passa pela cadeia ate o clinico geral", () -> {
            String saida = capturar(() -> encaminhar(TipoEncaminhamento.CLINICO_GERAL));
            contem("Clinico geral atendeu: Paciente Teste", saida);
            naoContem("Especialista atendeu", saida);
        });
        testar("solicitacao passa pela cadeia ate o especialista", () -> {
            String saida = capturar(() -> encaminhar(TipoEncaminhamento.ESPECIALISTA));
            contem("Especialista atendeu: Paciente Teste", saida);
            naoContem("Triagem atendeu", saida);
            naoContem("Clinico geral atendeu", saida);
        });
        testar("solicitacao sem handler e informada", () -> {
            String saida = capturar(() -> encaminhar(TipoEncaminhamento.NAO_CLASSIFICADO));
            contem("Nenhum handler atendeu o tipo NAO_CLASSIFICADO", saida);
        });
        testar("paciente nulo e rejeitado", () ->
                rejeita(NullPointerException.class, () ->
                        new br.edu.clinica.model.SolicitacaoEncaminhamento(
                                null, TipoEncaminhamento.TRIAGEM)));
        testar("tipo nulo e rejeitado", () ->
                rejeita(NullPointerException.class, () ->
                        new br.edu.clinica.model.SolicitacaoEncaminhamento(
                                new Paciente("Paciente Teste", "000"), null)));
        System.out.println("6 testes de Chain of Responsibility aprovados");
    }

    private static void encaminhar(TipoEncaminhamento tipo) {
        var paciente = new Paciente("Paciente Teste", "000");
        new EncaminhamentoService().encaminhar(paciente, tipo);
    }

    private static String capturar(Runnable acao) {
        PrintStream saidaOriginal = System.out;
        var bytes = new ByteArrayOutputStream();
        try (var saidaTeste = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(saidaTeste);
            acao.run();
        } finally {
            System.setOut(saidaOriginal);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static void testar(String nome, Runnable teste) {
        teste.run();
        System.out.println("OK: " + nome);
    }

    private static void contem(String trecho, String texto) {
        if (!texto.contains(trecho)) {
            throw new AssertionError("Saida nao contem o resultado esperado");
        }
    }

    private static void naoContem(String trecho, String texto) {
        if (texto.contains(trecho)) {
            throw new AssertionError("Saida contem um handler que nao deveria atender");
        }
    }

    private static void rejeita(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            if (tipo.isInstance(erro)) {
                return;
            }
            throw erro;
        }
        throw new AssertionError("Excecao esperada: " + tipo.getSimpleName());
    }
}
