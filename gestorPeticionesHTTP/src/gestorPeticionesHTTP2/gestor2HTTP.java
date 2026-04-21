package gestorPeticionesHTTP2;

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

public class gestor2HTTP {

    // 1️⃣ Entrar a IMDb para obtener cookies
    public static String obtenerCookies() throws Exception {

        URL url = new URL("https://www.imdb.com/");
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

    // 2️⃣ Buscar película enviando cookies
    public static String buscarPelicula(String titulo, String cookies) throws Exception {

        String texto = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
        String urlStr = "https://www.imdb.com/find?q=" + texto;

        URL url = new URL(urlStr);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();

        con.setRequestMethod("GET");

        con.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/122 Safari/537.36");
        con.setRequestProperty("Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
        con.setRequestProperty("Accept-Language", "es-ES,es;q=0.9");
        con.setRequestProperty("Referer", "https://www.google.com/");
        con.setRequestProperty("Connection", "keep-alive");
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

    public static void main(String[] args) {
        try {

            // Paso 1: cookies
            String cookies = obtenerCookies();

            // Paso 2: búsqueda IMDb
            String html = buscarPelicula("Tiburón", cookies);

            // Guardar archivo
            Files.writeString(Path.of("C:\\Users\\yo\\Desktop\\Navazo\\tiburon_movie.html"), html);

            System.out.println("Descarga IMDb completada");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}