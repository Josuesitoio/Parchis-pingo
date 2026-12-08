package mx.edu.itson.parchis_pingo.negocio;

import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.ServidorListener;

/** Sincronización sobre la conexión del servidor (simulado). */
public class ServidorSincronizacionModel implements ISincronizacionModel {

    private final Connection servidorConnection;

    public ServidorSincronizacionModel(Connection servidorConnection) {
        this.servidorConnection = servidorConnection;
    }

    @Override
    public void suscribir(String codigoSala, ServidorListener listener) {
        servidorConnection.suscribir(codigoSala, listener);
    }

    @Override
    public void desuscribir(String codigoSala, ServidorListener listener) {
        servidorConnection.desuscribir(codigoSala, listener);
    }

    @Override
    public void notificar(EventoSala evento) { servidorConnection.notificar(evento); }

    @Override
    public boolean hayConexion() { return servidorConnection.isConectado(); }

    @Override
    public void simularFallaDeRed(boolean falla) { servidorConnection.setConectado(!falla); }
}
