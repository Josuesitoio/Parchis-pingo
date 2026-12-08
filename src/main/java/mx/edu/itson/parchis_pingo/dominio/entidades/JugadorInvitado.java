package mx.edu.itson.parchis_pingo.dominio.entidades;

/**
 * Invitado: jugador que se une a una sala existente con un código (CU4).
 */
public class JugadorInvitado extends Jugador {

    private String codigoSala;

    public JugadorInvitado(Usuario usuario, String color) {
        super(usuario, color);
    }

    public void ingresarCodigo(String codigo) { this.codigoSala = codigo == null ? "" : codigo.trim().toUpperCase(); }

    public SolicitudUnirse solicitarUnirse() { return new SolicitudUnirse(codigoSala, this); }

    public String getCodigoSala() { return codigoSala; }
}
