package cl.martini.usuarios.service;

import cl.martini.usuarios.dto.LoginRequest;
import cl.martini.usuarios.dto.RegistroRequest;
import cl.martini.usuarios.exception.ApiException;
import cl.martini.usuarios.model.Rol;
import cl.martini.usuarios.model.Usuario;
import cl.martini.usuarios.repository.UsuarioRepository;
import cl.martini.usuarios.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock UsuarioRepository repo;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    UsuarioService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(repo, encoder, jwt);
    }

    private RegistroRequest registro(String rut) {
        return new RegistroRequest("Ana Perez", "Ana@Correo.cl", "+56912345678", rut, "Panaderia", "abc123");
    }

    @Test
    void registroConCorreoRepetidoLanzaConflicto() {
        when(repo.existsByCorreo("ana@correo.cl")).thenReturn(true);
        ApiException e = assertThrows(ApiException.class, () -> service.registrar(registro("12.345.678-5")));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(repo, never()).save(any());
    }

    @Test
    void registroConRutInvalidoLanza400() {
        ApiException e = assertThrows(ApiException.class, () -> service.registrar(registro("12.345.678-9")));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertTrue(e.getCampos().containsKey("rutEmpresa"));
    }

    @Test
    void registroValidoGuardaHashYDevuelveToken() {
        when(repo.existsByCorreo("ana@correo.cl")).thenReturn(false);
        when(encoder.encode("abc123")).thenReturn("HASH");
        when(repo.save(any(Usuario.class))).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwt.crear(1L, "ana@correo.cl", "CLIENTE", "Panaderia")).thenReturn("TOKEN");

        var r = service.registrar(registro("12.345.678-5"));

        assertEquals("TOKEN", r.token());
        assertEquals(Rol.CLIENTE, r.usuario().rol());
        assertEquals("ana@correo.cl", r.usuario().correo());
    }

    @Test
    void loginConClaveIncorrectaLanza401() {
        Usuario u = new Usuario();
        u.setPasswordHash("HASH");
        when(repo.findByCorreo("ana@correo.cl")).thenReturn(Optional.of(u));
        when(encoder.matches("mala1", "HASH")).thenReturn(false);
        ApiException e = assertThrows(ApiException.class,
                () -> service.login(new LoginRequest("ana@correo.cl", "mala1")));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatus());
    }

    @Test
    void loginConCorreoInexistenteLanza401() {
        when(repo.findByCorreo("x@x.cl")).thenReturn(Optional.empty());
        assertThrows(ApiException.class, () -> service.login(new LoginRequest("x@x.cl", "abc123")));
    }
}
