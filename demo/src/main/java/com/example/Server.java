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

        while (true) {
            try (Socket socket = server.accept();
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                String richiesta = in.readLine();
                System.out.println("Ricevuto: " + richiesta);

                if (richiesta == null) {
                    continue;
                }

                if (richiesta.trim().isEmpty()) {
                    errore(out, "400 Bad Request");
                    continue;
                }

                String[] parti = richiesta.trim().split("\\s+");

                if (parti.length != 3) {
                    errore(out, "400 Bad Request");
                    continue;
                }

                if (!parti[1].startsWith("/")) {
                    errore(out, "400 Bad Request");
                    continue;
                }

                if (!parti[2].startsWith("ARCH/")) {
                    errore(out, "400 Bad Request");
                    continue;
                }

                if (!parti[2].equals("ARCH/1.0")) {
                    errore(out, "505 Version Not Supported");
                    continue;
                }

                if (!parti[0].equals("LEGGI")) {
                    errore(out, "501 Not Implemented");
                    continue;
                }

                String nomeFile = parti[1].substring(1);

                if (nomeFile.isEmpty()
                        || nomeFile.contains(".")
                        || nomeFile.contains("/")
                        || nomeFile.contains("\\")
                        || nomeFile.contains(" ")) {
                    errore(out, "400 Bad Request");
                    continue;
                }

                File cartella = new File("documenti");
                File file = null;
                String tipoMime = null;

                for (String[] tipo : TIPI) {
                    File candidato = new File(cartella, nomeFile + "." + tipo[0]);

                    if (candidato.isFile()) {
                        file = candidato;
                        tipoMime = tipo[1];
                        break;
                    }
                }

                System.out.println("Cerco: " + nomeFile);

                if (file == null) {
                    errore(out, "404 Not Found");
                    continue;
                }

                try {
                    byte[] dati = Files.readAllBytes(file.toPath());

                    out.println("ARCH/1.0 200 OK");
                    out.println("Content-Type: " + tipoMime);
                    out.println("Content-Length: " + dati.length);
                    out.println();
                    out.flush();

                    socket.getOutputStream().write(dati);
                    socket.getOutputStream().flush();

                } catch (IOException e) {
                    errore(out, "500 Internal Server Error");
                    System.err.println("Errore durante la lettura di "
                            + file.getName() + ": " + e.getMessage());
                }

            } catch (IOException e) {
                System.err.println("Errore di connessione: " + e.getMessage());
            }
        }
    }

    private static void errore(PrintWriter out, String stato) {
        out.println("ARCH/1.0 " + stato);
        out.println();
    }
}
