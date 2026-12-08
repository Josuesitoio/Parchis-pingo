package mx.edu.itson.parchis_pingo.negocio;

import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;

/** CU1 Configurar Partida. */
public interface IInicioModel {

    boolean crearSala(ConfiguracionPartida config);

    String generarCodigoSala();

    boolean verificarConexion();

    /** Extra: recupera la sala recién creada para entrar a la sala de espera. */
    Sala obtenerSala(String codigoSala);
}
