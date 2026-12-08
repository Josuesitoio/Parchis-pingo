package mx.edu.itson.parchis_pingo.negocio;

import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;

/** CU2 Registrarse como Jugador (registro, inicio de sesión y recuperación). */
public interface IAuthModel {

    boolean validarCredenciales(String email, String password);

    boolean enviarCodigoRecuperacion(String email);

    boolean restablecerContrasena(String email, String codigo, String nuevaPassword);

    boolean verificarDisponibilidad(String email);

    boolean crearPerfil(Usuario usuario);

    /** Extra: obtiene el usuario que inició sesión. */
    Usuario obtenerUsuario(String email);

    /** Simulación: el código que se "envió por correo", para mostrarlo en pantalla. */
    String getUltimoCodigoEnviado();
}
