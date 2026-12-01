package br.edu.clinica.model;

import java.util.Objects;

/** Solicitacao imutavel que percorre a cadeia de encaminhamento. */
public record SolicitacaoEncaminhamento(Paciente paciente, TipoEncaminhamento tipo) {
    public SolicitacaoEncaminhamento {
        Objects.requireNonNull(paciente, "Paciente obrigatorio");
        Objects.requireNonNull(tipo, "Tipo de encaminhamento obrigatorio");
    }
}
