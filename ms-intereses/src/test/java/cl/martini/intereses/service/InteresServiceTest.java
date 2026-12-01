package cl.martini.intereses.service;

import cl.martini.intereses.dto.InteresesRequest;
import cl.martini.intereses.exception.ApiException;
import cl.martini.intereses.model.Interes;
import cl.martini.intereses.model.TamanoNegocio;
import cl.martini.intereses.model.TipoContenido;
import cl.martini.intereses.repository.InteresRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InteresServiceTest {

    @Mock InteresRepository repo;
    InteresService service;

    @BeforeEach
    void preparar() {
        service = new InteresService(repo);
    }

    private Interes interes(long usuario, String negocio, TamanoNegocio tam, boolean acepta, String... cats) {
        Interes i = new Interes();
        i.setUsuarioId(usuario);
        i.setTipoNegocio(negocio);
        i.setTamanoNegocio(tam);
        i.setAceptaInvitaciones(acepta);
        i.setCategorias(new LinkedHashSet<>(List.of(cats)));
        return i;
    }

    @Test
    void categoriaInvalidaLanza400() {
        var req = new InteresesRequest(TamanoNegocio.PEQUENO, List.of("Sushi"), List.of(), true);
        ApiException e = assertThrows(ApiException.class, () -> service.guardar(1L, "Panaderia", req));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void sinEncuestaLanza404() {
        when(repo.findByUsuarioId(1L)).thenReturn(Optional.empty());
        ApiException e = assertThrows(ApiException.class, () -> service.obtener(1L));
        assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    }

    @Test
    void segundaVezActualizaElMismoRegistro() {
        Interes existente = interes(1L, "Panaderia", TamanoNegocio.MICRO, false, "Masas");
        existente.setId(10L);
        when(repo.findByUsuarioId(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Interes.class))).thenAnswer(i -> i.getArgument(0));

        var req = new InteresesRequest(TamanoNegocio.GRANDE, List.of("Chocolatería"),
                List.of(TipoContenido.CURSO), true);
        var r = service.guardar(1L, "Panaderia", req);

        ArgumentCaptor<Interes> captor = ArgumentCaptor.forClass(Interes.class);
        verify(repo).save(captor.capture());
        assertEquals(10L, captor.getValue().getId());
        assertEquals(TamanoNegocio.GRANDE, r.tamanoNegocio());
        assertEquals(List.of("Chocolatería"), r.categorias());
        assertTrue(r.aceptaInvitaciones());
    }

    @Test
    void segmentosCuentaPorCategoriaTamanoEInvitaciones() {
        when(repo.findAll()).thenReturn(List.of(
                interes(1L, "Panaderia", TamanoNegocio.MICRO, true, "Masas", "Bollería"),
                interes(2L, "Panaderia", TamanoNegocio.MICRO, false, "Masas"),
                interes(3L, "Casino", TamanoNegocio.GRANDE, true, "Pastelería")));

        var s = service.segmentos();

        assertEquals(3, s.total());
        assertEquals(2L, s.porCategoria().get("Masas"));
        assertEquals(2L, s.porTipoNegocio().get("Panaderia"));
        assertEquals(2L, s.porTamano().get("MICRO"));
        assertEquals(2, s.aceptanInvitaciones());
    }
}
