package mx.edu.itson.parchis_pingo.dominio.entidades;

/**
 * Host Admin: jugador que crea la sala. Evalúa las solicitudes de unión (CU4).
 */
public class JugadorAdmin extends Jugador {

    private boolean esHost = true;

    public JugadorAdmin(Usuario usuario, String color) {
        super(usuario, color);
    }

    @Override
    public boolean esHost() { return esHost; }

    /** Acepta la solicitud si la sala tiene lugar; si no, la rechaza. */
    public boolean evaluarSolicitud(SolicitudUnirse solicitud, Sala sala) {
        if (sala.validarCodigo(solicitud.getCodigoIngresado()) && !sala.estaLlena()) {
            aceptarSolicitud(solicitud);
            return true;
        }
        rechazarSolicitud(solicitud);
        return false;
    }

    public void aceptarSolicitud(SolicitudUnirse solicitud) { solicitud.aceptar(); }

    public void rechazarSolicitud(SolicitudUnirse solicitud) { solicitud.rechazar(); }
}
