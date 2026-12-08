package mx.edu.itson.parchis_pingo.presentacion.red;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import mx.edu.itson.parchis_pingo.negocio.RedTurnoModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoPartida;
import mx.edu.itson.parchis_pingo.datos.red.ClienteRed;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Servidor de sockets con clientes reales conectados por TCP (localhost). */
class ServidorParchisTest {

    private static int puerto;

    @BeforeAll
    static void arrancarServidor() throws Exception {
        try (ServerSocket libre = new ServerSocket(0)) {
            puerto = libre.getLocalPort();
        }
        Thread servidor = new Thread(() -> {
            try {
                mx.edu.itson.parchis_pingo.MainServidor.main(new String[]{String.valueOf(puerto), "demo"});
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        servidor.setDaemon(true);
        servidor.start();
        Thread.sleep(300);
    }

    @Test
    void unClienteDeTextoRecibeErrorConComandoDesconocido() throws Exception {
        // Igual que Cliente2 del manual: escribir una línea y leer la respuesta.
        try (Socket socket = new Socket("localhost", puerto)) {
            Scanner entrada = new Scanner(socket.getInputStream(), StandardCharsets.UTF_8);
            PrintWriter salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            salida.println("HOLA");
            assertEquals("ERROR HOLA comando desconocido", entrada.nextLine());
            salida.println("LANZAR");
            assertEquals("ERROR LANZAR No estas en ninguna sala.", entrada.nextLine());
            salida.println("CREAR dos Rojo");
            assertEquals("ERROR CREAR Primero envia ENTRAR nombre avatar.", entrada.nextLine());
            salida.println("ENTRAR Prueba Zorro");
            assertTrue(entrada.nextLine().startsWith("OK ENTRAR "));
            salida.println("CREAR dos Rojo");
            assertEquals("ERROR CREAR numeros invalidos", entrada.nextLine());
        }
    }

    @Test
    void cuatroJugadoresJueganUnaPartidaCompletaPorSockets() throws Exception {
        String[] nombres = {"Ana", "Beto", "Carla", "Dani"};
        String[] colores = {"Rojo", "Verde", "Amarillo", "Azul"};
        List<ClienteRed> clientes = new ArrayList<>();
        for (String nombre : nombres) {
            ClienteRed c = new ClienteRed();
            c.conectar("localhost", puerto, new Usuario(nombre, "", "", nombre, "Zorro"));
            clientes.add(c);
        }
        String codigo = clientes.get(0).pedir("CREAR 4 Rojo");
        for (int i = 1; i < 4; i++) {
            clientes.get(i).pedir("UNIRSE " + codigo + " " + colores[i]);
            clientes.get(i).pedir("LISTO");
        }
        assertThrows(IllegalStateException.class, () -> clientes.get(1).pedir("INICIAR"),
                "solo el anfitrion puede iniciar");
        clientes.get(0).pedir("INICIAR");
        esperar(() -> clientes.stream().allMatch(c -> c.getPartida() != null));

        // Cada jugador usa RedTurnoModel con la MISMA lógica del TurnoController:
        // lanzar → fichas movibles → mover → ¿ganó? → ¿tiro extra? → pasar turno.
        Partida copiaAna = clientes.get(0).getPartida();
        int acciones = 0;
        while (copiaAna.estaEnCurso() && acciones < 5000) {
            String idEnTurno = copiaAna.getTurnoActual().getJugadorEnTurno().getIdJugador();
            ClienteRed c = clientes.stream().filter(x -> x.getIdJugadorLocal().equals(idEnTurno)).findFirst().orElseThrow();
            RedTurnoModel modelo = new RedTurnoModel(c);
            Jugador yo = c.getJugadorLocal();
            int valor = modelo.lanzarDado();
            List<Ficha> movibles = modelo.obtenerFichasMovibles(yo, valor);
            ResultadoMovimiento r = null;
            if (!movibles.isEmpty()) {
                Ficha masAvanzada = movibles.stream().max((a, b) -> a.getProgreso() - b.getProgreso()).get();
                r = modelo.moverFicha(masAvanzada, valor);
            }
            if (!modelo.verificarGanador(yo)) {
                boolean extra = r != null ? r.isTurnoExtra() : modelo.tieneTiroExtra();
                if (!extra) {
                    modelo.pasarTurno();
                }
            }
            acciones++;
            int total = c.getPartida().getTotalEventos();
            esperar(() -> clientes.stream().allMatch(x -> x.getPartida().getTotalEventos() >= total));
        }

        assertEquals(EstadoPartida.FINALIZADA, copiaAna.getEstado(), "la partida debe terminar");
        Jugador ganador = copiaAna.getGanador();
        assertNotNull(ganador);
        assertEquals(4, ganador.getFichasEnMeta());
        // Todas las copias (una por computadora) quedaron iguales.
        for (ClienteRed c : clientes) {
            assertEquals(ganador.getIdJugador(), c.getPartida().getGanador().getIdJugador());
            for (Jugador j : c.getPartida().getJugadores()) {
                Jugador deAna = copiaAna.getJugadores().stream()
                        .filter(x -> x.getIdJugador().equals(j.getIdJugador())).findFirst().orElseThrow();
                assertEquals(progresos(deAna), progresos(j));
            }
        }
        System.out.println("Partida en red terminada en " + acciones + " jugadas. Gano " + ganador.getNombreUsuario());
        clientes.forEach(ClienteRed::cerrar);
    }

    private static List<Integer> progresos(Jugador j) {
        return j.getFichas().stream().map(Ficha::getProgreso).toList();
    }

    private static void esperar(java.util.function.BooleanSupplier condicion) throws InterruptedException {
        long limite = System.currentTimeMillis() + 3000;
        while (!condicion.getAsBoolean()) {
            if (System.currentTimeMillis() > limite) {
                throw new AssertionError("Los clientes no recibieron el estado a tiempo");
            }
            Thread.sleep(5);
        }
    }
}
