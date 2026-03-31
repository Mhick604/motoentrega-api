package br.com.motoentrega.service;

import java.util.Base64;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class LeitorComandaService {

    // 1. COLOCA A SUA CHAVE AQUI
    private final String API_KEY = "SUA_CHAVE_API_AQUI"; 
    
    // 2. A nova URL oficial apontando para o modelo mais recente e poderoso (gemini-2.5-flash)
    private final String URL_API = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    public String extrairTextoDaImagem(MultipartFile ficheiro) throws Exception {
        try {
            RestTemplate restTemplate = new RestTemplate();
            ObjectMapper mapper = new ObjectMapper();

            // 3. Converter a foto em Base64
            String base64Imagem = Base64.getEncoder().encodeToString(ficheiro.getBytes());

            // 4. O Prompt Mágico com a NOVA REGRA NINJA para o GPS!
            String prompt = "Você é um sistema de retaguarda de um app de entregas. " +
                            "Leia a imagem desta comanda e extraia os dados. " +
                            "Me devolva APENAS um JSON válido e estrito, sem textos adicionais, sem markdown (```json). " +
                            "Use exatamente estas chaves: " +
                            "'nomeCliente', 'logradouro', 'numero', 'complemento', 'cidade', " +
                            "'bairro' (tente padronizar para um destes: pedreira, terra-firme, maracangalha, marco, canudos, marambaia, curio utinga, sao bras, val-de-caes, guama, sacramenta, reduto, barreiro, nazare, fatima, telegrafo, umarizal), " +
                            "'controle' (apenas os números), 'valorTotal' (apenas números, use ponto para decimais). " +
                            "IMPORTANTE PARA O ENDEREÇO: O GPS é rigoroso. Você DEVE expandir TODAS as abreviações de logradouro. " +
                            "Exemplos: Troque 'Av' por 'Avenida', 'Tv' ou 'Trav' por 'Travessa', 'Alm' por 'Almirante', 'Cel' por 'Coronel', 'Mal' por 'Marechal', 'Pres' por 'Presidente', 'S/' por 'Sem'. Escreva os nomes das ruas sempre por extenso.";

            // 5. O novo formato JSON estruturado exatamente como a documentação pede
            String requestBody = "{" +
                    "\"contents\": [{" +
                        "\"parts\": [" +
                            "{\"inline_data\": {" +
                                "\"mime_type\": \"image/jpeg\"," +
                                "\"data\": \"" + base64Imagem + "\"" +
                            "}}," +
                            "{\"text\": \"" + prompt + "\"}" +
                        "]" +
                    "}]" +
                "}";

            // 6. Configurar os cabeçalhos e injetar a Chave da API
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", API_KEY);

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            // 7. Enviar o pedido para a nuvem da Google
            String respostaJson = restTemplate.postForObject(URL_API, requestEntity, String.class);

            // 8. Navegar na resposta para extrair o texto limpo gerado pela IA
            JsonNode root = mapper.readTree(respostaJson);
            JsonNode textNode = root.path("candidates").get(0)
                                    .path("content")
                                    .path("parts").get(0)
                                    .path("text");

            return textNode.asText().trim();

        } catch (Exception e) {
            return "Erro ao processar imagem com a IA: " + e.getMessage();
        }
    }
}