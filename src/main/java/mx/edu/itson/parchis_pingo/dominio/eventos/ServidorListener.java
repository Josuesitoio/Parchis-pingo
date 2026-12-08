package mx.edu.itson.parchis_pingo.dominio.eventos;

/** Lo implementa quien quiere enterarse de los cambios de una sala. */
public interface ServidorListener {
    void eventoSala(EventoSala evento);
}
