package com.example;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class Server {

    private static final String[][] TIPI = {
            {"txt", "text/plain; charset=utf-8"},
            {"md", "text/markdown; charset=utf-8"},
            {"csv", "text/csv; charset=utf-8"}
    };

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(3000);
        System.out.println("Server avviato sulla porta 3000");
        boolean attivo = true;

        do {
            try (Socket socket = server.accept()) {
                System.out.println("Nuova connessione dalla porta 3000 ");

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                String richiesta = in.readLine();
                System.out.println("Ricevuto: " + richiesta);

                if (richiesta == null) {
                    continue;
                }

                if (richiesta.trim().isEmpty()) {
                    out.println("400 Bad Request");
                    out.println();
                    continue;
                }

                if (richiesta.trim().equals("ESCI")) {
                    attivo = false;
                    continue;
                }

                String[] parti = richiesta.trim().split("\\s+");

                if (!parti[0].equals("LEGGI")) {
                    out.println("501 Not Implemented");
                    out.println();
                    continue;
                }

                if (parti.length != 2) {
                    out.println("400 Bad Request");
                    out.println();
                    continue;
                }

                String nomeFile = parti[1];

                if (nomeFile.contains(".") || nomeFile.contains("/")
                        || nomeFile.contains("\\") || nomeFile.contains(" ")) {
                    out.println("400 Bad Request");
                    out.println();
                    continue;
                }

                File cartella = new File("documenti");
                File file = null;
                String tipo = null;

                for (int i = 0; i < TIPI.length; i++) {
                    File candidato = new File(cartella, nomeFile + "." + TIPI[i][0]);

                    if (candidato.isFile()) {
                        file = candidato;
                        tipo = TIPI[i][1];
                        break;
                    }
                }

                System.out.println("Cerco: " + nomeFile);

                if (file == null) {
                    out.println("404 Not Found");
                    out.println();
                    continue;
                }

                try {
                    byte[] dati = Files.readAllBytes(file.toPath());

                    out.println("202 OK");
                    out.println("Content-Type: " + tipo);
                    out.println("Content-Length: " + dati.length);
                    out.println();
                    out.flush();

                    socket.getOutputStream().write(dati);
                    socket.getOutputStream().flush();

                } catch (IOException e) {
                    out.println("500 Internal Server Error");
                    out.println();
                    System.err.println("Errore durante la lettura di "
                            + file.getName() + ": " + e.getMessage());
                }

            } catch (IOException e) {
                System.err.println("Errore di connessione: " + e.getMessage());
            }
        } while (attivo);

        server.close();
        System.out.println("Server spento.");
    }
}
