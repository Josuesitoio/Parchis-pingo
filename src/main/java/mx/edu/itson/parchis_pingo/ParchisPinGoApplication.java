package mx.edu.itson.parchis_pingo;

import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.negocio.FireBaseAuthModel;
import mx.edu.itson.parchis_pingo.negocio.IAuthModel;
import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.RedInicioModel;
import mx.edu.itson.parchis_pingo.negocio.ServidorPartidaModel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Punto de entrada de la versión web. Igual que Main en Swing, es el único
 * lugar que conoce las tres capas: crea la de datos y la de negocio, y Spring
 * le entrega las interfaces de negocio al controlador web (presentación).
 */
@SpringBootApplication
public class ParchisPinGoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParchisPinGoApplication.class, args);
    }

    // ---- Capa de datos ----
    @Bean
    public Connection conexion() { return Connection.getInstancia(); }

    // ---- Capa de negocio ----
    @Bean
    public IAuthModel authModel(Connection conexion) { return new FireBaseAuthModel(conexion); }

    @Bean
    public IInicioModel inicioModel(Connection conexion) { return new RedInicioModel(conexion); }

    @Bean
    public IPartidaModel partidaModel(Connection conexion) { return new ServidorPartidaModel(conexion); }
}
