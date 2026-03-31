package br.com.motoentrega.controller;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator; 
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.PathVariable;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature; 

import br.com.motoentrega.model.Comanda;
import br.com.motoentrega.repository.ComandaRepository;
import br.com.motoentrega.service.LeitorComandaService;
import br.com.motoentrega.service.TabelaPrecoService;
import br.com.motoentrega.service.GeolocalizacaoService; 

@RestController
@RequestMapping("/api/comandas")
@CrossOrigin(origins = "*") 
public class ComandaController {

    @Autowired
    private ComandaRepository comandaRepository;

    @Autowired
    private LeitorComandaService leitorService;

    @Autowired
    private TabelaPrecoService tabelaPrecoService;

    @Autowired
    private GeolocalizacaoService geolocalizacaoService;

    private static final double LATITUDE_BASE = -1.4300;  
    private static final double LONGITUDE_BASE = -48.4700; 

    @PostMapping
    public Comanda salvarComanda(@RequestBody Comanda comanda) {
        return comandaRepository.save(comanda);
    }

    @GetMapping
    public List<Comanda> listarComandas() {
        return comandaRepository.findAll();
    }

    @PostMapping(value = "/ler-fotos", consumes = "multipart/form-data") 
    public ResponseEntity<?> receberVariasFotos(@RequestParam("fotos") List<MultipartFile> fotos) {
        if (fotos == null || fotos.isEmpty()) {
            return ResponseEntity.badRequest().body("Nenhuma fotografia foi enviada!");
        }

        List<Comanda> comandasProntasParaEntrega = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);

        try {
            for (MultipartFile foto : fotos) {
                if (foto.isEmpty()) continue;

                String jsonDaIA = leitorService.extrairTextoDaImagem(foto);
                
                if (jsonDaIA == null || jsonDaIA.startsWith("Erro")) {
                    System.out.println("Ignorando foto devido a erro na IA: " + jsonDaIA);
                    continue; 
                }

                if(jsonDaIA != null) {
                    jsonDaIA = jsonDaIA.replace("```json", "").replace("```", "").trim();
                }

                Comanda[] comandasExtraidas = mapper.readValue(jsonDaIA, Comanda[].class);

                for (Comanda novaComanda : comandasExtraidas) {
                    if (novaComanda.getNomeCliente() == null || novaComanda.getLogradouro() == null) continue; 

                    boolean pedidoJaExiste = false;
                    for (Comanda comandaNaLista : comandasProntasParaEntrega) {
                        if (comandaNaLista.getControle() != null && comandaNaLista.getControle().equals(novaComanda.getControle())) {
                            pedidoJaExiste = true; break; 
                        }
                    }

                    if (!pedidoJaExiste) {
                        Double taxa = tabelaPrecoService.calcularTaxa(novaComanda.getBairro());
                        novaComanda.setTaxaEntrega(taxa);

                        double[] coordenadas = geolocalizacaoService.buscarCoordenadas(
                            novaComanda.getLogradouro(), novaComanda.getNumero(), novaComanda.getBairro(), novaComanda.getCidade()
                        );

                        if (coordenadas != null) {
                            double latCliente = coordenadas[0];
                            double lonCliente = coordenadas[1];
                            novaComanda.setLatitude(latCliente);
                            novaComanda.setLongitude(lonCliente);
                            
                            double distancia = calcularDistancia(LATITUDE_BASE, LONGITUDE_BASE, latCliente, lonCliente);
                            distancia = Math.round(distancia * 100.0) / 100.0;
                            novaComanda.setDistanciaEmKm(distancia);
                        } else {
                            novaComanda.setDistanciaEmKm(999.0);
                        }

                        if (novaComanda.getHoraPrevistaEntrega() != null) {
                            LocalTime agora = LocalTime.now();
                            long minutosAteLimite = ChronoUnit.MINUTES.between(agora, novaComanda.getHoraPrevistaEntrega());
                            novaComanda.setUrgente(minutosAteLimite <= 15);
                        }

                        Comanda comandaSalva = comandaRepository.save(novaComanda);
                        comandasProntasParaEntrega.add(comandaSalva); 
                    }
                }
            }
            
            comandasProntasParaEntrega.sort(
                Comparator.comparing(Comanda::isUrgente).reversed() 
                .thenComparing(comanda -> comanda.getDistanciaEmKm() != null ? comanda.getDistanciaEmKm() : 999.0) 
            );

            return ResponseEntity.ok(comandasProntasParaEntrega);
            
        } catch (Exception e) {
            e.printStackTrace(); 
            return ResponseEntity.internalServerError().body("Erro ao processar o lote: " + e.getMessage());
        }
    }

    // ========================================================================
    // A NOVA ROTA DO BOTÃO DE EDITAR (LÁPIS)
    // ========================================================================
    @PutMapping("/{id}/endereco")
    public ResponseEntity<?> atualizarEndereco(@PathVariable("id") Long id, @RequestBody Comanda dadosAtualizados) {
        return comandaRepository.findById(id).map(comandaExistente -> {
            // Atualiza os dados
            comandaExistente.setLogradouro(dadosAtualizados.getLogradouro());
            comandaExistente.setNumero(dadosAtualizados.getNumero());
            comandaExistente.setBairro(dadosAtualizados.getBairro());

            // Tenta buscar o GPS de novo com o endereço arrumado!
            double[] coordenadas = geolocalizacaoService.buscarCoordenadas(
                comandaExistente.getLogradouro(), comandaExistente.getNumero(), 
                comandaExistente.getBairro(), comandaExistente.getCidade()
            );

            if (coordenadas != null) {
                double latCliente = coordenadas[0];
                double lonCliente = coordenadas[1];
                comandaExistente.setLatitude(latCliente);
                comandaExistente.setLongitude(lonCliente);
                
                double distancia = calcularDistancia(LATITUDE_BASE, LONGITUDE_BASE, latCliente, lonCliente);
                distancia = Math.round(distancia * 100.0) / 100.0;
                comandaExistente.setDistanciaEmKm(distancia);
            } else {
                comandaExistente.setDistanciaEmKm(999.0);
                comandaExistente.setLatitude(null);
                comandaExistente.setLongitude(null);
            }

            Comanda comandaSalva = comandaRepository.save(comandaExistente);
            return ResponseEntity.ok(comandaSalva);
        }).orElse(ResponseEntity.notFound().build());
    }

    private double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        final int RAIO_TERRA = 6371; 
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return RAIO_TERRA * c; 
    }

    @GetMapping("/pendentes")
    public ResponseEntity<List<Comanda>> listarPendentes() {
        return ResponseEntity.ok(comandaRepository.findByRepasseMotoboyFalse());
    }

    @GetMapping("/historico")
    public ResponseEntity<List<Comanda>> listarHistorico() {
        return ResponseEntity.ok(comandaRepository.findByRepasseMotoboyTrue());
    }

    @PostMapping("/{id}/pagar-motoboy")
    public ResponseEntity<?> registrarPagamentoMotoboy(@PathVariable("id") Long id) {
        return comandaRepository.findById(id).map(comanda -> {
            comanda.setRepasseMotoboy(true); 
            comandaRepository.save(comanda);
            return ResponseEntity.ok().body("{\"mensagem\": \"Acerto registrado com sucesso!\"}");
        }).orElse(ResponseEntity.notFound().build());
    }
}