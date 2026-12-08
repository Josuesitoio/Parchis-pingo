package mx.edu.itson.parchis_pingo.presentacion.red;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;

/**
 * Capa de PRESENTACIÓN por sockets: servidor TCP del Parchís con UN HILO POR
 * JUGADOR (como ServidorHilos del manual). En lugar de pantallas, su
 * "interfaz" son los mensajes de texto del Protocolo.
 *
 * <p>El hilo principal solo acepta jugadores; cada jugador aceptado lo atiende
 * su propio hilo con {@link AtiendeJugador}, que llama a la capa de negocio.</p>
 */
public class ServidorParchis {

    private final int puerto;
    private final boolean modoDemo;
    private final IInicioModel inicioModel;
    private final IPartidaModel partidaModel;

    public ServidorParchis(int puerto, boolean modoDemo, IInicioModel inicioModel, IPartidaModel partidaModel) {
        this.puerto = puerto;
        this.modoDemo = modoDemo;
        this.inicioModel = inicioModel;
        this.partidaModel = partidaModel;
    }

    /** Escucha para siempre: acepta a cada jugador y le crea su hilo. */
    public void iniciar() throws IOException {
        ServerSocket servidor = new ServerSocket(puerto);               // 1. escuchar en el puerto
        System.out.println("Servidor de Parchis esperando en el puerto " + puerto + "..."
                + (modoDemo ? " (modo demo: el dado se puede fijar)" : ""));

        while (true) {
            Socket cliente = servidor.accept();                          // 2. esperar al siguiente jugador
            AtiendeJugador trabajo = new AtiendeJugador(cliente, modoDemo, inicioModel, partidaModel);
            Thread hilo = new Thread(trabajo);                           // 3. un hilo para ESTE jugador
            hilo.start();                                                // 4. arrancarlo (start, NO run)
            // y volver de inmediato a accept() para el siguiente jugador
        }
    }
}
