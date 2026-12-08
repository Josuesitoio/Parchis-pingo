package mx.edu.itson.parchis_pingo.presentacion.controlador;

import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.ISincronizacionModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorInvitado;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.SolicitudUnirse;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.presentacion.vista.IngresarCodigoView;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaEsperaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/** CU4 Solicitar Unirse: el invitado entra a una sala con su código. */
public class UnirsePartidaController {

    private final IngresarCodigoView ingresarCodigoView;
    private final SalaEsperaView salaEsperaView;
    private final IPartidaModel partidaModel;
    private final ISincronizacionModel sincronizacion;
    private final VentanaJuego ventana;
    private Sala sala;

    public UnirsePartidaController(IngresarCodigoView ingresarCodigoView, SalaEsperaView salaEsperaView,
                                   IPartidaModel partidaModel, ISincronizacionModel sincronizacion,
                                   VentanaJuego ventana) {
        this.ingresarCodigoView = ingresarCodigoView;
        this.salaEsperaView = salaEsperaView;
        this.partidaModel = partidaModel;
        this.sincronizacion = sincronizacion;
        this.ventana = ventana;
        ingresarCodigoView.addUnirseListener(e -> unirsePartida(ingresarCodigoView.capturarCodigo()));
        ingresarCodigoView.addRegresarListener(e -> ventana.getInicioController().iniciar());
    }

    public void iniciar() {
        ingresarCodigoView.mostrarFormulario();
        ventana.mostrar(ingresarCodigoView);
    }

    public void unirsePartida(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            ingresarCodigoView.mostrarError("Error: escribe el código de la sala.");
            return;
        }
        if (!sincronizacion.hayConexion()) {
            ingresarCodigoView.mostrarError("Error de conexión, intente de nuevo.");
            return;
        }
        JugadorInvitado invitado = new JugadorInvitado(ventana.getUsuario(), "Rojo");
        invitado.ingresarCodigo(codigo);
        Sala encontrada = partidaModel.obtenerSala(invitado.getCodigoSala());

        String resultado;
        if (encontrada == null || !encontrada.validarCodigo(invitado.getCodigoSala())) {
            resultado = "CODIGO_INVALIDO";
        } else if (encontrada.getEstado() == EstadoSala.EN_JUEGO) {
            resultado = "EN_JUEGO";
        } else if (encontrada.getJugadores().stream().anyMatch(j -> j.getIdJugador().equals(invitado.getIdJugador()))) {
            resultado = "YA_ESTA";
        } else if (encontrada.estaLlena()) {
            resultado = "SALA_LLENA";
        } else {
            SolicitudUnirse solicitud = invitado.solicitarUnirse();
            encontrada.getSolicitudes().add(solicitud);
            JugadorAdmin admin = anfitrionDe(encontrada);
            boolean aceptada = admin != null && admin.evaluarSolicitud(solicitud, encontrada)
                    && encontrada.agregarJugador(invitado);
            resultado = aceptada ? "ACEPTADA" : "SALA_LLENA";
        }
        manejarValidacion(resultado, encontrada, invitado);
    }

    private void manejarValidacion(String resultado, Sala encontrada, Jugador invitado) {
        switch (resultado) {
            case "CODIGO_INVALIDO" -> ingresarCodigoView.mostrarError("Código inválido: no existe una sala con ese código.");
            case "SALA_LLENA" -> ingresarCodigoView.mostrarError("La sala está llena.");
            case "EN_JUEGO" -> ingresarCodigoView.mostrarError("La sala ya está en juego.");
            case "YA_ESTA" -> ingresarCodigoView.mostrarError("Error: tu usuario ya está en esa sala (usa otra cuenta).");
            default -> {
                this.sala = encontrada;
                ventana.entrarSala(sala, invitado);
                salaEsperaView.mostrarMensaje("Te uniste a la sala.");
                notificarVista();
            }
        }
    }

    /** Avisa a los demás jugadores (y al anfitrión) que entró alguien nuevo. */
    public void notificarVista() {
        sincronizacion.notificar(new EventoSala(EventoSala.Tipo.JUGADOR_UNIDO, sala,
                ventana.getUsuario().getNombreUsuario() + " se unió a la sala."));
    }

    private JugadorAdmin anfitrionDe(Sala s) {
        return s.getJugadores().stream().filter(j -> j instanceof JugadorAdmin)
                .map(j -> (JugadorAdmin) j).findFirst().orElse(null);
    }
}
