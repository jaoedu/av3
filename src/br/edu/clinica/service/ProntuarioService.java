package br.edu.clinica.service;

import br.edu.clinica.model.Prontuario;

public class ProntuarioService {
    private final Prontuario prontuario = new Prontuario();
    private final HistoricoProntuario historico = new HistoricoProntuario(prontuario);

    public void escrever(String texto){
        historico.escrever(texto);
        System.out.println("[Service] Prontuário agora: " + prontuario.getTexto());
    }

    public void desfazer(){
        if (historico.desfazer()) {
            System.out.println("[Service] (undo) Restaurado: " + prontuario.getTexto());
        }
    }

    public String getTextoAtual() { return prontuario.getTexto(); }
}
