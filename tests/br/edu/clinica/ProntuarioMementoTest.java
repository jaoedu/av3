package br.edu.clinica;

import br.edu.clinica.model.Prontuario;
import br.edu.clinica.service.HistoricoProntuario;
import br.edu.clinica.service.ProntuarioService;

public class ProntuarioMementoTest {
    public static void main(String[] args) {
        testar("desfazer restaura versoes e estado inicial", () -> {
            var service = new ProntuarioService();
            igual("", service.getTextoAtual());
            service.escrever("Versao 1");
            service.escrever("Versao 2");
            service.desfazer();
            igual("Versao 1", service.getTextoAtual());
            service.desfazer();
            igual("", service.getTextoAtual());
            service.desfazer();
            igual("", service.getTextoAtual());
        });
        testar("texto nulo nao altera estado nem historico", () -> {
            var service = new ProntuarioService();
            service.escrever("Versao 1");
            rejeita(NullPointerException.class, () -> service.escrever(null));
            igual("Versao 1", service.getTextoAtual());
            service.desfazer();
            igual("", service.getTextoAtual());
        });
        testar("nova edicao apos desfazer segue o estado restaurado", () -> {
            var service = new ProntuarioService();
            service.escrever("A");
            service.escrever("B");
            service.desfazer();
            service.escrever("C");
            service.desfazer();
            igual("A", service.getTextoAtual());
            service.desfazer();
            igual("", service.getTextoAtual());
        });
        testar("snapshot permanece independente das edicoes", () -> {
            var prontuario = new Prontuario();
            prontuario.escrever("A");
            var snapshot = prontuario.salvar();
            prontuario.escrever("B");
            prontuario.restaurar(snapshot);
            igual("A", prontuario.getTexto());
            prontuario.escrever("C");
            prontuario.restaurar(snapshot);
            igual("A", prontuario.getTexto());
        });
        testar("snapshot de outro prontuario e rejeitado", () -> {
            var primeiro = new Prontuario();
            primeiro.escrever("A");
            var segundo = new Prontuario();
            segundo.escrever("B");
            rejeita(IllegalArgumentException.class, () -> segundo.restaurar(primeiro.salvar()));
            igual("B", segundo.getTexto());
        });
        testar("snapshot nulo preserva estado", () -> {
            var prontuario = new Prontuario();
            prontuario.escrever("A");
            rejeita(NullPointerException.class, () -> prontuario.restaurar(null));
            igual("A", prontuario.getTexto());
        });
        testar("historico vazio sinaliza ausencia de versao", () -> {
            var prontuario = new Prontuario();
            var historico = new HistoricoProntuario(prontuario);
            igual(false, historico.desfazer());
            historico.escrever("A");
            igual(true, historico.desfazer());
            igual("", prontuario.getTexto());
            igual(false, historico.desfazer());
        });
        testar("servicos mantem historicos separados", () -> {
            var primeiro = new ProntuarioService();
            var segundo = new ProntuarioService();
            primeiro.escrever("A");
            segundo.escrever("B");
            primeiro.desfazer();
            igual("", primeiro.getTextoAtual());
            igual("B", segundo.getTextoAtual());
        });
        testar("texto vazio e uma edicao valida", () -> {
            var service = new ProntuarioService();
            service.escrever("A");
            service.escrever("");
            igual("", service.getTextoAtual());
            service.desfazer();
            igual("A", service.getTextoAtual());
        });
        testar("historico exige prontuario", () ->
                rejeita(NullPointerException.class, () -> new HistoricoProntuario(null)));
        System.out.println("10 testes aprovados");
    }

    private static void testar(String nome, Runnable teste) {
        teste.run();
        System.out.println("OK: " + nome);
    }

    private static void igual(Object esperado, Object atual) {
        if (!esperado.equals(atual)) {
            throw new AssertionError("Estado diferente do esperado");
        }
    }

    private static void rejeita(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            if (tipo.isInstance(erro)) { return; }
            throw erro;
        }
        throw new AssertionError("Excecao esperada: " + tipo.getSimpleName());
    }
}
