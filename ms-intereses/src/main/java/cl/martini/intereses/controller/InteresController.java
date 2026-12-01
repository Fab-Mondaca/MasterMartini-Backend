package cl.martini.intereses.controller;

import cl.martini.intereses.dto.InteresesRequest;
import cl.martini.intereses.dto.InteresesResponse;
import cl.martini.intereses.dto.SegmentosResponse;
import cl.martini.intereses.service.InteresService;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/intereses")
public class InteresController {

    private final InteresService service;

    public InteresController(InteresService service) {
        this.service = service;
    }

    @GetMapping("/mios")
    public InteresesResponse mios(Authentication auth) {
        return service.obtener(Long.valueOf(auth.getName()));
    }

    @PutMapping("/mios")
    public InteresesResponse guardar(Authentication auth, @Valid @RequestBody InteresesRequest req) {
        String tipoNegocio = null;
        if (auth.getDetails() instanceof Claims claims) {
            tipoNegocio = claims.get("tipoNegocio", String.class);
        }
        return service.guardar(Long.valueOf(auth.getName()), tipoNegocio, req);
    }

    @GetMapping("/segmentos")
    @PreAuthorize("hasRole('ADMIN')")
    public SegmentosResponse segmentos() {
        return service.segmentos();
    }
}
