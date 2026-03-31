package br.com.motoentrega.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class GeolocalizacaoService {

    // ========================================================================
    // 🔑   CHAVE DO MAPBOX  
    // ========================================================================
    private final String MAPBOX_TOKEN = "COLE_SUA_CHAVE_DO_MAPBOX_AQUI";

    public double[] buscarCoordenadas(String logradouro, String numero, String bairro, String cidade) {
        
        // 1. Monta o endereço de forma inteligente para o Mapbox
        String enderecoCompleto = logradouro + ", " + numero + ", " + bairro + ", " + cidade + ", Brasil";

        try {
            // 2. Transforma espaços e acentos em formato de Link de Internet
            String query = URLEncoder.encode(enderecoCompleto, StandardCharsets.UTF_8.toString());
            
            // 3. Monta a URL oficial do Mapbox (Restringimos para o Brasil "&country=br" para ficar super rápido!)
            String url = "https://api.mapbox.com/geocoding/v5/mapbox.places/" + query + ".json?country=br&limit=1&access_token=" + MAPBOX_TOKEN;

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode features = root.path("features");

            if (features.isArray() && features.size() > 0) {
                // Ao contrário do Google, o Mapbox devolve as coordenadas na ordem [Longitude, Latitude]
                JsonNode center = features.get(0).path("center");
                double lon = center.get(0).asDouble();
                double lat = center.get(1).asDouble();
                
                System.out.println("✅ Mapbox encontrou o cliente exato: Lat " + lat + " | Lon " + lon);
                return new double[]{lat, lon};
            } else {
                
                // ========================================================================
                // PLANO B (FALLBACK): Se o cliente colocou um número de casa maluco ou novo, 
                // nós buscamos apenas pelo nome da rua no bairro para não perdermos a viagem!
                // ========================================================================
                System.out.println("⚠️ Mapbox não achou a porta exata. Tentando achar pelo menos a rua...");
                
                String enderecoSemNumero = logradouro + ", " + bairro + ", " + cidade + ", Brasil";
                String queryFallback = URLEncoder.encode(enderecoSemNumero, StandardCharsets.UTF_8.toString());
                String urlFallback = "https://api.mapbox.com/geocoding/v5/mapbox.places/" + queryFallback + ".json?country=br&limit=1&access_token=" + MAPBOX_TOKEN;
                
                ResponseEntity<String> responseFallback = restTemplate.getForEntity(urlFallback, String.class);
                JsonNode rootFallback = mapper.readTree(responseFallback.getBody());
                JsonNode featuresFallback = rootFallback.path("features");
                
                if (featuresFallback.isArray() && featuresFallback.size() > 0) {
                     JsonNode center = featuresFallback.get(0).path("center");
                     double lon = center.get(0).asDouble();
                     double lat = center.get(1).asDouble();
                     
                     System.out.println("✅ Mapbox salvou o dia encontrando a rua: Lat " + lat + " | Lon " + lon);
                     return new double[]{lat, lon};
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Erro ao conectar com o Mapbox: " + e.getMessage());
        }
        
        return null; // Retorna nulo apenas se a internet cair ou o endereço não existir no planeta!
    }
}