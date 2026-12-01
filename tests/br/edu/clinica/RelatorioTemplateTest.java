package br.edu.clinica;

import br.edu.clinica.model.*;
import br.edu.clinica.service.*;
import java.time.LocalDateTime;

public class RelatorioTemplateTest {
    public static void main(String[] args) {
        var service = new RelatorioService();
        var consulta = new Consulta(new Paciente("Ana Fictícia", "000"),
                new Medico("Carlos Fictício", "CRM-000", "Clínico"),
                LocalDateTime.of(2026, 12, 2, 10, 0));
        String inicio = "=== MediClinic | Relatório ===\n";
        String fim = "\n=== Fim do relatório ===";
        igual(inicio + "Tipo: Consulta\nPaciente: Ana Fictícia\nMédico: Carlos Fictício"
                + "\nData: 2026-12-02T10:00\nEstado: AGENDADA" + fim,
                service.gerarRelatorioConsulta(consulta));
        System.out.println("OK: relatório de consulta completo e ordenado");
        igual(inicio + "Tipo: Prescrição\nDescrição: Exemplo acadêmico" + fim,
                service.gerarRelatorioPrescricao(new Prescricao("Exemplo acadêmico")));
        System.out.println("OK: relatório de prescrição completo e ordenado");
        RelatorioTemplate novoTipo = new RelatorioTemplate() {
            @Override protected String corpo() { return "Novo conteúdo"; }
        };
        igual(inicio + "Novo conteúdo" + fim, novoTipo.gerar());
        System.out.println("OK: extensão do template preserva a estrutura");
        rejeita(() -> service.gerarRelatorioConsulta(null));
        rejeita(() -> service.gerarRelatorioPrescricao(null));
        System.out.println("OK: consulta e prescrição nulas são rejeitadas");
        System.out.println("4 testes Template Method aprovados");
    }

    private static void igual(String esperado, String atual) {
        if (!esperado.equals(atual)) {
            throw new AssertionError("Relatório diferente do esperado: " + atual);
        }
    }

    private static void rejeita(Runnable acao) {
        try {
            acao.run();
        } catch (NullPointerException esperado) {
            return;
        }
        throw new AssertionError("Entrada nula deveria ser rejeitada");
    }
}
