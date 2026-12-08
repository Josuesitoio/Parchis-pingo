package mx.edu.itson.parchis_pingo.presentacion.web;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import mx.edu.itson.parchis_pingo.negocio.IAuthModel;
import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.ITurnoModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorInvitado;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.SolicitudInicio;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoPartida;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoRespuesta;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Capa de PRESENTACIÓN web: recibe las peticiones HTTP del navegador y las
 * traduce a llamadas a la capa de negocio (solo por sus interfaces).
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GameApiController {

    private final IAuthModel authModel;
    private final IInicioModel inicioModel;
    private final IPartidaModel partidaModel;

    /** Spring entrega los modelos que se crean en ParchisPinGoApplication. */
    public GameApiController(IAuthModel authModel, IInicioModel inicioModel, IPartidaModel partidaModel) {
        this.authModel = authModel;
        this.inicioModel = inicioModel;
        this.partidaModel = partidaModel;
    }

    /** CU6: permite fijar el valor del dado para demostraciones (application.properties). */
    @Value("${parchis.modo-demo:false}")
    private boolean modoDemo;

    // ==========================================
    // AUTENTICACIÓN
    // ==========================================

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Ingresa correo y contraseña."));
        }

        if (authModel.verificarDisponibilidad(email)) {
            return ResponseEntity.status(401).body(Map.of("success", false, "error", "El correo no está registrado."));
        }

        if (!authModel.validarCredenciales(email, password.trim())) {
            return ResponseEntity.status(401).body(Map.of("success", false, "error", "Contraseña incorrecta."));
        }
        Usuario usuario = authModel.obtenerUsuario(email);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("usuario", mapUsuario(usuario));
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/auth/registro")
    public ResponseEntity<Map<String, Object>> registro(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        String nombreUsuario = body.get("nombreUsuario");
        String avatar = body.getOrDefault("avatar", "Zorro");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()
                || nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Completa todos los campos obligatorios."));
        }

        Usuario nuevo = new Usuario(null, email.trim(), password.trim(), nombreUsuario.trim(), avatar);
        if (!authModel.crearPerfil(nuevo)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "El correo ya está registrado."));
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("usuario", mapUsuario(nuevo));
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/auth/recuperar")
    public ResponseEntity<Map<String, Object>> recuperar(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || !authModel.enviarCodigoRecuperacion(email)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "El correo no existe."));
        }

        String codigo = authModel.getUltimoCodigoEnviado();

        return ResponseEntity.ok(Map.of("success", true, "codigoSimulado", codigo,
                "mensaje", "Código generado (simulado): " + codigo));
    }

    @PostMapping("/auth/restablecer")
    public ResponseEntity<Map<String, Object>> restablecer(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String codigo = body.get("codigo");
        String nuevaPassword = body.get("nuevaPassword");

        if (email == null || codigo == null || nuevaPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Faltan datos."));
        }

        if (!authModel.restablecerContrasena(email, codigo.trim(), nuevaPassword.trim())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Código incorrecto o vencido."));
        }
        return ResponseEntity.ok(Map.of("success", true, "mensaje", "Contraseña restablecida con éxito."));
    }

    // ==========================================
    // SALAS (CU1, CU4, CU5)
    // ==========================================

    @PostMapping("/salas")
    public ResponseEntity<Map<String, Object>> crearSala(@RequestBody Map<String, Object> body) {
        String hostEmail = (String) body.get("hostEmail");
        String color = (String) body.getOrDefault("color", "Rojo");
        int numJugadores = Integer.parseInt(body.getOrDefault("numJugadores", 4).toString());
        String modoJuego = (String) body.getOrDefault("modoJuego", "Clásico");
        boolean reglasBarrera = Boolean.parseBoolean(body.getOrDefault("reglasBarrera", true).toString());
        boolean reglasCaptura = Boolean.parseBoolean(body.getOrDefault("reglasCaptura", true).toString());
        double apuesta = Double.parseDouble(body.getOrDefault("apuesta", 0.0).toString());

        Usuario hostUsuario = authModel.obtenerUsuario(hostEmail);
        if (hostUsuario == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Usuario host no encontrado."));
        }

        String codigoSala = inicioModel.generarCodigoSala();
        ConfiguracionPartida config = new ConfiguracionPartida(numJugadores, color, modoJuego, reglasBarrera, reglasCaptura, apuesta);
        config.setCodigoSala(codigoSala);
        if (!inicioModel.crearSala(config)) {
            return ResponseEntity.status(503).body(Map.of("success", false, "error", "Error de conexión, intente de nuevo."));
        }

        Sala sala = inicioModel.obtenerSala(codigoSala);
        JugadorAdmin hostJugador = new JugadorAdmin(hostUsuario, color);
        hostJugador.setListo(true);
        sala.agregarJugador(hostJugador);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("codigoSala", codigoSala);
        resp.put("sala", mapSala(sala));
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/salas/{codigo}")
    public ResponseEntity<Map<String, Object>> obtenerSala(@PathVariable String codigo) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Sala no encontrada."));
        }
        return ResponseEntity.ok(Map.of("success", true, "sala", mapSala(sala)));
    }

    @PostMapping("/salas/{codigo}/unirse")
    public ResponseEntity<Map<String, Object>> unirseSala(@PathVariable String codigo, @RequestBody Map<String, String> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "El código de sala no existe."));
        }

        String email = body.get("email");
        Usuario usuario = authModel.obtenerUsuario(email);
        if (usuario == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Usuario no encontrado."));
        }

        // Si ya está en la sala (p. ej. recargó la página a mitad de la partida), se reconecta.
        for (Jugador j : sala.getJugadores()) {
            if (j.getIdJugador().equals(usuario.getIdUsuario())) {
                return ResponseEntity.ok(Map.of("success", true, "sala", mapSala(sala), "jugador", mapJugador(j),
                        "reconectado", true));
            }
        }

        if (sala.estaLlena()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "La sala ya está llena."));
        }

        if (sala.getEstado() == EstadoSala.EN_JUEGO) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "La partida ya inició."));
        }

        String color = body.getOrDefault("color", "Azul");
        JugadorInvitado invitado = new JugadorInvitado(usuario, color);
        invitado.setListo(false);
        boolean agregado = sala.agregarJugador(invitado);

        if (!agregado) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "No fue posible unirse a la sala."));
        }

        return ResponseEntity.ok(Map.of("success", true, "sala", mapSala(sala), "jugador", mapJugador(invitado)));
    }

    @PostMapping("/salas/{codigo}/toggle-listo")
    public ResponseEntity<Map<String, Object>> toggleListo(@PathVariable String codigo, @RequestBody Map<String, String> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Sala no encontrada."));
        }

        String idJugador = body.get("idJugador");
        for (Jugador j : sala.getJugadores()) {
            if (j.getIdJugador().equals(idJugador)) {
                j.setListo(!j.isListo());
                return ResponseEntity.ok(Map.of("success", true, "listo", j.isListo(), "sala", mapSala(sala)));
            }
        }

        return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Jugador no encontrado en la sala."));
    }

    @PostMapping("/salas/{codigo}/solicitar-inicio")
    public ResponseEntity<Map<String, Object>> solicitarInicio(@PathVariable String codigo, @RequestBody Map<String, String> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Sala no encontrada."));
        }

        if (sala.getJugadores().size() < 2) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Se necesitan al menos 2 jugadores para iniciar."));
        }

        SolicitudInicio solicitud = new SolicitudInicio(20, sala.getJugadores());
        // El host que solicita ya está listo
        String idJugador = body.get("idJugador");
        if (idJugador != null) {
            solicitud.registrarRespuesta(idJugador, EstadoRespuesta.LISTO);
        }
        sala.setSolicitudInicio(solicitud);

        return ResponseEntity.ok(Map.of("success", true, "solicitud", mapSolicitud(solicitud), "sala", mapSala(sala)));
    }

    @PostMapping("/salas/{codigo}/responder-solicitud")
    public ResponseEntity<Map<String, Object>> responderSolicitud(@PathVariable String codigo, @RequestBody Map<String, Object> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Sala no encontrada."));
        }

        SolicitudInicio solicitud = sala.getSolicitudInicio();
        if (solicitud == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "No hay solicitud activa."));
        }

        String idJugador = (String) body.get("idJugador");
        boolean acepto = Boolean.parseBoolean(body.getOrDefault("acepto", true).toString());

        EstadoRespuesta estadoResp = acepto ? EstadoRespuesta.LISTO : EstadoRespuesta.NO_LISTO;
        solicitud.registrarRespuesta(idJugador, estadoResp);

        for (Jugador j : sala.getJugadores()) {
            if (j.getIdJugador().equals(idJugador)) {
                j.setListo(acepto);
            }
        }

        return ResponseEntity.ok(Map.of("success", true, "solicitud", mapSolicitud(solicitud), "sala", mapSala(sala)));
    }

    @PostMapping("/salas/{codigo}/iniciar-partida")
    public ResponseEntity<Map<String, Object>> iniciarPartida(@PathVariable String codigo) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Sala no encontrada."));
        }

        synchronized (sala) {
            // Si la partida ya se creó (p. ej. doble clic o polling), devolver la existente.
            if (sala.getPartida() != null) {
                return ResponseEntity.ok(Map.of("success", true, "partida", mapPartida(sala.getPartida()), "sala", mapSala(sala)));
            }

            String error = partidaModel.validarRequisitosInicio(sala);
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", error));
            }

            Partida partida = partidaModel.crearPartida(sala);
            partidaModel.sortearPrimerTurno(partida);

            return ResponseEntity.ok(Map.of("success", true, "partida", mapPartida(partida), "sala", mapSala(sala)));
        }
    }

    // ==========================================
    // PARTIDA (CU6 - EJERCER TURNO)
    // ==========================================

    /** FLUJO LANZAR DADO: el jugador en turno lanza; si no puede mover, termina su turno. */
    @PostMapping("/salas/{codigo}/lanzar-dado")
    public ResponseEntity<Map<String, Object>> lanzarDado(@PathVariable String codigo, @RequestBody Map<String, Object> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null || sala.getPartida() == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Partida no encontrada."));
        }

        Partida partida = sala.getPartida();
        synchronized (partida) {
            String error = validarJugadorEnTurno(partida, texto(body.get("idJugador")));
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", error));
            }
            if (modoDemo && body.get("valorDemo") != null) {
                partida.getDado().forzarSiguiente(entero(body.get("valorDemo")));
            }

            ITurnoModel turnoModel = partidaModel.crearTurnoModel(partida);
            Jugador jugador = partida.getTurnoActual().getJugadorEnTurno();
            int valor;
            List<Ficha> movibles;
            try {
                valor = turnoModel.lanzarDado();
                movibles = turnoModel.obtenerFichasMovibles(jugador, valor);
                if (movibles.isEmpty()) {
                    manejarFinTurno(turnoModel, jugador, null);
                }
            } catch (IllegalStateException ex) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", ex.getMessage()));
            }

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("valorDado", valor);
            resp.put("movibles", movibles.stream().map(Ficha::getIdFicha).toList());
            resp.put("partida", mapPartida(partida));
            return ResponseEntity.ok(resp);
        }
    }

    /** FLUJO MOVER FICHA: mueve la ficha elegida con el valor pendiente del dado. */
    @PostMapping("/salas/{codigo}/mover-ficha")
    public ResponseEntity<Map<String, Object>> moverFicha(@PathVariable String codigo, @RequestBody Map<String, Object> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null || sala.getPartida() == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Partida no encontrada."));
        }

        Partida partida = sala.getPartida();
        synchronized (partida) {
            String error = validarJugadorEnTurno(partida, texto(body.get("idJugador")));
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", error));
            }

            Turno turno = partida.getTurnoActual();
            Jugador jugador = turno.getJugadorEnTurno();
            int idFicha = entero(body.get("idFicha"));
            Ficha ficha = jugador.getFichas().stream().filter(f -> f.getIdFicha() == idFicha).findFirst().orElse(null);

            ITurnoModel turnoModel = partidaModel.crearTurnoModel(partida);
            ResultadoMovimiento resultado;
            try {
                resultado = turnoModel.moverFicha(ficha, turno.getValorDado());
                manejarFinTurno(turnoModel, jugador, resultado);
            } catch (IllegalStateException ex) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", ex.getMessage()));
            }

            Map<String, Object> res = new LinkedHashMap<>();
            res.put("movimientoValido", resultado.isMovimientoValido());
            res.put("huboCaptura", resultado.isHuboCaptura());
            res.put("formoBloqueo", resultado.isFormoBloqueo());
            res.put("llegoAMeta", resultado.isLlegoAMeta());
            res.put("turnoExtra", resultado.isTurnoExtra() && partida.estaEnCurso());
            res.put("idFicha", resultado.getFicha().getIdFicha());
            res.put("progresoInicial", resultado.getProgresoInicial());

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("resultado", res);
            resp.put("partida", mapPartida(partida));
            return ResponseEntity.ok(resp);
        }
    }

    @PostMapping("/salas/{codigo}/pasar-turno")
    public ResponseEntity<Map<String, Object>> pasarTurno(@PathVariable String codigo, @RequestBody Map<String, Object> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala == null || sala.getPartida() == null) {
            return ResponseEntity.status(404).body(Map.of("success", false, "error", "Partida no encontrada."));
        }

        Partida partida = sala.getPartida();
        synchronized (partida) {
            String error = validarJugadorEnTurno(partida, texto(body.get("idJugador")));
            if (error != null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", error));
            }
            try {
                partidaModel.crearTurnoModel(partida).pasarTurno();
            } catch (IllegalStateException ex) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", ex.getMessage()));
            }
            return ResponseEntity.ok(Map.of("success", true, "partida", mapPartida(partida)));
        }
    }

    /** FLUJO FIN DE TURNO: ¿ganó?, ¿tiene tiro extra?, si no, el turno pasa al siguiente. */
    private void manejarFinTurno(ITurnoModel turnoModel, Jugador jugador, ResultadoMovimiento resultado) {
        if (turnoModel.verificarGanador(jugador)) {
            return;
        }
        boolean turnoExtra = resultado != null ? resultado.isTurnoExtra() : turnoModel.tieneTiroExtra();
        if (!turnoExtra) {
            turnoModel.pasarTurno();
        }
    }

    @PostMapping("/salas/{codigo}/salir")
    public ResponseEntity<Map<String, Object>> salirSala(@PathVariable String codigo, @RequestBody Map<String, String> body) {
        Sala sala = partidaModel.obtenerSala(codigo);
        if (sala != null) {
            String idJugador = body.get("idJugador");
            if (idJugador != null) {
                sala.removerJugador(idJugador);
                Partida partida = sala.getPartida();
                if (partida != null) {
                    partidaModel.abandonarPartida(partida, idJugador);
                }
            }
        }
        return ResponseEntity.ok(Map.of("success", true));
    }

    private String validarJugadorEnTurno(Partida partida, String idJugador) {
        if (partida.getEstado() != EstadoPartida.EN_CURSO) {
            return "La partida ya terminó.";
        }
        Jugador enTurno = partida.getTurnoActual() != null ? partida.getTurnoActual().getJugadorEnTurno() : null;
        if (enTurno == null || idJugador == null || !enTurno.getIdJugador().equals(idJugador)) {
            return "No es tu turno.";
        }
        return null;
    }

    private static String texto(Object valor) {
        return valor == null ? null : valor.toString();
    }

    private static int entero(Object valor) {
        try {
            return Integer.parseInt(String.valueOf(valor));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    // ==========================================
    // HELPERS DE SERIALIZACIÓN
    // ==========================================

    private Map<String, Object> mapUsuario(Usuario u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idUsuario", u.getIdUsuario());
        m.put("email", u.getEmail());
        m.put("nombreUsuario", u.getNombreUsuario());
        m.put("avatar", u.getAvatar());
        return m;
    }

    private Map<String, Object> mapJugador(Jugador j) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idJugador", j.getIdJugador());
        m.put("nombreUsuario", j.getNombreUsuario());
        m.put("avatar", j.getAvatar());
        m.put("color", j.getColor());
        m.put("listo", j.isListo());
        m.put("conectado", j.isConectado());
        m.put("esHost", j.esHost());
        m.put("fichasEnMeta", j.getFichasEnMeta());

        List<Map<String, Object>> fichas = j.getFichas().stream().map(f -> {
            Map<String, Object> fm = new LinkedHashMap<>();
            fm.put("idFicha", f.getIdFicha());
            fm.put("color", f.getColor());
            fm.put("estado", f.getEstado());
            fm.put("posicion", f.getPosicion());
            fm.put("progreso", f.getProgreso());
            return fm;
        }).collect(Collectors.toList());
        m.put("fichas", fichas);

        return m;
    }

    private Map<String, Object> mapSolicitud(SolicitudInicio s) {
        if (s == null) return null;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("idSolicitud", s.getIdSolicitud());
        m.put("timeoutSegundos", s.getTimeoutSegundos());
        m.put("segundosRestantes", s.segundosRestantes());
        m.put("haExpirado", s.haExpirado());
        m.put("estaTotalmenteAceptada", s.estaTotalmenteAceptada());
        m.put("hayRechazo", s.hayRechazo());
        m.put("estados", s.getEstados());
        return m;
    }

    private Map<String, Object> mapSala(Sala s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("codigoSala", s.getCodigoSala());
        m.put("capacidad", s.getCapacidad());
        m.put("estado", s.getEstado().name());
        m.put("estaListaParaIniciar", s.estaListaParaIniciar());
        m.put("estanTodosListos", s.estanTodosListos());
        m.put("estaLlena", s.estaLlena());

        List<Map<String, Object>> jugadores = s.getJugadores().stream()
                .map(this::mapJugador)
                .collect(Collectors.toList());
        m.put("jugadores", jugadores);

        if (s.getConfiguracion() != null) {
            Map<String, Object> cfg = new LinkedHashMap<>();
            cfg.put("numJugadores", s.getConfiguracion().getNumJugadores());
            cfg.put("colorInicial", s.getConfiguracion().getColorInicial());
            cfg.put("modoJuego", s.getConfiguracion().getModoJuego());
            cfg.put("reglasBarrera", s.getConfiguracion().isReglasBarrera());
            cfg.put("reglasCaptura", s.getConfiguracion().isReglasCaptura());
            cfg.put("apuesta", s.getConfiguracion().getApuesta());
            m.put("configuracion", cfg);
        }

        m.put("solicitudInicio", mapSolicitud(s.getSolicitudInicio()));
        m.put("partidaIniciada", s.getPartida() != null);
        if (s.getPartida() != null) {
            m.put("partida", mapPartida(s.getPartida()));
        }
        return m;
    }

    private Map<String, Object> mapPartida(Partida p) {
        synchronized (p) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("idPartida", p.getIdPartida());
            m.put("codigoSala", p.getCodigoSala());
            m.put("estado", p.getEstado().name());
            m.put("resultadosSorteo", p.getResultadosSorteo());
            m.put("reglasBarrera", p.isReglasBarrera());
            m.put("reglasCaptura", p.isReglasCaptura());
            m.put("ultimoValorDado", p.getUltimoValorDado());
            m.put("totalTiros", p.getTotalTiros());
            m.put("eventos", p.getEventos());
            m.put("totalEventos", p.getTotalEventos());
            m.put("modoDemo", modoDemo);
            m.put("ganador", p.getGanador() != null ? mapJugador(p.getGanador()) : null);

            Turno turno = p.getTurnoActual();
            if (turno != null) {
                ITurnoModel turnoModel = partidaModel.crearTurnoModel(p);
                Jugador enTurno = turno.getJugadorEnTurno();
                Map<String, Object> t = new LinkedHashMap<>();
                t.put("numeroTurno", turno.getNumeroTurno());
                t.put("jugadorEnTurno", enTurno != null ? mapJugador(enTurno) : null);
                t.put("valorDado", turno.getValorDado());
                t.put("tirosSeguidos", turno.getTirosSeguidos());
                t.put("tiroExtra", turnoModel.tieneTiroExtra());
                t.put("movibles", turno.hayMovimientoPendiente()
                        ? turnoModel.obtenerFichasMovibles(enTurno, turno.getValorDado()).stream().map(Ficha::getIdFicha).toList()
                        : List.of());
                t.put("orden", turno.getOrdenJugadores().stream().map(Jugador::getIdJugador).toList());
                m.put("turno", t);
            }

            List<Map<String, Object>> jugadores = p.getJugadores().stream()
                    .map(this::mapJugador)
                    .collect(Collectors.toList());
            m.put("jugadores", jugadores);

            return m;
        }
    }
}
