package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import java.util.Objects;

public class RelatorioConsulta extends RelatorioTemplate {
    private final Consulta consulta;

    public RelatorioConsulta(Consulta consulta) {
        this.consulta = Objects.requireNonNull(consulta, "Consulta obrigatória");
    }

    @Override
    protected String corpo() {
        return "Tipo: Consulta\nPaciente: " + consulta.getPaciente().getNome()
                + "\nMédico: " + consulta.getMedico().getNome()
                + "\nData: " + consulta.getDataHora()
                + "\nEstado: " + consulta.getEstado();
    }
}
