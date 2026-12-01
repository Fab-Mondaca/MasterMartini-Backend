package cl.martini.contenidos.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Publico. Sirve para saber si el servicio esta vivo (y para el "semaforo" de la app). */
@RestController
@RequestMapping("/api/v1")
public class EstadoController {
    @GetMapping("/estado")
    public Map<String, String> estado() {
        return Map.of("estado", "ok", "servicio", "ms-contenidos");
    }
}
