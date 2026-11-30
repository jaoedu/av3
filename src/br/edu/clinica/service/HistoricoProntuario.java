package br.edu.clinica.service;

import br.edu.clinica.model.Prontuario;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/** Caretaker: guarda snapshots sem ler ou modificar seu conteudo. */
public class HistoricoProntuario {
    private final Prontuario prontuario;
    private final Deque<Prontuario.Snapshot> versoes = new ArrayDeque<>();

    public HistoricoProntuario(Prontuario prontuario) {
        this.prontuario = Objects.requireNonNull(prontuario, "Prontuario obrigatorio");
    }

    public void escrever(String texto) {
        Objects.requireNonNull(texto, "Texto obrigatorio");
        versoes.push(prontuario.salvar());
        prontuario.escrever(texto);
    }

    public boolean desfazer() {
        if (versoes.isEmpty()) { return false; }
        prontuario.restaurar(versoes.peek());
        versoes.pop();
        return true;
    }
}
