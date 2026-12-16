package com.constructora.modulos.reportes.infraestructura;

import com.constructora.modulos.reportes.aplicacion.ExplicarIndicadores;
import com.constructora.modulos.reportes.dominio.CentroReportes.Indicador;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
final class ExplicarIndicadoresCloudflare implements ExplicarIndicadores {
    private final RestClient cliente;
    private final String cuenta;
    private final String token;

    ExplicarIndicadoresCloudflare(@Value("${CLOUDFLARE_ACCOUNT_ID:}") String cuenta,
                                  @Value("${CLOUDFLARE_AI_TOKEN:}") String token) {
        this.cuenta = cuenta.strip();
        this.token = token.strip();
        var fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(3));
        fabrica.setReadTimeout(Duration.ofSeconds(12));
        cliente = RestClient.builder().baseUrl("https://api.cloudflare.com/client/v4")
                .requestFactory(fabrica).build();
    }

    @Override
    public Optional<String> explicar(List<Indicador> indicadores) {
        if (cuenta.isBlank() || token.isBlank()) return Optional.empty();

        String cifras = indicadores.stream()
                .map(indicador -> indicador.titulo() + ": " + indicador.valor())
                .collect(Collectors.joining("\n"));
        try {
            JsonNode respuesta = cliente.post()
                    .uri("/accounts/{cuenta}/ai/run/@cf/meta/llama-3.1-8b-instruct", cuenta)
                    .headers(cabeceras -> cabeceras.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("max_tokens", 180, "messages", List.of(
                            Map.of("role", "system", "content", """
                                    Explica los indicadores de avance de obra en español y en dos o tres frases.
                                    Usa únicamente las cifras recibidas. Si faltan datos para comparar avance con un plan,
                                    indícalo. Evita inventar fechas, causas, metas o recomendaciones específicas.
                                    Devuelve solo texto plano.
                                    """),
                            Map.of("role", "user", "content", cifras))))
                    .retrieve().body(JsonNode.class);
            if (respuesta == null || !respuesta.path("success").asBoolean()) return Optional.empty();
            return Optional.of(respuesta.path("result").path("response").asText("").strip())
                    .filter(texto -> !texto.isEmpty());
        } catch (RestClientException error) {
            return Optional.empty();
        }
    }
}
