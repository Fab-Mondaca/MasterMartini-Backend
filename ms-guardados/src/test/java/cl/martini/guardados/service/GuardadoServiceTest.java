package cl.martini.guardados.service;

import cl.martini.guardados.client.ContenidosClient;
import cl.martini.guardados.exception.ApiException;
import cl.martini.guardados.model.Guardado;
import cl.martini.guardados.repository.GuardadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuardadoServiceTest {

    @Mock GuardadoRepository repo;
    @Mock ContenidosClient contenidos;
    GuardadoService service;

    @BeforeEach
    void preparar() {
        service = new GuardadoService(repo, contenidos);
    }

    @Test
    void contenidoInexistenteLanza404() {
        when(contenidos.existe(999L)).thenReturn(false);
        ApiException e = assertThrows(ApiException.class, () -> service.guardar(1L, 999L));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
        verify(repo, never()).save(any());
    }

    @Test
    void guardarDuplicadoLanza409() {
        when(contenidos.existe(3L)).thenReturn(true);
        when(repo.existsByUsuarioIdAndContenidoId(1L, 3L)).thenReturn(true);
        ApiException e = assertThrows(ApiException.class, () -> service.guardar(1L, 3L));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
    }

    @Test
    void guardarOkUsaElUsuarioDelToken() {
        when(contenidos.existe(3L)).thenReturn(true);
        when(repo.existsByUsuarioIdAndContenidoId(1L, 3L)).thenReturn(false);
        when(repo.save(any(Guardado.class))).thenAnswer(i -> {
            Guardado g = i.getArgument(0);
            g.setId(7L);
            return g;
        });
        var r = service.guardar(1L, 3L);
        assertEquals(7L, r.id());
        assertEquals(3L, r.contenidoId());
    }

    @Test
    void notaDeOtroUsuarioLanza404() {
        when(repo.findByIdAndUsuarioId(5L, 1L)).thenReturn(Optional.empty());
        ApiException e = assertThrows(ApiException.class, () -> service.cambiarNota(1L, 5L, "hola"));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void notaMuyLargaLanza400() {
        ApiException e = assertThrows(ApiException.class, () -> service.cambiarNota(1L, 5L, "x".repeat(121)));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
        assertTrue(e.getCampos().containsKey("nota"));
    }

    @Test
    void catalogoCaidoDevuelve503() {
        when(contenidos.existe(3L)).thenThrow(new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "caido"));
        ApiException e = assertThrows(ApiException.class, () -> service.guardar(1L, 3L));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatus());
    }
}
