package cl.martini.usuarios.dto;

public record AuthResponse(String token, UsuarioResponse usuario) {}
