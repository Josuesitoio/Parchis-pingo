package mx.edu.itson.parchis_pingo.dominio.entidades;

/** CU6: resultado de mover una ficha. */
public class ResultadoMovimiento {

    private final boolean movimientoValido;
    private final boolean huboCaptura;
    private final boolean formoBloqueo;
    private final boolean llegoAMeta;
    private final boolean turnoExtra;
    /** Ficha que se movió, de dónde salió (progreso) y la rival que regresó a su base. */
    private final Ficha ficha;
    private final int progresoInicial;
    private final Ficha fichaCapturada;

    public ResultadoMovimiento(boolean movimientoValido, boolean huboCaptura, boolean formoBloqueo,
                               boolean llegoAMeta, boolean turnoExtra,
                               Ficha ficha, int progresoInicial, Ficha fichaCapturada) {
        this.movimientoValido = movimientoValido;
        this.huboCaptura = huboCaptura;
        this.formoBloqueo = formoBloqueo;
        this.llegoAMeta = llegoAMeta;
        this.turnoExtra = turnoExtra;
        this.ficha = ficha;
        this.progresoInicial = progresoInicial;
        this.fichaCapturada = fichaCapturada;
    }

    public boolean isMovimientoValido() { return movimientoValido; }
    public boolean isHuboCaptura() { return huboCaptura; }
    public boolean isFormoBloqueo() { return formoBloqueo; }
    public boolean isLlegoAMeta() { return llegoAMeta; }
    public boolean isTurnoExtra() { return turnoExtra; }
    public Ficha getFicha() { return ficha; }
    public int getProgresoInicial() { return progresoInicial; }
    public Ficha getFichaCapturada() { return fichaCapturada; }
}
