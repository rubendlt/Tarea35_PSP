import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Tarea35 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Introduce el nombre o símbolo de la criptomoneda: ");
        String query = scanner.nextLine().trim();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.coinlore.net/api/tickers/"))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String json = response.body();

            String regex = "\\{[^\\{]*?\"(symbol|name)\":\"" + query + "\".*?\\}";
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(json);

            if (matcher.find()) {
                String block = matcher.group();

                String nombre = extraer(block, "name");
                String simbolo = extraer(block, "symbol");
                String precio = extraer(block, "price_usd");
                String rank = extraer(block, "rank");
                String var24h = extraer(block, "percent_change_24h");

                double cambio = Double.parseDouble(var24h);
                String indicador = (cambio >= 0) ? "(+)" : "(-)";
                String color = (cambio >= 0) ? "\u001B[32m" : "\u001B[31m";
                String reset = "\u001B[0m";

                System.out.println("\nNombre: " + nombre + " (" + simbolo + ")");
                System.out.println("Precio: " + precio + " USD");
                System.out.println("Ranking: " + rank);
                System.out.println("Variación 24h: " + color + indicador + " " + var24h + "%" + reset);
            } else {
                System.out.println("Moneda no encontrada.");
            }

        } catch (Exception e) {
            System.out.println("Error en la conexión.");
        }
    }

    private static String extraer(String json, String clave) {
        Pattern p = Pattern.compile("\"" + clave + "\":\\s*\"?([^,\"}]+)\"?");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1).trim() : "N/A";
    }
}