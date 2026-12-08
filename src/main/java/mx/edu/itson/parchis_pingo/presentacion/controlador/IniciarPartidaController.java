package mx.edu.itson.parchis_pingo.presentacion.controlador;

import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.ITurnoModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaEsperaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.TableroView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/**
 * CU3 Iniciar Partida: valida requisitos, crea la partida, sortea el primer
 * turno con el dado y muestra el tablero en todas las ventanas.
 */
public class IniciarPartidaController {

    private final SalaEsperaView salaEsperaView;
    private final TableroView tableroView;
    private final IPartidaModel partidaModel;
    private final VentanaJuego ventana;

    public IniciarPartidaController(SalaEsperaView salaEsperaView, TableroView tableroView,
                                    IPartidaModel partidaModel, VentanaJuego ventana) {
        this.salaEsperaView = salaEsperaView;
        this.tableroView = tableroView;
        this.partidaModel = partidaModel;
        this.ventana = ventana;
    }

    public void iniciar() {
        // El botón "Lanzar dado" y el clic en las fichas los conecta el TurnoController (CU6).
    }

    /** El anfitrión (o el inicio automático) pide arrancar la partida. */
    public void manejarIniciarPartida() {
        Sala sala = ventana.getSala();
        if (sala == null || sala.getEstado() == EstadoSala.EN_JUEGO) {
            return;
        }
        String motivo = partidaModel.validarRequisitosInicio(sala);
        if (motivo != null) {
            manejarRequisitosInvalidos(motivo);
            return;
        }
        Partida partida = partidaModel.crearPartida(sala);
        partidaModel.sortearPrimerTurno(partida);
        partidaModel.notificarInicio(partida);
    }

    private void manejarRequisitosInvalidos(String motivo) {
        salaEsperaView.mostrarMensaje("No se puede iniciar: " + motivo);
    }

    /** Llega el aviso "partida iniciada": cada ventana muestra el tablero y empieza el CU6. */
    public void manejarPartidaIniciada(Partida partida) {
        manejarPartidaIniciada(partida, partidaModel.crearTurnoModel(partida));
    }

    /** Igual, con el modelo de turno que corresponda: local o en red (RedTurnoModel). */
    public void manejarPartidaIniciada(Partida partida, ITurnoModel turnoModel) {
        tableroView.mostrarTablero(partida);
        tableroView.mostrarSorteoTurnos(partida.getResultadosSorteo());
        tableroView.resaltarTurno(partida.getTurnoActual().getJugadorEnTurno());
        ventana.mostrar(tableroView);

        ventana.getTurnoController().setPartida(partida, turnoModel);
        ventana.getTurnoController().actualizarTablero();
    }
}
