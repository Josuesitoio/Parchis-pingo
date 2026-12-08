package mx.edu.itson.parchis_pingo.dominio.entidades;

/**
 * CU2 Registrarse como Jugador. Cuenta registrada en el sistema.
 * El avatar se guarda como el nombre de uno de los avatares predefinidos.
 */
public class Usuario {

    private String idUsuario;
    private String email;
    private String password;
    private String nombreUsuario;
    private String avatar;

    public Usuario(String idUsuario, String email, String password, String nombreUsuario, String avatar) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.password = password;
        this.nombreUsuario = nombreUsuario;
        this.avatar = avatar;
    }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}
