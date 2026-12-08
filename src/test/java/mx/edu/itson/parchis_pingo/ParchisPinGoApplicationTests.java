package mx.edu.itson.parchis_pingo;

import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorInvitado;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoPartida;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ParchisPinGoApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void testCreacionSalaYPartida() {
        Usuario usuarioAdmin = new Usuario("u1", "admin@test.com", "pass", "Admin", "avatar1.png");
        JugadorAdmin admin = new JugadorAdmin(usuarioAdmin, "Rojo");
        admin.setListo(true);

        ConfiguracionPartida config = new ConfiguracionPartida(4, "Rojo", "Clasico", true, true, 0.0);
        config.setCodigoSala("SALA1");
        Sala sala = new Sala(config);
        sala.agregarJugador(admin);

        Usuario usuarioInvitado = new Usuario("u2", "invitado@test.com", "pass", "Invitado", "avatar2.png");
        JugadorInvitado invitado = new JugadorInvitado(usuarioInvitado, "Azul");
        invitado.setListo(true);
        sala.agregarJugador(invitado);

        assertEquals(2, sala.getJugadores().size());
        assertTrue(sala.estaListaParaIniciar());

        Partida partida = Partida.crear(sala);
        assertNotNull(partida);
        assertEquals(EstadoPartida.CREADA, partida.getEstado());
        partida.iniciar();
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstado());
    }

}
