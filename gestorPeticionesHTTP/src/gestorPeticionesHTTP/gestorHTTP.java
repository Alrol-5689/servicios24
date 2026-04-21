package gestorPeticionesHTTP;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class gestorHTTP {

    // Paso 1: obtener cookies de la web
    public static String obtenerCookies() throws Exception {

        URL url = new URL("https://dle.rae.es/");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("GET");
        con.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/122 Safari/537.36");
        con.setRequestProperty("Accept-Language", "es-ES,es;q=0.9");

        con.getResponseCode();

        Map<String, List<String>> headers = con.getHeaderFields();
        List<String> cookies = headers.get("Set-Cookie");

        StringBuilder cookieFinal = new StringBuilder();
        if (cookies != null) {
            for (String cookie : cookies) {
                cookieFinal.append(cookie.split(";")[0]).append("; ");
            }
        }

        con.disconnect();
        return cookieFinal.toString();
    }

    // Paso 2: hacer la petición real con cookies
    public static String descargarPaginaRAE(String palabra, String cookies) throws Exception {

        String urlStr = "https://dle.rae.es/" +
                URLEncoder.encode(palabra, StandardCharsets.UTF_8);

        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("GET");

        con.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/122 Safari/537.36");
        con.setRequestProperty("Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
        con.setRequestProperty("Accept-Language", "es-ES,es;q=0.9");
        con.setRequestProperty("Referer", "https://www.google.com/");
        con.setRequestProperty("Cookie", cookies);

        BufferedReader br = new BufferedReader(
                new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));

        String linea;
        StringBuilder html = new StringBuilder();

        while ((linea = br.readLine()) != null) {
            html.append(linea).append("\n");
        }

        br.close();
        con.disconnect();

        return html.toString();
    }

    public static void escribirArchivo(String ruta, String contenido) throws Exception {
        Files.writeString(Path.of(ruta), contenido);
    }

    public static void main(String[] args) {
        try {
            String palabra = "tiburón";

            // Obtener cookies
            String cookies = obtenerCookies();

            // Descargar página con cookies
            String html = descargarPaginaRAE(palabra, cookies);

            // Guardar archivo
            escribirArchivo("C:\\Users\\yo\\Desktop\\Navazo\\tiburon.html", html);

            System.out.println("Descarga completada");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
