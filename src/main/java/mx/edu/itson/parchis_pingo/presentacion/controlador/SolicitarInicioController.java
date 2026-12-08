package mx.edu.itson.parchis_pingo.presentacion.controlador;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Timer;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.SolicitudInicio;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoRespuesta;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSolicitud;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.ISincronizacionModel;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.ServidorListener;
import mx.edu.itson.parchis_pingo.presentacion.vista.ConfirmarInicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.EstadoSolicitudInicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaEsperaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaIncompletaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/**
 * CU5 Solicitar Inicio: el anfitrión solicita empezar; los invitados
 * responden (listo/no listo). Se usa un Timer para el conteo regresivo.
 */
public class SolicitarInicioController implements ServidorListener {

    private static final int TIMEOUT_SEGUNDOS = 15;

    private final SalaEsperaView salaEsperaView;
    private final ConfirmarInicioView confirmarView;
    private final EstadoSolicitudInicioView estadoView;
    private final SalaIncompletaView incompletaView;
    private final VentanaJuego ventana;
    private final IPartidaModel partidaModel;
    private final ISincronizacionModel sincronizacion;
    private final Timer temporizador;

    private Sala sala;
    private Jugador jugadorLocal;
    private SolicitudInicio solicitud;

    public SolicitarInicioController(SalaEsperaView salaEsperaView, ConfirmarInicioView confirmarView,
                                     EstadoSolicitudInicioView estadoView, SalaIncompletaView incompletaView,
                                     IPartidaModel partidaModel, ISincronizacionModel sincronizacion,
                                     VentanaJuego ventana) {
        this.salaEsperaView = salaEsperaView;
        this.confirmarView = confirmarView;
        this.estadoView = estadoView;
        this.incompletaView = incompletaView;
        this.ventana = ventana;
        this.partidaModel = partidaModel;
        this.sincronizacion = sincronizacion;

        // CU4: Unirse / estar en la sala
        salaEsperaView.addToggleListoListener(e -> toggleListo());
        salaEsperaView.addSalirListener(e -> salirDeSala());
        ventana.alCerrar(this::desconectar);

        // CU5: Solicitar inicio (Anfitrión)
        salaEsperaView.addIniciarJuegoListener(e -> iniciarSolicitudInicio());
        confirmarView.addConfirmarListener(e -> confirmarSolicitudInicio());
        confirmarView.addCancelarListener(e -> confirmarView.cerrar());
        estadoView.addCancelarListener(e -> cancelarSolicitudInicio(solicitud.getIdSolicitud()));
        incompletaView.addAceptarListener(e -> incompletaView.cerrar());

        // CU5: Responder solicitud (Invitados)
        salaEsperaView.addAceptarSolicitudListener(e -> manejarRespuestaJugador(
                sala.getSolicitudInicio().getIdSolicitud(), jugadorLocal.getIdJugador(), true));
        salaEsperaView.addRechazarSolicitudListener(e -> manejarRespuestaJugador(
                sala.getSolicitudInicio().getIdSolicitud(), jugadorLocal.getIdJugador(), false));

        temporizador = new Timer(1000, e -> {
            if (solicitud != null && solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
                if (jugadorLocal.esHost()) {
                    evaluarSolicitud();
                } else if (solicitud.estaExpirada()) {
                    // El servidor (host en este caso) cierra la solicitud por tiempo,
                    // el cliente solo oculta el diálogo.
                    salaEsperaView.mostrarSolicitudInicio(false);
                }
            }
        });
    }

    public void iniciar(Sala sala, Jugador jugador) {
        this.sala = sala;
        this.jugadorLocal = jugador;
        sincronizacion.suscribir(sala.getCodigoSala(), this);
        ventana.mostrar(salaEsperaView);
        salaEsperaView.mostrarSala(sala, jugador);
        salaEsperaView.mostrarMensaje(jugador.esHost() ? "Sala creada. Comparte el código con tus amigos." : " ");
    }

    /** Alterna el estado de listo y notifica a los demás (CU4). */
    public void toggleListo() {
        if (sala.getEstado() == EstadoSala.EN_JUEGO) {
            return;
        }
        boolean listo = !jugadorLocal.isListo();
        SolicitudInicio s = sala.getSolicitudInicio();
        if (s != null && s.getEstado() == EstadoSolicitud.PENDIENTE) {
            manejarRespuestaJugador(s.getIdSolicitud(), jugadorLocal.getIdJugador(), listo);
            return;
        }
        jugadorLocal.setListo(listo);
        notificarVistas(EventoSala.Tipo.SALA_ACTUALIZADA,
                jugadorLocal.getNombreUsuario() + (listo ? " está listo." : " ya no está listo."));
    }

    /** Anfitrión: clic en "Iniciar Juego" (initiateStartGame). */
    public void iniciarSolicitudInicio() {
        if (sala.getJugadores().size() < 2) {
            salaEsperaView.mostrarMensaje("No hay suficientes jugadores: se necesitan al menos 2.");
            return;
        }
        if (solicitud != null && solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
            estadoView.mostrarEstadoSolicitud(solicitud.segundosRestantes());
            return;
        }
        confirmarView.mostrarConfirmacion((int) sala.contarListos(), sala.getJugadores().size());
    }

    /** Anfitrión: confirma y se crea la SolicitudInicio (confirmStartRequest). */
    public void confirmarSolicitudInicio() {
        confirmarView.cerrar();
        solicitud = sala.crearSolicitudInicio(TIMEOUT_SEGUNDOS);
        solicitud.registrarRespuesta(jugadorLocal.getIdJugador(), EstadoRespuesta.LISTO);
        jugadorLocal.setListo(true);
        notificarVistas(EventoSala.Tipo.SOLICITUD_INICIO, "El anfitrión ha solicitado iniciar el juego.");
        temporizador.start();
        estadoView.mostrarEstadoSolicitud(solicitud.segundosRestantes());
        estadoView.actualizarEstado(estadosPorNombre());
    }

    /** Cada participante responde "Estoy listo" / "No estoy listo" (handlePlayerResponse). */
    public void manejarRespuestaJugador(String idSolicitud, String idJugador, boolean aceptada) {
        SolicitudInicio s = sala.getSolicitudInicio();
        salaEsperaView.mostrarSolicitudInicio(false);
        if (s == null || !s.getIdSolicitud().equals(idSolicitud) || s.getEstado() != EstadoSolicitud.PENDIENTE) {
            return;
        }
        s.registrarRespuesta(idJugador, aceptada ? EstadoRespuesta.LISTO : EstadoRespuesta.NO_LISTO);
        sala.getJugadores().stream().filter(j -> j.getIdJugador().equals(idJugador))
                .forEach(j -> j.responderSolicitudInicio(aceptada));
        notificarVistas(EventoSala.Tipo.SALA_ACTUALIZADA,
                jugadorLocal.getNombreUsuario() + (aceptada ? " está listo." : " no está listo."));
    }

    /** Anfitrión cancela la solicitud (cancelStartRequest). */
    public void cancelarSolicitudInicio(String idSolicitud) {
        if (solicitud != null && solicitud.getIdSolicitud().equals(idSolicitud)) {
            solicitud.cancelar();
            terminarSolicitud("El anfitrión canceló la solicitud de inicio.");
        }
    }

    /** ¿Todos aceptaron y la sala cumple el mínimo? (checkAllPlayersReady). */
    public boolean verificarTodosListos(String idSolicitud) {
        return solicitud != null && solicitud.getIdSolicitud().equals(idSolicitud)
                && solicitud.estaTotalmenteAceptada() && sala.estaListaParaIniciar();
    }

    /** Anfitrión: revisa si ya se puede lanzar, o si hubo rechazo / tiempo agotado. */
    private void evaluarSolicitud() {
        if (solicitud == null || !jugadorLocal.esHost()) {
            return;
        }
        if (solicitud.estaExpirada()) {
            solicitud.cancelarPorTimeout();
            terminarSolicitud("Se agotó el tiempo de espera.");
            incompletaView.mostrar(estadosPorNombre(), (int) sala.contarListos(), sala.getJugadores().size());
        } else if (solicitud.huboRechazo()) {
            solicitud.cancelarPorRechazo();
            terminarSolicitud("Uno o más jugadores indicaron que no están listos.");
            incompletaView.mostrar(estadosPorNombre(), (int) sala.contarListos(), sala.getJugadores().size());
        } else if (verificarTodosListos(solicitud.getIdSolicitud())) {
            lanzarPartida(sala.getCodigoSala());
        } else {
            estadoView.mostrarEstadoSolicitud(solicitud.segundosRestantes());
            estadoView.actualizarEstado(estadosPorNombre());
        }
    }

    private void terminarSolicitud(String mensaje) {
        temporizador.stop();
        estadoView.cerrar();
        sala.setSolicitudInicio(null);
        sala.setEstado(EstadoSala.ESPERANDO);
        solicitud = null;
        notificarVistas(EventoSala.Tipo.SOLICITUD_CANCELADA, mensaje);
    }

    /** Todos listos: se pasa al CU3 Iniciar Partida (launchGame). */
    public void lanzarPartida(String codigoSala) {
        temporizador.stop();
        estadoView.cerrar();
        confirmarView.cerrar();
        if (solicitud != null) {
            solicitud.setEstado(EstadoSolicitud.ACEPTADA);
        }
        ventana.getIniciarPartidaController().manejarIniciarPartida();
    }

    /** Envía un evento a todas las ventanas de la sala (notifyViews). */
    public void notificarVistas(EventoSala.Tipo tipo, String mensaje) {
        sincronizacion.notificar(new EventoSala(tipo, sala, mensaje));
    }

    @Override
    public void eventoSala(EventoSala e) {
        if (sala == null || e.getSala() != sala || e.getTipo().esDeTurno()) {
            return; // Los eventos del juego en curso los atiende el TurnoController (CU6).
        }
        switch (e.getTipo()) {
            case PARTIDA_INICIADA -> {
                temporizador.stop();
                estadoView.cerrar();
                confirmarView.cerrar();
                incompletaView.cerrar();
                ventana.getIniciarPartidaController().manejarPartidaIniciada(sala.getPartida());
            }
            case SOLICITUD_INICIO -> {
                salaEsperaView.mostrarSala(sala, jugadorLocal);
                SolicitudInicio s = sala.getSolicitudInicio();
                boolean pendiente = s != null && s.getEstados().get(jugadorLocal.getIdJugador()) != EstadoRespuesta.LISTO;
                if (!jugadorLocal.esHost() && pendiente) {
                    salaEsperaView.mostrarSolicitudInicio(true);
                }
                salaEsperaView.mostrarMensaje(e.getMensaje());
            }
            case SOLICITUD_CANCELADA -> {
                salaEsperaView.mostrarSolicitudInicio(false);
                salaEsperaView.mostrarSala(sala, jugadorLocal);
                salaEsperaView.mostrarMensaje(e.getMensaje().startsWith("El anfitrión")
                        ? "Alerta: " + e.getMensaje() : e.getMensaje());
            }
            case SALA_ACTUALIZADA -> {
                if (sala.getEstado() == EstadoSala.EN_JUEGO) {
                    ventana.getTurnoController().actualizarTablero();
                } else {
                    salaEsperaView.mostrarSala(sala, jugadorLocal);
                    if (e.getMensaje() != null) {
                        salaEsperaView.mostrarMensaje(e.getMensaje());
                    }
                }
            }
            default -> {
                salaEsperaView.mostrarSala(sala, jugadorLocal);
                if (e.getMensaje() != null) {
                    salaEsperaView.mostrarMensaje(e.getMensaje());
                }
                if (jugadorLocal.esHost()) {
                    if (solicitud != null) {
                        evaluarSolicitud();
                    } else if (sala.getEstado() == EstadoSala.ESPERANDO && sala.estaLlena() && sala.estaListaParaIniciar()) {
                        salaEsperaView.mostrarMensaje("Sala completa y todos listos: iniciando automáticamente...");
                        lanzarPartida(sala.getCodigoSala());
                    }
                }
            }
        }
    }

    /** Sale de la sala y regresa al menú. */
    private void salirDeSala() {
        if (sala != null && sala.getEstado() != EstadoSala.EN_JUEGO) {
            if (solicitud != null) {
                cancelarSolicitudInicio(solicitud.getIdSolicitud());
            }
            sala.removerJugador(jugadorLocal.getIdJugador());
            notificarVistas(EventoSala.Tipo.SALA_ACTUALIZADA, jugadorLocal.getNombreUsuario()
                    + (jugadorLocal.esHost() ? " (anfitrión) salió de la sala." : " salió de la sala."));
            sincronizacion.desuscribir(sala.getCodigoSala(), this);
        }
        sala = null;
        ventana.salirDeSala();
        ventana.getInicioController().iniciar();
    }

    /** Al cerrar la ventana el jugador queda desconectado (lo valida el CU3). */
    private void desconectar() {
        temporizador.stop();
        if (sala != null && jugadorLocal != null) {
            Partida partida = sala.getPartida();
            if (partida != null) {
                // CU6: si estaba jugando, abandona la partida y su turno se salta.
                partidaModel.abandonarPartida(partida, jugadorLocal.getIdJugador());
            }
            jugadorLocal.setConectado(false);
            notificarVistas(EventoSala.Tipo.SALA_ACTUALIZADA, jugadorLocal.getNombreUsuario() + " se desconectó.");
            sincronizacion.desuscribir(sala.getCodigoSala(), this);
        }
    }

    private Map<String, EstadoRespuesta> estadosPorNombre() {
        Map<String, EstadoRespuesta> m = new LinkedHashMap<>();
        if (solicitud == null) {
            return m;
        }
        Map<String, EstadoRespuesta> porId = solicitud.getEstados();
        for (Jugador j : sala.getJugadores()) {
            m.put(j.getNombreUsuario(), porId.getOrDefault(j.getIdJugador(), EstadoRespuesta.RESPONDIENDO));
        }
        return m;
    }
}
