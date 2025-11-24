package serveur.reseau;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;

/**
 * La classe ThreadConnexion est un thread qui va géré la lecture et l'écriture des messages
 * dans la socket. Ici, les messages sont des chaines de caractères. Cette classe ne regarde pas
 * ce qu'il y a dedans. La vérification du protocole est faite par ConnexionUtilisateur.
 */
/**
 * La classe ThreadConnexion est un thread qui va gérer la lecture et l'écriture des messages
 * dans la socket. Ici, les messages sont des chaînes de caractères. Cette classe ne regarde pas
 * ce qu'il y a dedans. La vérification du protocole est faite par ConnexionUtilisateur.
 */
/**
 * La classe ThreadConnexion est un thread qui va gérer la lecture et l'écriture des messages
 * dans la socket. Ici, les messages sont des chaînes de caractères. Cette classe ne regarde pas
 * ce qu'il y a dedans. La vérification du protocole est faite par ConnexionUtilisateur.
 */
public class ThreadConnexion extends Thread {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private serveur.reseau.ConnexionUtilisateur connexion;
    private boolean fin = false;

    public ThreadConnexion(ConnexionUtilisateur connexion, Socket socket) {
        this.connexion = connexion;
        this.socket = socket;
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("Erreur lors de la récupération des flux : " + e.getMessage());
        }
        System.out.println("thread connecté");
        start();
    }

    public ThreadConnexion(Socket socket, serveur.reseau.ConnexionUtilisateur connexionUtilisateur) {
    }

    @Override
    public void run() {

        String message = null;
        try {

            message = in.readLine();
            System.out.println(message);
            connexion.traiterMessage(message);


        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du message : " + e.getMessage());
            fin = true;
        }
    }

    /**
     * Envoie un message au client distant via le flux de sortie.
     * @param message Le message à envoyer.
     */
    public void envoyerMessage(String message) {
        if (out != null && !fin) {
            out.println(message);
        } else {
            System.err.println("Impossible d'envoyer le message : le flux de sortie est null ou la connexion est terminée.");
        }
    }

    /**
     * Termine le thread et ferme la connexion.
     */
    public void fin() {
        fin = true;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la fermeture de la socket : " + e.getMessage());
        }
    }
}