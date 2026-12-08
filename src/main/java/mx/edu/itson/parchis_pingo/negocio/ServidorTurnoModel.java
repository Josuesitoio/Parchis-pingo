package mx.edu.itson.parchis_pingo.negocio;

import java.util.ArrayList;
import java.util.List;
import mx.edu.itson.parchis_pingo.dominio.entidades.Casilla;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ReglasJuego;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;

/**
 * CU6 Ejercer Turno en el servidor (simulado). Valida cada acción con
 * {@link ReglasJuego}, actualiza la partida y sincroniza el cambio con el
 * resto de los jugadores de la sala.
 */
public class ServidorTurnoModel implements ITurnoModel {

    private final Connection servidorConnection;
    private final ReglasJuego reglas;
    private final Partida partida;

    public ServidorTurnoModel(Connection servidorConnection, Partida partida) {
        this.servidorConnection = servidorConnection;
        this.partida = partida;
        this.reglas = new ReglasJuego(partida);
    }

    @Override
    public int lanzarDado() {
        synchronized (partida) {
            Turno turno = validarTurno();
            if (turno.hayMovimientoPendiente()) {
                throw new IllegalStateException("Primero mueve una ficha con el " + turno.getValorDado() + ".");
            }
            validarConexion();
            Jugador jugador = turno.getJugadorEnTurno();
            String nombre = jugador.getNombreUsuario();
            int valor = partida.lanzarDado();
            turno.registrarTiro(valor);

            String msg;
            if (reglas.pierdeTurnoPorSeises(turno.getTirosSeguidos())) {
                turno.setValorDado(0);
                msg = "⚠️ " + nombre + " sacó tres 6 seguidos y pierde el turno";
                Ficha ultima = turno.getUltimaFichaMovida();
                if (ultima != null && ultima.estaEnRecorrido()) {
                    ultima.regresarABase();
                    getTablero().actualizarPosiciones(partida.getJugadores());
                    msg += "; su ficha " + ultima.getIdFicha() + " vuelve a casa";
                }
                msg += ".";
            } else if (obtenerFichasMovibles(jugador, valor).isEmpty()) {
                turno.setValorDado(0);
                msg = "🎲 " + nombre + " sacó un " + valor + " y no puede mover"
                        + (reglas.daTurnoExtra(valor, turno.getTirosSeguidos()) ? ". ¡Tira otra vez!" : ".");
            } else {
                msg = "🎲 " + nombre + " sacó un " + valor + ".";
            }
            partida.agregarEvento(msg);
            sincronizar(EventoSala.Tipo.DADO_LANZADO, msg);
            return valor;
        }
    }

    @Override
    public List<Ficha> obtenerFichasMovibles(Jugador jugador, int valor) {
        synchronized (partida) {
            List<Ficha> movibles = new ArrayList<>();
            Turno turno = partida.getTurnoActual();
            if (jugador == null || !partida.estaEnCurso() || turno == null) {
                return movibles;
            }
            // Para el jugador en turno solo cuenta el tiro que tiene pendiente.
            if (esJugadorEnTurno(jugador, turno) && turno.getValorDado() != valor) {
                return movibles;
            }
            getTablero().actualizarPosiciones(partida.getJugadores());
            for (Ficha f : jugador.getFichas()) {
                if (reglas.validarMovimiento(f, valor)) {
                    movibles.add(f);
                }
            }
            return movibles;
        }
    }

    @Override
    public ResultadoMovimiento moverFicha(Ficha ficha, int valor) {
        synchronized (partida) {
            Turno turno = validarTurno();
            if (!turno.hayMovimientoPendiente()) {
                throw new IllegalStateException("Primero lanza el dado.");
            }
            if (valor != turno.getValorDado()) {
                throw new IllegalStateException("Debes mover con el " + turno.getValorDado() + " que sacaste.");
            }
            Jugador jugador = turno.getJugadorEnTurno();
            if (ficha == null || !jugador.getFichas().contains(ficha)) {
                throw new IllegalStateException("Esa ficha no es tuya.");
            }
            validarConexion();
            Tablero tablero = getTablero();
            tablero.actualizarPosiciones(partida.getJugadores());
            if (!reglas.validarMovimiento(ficha, valor)) {
                throw new IllegalStateException("La ficha " + ficha.getIdFicha() + " no puede moverse con un " + valor + ".");
            }

            int desde = ficha.getProgreso();
            boolean salioDeBase = ficha.estaEnBase();
            Casilla destino = reglas.casillaDestino(ficha, valor);
            Ficha rival = reglas.fichaCapturada(destino, ficha);
            boolean captura = reglas.hayCaptura(destino, ficha);
            boolean bloqueo = reglas.formaBloqueo(destino, ficha);
            boolean turnoExtra = reglas.daTurnoExtra(valor, turno.getTirosSeguidos());

            if (captura) {
                rival.regresarABase();
            }
            if (salioDeBase) {
                ficha.salirDeBase();
            } else {
                ficha.avanzar(valor);
            }
            boolean meta = ficha.estaEnMeta();
            if (meta) {
                jugador.incrementarFichasEnMeta();
            }
            turno.setUltimaFichaMovida(ficha);
            turno.setValorDado(0);
            tablero.actualizarPosiciones(partida.getJugadores());

            String nombre = jugador.getNombreUsuario();
            StringBuilder msg = new StringBuilder(salioDeBase
                    ? "🚀 " + nombre + " sacó su ficha " + ficha.getIdFicha() + " de casa"
                    : "➡️ " + nombre + " movió la ficha " + ficha.getIdFicha() + " " + valor + " casillas");
            if (captura) {
                msg.append(" y se comió una ficha de ").append(nombreDueno(rival)).append(" 💥");
            }
            if (meta) {
                msg.append(" y llegó a la META 🏁");
            }
            if (bloqueo) {
                msg.append(" formando un bloqueo 🧱");
            }
            msg.append(turnoExtra && jugador.getFichasEnMeta() < jugador.getFichas().size() ? ". ¡Tira otra vez!" : ".");
            partida.agregarEvento(msg.toString());
            sincronizar(EventoSala.Tipo.MOVIMIENTO_REALIZADO, msg.toString());
            return new ResultadoMovimiento(true, captura, bloqueo, meta, turnoExtra, ficha, desde, rival);
        }
    }

    @Override
    public boolean verificarGanador(Jugador jugador) {
        synchronized (partida) {
            if (jugador == null || jugador.getFichas().isEmpty()) {
                return false;
            }
            boolean gano = jugador.getFichasEnMeta() >= jugador.getFichas().size();
            if (gano && partida.estaEnCurso()) {
                partida.finalizar(jugador);
                sincronizar(EventoSala.Tipo.PARTIDA_FINALIZADA, "¡" + jugador.getNombreUsuario() + " gana la partida!");
            }
            return gano;
        }
    }

    @Override
    public Jugador pasarTurno() {
        synchronized (partida) {
            Turno turno = validarTurno();
            if (turno.hayMovimientoPendiente()) {
                throw new IllegalStateException("Todavía tienes que mover una ficha con el " + turno.getValorDado() + ".");
            }
            Jugador siguiente = partida.siguienteTurno();
            String msg = "👉 Turno de " + siguiente.getNombreUsuario() + ".";
            partida.agregarEvento(msg);
            sincronizar(EventoSala.Tipo.TURNO_CAMBIADO, msg);
            return siguiente;
        }
    }

    @Override
    public Tablero getTablero() { return partida.getTablero(); }

    @Override
    public boolean tieneTiroExtra() {
        synchronized (partida) {
            Turno turno = partida.getTurnoActual();
            return partida.estaEnCurso() && turno != null && !turno.hayMovimientoPendiente()
                    && reglas.daTurnoExtra(turno.getUltimoTiro(), turno.getTirosSeguidos());
        }
    }

    @Override
    public void fijarSiguienteTiro(int valor) { partida.getDado().forzarSiguiente(valor); }

    /** Avisa a todos los jugadores de la sala (simula el WebSocket del servidor). */
    private void sincronizar(EventoSala.Tipo tipo, String mensaje) {
        Sala sala = servidorConnection.buscarSala(partida.getCodigoSala());
        if (sala != null) {
            servidorConnection.notificar(new EventoSala(tipo, sala, mensaje));
        }
    }

    private void validarConexion() {
        if (!servidorConnection.isConectado()) {
            throw new IllegalStateException("Error de conexión: no se pudo sincronizar con el servidor.");
        }
    }

    private Turno validarTurno() {
        if (!partida.estaEnCurso()) {
            throw new IllegalStateException("La partida ya terminó.");
        }
        Turno turno = partida.getTurnoActual();
        if (turno == null || turno.getJugadorEnTurno() == null) {
            throw new IllegalStateException("No hay un turno activo.");
        }
        return turno;
    }

    private boolean esJugadorEnTurno(Jugador jugador, Turno turno) {
        Jugador enTurno = turno.getJugadorEnTurno();
        return enTurno != null && enTurno.getIdJugador().equals(jugador.getIdJugador());
    }

    private String nombreDueno(Ficha ficha) {
        return partida.getJugadores().stream()
                .filter(j -> j.getFichas().contains(ficha))
                .map(Jugador::getNombreUsuario)
                .findFirst().orElse(ficha.getColor());
    }

    public Partida getPartida() { return partida; }
    public ReglasJuego getReglas() { return reglas; }
}
