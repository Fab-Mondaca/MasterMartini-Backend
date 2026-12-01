package cl.martini.intereses.dto;

import java.util.Map;

/** Totales para marketing: a quien contactar e invitar a eventos. */
public record SegmentosResponse(long total, Map<String, Long> porCategoria, Map<String, Long> porTipoNegocio,
                                Map<String, Long> porTamano, long aceptanInvitaciones) {}
