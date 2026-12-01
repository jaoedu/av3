package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.Prescricao;
import java.time.LocalDateTime;

public class RelatorioService {
    // Mantém a demonstração original disponível, com dados fictícios.
    public void gerarRelatorioConsulta() {
        var consulta = new Consulta(new Paciente("Paciente Exemplo", "000"),
                new Medico("Médico Exemplo", "CRM-000", "Clínico"),
                LocalDateTime.of(2026, 12, 2, 10, 0));
        System.out.println(gerarRelatorioConsulta(consulta));
    }

    public String gerarRelatorioConsulta(Consulta consulta) {
        return new RelatorioConsulta(consulta).gerar();
    }

    public String gerarRelatorioPrescricao(Prescricao prescricao) {
        return new RelatorioPrescricao(prescricao).gerar();
    }
}
