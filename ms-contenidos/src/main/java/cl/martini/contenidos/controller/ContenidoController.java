package cl.martini.contenidos.controller;

import cl.martini.contenidos.dto.*;
import cl.martini.contenidos.service.ContenidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contenidos")
public class ContenidoController {

    private final ContenidoService service;

    public ContenidoController(ContenidoService service) {
        this.service = service;
    }

    // ----- publicos -----

    @GetMapping
    public List<ContenidoResponse> listar(@RequestParam(required = false) String tipo,
                                          @RequestParam(required = false) String categoria,
                                          @RequestParam(required = false) String nivel,
                                          @RequestParam(required = false) String texto,
                                          @RequestParam(required = false) String orden) {
        return service.listar(tipo, categoria, nivel, texto, orden);
    }

    @GetMapping("/destacados")
    public List<ContenidoResponse> destacados() {
        return service.destacados();
    }

    @GetMapping("/novedades")
    public List<ContenidoResponse> novedades() {
        return service.novedades();
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return service.categorias();
    }

    @GetMapping("/{id}")
    public ContenidoResponse detalle(@PathVariable Long id) {
        return service.obtener(id);
    }

    /** Lo usa ms-guardados para validar que el contenido existe. */
    @GetMapping("/{id}/exists")
    public boolean existe(@PathVariable Long id) {
        return service.existe(id);
    }

    @PostMapping("/{id}/visitas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void visita(@PathVariable Long id) {
        service.sumarVisita(id);
    }

    // ----- solo ADMIN -----

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ContenidoResponse crear(@Valid @RequestBody ContenidoRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ContenidoResponse editar(@PathVariable Long id, @Valid @RequestBody ContenidoRequest req) {
        return service.editar(id, req);
    }

    @PutMapping("/{id}/destacado")
    @PreAuthorize("hasRole('ADMIN')")
    public ContenidoResponse destacado(@PathVariable Long id, @Valid @RequestBody DestacadoRequest req) {
        return service.marcarDestacado(id, req.destacado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
