package cl.martini.usuarios.dto;

import cl.martini.usuarios.model.Rol;
import cl.martini.usuarios.model.Usuario;

/** Nunca incluye password_hash. */
public record UsuarioResponse(Long id, String nombre, String correo, String telefono,
                              String rutEmpresa, String tipoNegocio, Rol rol) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getTelefono(),
                u.getRutEmpresa(), u.getTipoNegocio(), u.getRol());
    }
}
