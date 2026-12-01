package cl.martini.usuarios.controller;

import cl.martini.usuarios.dto.CambiarRolRequest;
import cl.martini.usuarios.dto.EditarPerfilRequest;
import cl.martini.usuarios.dto.UsuarioResponse;
import cl.martini.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public UsuarioResponse me(Authentication auth) {
        return service.me(Long.valueOf(auth.getName()));
    }

    @PutMapping("/me")
    public UsuarioResponse editar(Authentication auth, @Valid @RequestBody EditarPerfilRequest req) {
        return service.editar(Long.valueOf(auth.getName()), req);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(Authentication auth) {
        service.eliminar(Long.valueOf(auth.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @PutMapping("/{id}/rol")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse cambiarRol(Authentication auth, @PathVariable Long id,
                                      @Valid @RequestBody CambiarRolRequest req) {
        return service.cambiarRol(Long.valueOf(auth.getName()), id, req.rol());
    }
}
