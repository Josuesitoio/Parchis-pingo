package mx.edu.itson.parchis_pingo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Comprueba el estilo en capas leyendo los import de cada archivo:
 *
 * <pre>
 *  presentacion  →  negocio (solo interfaces I...)  y  dominio
 *  negocio       →  datos  y  dominio
 *  datos         →  dominio
 *  dominio       →  nada del proyecto fuera de dominio
 * </pre>
 * Además, ni negocio, ni datos, ni dominio pueden usar Swing/AWT. Las clases
 * de la raíz (Main, MainServidor, ParchisPinGoApplication) arman las capas y
 * pueden conocerlas todas.
 */
class ArquitecturaCapasTest {

    private static final Path FUENTES = Path.of("src/main/java/mx/edu/itson/parchis_pingo");
    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+);", Pattern.MULTILINE);
    private static final String BASE = "mx.edu.itson.parchis_pingo.";

    @Test
    void cadaCapaSoloUsaLaDeAbajo() throws IOException {
        List<String> violaciones = new ArrayList<>();
        try (Stream<Path> archivos = Files.walk(FUENTES)) {
            for (Path archivo : archivos.filter(p -> p.toString().endsWith(".java")).toList()) {
                String capa = capaDe(archivo);
                if (capa.isEmpty()) {
                    continue;                                     // raíz: arma las capas
                }
                Matcher m = IMPORT.matcher(Files.readString(archivo, StandardCharsets.UTF_8));
                while (m.find()) {
                    String importado = m.group(1);
                    if (!permitido(capa, importado)) {
                        violaciones.add(FUENTES.relativize(archivo) + " (" + capa + ") importa " + importado);
                    }
                }
            }
        }
        assertTrue(violaciones.isEmpty(), "Saltos de capa:\n" + String.join("\n", violaciones));
    }

    private static String capaDe(Path archivo) {
        Path relativo = FUENTES.relativize(archivo);
        return relativo.getNameCount() > 1 ? relativo.getName(0).toString() : "";
    }

    private static boolean permitido(String capa, String importado) {
        boolean interfazGrafica = importado.startsWith("javax.swing") || importado.startsWith("java.awt");
        if (!importado.startsWith(BASE)) {
            return capa.equals("presentacion") || !interfazGrafica;
        }
        String destino = importado.substring(BASE.length()).split("\\.")[0];
        String clase = importado.substring(importado.lastIndexOf('.') + 1);
        return switch (capa) {
            case "presentacion" -> destino.equals("presentacion") || destino.equals("dominio")
                    || (destino.equals("negocio") && clase.matches("I[A-Z]\\w*"));
            case "negocio" -> destino.equals("negocio") || destino.equals("datos") || destino.equals("dominio");
            case "datos" -> destino.equals("datos") || destino.equals("dominio");
            case "dominio" -> destino.equals("dominio");
            default -> false;
        };
    }
}
