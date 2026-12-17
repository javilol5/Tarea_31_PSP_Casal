package javier.casal;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;


public class Inspector {

    // Requisito técnico: constante de inspección
    private static final int BUFFER_INSPECCION = 512;
    private static final int TIMEOUT_SEGUNDOS = 4;
    private static final String ARCHIVO_SALIDA = "pagina.html";

    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RESET = "\u001B[0m";

    public static void main(String[] args) {
        System.out.println("=== Inspector de URLs HTTP ===");
        System.out.println("BUFFER_INSPECCION: " + BUFFER_INSPECCION);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Introduce una URL (ej. https://www.google.es): ");
        String urlEntrada = scanner.nextLine().trim();

        if (urlEntrada.isEmpty()) {
            System.out.println("Error: No se ha introducido ninguna URL.");
            scanner.close();
            return;
        }

        URI uri;
        try {
            uri = URI.create(urlEntrada);
            if (uri.getScheme() == null || uri.getHost() == null) {
                System.out.println(RED + "Error:" + RESET + " La URL no tiene un formato válido (asegúrate de incluir http:// o https://).");
                scanner.close();
                return;
            }
        } catch (IllegalArgumentException e) {
            System.out.println(RED + "Error:" + RESET + " La URL está mal escrita y no se puede interpretar.");
            scanner.close();
            return;
        }

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(TIMEOUT_SEGUNDOS))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(TIMEOUT_SEGUNDOS))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int codigoEstado = response.statusCode();
            String significado = clasificarCodigoEstado(codigoEstado);
            String cuerpo = response.body() != null ? response.body() : "";
            int numCaracteres = cuerpo.length();

            System.out.println("\n--- Resultado de la petición ---");
            System.out.println("Código de estado: " + RED + codigoEstado + RESET);
            System.out.println("Significado: " + significado);
            System.out.println("Número de caracteres del cuerpo: " + numCaracteres);

            if (codigoEstado == 200) {
                try {
                    Files.writeString(Path.of(ARCHIVO_SALIDA), cuerpo, StandardCharsets.UTF_8);
                    System.out.println("HTML guardado correctamente en '" + ARCHIVO_SALIDA + "'.");
                } catch (IOException ioEx) {
                    System.out.println("Aviso: La respuesta fue 200, pero no se pudo guardar '" + ARCHIVO_SALIDA + "'.");
                }
            }

        } catch (HttpTimeoutException e) {
            System.out.println("Error: Se agotó el tiempo de espera (" + TIMEOUT_SEGUNDOS + " segundos) al conectar o recibir la respuesta.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: La URL no es válida para realizar la petición HTTP.");
        } catch (IOException e) {
            System.out.println("Error: No se ha podido establecer conexión o resolver el servidor.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Error: La petición fue interrumpida.");
        } catch (Exception e) {
            System.out.println("Error: Ocurrió un problema inesperado al procesar la petición.");
        } finally {
            scanner.close();
        }
    }

    private static String clasificarCodigoEstado(int codigo) {
        if (codigo >= 200 && codigo < 300) {
            return GREEN + "Éxito" + RESET;
        } else if (codigo >= 300 && codigo < 400) {
            return YELLOW + "Redirección" + RESET;
        } else if (codigo >= 400 && codigo < 500) {
            return RED + "Error del cliente" + RESET;
        } else if (codigo >= 500 && codigo < 600) {
            return RED + "Error del servidor" + RESET;
        } else {
            return "Código no clasificado";
        }
    }
}