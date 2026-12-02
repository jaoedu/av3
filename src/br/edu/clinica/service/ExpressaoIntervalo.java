package br.edu.clinica.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpressaoIntervalo {
    private static final Pattern FORMATO = Pattern.compile("([1-9][0-9]*)/\\1h");

    public int interpretar(String trecho) {
        if (trecho == null) {
            throw new IllegalArgumentException("Trecho não pode ser nulo");
        }
        Matcher matcher = FORMATO.matcher(trecho);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Use o formato 8/8h");
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número fora do limite suportado", e);
        }
    }
}
