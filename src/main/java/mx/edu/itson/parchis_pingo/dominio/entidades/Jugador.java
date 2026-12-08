package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Rol que toma un Usuario dentro de una sala. Posee 4 fichas.
 */
public class Jugador {

    private String idJugador;
    private String nombreUsuario;
    private String avatar;
    private String color;
    private boolean listo;
    private boolean conectado;
    private int fichasEnMeta;
    private final List<Ficha> fichas = new ArrayList<>();

    public Jugador(Usuario usuario, String color) {
        this.idJugador = usuario.getIdUsuario();
        this.nombreUsuario = usuario.getNombreUsuario();
        this.avatar = usuario.getAvatar();
        this.conectado = true;
        setColor(color);
    }

    public boolean isListo() { return listo; }
    public void setListo(boolean listo) { this.listo = listo; }
    public boolean isConectado() { return conectado; }
    public void setConectado(boolean conectado) { this.conectado = conectado; }

    /** CU5 (respondToStartRequest): el jugador responde a la solicitud de inicio. */
    public void responderSolicitudInicio(boolean acepta) { this.listo = acepta; }

    public boolean esHost() { return false; }

    public String getIdJugador() { return idJugador; }
    public String getNombreUsuario() { return nombreUsuario; }
    public String getAvatar() { return avatar; }
    public String getColor() { return color; }
    public int getFichasEnMeta() { return fichasEnMeta; }
    public void setFichasEnMeta(int fichasEnMeta) { this.fichasEnMeta = fichasEnMeta; }
    /** CU6: una de sus fichas llegó a la meta. */
    public void incrementarFichasEnMeta() { fichasEnMeta++; }
    public List<Ficha> getFichas() { return fichas; }

    /** Cambia el color y vuelve a crear sus 4 fichas en la base. */
    public final void setColor(String color) {
        this.color = color;
        fichas.clear();
        for (int i = 1; i <= 4; i++) {
            fichas.add(new Ficha(i, color));
        }
    }

    @Override
    public String toString() { return nombreUsuario + " (" + color + ")"; }
}
