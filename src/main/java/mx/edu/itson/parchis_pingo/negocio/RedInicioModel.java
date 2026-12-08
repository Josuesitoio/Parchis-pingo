package mx.edu.itson.parchis_pingo.negocio;

import java.security.SecureRandom;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.datos.Connection;

/** CU1: implementación del modelo de inicio sobre la red (simulada). */
public class RedInicioModel implements IInicioModel {

    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();
    private final Connection redConnection;

    public RedInicioModel(Connection redConnection) {
        this.redConnection = redConnection;
    }

    @Override
    public boolean crearSala(ConfiguracionPartida config) {
        if (!verificarConexion() || config.getCodigoSala() == null) {
            return false;
        }
        redConnection.guardarSala(new Sala(config));
        return true;
    }

    @Override
    public String generarCodigoSala() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sb.append(LETRAS.charAt(random.nextInt(LETRAS.length())));
            }
            codigo = sb.toString();
        } while (redConnection.existeSala(codigo));
        return codigo;
    }

    @Override
    public boolean verificarConexion() { return redConnection.isConectado(); }

    @Override
    public Sala obtenerSala(String codigoSala) { return redConnection.buscarSala(codigoSala); }
}
