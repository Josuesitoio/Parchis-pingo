package mx.edu.itson.parchis_pingo.dominio.eventos;

import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;

/** Mensaje que el servidor (simulado) envía a todos los jugadores de una sala. */
public class EventoSala {

    public enum Tipo {
        JUGADOR_UNIDO, SALA_ACTUALIZADA, SOLICITUD_INICIO, SOLICITUD_CANCELADA, PARTIDA_INICIADA, INICIO_FALLIDO,
        // CU6 Ejercer Turno
        DADO_LANZADO, MOVIMIENTO_REALIZADO, TURNO_CAMBIADO, PARTIDA_FINALIZADA;

        /** Eventos del juego en curso que atiende el TurnoController (CU6). */
        public boolean esDeTurno() {
            return this == DADO_LANZADO || this == MOVIMIENTO_REALIZADO || this == TURNO_CAMBIADO
                    || this == PARTIDA_FINALIZADA;
        }
    }

    private final Tipo tipo;
    private final Sala sala;
    private final String mensaje;

    public EventoSala(Tipo tipo, Sala sala, String mensaje) {
        this.tipo = tipo;
        this.sala = sala;
        this.mensaje = mensaje;
    }

    public Tipo getTipo() { return tipo; }
    public Sala getSala() { return sala; }
    public String getMensaje() { return mensaje; }
}
