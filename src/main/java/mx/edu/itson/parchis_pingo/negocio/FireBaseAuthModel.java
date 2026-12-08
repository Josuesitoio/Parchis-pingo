package mx.edu.itson.parchis_pingo.negocio;

import java.util.Random;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.datos.Connection;

/**
 * CU2: autenticación. Por ahora usa la conexión simulada; después se
 * reemplaza por Firebase Authentication / Firestore.
 */
public class FireBaseAuthModel implements IAuthModel {

    private final Connection firebaseConnection;
    private String ultimoCodigoEnviado;

    public FireBaseAuthModel(Connection firebaseConnection) {
        this.firebaseConnection = firebaseConnection;
    }

    @Override
    public boolean validarCredenciales(String email, String password) {
        Usuario u = firebaseConnection.buscarUsuario(email);
        return u != null && u.getPassword().equals(password);
    }

    @Override
    public boolean enviarCodigoRecuperacion(String email) {
        if (firebaseConnection.buscarUsuario(email) == null) {
            return false;
        }
        ultimoCodigoEnviado = String.format("%06d", new Random().nextInt(1_000_000));
        firebaseConnection.guardarCodigoRecuperacion(email, ultimoCodigoEnviado);
        return true;
    }

    @Override
    public boolean restablecerContrasena(String email, String codigo, String nuevaPassword) {
        Usuario u = firebaseConnection.buscarUsuario(email);
        String esperado = firebaseConnection.obtenerCodigoRecuperacion(email);
        if (u == null || esperado == null || !esperado.equals(codigo)) {
            return false;
        }
        u.setPassword(nuevaPassword);
        return true;
    }

    @Override
    public boolean verificarDisponibilidad(String email) { return firebaseConnection.buscarUsuario(email) == null; }

    @Override
    public boolean crearPerfil(Usuario usuario) {
        if (!verificarDisponibilidad(usuario.getEmail())) {
            return false;
        }
        usuario.setIdUsuario("U" + (firebaseConnection.totalUsuarios() + 1));
        firebaseConnection.guardarUsuario(usuario);
        return true;
    }

    @Override
    public Usuario obtenerUsuario(String email) { return firebaseConnection.buscarUsuario(email); }

    /** Solo para la simulación: el "correo" con el código se muestra en pantalla. */
    @Override
    public String getUltimoCodigoEnviado() { return ultimoCodigoEnviado; }
}
