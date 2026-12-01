package cl.martini.usuarios.service;

import cl.martini.usuarios.dto.*;
import cl.martini.usuarios.exception.ApiException;
import cl.martini.usuarios.model.Rol;
import cl.martini.usuarios.model.Usuario;
import cl.martini.usuarios.repository.UsuarioRepository;
import cl.martini.usuarios.security.JwtService;
import cl.martini.usuarios.util.RutValidator;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse registrar(RegistroRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (!RutValidator.esValido(req.rutEmpresa())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Revisa los datos ingresados",
                    Map.of("rutEmpresa", "RUT inválido"));
        }
        if (repo.existsByCorreo(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Este correo ya está registrado",
                    Map.of("correo", "Este correo ya está registrado"));
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setCorreo(correo);
        u.setTelefono(req.telefono().replace(" ", ""));
        u.setRutEmpresa(req.rutEmpresa().trim());
        u.setTipoNegocio(req.tipoNegocio().trim());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRol(Rol.CLIENTE);
        u = repo.save(u);
        return respuestaAuth(u);
    }

    public AuthResponse login(LoginRequest req) {
        Usuario u = repo.findByCorreo(req.correo().trim().toLowerCase()).orElse(null);
        if (u == null || !encoder.matches(req.password(), u.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        return respuestaAuth(u);
    }

    public UsuarioResponse me(Long id) {
        return UsuarioResponse.de(buscar(id));
    }

    public UsuarioResponse editar(Long id, EditarPerfilRequest req) {
        Usuario u = buscar(id);
        u.setNombre(req.nombre().trim());
        u.setTelefono(req.telefono().replace(" ", ""));
        return UsuarioResponse.de(repo.save(u));
    }

    public void eliminar(Long id) {
        Usuario u = buscar(id);
        if (u.getRol() == Rol.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La cuenta de administrador no se puede eliminar");
        }
        repo.delete(u);
    }

    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse cambiarRol(Long quienLlama, Long id, Rol rol) {
        if (quienLlama.equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol");
        }
        Usuario u = buscar(id);
        u.setRol(rol);
        return UsuarioResponse.de(repo.save(u));
    }

    private Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "El usuario no existe"));
    }

    private AuthResponse respuestaAuth(Usuario u) {
        String token = jwt.crear(u.getId(), u.getCorreo(), u.getRol().name(), u.getTipoNegocio());
        return new AuthResponse(token, UsuarioResponse.de(u));
    }
}
