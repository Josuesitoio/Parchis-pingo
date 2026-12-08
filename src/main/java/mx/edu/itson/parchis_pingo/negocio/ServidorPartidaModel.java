package mx.edu.itson.parchis_pingo.negocio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ReglasJuego;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;

/** CU3: lógica de inicio de partida en el servidor (simulado). */
public class ServidorPartidaModel implements IPartidaModel {

    private final Connection servidorConnection;
    private final ReglasJuego reglas = new ReglasJuego();

    public ServidorPartidaModel(Connection servidorConnection) {
        this.servidorConnection = servidorConnection;
    }

    @Override
    public Sala obtenerSala(String codigoSala) { return servidorConnection.buscarSala(codigoSala); }

    @Override
    public String validarRequisitosInicio(Sala sala) {
        if (!servidorConnection.isConectado()) {
            return "Error de conexión con el servidor.";
        }
        if (!reglas.cumpleMinimoJugadores(sala)) {
            return "Faltan jugadores: se necesitan al menos 2.";
        }
        if (reglas.hayJugadorDesconectado(sala)) {
            return "Hay un jugador desconectado.";
        }
        if (!sala.estanTodosListos()) {
            return "No todos los jugadores están listos.";
        }
        return null;
    }

    @Override
    public Partida crearPartida(Sala sala) {
        Partida partida = Partida.crear(sala);
        partida.iniciar();
        sala.setPartida(partida);
        sala.iniciarPartida();
        return partida;
    }

    /**
     * Cada jugador lanza el dado; si hay empate en el valor máximo, solo los
     * empatados vuelven a lanzar hasta que haya un ganador.
     */
    @Override
    public Map<Jugador, Integer> sortearPrimerTurno(Partida partida) {
        Map<Jugador, Integer> resultados = new LinkedHashMap<>();
        for (Jugador j : partida.getJugadores()) {
            resultados.put(j, partida.getDado().lanzar());
        }
        List<Jugador> empatados = empatadosEnMaximo(resultados);
        while (empatados.size() > 1) {
            for (Jugador j : empatados) {
                resultados.put(j, partida.getDado().lanzar());
            }
            empatados = empatadosEnMaximo(resultados).stream().filter(empatados::contains).toList();
            if (empatados.isEmpty()) {
                empatados = empatadosEnMaximo(resultados);
            }
        }
        Turno turno = new Turno();
        turno.asignarPrimerTurno(resultados);
        partida.setTurnoActual(turno);
        partida.getResultadosSorteo().clear();
        resultados.forEach((j, v) -> partida.getResultadosSorteo().put(j.getNombreUsuario(), v));
        partida.agregarEvento("🎉 ¡Comienza la partida! Empieza " + turno.getJugadorEnTurno().getNombreUsuario()
                + ". Saca un " + ReglasJuego.VALOR_SALIDA + " para salir de casa.");
        return resultados;
    }

    @Override
    public void abandonarPartida(Partida partida, String idJugador) {
        synchronized (partida) {
            partida.abandonarPartida(idJugador);
        }
    }

    @Override
    public ITurnoModel crearTurnoModel(Partida partida) {
        return new ServidorTurnoModel(servidorConnection, partida);
    }

    private List<Jugador> empatadosEnMaximo(Map<Jugador, Integer> resultados) {
        int max = resultados.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<Jugador> lista = new ArrayList<>();
        resultados.forEach((j, v) -> { if (v == max) lista.add(j); });
        return lista;
    }

    @Override
    public void notificarInicio(Partida partida) {
        Sala sala = servidorConnection.buscarSala(partida.getCodigoSala());
        if (sala != null) {
            servidorConnection.notificar(new EventoSala(EventoSala.Tipo.PARTIDA_INICIADA, sala, "Partida iniciada"));
        }
    }
}
