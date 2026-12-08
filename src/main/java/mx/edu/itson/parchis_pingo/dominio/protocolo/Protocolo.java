package mx.edu.itson.parchis_pingo.dominio.protocolo;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;

/**
 * Reglas de comunicación (protocolo) entre el servidor y los jugadores por TCP.
 *
 * <p>Cada mensaje es UNA línea de texto: se envía con {@code println} y se lee
 * con {@code nextLine}, así el salto de línea marca dónde termina.</p>
 *
 * <pre>
 * Jugador → servidor (comando y datos separados por espacios):
 *   ENTRAR nombre avatar        CREAR capacidad color      UNIRSE codigo color
 *   LISTO                       INICIAR                    SALIR
 *   LANZAR [valorDemo]          MOVIBLES valor             MOVER idFicha valor
 *   GANADOR                     EXTRA                      PASAR
 *
 * Servidor → jugador que pidió (respuesta):
 *   OK COMANDO datos...         ERROR COMANDO mensaje
 *
 * Servidor → todos los jugadores de la sala (difusión):
 *   SALA|codigo|estado|capacidad|modo|barrera|captura|jugadores
 *   PARTIDA|estado|turno|idEnTurno|valorDado|seises|ultimoTiro|ultimoValor|tiros|idGanador|orden|fichas|sorteo|totalEventos|eventos
 *   EVENTO|tipo|texto
 * </pre>
 */
public final class Protocolo {

    public static final int PUERTO = 5050;
    public static final String SEPARADOR = "|";

    private Protocolo() { }

    /** Quita los caracteres que el protocolo usa como separadores. */
    public static String limpiar(String texto) {
        if (texto == null || texto.isBlank()) {
            return "-";
        }
        return texto.replaceAll("[|;,:=\\t\\r\\n]", " ").trim().replace(' ', '_');
    }

    /** Texto libre (eventos): solo se quitan el separador de campos y los saltos de línea. */
    public static String limpiarTexto(String texto) {
        return texto == null ? "" : texto.replaceAll("[|\\t\\r\\n]", " ");
    }

    /** Estado de la sala de espera. */
    public static String sala(Sala sala) {
        StringJoiner jugadores = new StringJoiner(";");
        for (Jugador j : sala.getJugadores()) {
            jugadores.add(String.join(",", j.getIdJugador(), limpiar(j.getNombreUsuario()), limpiar(j.getAvatar()),
                    j.getColor(), bit(j.isListo()), bit(j.isConectado()), bit(j.esHost())));
        }
        return String.join(SEPARADOR, "SALA", sala.getCodigoSala(), sala.getEstado().name(),
                String.valueOf(sala.getCapacidad()), limpiar(sala.getConfiguracion().getModoJuego()),
                bit(sala.getConfiguracion().isReglasBarrera()), bit(sala.getConfiguracion().isReglasCaptura()),
                jugadores.toString());
    }

    /** Estado completo de la partida: turno, posición de cada ficha y bitácora. */
    public static String partida(Partida p) {
        synchronized (p) {
            Turno t = p.getTurnoActual();
            StringJoiner orden = new StringJoiner(",");
            t.getOrdenJugadores().forEach(j -> orden.add(j.getIdJugador()));

            StringJoiner fichas = new StringJoiner(";");
            for (Jugador j : p.getJugadores()) {
                StringJoiner progresos = new StringJoiner(",");
                j.getFichas().forEach(f -> progresos.add(String.valueOf(f.getProgreso())));
                fichas.add(j.getIdJugador() + ":" + j.getFichasEnMeta() + ":" + progresos);
            }

            StringJoiner sorteo = new StringJoiner(",");
            p.getResultadosSorteo().forEach((nombre, valor) -> sorteo.add(limpiar(nombre) + "=" + valor));

            List<String> eventos = new ArrayList<>();
            p.getEventos().forEach(e -> eventos.add(limpiarTexto(e)));

            return String.join(SEPARADOR, "PARTIDA", p.getEstado().name(), String.valueOf(t.getNumeroTurno()),
                    t.getJugadorEnTurno() == null ? "-" : t.getJugadorEnTurno().getIdJugador(),
                    String.valueOf(t.getValorDado()), String.valueOf(t.getTirosSeguidos()),
                    String.valueOf(t.getUltimoTiro()), String.valueOf(p.getUltimoValorDado()),
                    String.valueOf(p.getTotalTiros()), p.getGanador() == null ? "-" : p.getGanador().getIdJugador(),
                    orden.toString(), fichas.toString(), sorteo.toString(),
                    String.valueOf(p.getTotalEventos()), String.join("\t", eventos));
        }
    }

    /** Aviso de algo que pasó en el juego (para que cada ventana muestre el mensaje). */
    public static String evento(EventoSala.Tipo tipo, String texto) {
        return String.join(SEPARADOR, "EVENTO", tipo.name(), limpiarTexto(texto));
    }

    private static String bit(boolean valor) { return valor ? "1" : "0"; }
}
