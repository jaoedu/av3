package br.edu.clinica;

import br.edu.clinica.service.ExpressaoQuantidade;

public class ExpressaoQuantidadeTest {
    public static void main(String[] args) {
        var expressao = new ExpressaoQuantidade();
        igual(1, expressao.interpretar("1cp"));
        igual(2, expressao.interpretar("2cp"));
        rejeita(() -> expressao.interpretar("umcp"));
        rejeita(() -> expressao.interpretar(null));
        rejeita(() -> expressao.interpretar("0cp"));
        System.out.println("5 testes ExpressaoQuantidade aprovados");
    }

    private static void igual(int esperado, int atual) {
        if (esperado != atual) {
            throw new AssertionError("Esperado " + esperado + ", obtido " + atual);
        }
    }

    private static void rejeita(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException esperado) {
            return;
        }
        throw new AssertionError("Trecho inválido deveria ser rejeitado");
    }
}
