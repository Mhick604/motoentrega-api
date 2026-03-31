package br.com.motoentrega.service;

import org.springframework.stereotype.Service;
import java.text.Normalizer;

@Service
public class TabelaPrecoService {

    /**
     * Calcula a taxa de entrega baseada no bairro do cliente.
     */
    public Double calcularTaxa(String bairro) {
        if (bairro == null || bairro.isBlank()) {
            return 0.0; // Retorna 0 se não vier bairro na nota
        }

        // 1. O "Limpador": Tira espaços, deixa tudo minúsculo e remove acentos
        String bairroNormalizado = removerAcentos(bairro.trim().toLowerCase());

        // 2. A Tabela de Preços (Baseada nas Regras de Negócio do PDF)
        return switch (bairroNormalizado) {
            
            // Taxa de R$ 8,00
            case "pedreira", "terra-firme", "maracangalha", "marco", "canudos", "marambaia" -> 8.00;
            
            // Taxa de R$ 10,00
            case "curio utinga", "sao bras", "val-de-caes", "guama", "sacramenta", "reduto" -> 10.00;
            
            // Taxa de R$ 12,00
            case "barreiro", "nazare", "fatima", "telegrafo", "umarizal" -> 12.00;
            
            // Valor padrão caso a IA leia um bairro que não está na sua lista
            default -> 0.0; 
        };
    }

    /**
     * Método auxiliar ("Limpador") para remover acentos de palavras.
     * Exemplo: Transforma "São Brás" em "sao bras".
     */
    private String removerAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}