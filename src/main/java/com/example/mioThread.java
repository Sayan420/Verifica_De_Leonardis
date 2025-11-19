package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class mioThread extends Thread {
    Socket s;
    BufferedReader in;
    PrintWriter out;

    public mioThread(Socket s) throws IOException {
        this.s = s;

        in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out = new PrintWriter(s.getOutputStream(), true);
    }

    public void run() {
        try {
            int balance = 0;
            ArrayList<String> history = new ArrayList<>();
            boolean initAllowed = true;
            out.println("WELCOME BANK v1 BAL 0"); // benvenuto del server verso il client
            do {
                String line = "";
                line = in.readLine();
                history.add(line);
                String[] parts = line.split(" ");

                int importo = 0; 

                int operazioni = history.size();

                // COMANDO INIT

                if (parts[0].equals("INIT") && parts.length == 2) {  // gestione del comando init 
                    if (initAllowed == true) {
                        try {
                            importo = Integer.parseInt(parts[1]); 
                            if (importo < 0) {
                                out.println("ERR NOTALLOWED");    //sezione di codice ripetuta nel programma per la gestione del importo inserito da parte del client
                                continue;
                            }
                        } catch (NumberFormatException e) {
                            out.println("ERR SYNTAX");
                            continue;
                        }
                        balance = importo;
                        initAllowed = false;
                        out.println("OK INIT BAL " + balance); // inserimento del bilancio iniziale e messaggio di successo
                        history.add(line);
                        continue;
                    } else if (operazioni != 0) {
                        out.println("ERR NOTALLOWED"); // fallimento dell'inserimento
                        continue;

                    }

                } else if (parts[0].equals("INIT") && parts.length != 2) {
                    out.println("ERR SYNTAX");
                    continue;
                }

                // COMANDO BAL

                if (parts[0].equals("BAL")) {
                    out.println("INFO BAL " + balance); // restituisce il bilancio del conto 
                    continue;
                }

                //COMANDO DEPOSIT 

                else if (parts[0].equals("DEPOSIT")) {
                    if (parts.length == 2) {
                        try {
                            importo = Integer.parseInt(parts[1]);
                            if (importo < 0) {
                                out.println("ERR SYNTAX");
                                continue;
                            }
                        } catch (NumberFormatException e) {
                            out.println("ERR SYNTAX");
                            continue;
                        }
                        balance += importo;
                        out.println("OK DEPOSIT " + balance);    //messaggio di successo del deposito
                        history.add(line);
                        continue;
                    } else {
                        out.println("ERR SYNTAX");
                        continue;
                    }
                }

                // COMADO WITHDRAW

                else if (parts[0].equals("WITHDRAW")) { // gestione del comando withdraw
                    try {
                        importo = Integer.parseInt(parts[1]); //
                        if (importo < 0) {
                            out.println("ERR SYNTAX");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        out.println("ERR SYNTAX");
                        continue;
                    }
                    if (parts.length == 2 && importo > 0) {
                        if (importo < balance) {
                            try {
                                importo = Integer.parseInt(parts[1]);
                                if (importo < 0) {
                                    out.println("ERR SYNTAX");
                                    continue;
                                }
                            } catch (NumberFormatException e) {
                                out.println("ERR SYNTAX");
                                continue;
                            }
                            balance = balance - importo;
                            history.add(line);
                            continue;
                        } else {
                            out.println("ERR FUNDS " + balance);
                            continue;
                        }
                    }
                }

                // COMANDO HISTORY

                else if (parts[0].equals("HISTORY")) { // funzionante ma non strettamente aderente al protocollo :(
                    if (history.size() == 0) {
                        out.println("INFO HISTORY 0");  
                    } else {
                        out.println("INFO HISTORY "+history);
                    }

                }
                //COMANDO QUIT

                else if (parts[0].equals("QUIT")) { // permette di uscire dal programa
                    out.println("BYE");
                    s.close();
                    break;
                }
                
                // COMANDO RESET 

                else if (parts[0].equals("RESET")) {
                    balance = 0;
                    out.println("OK RESET BAL 0"); //messaggio di successo e azzeramento del conto

                // GESTORE DEGLI INPUT

                } else if (!(parts[0].equals("INIT") ||
                        parts[0].equals("BAL") ||
                        parts[0].equals("DEPOSIT") ||
                        parts[0].equals("WITHDRAW") ||
                        parts[0].equals("HISTORY") ||
                        parts[0].equals("RESET") ||
                        parts[0].equals("QUIT"))) {

                    out.println("ERR UNKNOWNCMD");

                }

            } while (true);

        } catch (

        Exception e) {
        }

    }

}
