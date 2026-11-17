import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Server {

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(3000);
        System.out.println("Server avviato sulla porta 3000");
        boolean attivo = true;
        private static final String[] Estensioni = {"txt", "md", "csv"};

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
                    out.println("ERR SYNTAX");
                    out.println();
                    continue;
                }

                if (richiesta.trim().equals("ESCI")) {
                    attivo = false;
                    continue;
                }

                String[] parti = richiesta.trim().split("\\s+");

                if (!parti[0].equals("LEGGI")) {
                    out.println("ERR UNKNOWNCMD");
                    out.println();
                    continue;
                }

                if (parti.length != 2) {
                    out.println("ERR SYNTAX");
                    out.println();
                    continue;
                }

                String nomeFile = parti[1];

                if (nomeFile.contains("/") || nomeFile.contains("\\") || nomeFile.contains("..")) {
                    out.println("ERR SYNTAX");
                    out.println();
                    continue;
                }

                 File cartella = new File("documenti");
                File file = null;
                String estensioneTrovata = null;

                for (int i = 0; i < Estensioni.length; i++) {
                    String estensione = Estensioni[i];
                    File candidato = new File(cartella, nomeFile + "." + estensione);

                    if (candidato.isFile()) {
                        file = candidato;
                        estensioneTrovata = estensione;
                        break;
                    }
                }

                System.out.println("Cerco: " + nomeFile);

                if (file == null) {
                    out.println("ERR NOTFOUND");
                    out.println();
                    continue;
                }

                boolean statoInviato = false;
                try (BufferedReader lettoreFile = new BufferedReader(
                        new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

                    out.println("OK FILE");
                    out.println("TYPE " + estensioneTrovata);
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
                        System.err.println("Errore durante la lettura di "
                                + nomeFile + ": " + e.getMessage());
                    } else {
                        out.println("ERR READ");
                        out.println();
                    }
                }

            } catch (IOException e) {
                System.err.println("Errore di connessione: " + e.getMessage());
            }
        } while (attivo);

        server.close();
        System.out.println("Server spento.");
    }
}