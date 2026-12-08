package mx.edu.itson.parchis_pingo.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorInvitado;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoPartida;
import mx.edu.itson.parchis_pingo.datos.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** CU6 Ejercer Turno: reglas de movimiento del parchís. */
class ServidorTurnoModelTest {

    private Partida partida;
    private Jugador rojo;
    private Jugador azul;
    private ServidorTurnoModel modelo;

    @BeforeEach
    void preparar() {
        ConfiguracionPartida cfg = new ConfiguracionPartida(4, "Rojo", "Clásico", true, true, 0);
        cfg.setCodigoSala("TEST" + System.nanoTime());
        Sala sala = new Sala(cfg);
        rojo = new JugadorAdmin(new Usuario("R", "r@t.mx", "1", "Rojo", "Zorro"), "Rojo");
        azul = new JugadorInvitado(new Usuario("A", "a@t.mx", "1", "Azul", "Buho"), "Azul");
        sala.agregarJugador(rojo);
        sala.agregarJugador(azul);
        partida = Partida.crear(sala);
        partida.iniciar();
        Map<Jugador, Integer> sorteo = new LinkedHashMap<>();
        sorteo.put(rojo, 6);
        sorteo.put(azul, 1);
        Turno turno = new Turno();
        turno.asignarPrimerTurno(sorteo);
        partida.setTurnoActual(turno);
        modelo = new ServidorTurnoModel(Connection.getInstancia(), partida);
    }

    /** Lanza el dado con el valor indicado (modo demostración). */
    private int lanzar(int valor) {
        partida.getDado().forzarSiguiente(valor);
        return modelo.lanzarDado();
    }

    private Ficha ficha(Jugador j, int id) { return j.getFichas().get(id - 1); }

    /** Progreso que deja a la ficha del color en la casilla absoluta indicada. */
    private int progresoEn(String color, int casilla) {
        return Math.floorMod(casilla - Tablero.casillaSalida(color), Tablero.TOTAL_CASILLAS);
    }

    @Test
    void soloSeSaleDeCasaConCinco() {
        lanzar(3);
        assertTrue(modelo.obtenerFichasMovibles(rojo, 3).isEmpty());
        assertFalse(modelo.tieneTiroExtra());
        modelo.pasarTurno();
        modelo.pasarTurno();

        assertEquals(5, lanzar(5));
        assertEquals(4, modelo.obtenerFichasMovibles(rojo, 5).size());
        ResultadoMovimiento r = modelo.moverFicha(ficha(rojo, 1), 5);
        assertTrue(r.isMovimientoValido());
        assertEquals(Tablero.casillaSalida("Rojo"), ficha(rojo, 1).getPosicion());
        assertFalse(r.isTurnoExtra());
    }

    @Test
    void caerSobreRivalLaRegresaACasa() {
        ficha(rojo, 1).moverA(10);
        ficha(azul, 1).moverA(progresoEn("Azul", 13));
        lanzar(2);
        ResultadoMovimiento r = modelo.moverFicha(ficha(rojo, 1), 2);
        assertTrue(r.isHuboCaptura());
        assertSame(ficha(azul, 1), r.getFichaCapturada());
        assertTrue(ficha(azul, 1).estaEnBase());
        assertEquals(13, ficha(rojo, 1).getPosicion());
    }

    @Test
    void enCasillaSeguraNoSeCome() {
        ficha(rojo, 1).moverA(4);
        ficha(azul, 1).moverA(progresoEn("Azul", 9));
        lanzar(4);
        ResultadoMovimiento r = modelo.moverFicha(ficha(rojo, 1), 4);
        assertFalse(r.isHuboCaptura());
        assertFalse(ficha(azul, 1).estaEnBase());
    }

    @Test
    void alSalirDeCasaSeComeALaRivalEnLaSalida() {
        ficha(azul, 1).moverA(progresoEn("Azul", Tablero.casillaSalida("Rojo")));
        lanzar(5);
        ResultadoMovimiento r = modelo.moverFicha(ficha(rojo, 2), 5);
        assertTrue(r.isHuboCaptura());
        assertTrue(ficha(azul, 1).estaEnBase());
    }

    @Test
    void dosFichasPropiasFormanBloqueoQueNadiePasa() {
        ficha(rojo, 1).moverA(10);
        ficha(rojo, 2).moverA(7);
        lanzar(3);
        assertTrue(modelo.moverFicha(ficha(rojo, 2), 3).isFormoBloqueo());

        // Turno de Azul: su ficha está 3 casillas antes del bloqueo y no puede pasarlo.
        assertSame(azul, modelo.pasarTurno());
        Ficha f = ficha(azul, 1);
        f.moverA(progresoEn("Azul", 8));
        lanzar(4);
        assertFalse(modelo.obtenerFichasMovibles(azul, 4).contains(f));
    }

    @Test
    void noSePuedeSalirSiLaSalidaTieneBloqueoPropio() {
        ficha(rojo, 1).moverA(0);
        ficha(rojo, 2).moverA(0);
        lanzar(5);
        List<Ficha> movibles = modelo.obtenerFichasMovibles(rojo, 5);
        assertFalse(movibles.contains(ficha(rojo, 3)));
        assertTrue(movibles.contains(ficha(rojo, 1)));
    }

    @Test
    void laMetaRequiereElNumeroExacto() {
        ficha(rojo, 1).moverA(53);
        lanzar(4);
        assertTrue(modelo.obtenerFichasMovibles(rojo, 4).isEmpty());
        modelo.pasarTurno();
        modelo.pasarTurno();

        lanzar(3);
        ResultadoMovimiento r = modelo.moverFicha(ficha(rojo, 1), 3);
        assertTrue(r.isLlegoAMeta());
        assertEquals(1, rojo.getFichasEnMeta());
    }

    @Test
    void unSeisDaTiroExtraYTresSeguidosHacenPerderElTurno() {
        ficha(rojo, 1).moverA(0);
        lanzar(6);
        assertTrue(modelo.moverFicha(ficha(rojo, 1), 6).isTurnoExtra());
        assertTrue(modelo.tieneTiroExtra());
        lanzar(6);
        assertTrue(modelo.moverFicha(ficha(rojo, 1), 6).isTurnoExtra());
        assertEquals(12, ficha(rojo, 1).getProgreso());

        lanzar(6);
        assertTrue(modelo.obtenerFichasMovibles(rojo, 6).isEmpty());
        assertFalse(modelo.tieneTiroExtra());
        assertTrue(ficha(rojo, 1).estaEnBase(), "la última ficha movida vuelve a casa");
        assertSame(azul, modelo.pasarTurno());
    }

    @Test
    void ganaQuienMeteSusCuatroFichas() {
        for (int i = 1; i <= 3; i++) {
            ficha(rojo, i).moverA(Tablero.PROGRESO_META);
        }
        rojo.setFichasEnMeta(3);
        ficha(rojo, 4).moverA(Tablero.PROGRESO_META - 1);
        lanzar(1);
        modelo.moverFicha(ficha(rojo, 4), 1);
        assertTrue(modelo.verificarGanador(rojo));
        assertEquals(EstadoPartida.FINALIZADA, partida.getEstado());
        assertSame(rojo, partida.getGanador());
        assertThrows(IllegalStateException.class, () -> lanzar(3));
    }

    @Test
    void noSePuedeMoverSinLanzarNiFichasAjenas() {
        assertThrows(IllegalStateException.class, () -> modelo.moverFicha(ficha(rojo, 1), 5));
        lanzar(5);
        assertThrows(IllegalStateException.class, () -> modelo.moverFicha(ficha(azul, 1), 5));
        assertThrows(IllegalStateException.class, () -> modelo.lanzarDado());
        assertThrows(IllegalStateException.class, () -> modelo.pasarTurno());
    }

    @Test
    void elTurnoAvanzaEnSentidoHorario() {
        Jugador verde = new JugadorInvitado(new Usuario("V", "v@t.mx", "1", "Verde", "Gato"), "Verde");
        Map<Jugador, Integer> sorteo = new LinkedHashMap<>();
        sorteo.put(azul, 2);
        sorteo.put(verde, 3);
        sorteo.put(rojo, 6);
        Turno turno = new Turno();
        turno.asignarPrimerTurno(sorteo);
        assertEquals(List.of(rojo, verde, azul), turno.getOrdenJugadores());
        assertSame(verde, turno.siguiente());
        assertSame(azul, turno.siguiente());
        assertSame(rojo, turno.siguiente());
    }
}
