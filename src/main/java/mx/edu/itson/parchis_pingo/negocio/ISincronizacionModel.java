package mx.edu.itson.parchis_pingo.negocio;

import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.ServidorListener;

/**
 * Avisos en tiempo real entre los jugadores de una sala (CU3, CU4, CU5 y CU6).
 * La presentación se suscribe aquí y nunca toca la capa de datos.
 */
public interface ISincronizacionModel {

    void suscribir(String codigoSala, ServidorListener listener);

    void desuscribir(String codigoSala, ServidorListener listener);

    /** Envía el aviso a todos los suscritos a la sala del evento. */
    void notificar(EventoSala evento);

    boolean hayConexion();

    /** Simulación: corta o restablece la conexión con el servidor. */
    void simularFallaDeRed(boolean falla);
}
