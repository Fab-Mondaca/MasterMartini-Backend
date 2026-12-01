package cl.martini.contenidos.service;

import cl.martini.contenidos.dto.ContenidoRequest;
import cl.martini.contenidos.dto.ContenidoResponse;
import cl.martini.contenidos.dto.ModuloDto;
import cl.martini.contenidos.exception.ApiException;
import cl.martini.contenidos.model.*;
import cl.martini.contenidos.repository.ContenidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ContenidoServiceTest {

    @Mock ContenidoRepository repo;
    ContenidoService service;

    private Contenido c(long id, TipoContenido tipo, String titulo, String categoria, int dur, boolean dest) {
        Contenido c = new Contenido();
        c.setId(id);
        c.setTipo(tipo);
        c.setTitulo(titulo);
        c.setCategoria(categoria);
        c.setNivel(Nivel.BASICO);
        c.setDuracionMin(dur);
        c.setDescripcion("Descripcion de " + titulo);
        c.setDestacado(dest);
        return c;
    }

    @BeforeEach
    void preparar() {
        service = new ContenidoService(repo);
        lenient().when(repo.findAll()).thenReturn(List.of(
                c(1, TipoContenido.RECETA, "Torta tres leches", "Pastelería", 75, false),
                c(2, TipoContenido.CURSO, "Curso de chocolatería básica", "Chocolatería", 180, true),
                c(3, TipoContenido.VIDEO, "Atemperado", "Chocolatería", 12, false)));
    }

    @Test
    void filtraPorTipo() {
        List<ContenidoResponse> r = service.listar("CURSO", null, null, null, null);
        assertEquals(1, r.size());
        assertEquals(2L, r.get(0).id());
    }

    @Test
    void buscaTextoSinTildesNiMayusculas() {
        List<ContenidoResponse> r = service.listar(null, null, null, "PASTELERIA", null);
        assertEquals(1, r.size());
        assertEquals("Torta tres leches", r.get(0).titulo());
    }

    @Test
    void filtraPorCategoriaSinTildes() {
        assertEquals(2, service.listar(null, "chocolateria", null, null, null).size());
    }

    @Test
    void porDefectoLosDestacadosVanPrimero() {
        assertEquals(2L, service.listar(null, null, null, null, null).get(0).id());
    }

    @Test
    void ordenMasCortosPoneElDeMenorDuracion() {
        assertEquals(3L, service.listar(null, null, null, null, "masCortos").get(0).id());
    }

    @Test
    void tipoInvalidoLanza400() {
        ApiException e = assertThrows(ApiException.class, () -> service.listar("OTRO", null, null, null, null));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void cursoSinModulosLanza400() {
        var req = new ContenidoRequest(TipoContenido.CURSO, "Curso", "Masas", Nivel.BASICO, 60,
                "desc", List.of(), List.of(), List.of(), null, false, false);
        ApiException e = assertThrows(ApiException.class, () -> service.validar(req));
        assertTrue(e.getCampos().containsKey("modulos"));
    }

    @Test
    void cursoConDuracionQueNoEsLaSumaLanza400() {
        var req = new ContenidoRequest(TipoContenido.CURSO, "Curso", "Masas", Nivel.BASICO, 99, "desc",
                List.of(), List.of(), List.of(new ModuloDto("M1", 30, "https://youtu.be/x")), null, false, false);
        ApiException e = assertThrows(ApiException.class, () -> service.validar(req));
        assertTrue(e.getCampos().containsKey("duracionMin"));
    }

    @Test
    void recetaSinVideoLanza400() {
        var req = new ContenidoRequest(TipoContenido.RECETA, "Receta", "Masas", Nivel.BASICO, 30, "desc",
                List.of("a"), List.of("b"), List.of(), "", false, false);
        ApiException e = assertThrows(ApiException.class, () -> service.validar(req));
        assertTrue(e.getCampos().containsKey("videoUrl"));
    }

    @Test
    void categoriaInvalidaLanza400() {
        var req = new ContenidoRequest(TipoContenido.VIDEO, "Video", "Sushi", Nivel.BASICO, 10, "desc",
                List.of(), List.of(), List.of(), "https://youtu.be/x", false, false);
        ApiException e = assertThrows(ApiException.class, () -> service.validar(req));
        assertTrue(e.getCampos().containsKey("categoria"));
    }
}
