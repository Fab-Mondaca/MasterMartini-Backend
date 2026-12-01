package cl.martini.contenidos.service;

import cl.martini.contenidos.dto.*;
import cl.martini.contenidos.exception.ApiException;
import cl.martini.contenidos.model.*;
import cl.martini.contenidos.repository.ContenidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContenidoService {

    private final ContenidoRepository repo;

    public ContenidoService(ContenidoRepository repo) {
        this.repo = repo;
    }

    // ---------- lectura ----------

    /** Misma logica que FiltroCatalogo.aplicar de la app: busqueda sin tildes y por varias palabras. */
    @Transactional(readOnly = true)
    public List<ContenidoResponse> listar(String tipo, String categoria, String nivel, String texto, String orden) {
        TipoContenido t = parseTipo(tipo);
        Nivel n = parseNivel(nivel);
        String cat = (categoria == null || categoria.isBlank()) ? null : normalizar(categoria);
        List<String> palabras = (texto == null || texto.isBlank())
                ? List.of() : Arrays.asList(normalizar(texto).trim().split("\\s+"));

        List<Contenido> lista = repo.findAll().stream()
                .filter(c -> t == null || c.getTipo() == t)
                .filter(c -> n == null || c.getNivel() == n)
                .filter(c -> cat == null || normalizar(c.getCategoria()).equals(cat))
                .filter(c -> palabras.isEmpty() || coincide(c, palabras))
                .collect(Collectors.toCollection(ArrayList::new));

        Comparator<Contenido> cmp;
        if ("alfabetico".equalsIgnoreCase(orden)) {
            cmp = Comparator.comparing((Contenido c) -> normalizar(c.getTitulo()));
        } else if ("masCortos".equalsIgnoreCase(orden)) {
            cmp = Comparator.comparing(Contenido::getDuracionMin).thenComparing(c -> normalizar(c.getTitulo()));
        } else { // destacados primero (por defecto)
            cmp = Comparator.comparing(Contenido::isDestacado).reversed().thenComparing(Contenido::getId);
        }
        lista.sort(cmp);
        return lista.stream().map(ContenidoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ContenidoResponse> destacados() {
        return repo.findAll().stream().filter(Contenido::isDestacado)
                .sorted(Comparator.comparing(Contenido::getId)).map(ContenidoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ContenidoResponse> novedades() {
        return repo.findAll().stream().filter(Contenido::isNuevo)
                .sorted(Comparator.comparing(Contenido::getId)).map(ContenidoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> categorias() {
        Map<String, Long> cuenta = repo.findAll().stream()
                .collect(Collectors.groupingBy(Contenido::getCategoria, Collectors.counting()));
        return Categorias.LISTA.stream()
                .map(nombre -> new CategoriaResponse(nombre, cuenta.getOrDefault(nombre, 0L))).toList();
    }

    @Transactional(readOnly = true)
    public ContenidoResponse obtener(Long id) {
        return ContenidoResponse.de(buscar(id));
    }

    public boolean existe(Long id) {
        return repo.existsById(id);
    }

    @Transactional
    public void sumarVisita(Long id) {
        if (repo.sumarVisita(id) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "El contenido no existe");
        }
    }

    // ---------- administracion ----------

    @Transactional
    public ContenidoResponse crear(ContenidoRequest req) {
        validar(req);
        Contenido c = new Contenido();
        aplicar(c, req);
        return ContenidoResponse.de(repo.save(c));
    }

    @Transactional
    public ContenidoResponse editar(Long id, ContenidoRequest req) {
        validar(req);
        Contenido c = buscar(id);
        aplicar(c, req);
        return ContenidoResponse.de(repo.save(c));
    }

    @Transactional
    public ContenidoResponse marcarDestacado(Long id, boolean valor) {
        Contenido c = buscar(id);
        c.setDestacado(valor);
        return ContenidoResponse.de(repo.save(c));
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    // ---------- reglas ----------

    void validar(ContenidoRequest r) {
        Map<String, String> campos = new LinkedHashMap<>();
        if (Categorias.LISTA.stream().noneMatch(c -> c.equals(r.categoria()))) {
            campos.put("categoria", "Categoría inválida. Usa: " + String.join(", ", Categorias.LISTA));
        }
        if (r.tipo() == TipoContenido.CURSO) {
            List<ModuloDto> mods = r.modulos();
            if (mods == null || mods.isEmpty()) {
                campos.put("modulos", "Un curso necesita al menos 1 módulo");
            } else {
                int suma = mods.stream().mapToInt(ModuloDto::duracionMin).sum();
                if (suma != r.duracionMin()) {
                    campos.put("duracionMin", "La duración del curso debe ser la suma de sus módulos (" + suma + ")");
                }
            }
        } else if (r.videoUrl() == null || r.videoUrl().isBlank()) {
            campos.put("videoUrl", "El video es obligatorio");
        }
        if (!campos.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Revisa los datos ingresados", campos);
        }
    }

    private void aplicar(Contenido c, ContenidoRequest r) {
        c.setTipo(r.tipo());
        c.setTitulo(r.titulo().trim());
        c.setCategoria(r.categoria());
        c.setNivel(r.nivel());
        c.setDuracionMin(r.duracionMin());
        c.setDescripcion(r.descripcion().trim());
        c.setVideoUrl(r.videoUrl());
        c.setDestacado(Boolean.TRUE.equals(r.destacado()));
        c.setNuevo(Boolean.TRUE.equals(r.nuevo()));
        c.getIngredientes().clear();
        if (r.ingredientes() != null) c.getIngredientes().addAll(r.ingredientes());
        c.getPasos().clear();
        if (r.pasos() != null) c.getPasos().addAll(r.pasos());
        c.getModulos().clear();
        if (r.modulos() != null) r.modulos().forEach(m -> c.getModulos().add(m.aEntidad()));
    }

    private Contenido buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "El contenido no existe"));
    }

    private boolean coincide(Contenido c, List<String> palabras) {
        String blob = normalizar(String.join(" ", c.getTitulo(), c.getDescripcion(), c.getCategoria(),
                c.getTipo().name(), String.join(" ", c.getIngredientes())));
        return palabras.stream().allMatch(blob::contains);
    }

    static String normalizar(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    private TipoContenido parseTipo(String v) {
        if (v == null || v.isBlank()) return null;
        try { return TipoContenido.valueOf(v.trim().toUpperCase()); }
        catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tipo inválido. Usa RECETA, VIDEO o CURSO");
        }
    }

    private Nivel parseNivel(String v) {
        if (v == null || v.isBlank()) return null;
        try { return Nivel.valueOf(normalizar(v).trim().toUpperCase()); }
        catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nivel inválido. Usa BASICO, INTERMEDIO o AVANZADO");
        }
    }
}
