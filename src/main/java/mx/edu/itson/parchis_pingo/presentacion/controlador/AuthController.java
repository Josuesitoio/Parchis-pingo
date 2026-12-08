package mx.edu.itson.parchis_pingo.presentacion.controlador;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import mx.edu.itson.parchis_pingo.negocio.IAuthModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.presentacion.vista.LoginView;
import mx.edu.itson.parchis_pingo.presentacion.vista.RecuperarContrasenaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.RegistroView;
import mx.edu.itson.parchis_pingo.presentacion.vista.RestablecerContrasenaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/** CU2 Registrarse como Jugador: registro, inicio de sesión y recuperación de contraseña. */
public class AuthController {

    private final LoginView loginView;
    private final RegistroView registroView;
    private final RecuperarContrasenaView recuperarView;
    private final RestablecerContrasenaView restablecerView;
    private final IAuthModel authModel;
    private final VentanaJuego ventana;
    private String emailEnRecuperacion;

    public AuthController(LoginView loginView, RegistroView registroView, RecuperarContrasenaView recuperarView,
                          RestablecerContrasenaView restablecerView, IAuthModel authModel, VentanaJuego ventana) {
        this.loginView = loginView;
        this.registroView = registroView;
        this.recuperarView = recuperarView;
        this.restablecerView = restablecerView;
        this.authModel = authModel;
        this.ventana = ventana;

        loginView.addLoginListener(e -> manejarLogin());
        loginView.addIrRegistroListener(e -> {
            registroView.limpiar();
            ventana.mostrar(registroView);
        });
        loginView.addRecuperarListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                recuperarView.limpiar();
                ventana.mostrar(recuperarView);
            }
        });
        registroView.addRegistroListener(e -> manejarRegistro());
        registroView.addRegresarListener(e -> iniciar());
        recuperarView.addEnviarCodigoListener(e -> manejarRecuperacion());
        recuperarView.addRegresarListener(e -> iniciar());
        restablecerView.addRestablecerListener(e -> manejarRestablecimiento());
        restablecerView.addRegresarListener(e -> iniciar());
    }

    public void iniciar() {
        loginView.limpiar();
        ventana.mostrar(loginView);
    }

    private void manejarLogin() {
        String email = loginView.getEmail();
        String password = loginView.getPassword();
        if (email.isEmpty() || password.isEmpty()) {
            loginView.mostrarMensaje("Error: escribe tu correo y tu contraseña.");
            return;
        }
        loginView.mostrarEstadoValidando();
        if (authModel.validarCredenciales(email, password)) {
            loginView.mostrarMensaje("Acceso concedido");
            ventana.setUsuario(authModel.obtenerUsuario(email));
            ventana.getInicioController().iniciar();
        } else {
            loginView.mostrarMensaje("Error de autenticación: correo o contraseña incorrectos.");
        }
    }

    private void manejarRecuperacion() {
        String email = recuperarView.getEmailRecuperacion();
        if (email.isEmpty()) {
            recuperarView.mostrarMensaje("Error: escribe tu correo.");
            return;
        }
        if (authModel.enviarCodigoRecuperacion(email)) {
            emailEnRecuperacion = email;
            restablecerView.limpiar();
            String codigo = authModel.getUltimoCodigoEnviado();
            restablecerView.mostrarMensaje("Código enviado a " + email + ". (Simulación de correo: " + codigo + ")");
            ventana.mostrar(restablecerView);
        } else {
            recuperarView.mostrarMensaje("No existe una cuenta con ese correo.");
        }
    }

    private void manejarRestablecimiento() {
        String nueva = restablecerView.getNuevaContrasena();
        if (nueva.length() < 4) {
            restablecerView.mostrarMensaje("Error: la contraseña debe tener al menos 4 caracteres.");
            return;
        }
        if (!nueva.equals(restablecerView.getRepetirContrasena())) {
            restablecerView.mostrarMensaje("Error: las contraseñas no coinciden.");
            return;
        }
        boolean exito = authModel.restablecerContrasena(emailEnRecuperacion, restablecerView.getCodigoAutenticacion(), nueva);
        if (exito) {
            loginView.limpiar();
            loginView.setEmail(emailEnRecuperacion);
            ventana.mostrar(loginView);
            loginView.mostrarMensaje("Contraseña actualizada. Ya puedes iniciar sesión.");
        } else {
            restablecerView.mostrarMensaje("Error: código inválido.");
        }
    }

    private void manejarRegistro() {
        Usuario usuario = registroView.getDatosRegistro();
        if (usuario.getNombreUsuario().isEmpty() || usuario.getEmail().isEmpty()) {
            registroView.mostrarMensaje("Error: completa todos los campos.");
            return;
        }
        if (!usuario.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            registroView.mostrarMensaje("Error: el correo no es válido.");
            return;
        }
        if (usuario.getPassword().length() < 4) {
            registroView.mostrarMensaje("Error: la contraseña debe tener al menos 4 caracteres.");
            return;
        }
        if (!authModel.verificarDisponibilidad(usuario.getEmail())) {
            registroView.mostrarMensaje("Alerta: el correo ya está en uso.");
            return;
        }
        if (authModel.crearPerfil(usuario)) {
            registroView.mostrarMensaje("Registro exitoso");
            ventana.setUsuario(usuario);
            ventana.getInicioController().iniciar();
        } else {
            registroView.mostrarMensaje("No fue posible crear el perfil.");
        }
    }
}
