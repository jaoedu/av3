package br.edu.clinica.model;

import java.util.Objects;

/** Originator: apenas o prontuario interpreta o conteudo do snapshot. */
public class Prontuario {
    private final Object identidade = new Object();
    private String texto = "";

    public String getTexto() { return texto; }

    public void escrever(String novoTexto) {
        texto = Objects.requireNonNull(novoTexto, "Texto obrigatorio");
    }

    public Snapshot salvar() {
        return new Snapshot(identidade, texto);
    }

    public void restaurar(Snapshot snapshot) {
        Objects.requireNonNull(snapshot, "Snapshot obrigatorio");
        if (snapshot.origem != identidade) {
            throw new IllegalArgumentException("Snapshot pertence a outro prontuario");
        }
        texto = snapshot.texto;
    }

    /** Memento imutavel e opaco para o caretaker. */
    public static final class Snapshot {
        private final Object origem;
        private final String texto;

        private Snapshot(Object origem, String texto) {
            this.origem = origem;
            this.texto = texto;
        }
    }
}
