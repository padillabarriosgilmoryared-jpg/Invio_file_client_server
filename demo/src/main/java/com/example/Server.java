package com.example;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(3000);
        System.out.println("Server avviato sulla porta 3000");

        do {
            try (Socket socket = server.accept()) {
                System.out.println("Nuova connessione da porta 3000");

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
                    inviaStato(out, "ERR SYNTAX");
                    continue;
                }

                String[] parti = richiesta.trim().split("\\s+");

                if (!parti[0].equals("LEGGI")) {
                    inviaStato(out, "ERR UNKNOWNCMD");
                    continue;
                }

                if (parti.length != 2) {
                    inviaStato(out, "ERR SYNTAX");
                    continue;
                }

                String nomeFile = parti[1];

                if (nomeFile.contains("/") || nomeFile.contains("\\") || nomeFile.contains("..")
                        || !nomeFile.endsWith(".txt")) {
                    inviaStato(out, "ERR SYNTAX");
                    continue;
                }

                File cartella = new File("documenti");
                File file = new File(cartella, nomeFile);
                System.out.println("Cerco: " + file.getAbsolutePath());

                if (!file.isFile()) {
                    inviaStato(out, "ERR NOTFOUND");
                    continue;
                }

                boolean statoInviato = false;
                try (BufferedReader lettoreFile = new BufferedReader(
                        new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

                    out.println("OK FILE");
                    out.println();
                    statoInviato = true;

                    String riga = lettoreFile.readLine();
                    if (riga != null) {
                        do {
                            out.println(riga);
                            riga = lettoreFile.readLine();
                        } while (riga != null);
                    }
                } catch (IOException e) {
                    if (statoInviato) {
                        System.err.println("Errore durante la lettura di " + nomeFile + ": " + e.getMessage());
                    } else {
                        inviaStato(out, "ERR READ");
                    }
                }
            } catch (IOException e) {
                System.err.println("Errore di connessione: " + e.getMessage());
            }
        } while (true);
    }

    private static void inviaStato(PrintWriter out, String stato) {
        out.println(stato);
        out.println();
    }
}