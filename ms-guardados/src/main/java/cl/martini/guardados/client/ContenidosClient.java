package cl.martini.guardados.client;

import cl.martini.guardados.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Comunicacion entre microservicios: pregunta a ms-contenidos si un contenido existe. */
@Component
public class ContenidosClient {

    private final RestClient rest;

    public ContenidosClient(@Value("${app.contenidos.url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.rest = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public boolean existe(Long contenidoId) {
        try {
            Boolean r = rest.get().uri("/api/v1/contenidos/{id}/exists", contenidoId)
                    .retrieve().body(Boolean.class);
            return Boolean.TRUE.equals(r);
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El catálogo no está disponible, inténtalo más tarde");
        }
    }
}
