package cl.martini.contenidos.config;

import cl.martini.contenidos.model.*;
import cl.martini.contenidos.repository.ContenidoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Carga los 14 contenidos de ContenidoRepository.kt de la app, en el MISMO orden:
 * con la tabla vacia los ids quedan 1..14 (los guardados de la app siguen apuntando bien).
 */
@Component
public class ContenidoSeed implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContenidoSeed.class);
    private static final String VIDEO_EJEMPLO = "https://youtu.be/594j3Mk4gRQ";

    private final ContenidoRepository repo;

    public ContenidoSeed(ContenidoRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        List<Contenido> lista = new ArrayList<>();
        add(lista, TipoContenido.RECETA, "Croissant de mantequilla", "Bollería", Nivel.INTERMEDIO, 90,
            "Laminado clásico con mantequilla de alto punto de fusión.",
            List.of("500 g de harina de fuerza", "60 g de azúcar", "10 g de sal", "10 g de levadura fresca", "300 ml de leche fría", "250 g de mantequilla para laminar"), List.of("Preparar la masa base y reposar en frío.", "Incorporar la mantequilla y dar 3 pliegues simples.", "Cortar, enrollar y fermentar.", "Hornear a 190 °C hasta dorar."), List.of(), true, false);
        add(lista, TipoContenido.RECETA, "Bombones de chocolate semiamargo", "Chocolatería", Nivel.AVANZADO, 60,
            "Atemperado y relleno de ganache suave.",
            List.of("400 g de chocolate semiamargo", "150 ml de crema", "30 g de mantequilla", "1 cdta. de vainilla"), List.of("Atemperar el chocolate.", "Moldear las cáscaras.", "Rellenar con ganache.", "Sellar y desmoldar."), List.of(), false, false);
        add(lista, TipoContenido.RECETA, "Torta tres leches", "Pastelería", Nivel.BASICO, 75,
            "Bizcocho húmedo ideal para vitrina.",
            List.of("6 huevos", "200 g de azúcar", "200 g de harina", "1 taza de leche condensada", "1 taza de leche evaporada", "1 taza de crema para batir"), List.of("Hornear el bizcocho.", "Perforar y bañar con la mezcla de tres leches.", "Cubrir con crema y refrigerar."), List.of(), true, false);
        add(lista, TipoContenido.RECETA, "Helado cremoso de vainilla", "Heladería", Nivel.INTERMEDIO, 45,
            "Base de crema con textura estable.",
            List.of("500 ml de leche", "300 ml de crema", "120 g de azúcar", "5 yemas", "1 vaina de vainilla"), List.of("Cocer la base a 82 °C.", "Enfriar rápido.", "Madurar 4 horas.", "Mantecar."), List.of(), false, false);
        add(lista, TipoContenido.RECETA, "Masa de hoja rápida", "Masas", Nivel.BASICO, 50,
            "Hojaldre simple para tartas y pasteles.",
            List.of("300 g de harina", "250 g de mantequilla fría", "1 cdta. de sal", "100 ml de agua helada"), List.of("Mezclar harina y mantequilla fría.", "Dar pliegues dobles.", "Reposar y estirar."), List.of(), false, false);
        add(lista, TipoContenido.RECETA, "Empanadas de queso al horno", "Empanadas", Nivel.BASICO, 55,
            "Masa crujiente con relleno cremoso.",
            List.of("500 g de harina", "150 g de mantequilla", "300 g de queso mantecoso", "1 huevo", "Sal"), List.of("Preparar la masa.", "Rellenar con queso.", "Pintar con huevo.", "Hornear a 200 °C."), List.of(), false, false);
        add(lista, TipoContenido.RECETA, "Galletas de mantequilla", "Galletería", Nivel.BASICO, 40,
            "Galleta clásica, crujiente por fuera y suave por dentro.",
            List.of("250 g de mantequilla", "150 g de azúcar flor", "1 huevo", "400 g de harina", "1 pizca de sal"), List.of("Cremar la mantequilla con el azúcar.", "Agregar el huevo y la harina.", "Reposar la masa 30 minutos en frío.", "Cortar y hornear a 175 °C."), List.of(), false, true);
        add(lista, TipoContenido.RECETA, "Brownie de cacao", "Chocolatería", Nivel.BASICO, 50,
            "Textura densa y húmeda con cacao intenso.",
            List.of("200 g de chocolate", "150 g de mantequilla", "3 huevos", "180 g de azúcar", "100 g de harina"), List.of("Derretir chocolate y mantequilla.", "Mezclar con huevos y azúcar.", "Agregar la harina.", "Hornear a 180 °C por 25 minutos."), List.of(), false, true);
        add(lista, TipoContenido.VIDEO, "Atemperado de chocolate paso a paso", "Chocolatería", Nivel.INTERMEDIO, 12,
            "Curvas de temperatura y señales para saber si el chocolate quedó bien atemperado.",
            List.of(), List.of(), List.of(), true, false);
        add(lista, TipoContenido.VIDEO, "Errores comunes al laminar masa", "Masas", Nivel.INTERMEDIO, 9,
            "Cómo evitar que se escurra la mantequilla y lograr capas parejas.",
            List.of(), List.of(), List.of(), false, false);
        add(lista, TipoContenido.VIDEO, "Montaje de una vitrina de pastelería", "Pastelería", Nivel.BASICO, 15,
            "Ideas de exhibición y rotación de productos para vender más.",
            List.of(), List.of(), List.of(), false, true);
        add(lista, TipoContenido.CURSO, "Curso de chocolatería básica", "Chocolatería", Nivel.BASICO, 180,
            "De la materia prima al bombón terminado, en cuatro módulos prácticos.",
            List.of(), List.of(), List.of(new Modulo("Introducción y materias primas", 25, VIDEO_EJEMPLO), new Modulo("Atemperado del chocolate", 40, VIDEO_EJEMPLO), new Modulo("Moldeado de bombones", 55, VIDEO_EJEMPLO), new Modulo("Rellenos y ganaches", 60, VIDEO_EJEMPLO)), true, false);
        add(lista, TipoContenido.CURSO, "Pastelería de vitrina", "Pastelería", Nivel.INTERMEDIO, 150,
            "Bizcochos, cremas y decoración para una vitrina atractiva.",
            List.of(), List.of(), List.of(new Modulo("Bizcochos base", 35, VIDEO_EJEMPLO), new Modulo("Cremas y rellenos", 40, VIDEO_EJEMPLO), new Modulo("Armado y cobertura", 45, VIDEO_EJEMPLO), new Modulo("Decoración y presentación", 30, VIDEO_EJEMPLO)), false, false);
        add(lista, TipoContenido.CURSO, "Bollería y masas de hoja", "Bollería", Nivel.AVANZADO, 140,
            "Fermentación, laminado y formado de croissant.",
            List.of(), List.of(), List.of(new Modulo("Fermentación y masa base", 30, VIDEO_EJEMPLO), new Modulo("Laminado", 50, VIDEO_EJEMPLO), new Modulo("Croissant y pain au chocolat", 60, VIDEO_EJEMPLO)), false, true);
        lista.forEach(repo::save); // uno por uno y en orden para asegurar ids 1..14
        log.info("Se cargaron {} contenidos de ejemplo", lista.size());
    }

    private void add(List<Contenido> lista, TipoContenido tipo, String titulo, String categoria, Nivel nivel,
                     int duracion, String descripcion, List<String> ingredientes, List<String> pasos,
                     List<Modulo> modulos, boolean destacado, boolean nuevo) {
        Contenido c = new Contenido();
        c.setTipo(tipo);
        c.setTitulo(titulo);
        c.setCategoria(categoria);
        c.setNivel(nivel);
        c.setDuracionMin(duracion);
        c.setDescripcion(descripcion);
        c.setVideoUrl(VIDEO_EJEMPLO);
        c.setDestacado(destacado);
        c.setNuevo(nuevo);
        c.getIngredientes().addAll(ingredientes);
        c.getPasos().addAll(pasos);
        c.getModulos().addAll(modulos);
        lista.add(c);
    }
}
