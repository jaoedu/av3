package br.edu.clinica.service;

public abstract class RelatorioTemplate {
    public final String gerar() {
        return cabecalho() + "\n" + corpo() + "\n" + rodape();
    }

    private String cabecalho() {
        return "=== MediClinic | Relatório ===";
    }

    protected abstract String corpo();

    private String rodape() {
        return "=== Fim do relatório ===";
    }
}
