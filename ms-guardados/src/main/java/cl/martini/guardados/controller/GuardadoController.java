package cl.martini.guardados.controller;

import cl.martini.guardados.dto.GuardadoResponse;
import cl.martini.guardados.dto.GuardarRequest;
import cl.martini.guardados.dto.NotaRequest;
import cl.martini.guardados.service.GuardadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/guardados")
public class GuardadoController {

    private final GuardadoService service;

    public GuardadoController(GuardadoService service) {
        this.service = service;
    }

    private Long usuario(Authentication auth) {
        return Long.valueOf(auth.getName());
    }

    @GetMapping
    public List<GuardadoResponse> mios(Authentication auth) {
        return service.listar(usuario(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuardadoResponse guardar(Authentication auth, @Valid @RequestBody GuardarRequest req) {
        return service.guardar(usuario(auth), req.contenidoId());
    }

    @PutMapping("/{id}/nota")
    public GuardadoResponse nota(Authentication auth, @PathVariable Long id, @Valid @RequestBody NotaRequest req) {
        return service.cambiarNota(usuario(auth), id, req.nota());
    }

    @DeleteMapping("/mios")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarTodos(Authentication auth) {
        service.quitarTodos(usuario(auth));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(Authentication auth, @PathVariable Long id) {
        service.quitar(usuario(auth), id);
    }
}
