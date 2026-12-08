package mx.edu.itson.parchis_pingo.presentacion.controlador;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.SwingUtilities;
import mx.edu.itson.parchis_pingo.negocio.ITurnoModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.negocio.ISincronizacionModel;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.ServidorListener;
import mx.edu.itson.parchis_pingo.presentacion.vista.TableroView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/**
 * CU6 Ejercer Turno. El jugador en turno lanza el dado y elige en el tablero
 * la ficha a mover; al terminar, el turno pasa al siguiente jugador. Escucha
 * al servidor para reflejar en tiempo real lo que hacen los demás.
 */
public class TurnoController implements ServidorListener {

    private final TableroView tableroView;
    private final VentanaJuego ventana;
    private final ISincronizacionModel sincronizacion;
    private ITurnoModel turnoModel;
    private int valorDado;
    private Partida partida;
    private boolean ganadorAnunciado;
    /** Último tiro que ya se mostró girando en el dado. */
    private int tiroMostrado;

    public TurnoController(TableroView tableroView, ISincronizacionModel sincronizacion, VentanaJuego ventana) {
        this.tableroView = tableroView;
        this.sincronizacion = sincronizacion;
        this.ventana = ventana;
        ventana.alCerrar(this::desconectar);
    }

    public void iniciar() {
        tableroView.addLanzarDadoListener(e -> manejarLanzarDado());
        tableroView.addSeleccionarFichaListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                manejarSeleccionFicha();
            }
        });
    }

    /** CU3 → CU6: la partida comenzó; se conecta al modelo de turno y al servidor. */
    public void setPartida(Partida partida, ITurnoModel turnoModel) {
        desconectar();
        this.partida = partida;
        this.turnoModel = turnoModel;
        this.valorDado = 0;
        this.ganadorAnunciado = false;
        this.tiroMostrado = partida.getTotalTiros();
        sincronizacion.suscribir(partida.getCodigoSala(), this);
    }

    // ---- FLUJO: LANZAR DADO ----

    private void manejarLanzarDado() {
        if (!esMiTurno()) {
            return;
        }
        try {
            turnoModel.fijarSiguienteTiro(ventana.getValorDadoDemo());   // dado de demostración (0 = aleatorio)
            valorDado = turnoModel.lanzarDado();
            tiroMostrado = partida.getTotalTiros();
            tableroView.mostrarValorDado(valorDado);
            Jugador jugador = partida.getTurnoActual().getJugadorEnTurno();
            List<Ficha> movibles = turnoModel.obtenerFichasMovibles(jugador, valorDado);
            if (movibles.isEmpty()) {
                tableroView.mostrarMensaje(ultimoEvento());
                manejarFinTurno(null);
            } else {
                tableroView.resaltarFichasMovibles(movibles);
                tableroView.mostrarMensaje("Sacaste " + valorDado + ". Haz clic en una ficha resaltada.");
                actualizarTablero();
            }
        } catch (IllegalStateException ex) {
            tableroView.mostrarError(ex.getMessage());
        }
    }

    // ---- FLUJO: MOVER FICHA ----

    private void manejarSeleccionFicha() {
        Turno turno = partida == null ? null : partida.getTurnoActual();
        if (!esMiTurno() || turno == null || !turno.hayMovimientoPendiente()) {
            return;
        }
        Ficha ficha = tableroView.getFichaSeleccionada();
        if (ficha == null) {
            return;
        }
        try {
            manejarResultado(turnoModel.moverFicha(ficha, valorDado));
        } catch (IllegalStateException ex) {
            tableroView.mostrarError(ex.getMessage());
        }
    }

    private void manejarResultado(ResultadoMovimiento resultado) {
        tableroView.resaltarFichasMovibles(List.of());
        tableroView.actualizarTablero(turnoModel.getTablero());
        if (resultado.isHuboCaptura()) {
            tableroView.mostrarMensaje("¡Capturaste una ficha rival! Regresa a su casa.");
        } else if (resultado.isLlegoAMeta()) {
            tableroView.mostrarMensaje("¡Tu ficha " + resultado.getFicha().getIdFicha() + " llegó a la meta!");
        } else if (resultado.isFormoBloqueo()) {
            tableroView.mostrarMensaje("¡Formaste un bloqueo! Nadie puede pasar.");
        } else {
            tableroView.mostrarMensaje(ultimoEvento());
        }
        manejarFinTurno(resultado);
    }

    // ---- FLUJO: FIN DE TURNO ----

    private void manejarFinTurno(ResultadoMovimiento resultado) {
        Jugador jugador = partida.getTurnoActual().getJugadorEnTurno();
        if (turnoModel.verificarGanador(jugador)) {
            actualizarTablero();
            return;
        }
        boolean turnoExtra = resultado != null ? resultado.isTurnoExtra() : turnoModel.tieneTiroExtra();
        if (turnoExtra) {
            tableroView.mostrarMensaje("Sacaste 6, vuelve a lanzar.");
        } else {
            Jugador siguiente = turnoModel.pasarTurno();
            tableroView.resaltarTurno(siguiente);
        }
        actualizarTablero();
    }

    /** Refresca el tablero y habilita los controles según el estado de la partida. */
    public void actualizarTablero() {
        if (partida == null) {
            return;
        }
        tableroView.actualizarTablero(turnoModel.getTablero());
        Turno turno = partida.getTurnoActual();
        Jugador enTurno = turno == null ? null : turno.getJugadorEnTurno();
        if (enTurno != null) {
            tableroView.resaltarTurno(enTurno);
        }
        if (!partida.estaEnCurso() || enTurno == null) {
            tableroView.habilitarDado(false);
            tableroView.resaltarFichasMovibles(List.of());
            tableroView.mostrarIndicacion("La partida terminó.");
            anunciarGanador();
            return;
        }
        boolean miTurno = esMiTurno();
        boolean pendiente = turno.hayMovimientoPendiente();
        tableroView.habilitarDado(miTurno && !pendiente);
        if (miTurno && pendiente) {
            valorDado = turno.getValorDado();
            tableroView.resaltarFichasMovibles(turnoModel.obtenerFichasMovibles(enTurno, valorDado));
            tableroView.mostrarIndicacion("Elige una ficha resaltada para mover " + valorDado + ".");
        } else {
            tableroView.resaltarFichasMovibles(List.of());
            tableroView.mostrarIndicacion(!miTurno ? "Esperando a " + enTurno.getNombreUsuario() + "..."
                    : turnoModel.tieneTiroExtra() ? "¡Sacaste 6! Lanza otra vez." : "¡Es tu turno! Lanza el dado.");
        }
    }

    /** Llega un aviso del servidor: otro jugador (o esta ventana) cambió la partida. */
    @Override
    public void eventoSala(EventoSala e) {
        if (partida == null || e.getSala() == null || !e.getTipo().esDeTurno()
                || !partida.getCodigoSala().equals(e.getSala().getCodigoSala())) {
            return;
        }
        if (partida.getTotalTiros() != tiroMostrado) {
            tiroMostrado = partida.getTotalTiros();
            tableroView.mostrarValorDado(partida.getUltimoValorDado());
        }
        if (!esMiTurno() || e.getTipo() == EventoSala.Tipo.TURNO_CAMBIADO) {
            tableroView.mostrarMensaje(e.getMensaje());
        }
        actualizarTablero();
    }

    private void anunciarGanador() {
        if (ganadorAnunciado) {
            return;
        }
        ganadorAnunciado = true;
        Jugador ganador = partida.getGanador();
        Jugador local = ventana.getJugadorLocal();
        boolean gane = ganador != null && local != null && ganador.getIdJugador().equals(local.getIdJugador());
        SwingUtilities.invokeLater(() -> {
            if (tableroView.mostrarGanador(ganador, gane)) {
                volverAlMenu();
            }
        });
    }

    private void volverAlMenu() {
        desconectar();
        partida = null;
        ventana.salirDeSala();
        ventana.getInicioController().iniciar();
    }

    private void desconectar() {
        if (partida != null) {
            sincronizacion.desuscribir(partida.getCodigoSala(), this);
        }
    }

    private boolean esMiTurno() {
        if (partida == null || turnoModel == null || partida.getTurnoActual() == null) {
            return false;
        }
        Jugador enTurno = partida.getTurnoActual().getJugadorEnTurno();
        Jugador local = ventana.getJugadorLocal();
        return enTurno != null && local != null && enTurno.getIdJugador().equals(local.getIdJugador());
    }

    private String ultimoEvento() {
        List<String> eventos = partida.getEventos();
        return eventos.isEmpty() ? " " : eventos.get(eventos.size() - 1);
    }
}
