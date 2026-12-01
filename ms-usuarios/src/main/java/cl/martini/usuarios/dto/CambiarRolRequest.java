package cl.martini.usuarios.dto;

import cl.martini.usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;

public record CambiarRolRequest(@NotNull(message = "El rol es obligatorio") Rol rol) {}
