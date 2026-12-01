package cl.martini.usuarios.config;

import cl.martini.usuarios.model.Rol;
import cl.martini.usuarios.model.Usuario;
import cl.martini.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea admin@mastermartini.local al arrancar, solo si existe la variable ADMIN_PASSWORD. */
@Component
public class AdminSeed implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeed.class);
    private static final String CORREO = "admin@mastermartini.local";

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final String clave;

    public AdminSeed(UsuarioRepository repo, PasswordEncoder encoder,
                     @Value("${ADMIN_PASSWORD:}") String clave) {
        this.repo = repo;
        this.encoder = encoder;
        this.clave = clave;
    }

    @Override
    public void run(String... args) {
        if (clave.isBlank()) {
            log.warn("ADMIN_PASSWORD no definida: no se crea el administrador");
            return;
        }
        if (repo.existsByCorreo(CORREO)) return;
        Usuario a = new Usuario();
        a.setNombre("Administrador");
        a.setCorreo(CORREO);
        a.setTelefono("+56900000000");
        a.setRutEmpresa("76.000.000-0");
        a.setTipoNegocio("Otro");
        a.setPasswordHash(encoder.encode(clave));
        a.setRol(Rol.ADMIN);
        repo.save(a);
        log.info("Administrador creado: {}", CORREO);
    }
}
