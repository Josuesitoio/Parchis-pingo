package mx.edu.itson.parchis_pingo;

import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.dominio.protocolo.Protocolo;
import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.RedInicioModel;
import mx.edu.itson.parchis_pingo.negocio.ServidorPartidaModel;
import mx.edu.itson.parchis_pingo.presentacion.red.ServidorParchis;

/**
 * Punto de entrada del servidor de sockets. Arma las capas (datos → negocio)
 * y le entrega las interfaces de negocio a la presentación por sockets.
 *
 * <p>Argumentos opcionales: el puerto (5050 por defecto) y la palabra
 * {@code demo} para permitir que los jugadores fijen el valor del dado.</p>
 */
public class MainServidor {

    public static void main(String[] args) throws Exception {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : Protocolo.PUERTO;
        boolean modoDemo = args.length > 1 && args[1].equalsIgnoreCase("demo");

        // ---- Capa de datos ----
        Connection conexion = Connection.getInstancia();
        // ---- Capa de negocio ----
        IInicioModel inicioModel = new RedInicioModel(conexion);
        IPartidaModel partidaModel = new ServidorPartidaModel(conexion);
        // ---- Capa de presentación (por sockets) ----
        new ServidorParchis(puerto, modoDemo, inicioModel, partidaModel).iniciar();
    }
}
