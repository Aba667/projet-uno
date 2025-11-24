package tp.client;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;

/**
 * La classe ClientChat crée un thread pour traiter les messages reçus du serveur (voir ThreadConsole).
 * La classe est centrée
 */
public class ClientChat {
    private static final String SERVEUR = "localhost";
    private static final int PORT = 4567;

    private AppClient app; // utile pour accéder à la méthode afficherConsole
    private ThreadConsole threadConsole; // gère la récepotion des messages du serveur
    private Socket socket; // La connexion
    private PrintWriter out; // Le flux vers le serveur (le flux d'entrée est unqiement utile dans le thread)
    private String pseudo; // Le pseudo de ce client

    public ClientChat(AppClient appClient) {
        this.app = appClient;
        try {
            // Initialisation de la socket et des flux de communication
            this.socket = new Socket(SERVEUR, PORT);
            this.out = new PrintWriter(socket.getOutputStream(), true);

            // Démarrage du thread pour recevoir les messages du serveur
            this.threadConsole = new ThreadConsole(this);
            this.threadConsole.start();
        } catch (IOException e) {
            app.afficherConsole("!!!ERREUR!!! : Impossible de se connecter au serveur.");
        }
    }

    public Socket getSocket() {
        return socket;
    }

    /**
     * La méthode afficherMessage est appelée par le threadConsole lorsqu'un message a été reçu du serveur.
     * Il faut savoir quel est le type du message pour éventuellement l'afficher d'une certaine manière dans
     * l'interface (dans cette application, tout s'affiche dans la console mais on pourrait imaginer une
     * fenêtre pour les messages publics, une autre pour les messages privés et encore une autre pour les
     * erreurs, etc.)
     * @param message Le message reçu du serveur
     */
    public void afficherMessage(String message) {
        String[] mots = message.split(" ");
        switch (mots[0]) {
            case "@PUBLIC_FROM" -> afficherMessagePublic(mots);
            case "@MP_FROM" -> afficherMessagePrive(mots);
            case "@ERREUR" -> afficherErreur(mots);
        }
    }

    private void afficherMessagePrive(String[] mots) {
        String str = "**"+mots[1]+"** : "+getContenu(Arrays.copyOfRange(mots, 2, mots.length));
        app.afficherConsole(str);
    }

    private void afficherMessagePublic(String[] mots) {
        String str = mots[1]+" : "+getContenu(Arrays.copyOfRange(mots, 2, mots.length));
        app.afficherConsole(str);
    }

    private void afficherErreur(String[] mots) {
        String str = "!!!ERREUR!!! : "+getContenu(Arrays.copyOfRange(mots, 1, mots.length));
        app.afficherConsole(str);
    }

    private String getContenu(String[] mots) {
        String str = "";

        for (int i=0; i<mots.length-1; i++) {
            str += mots[i]+" ";
        }
        str += mots[mots.length-1];

        return str;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    /**
     * Mise en forme de la phrase du protocole pour déclarer la connexion. Cette méthode est appelée
     * par le bouton "Connexion!"
     */
    public void envoyerConnexion() {
        if (pseudo != null && !pseudo.isEmpty()) {
            out.println("@CONNEXION " + pseudo);
        } else {
            app.afficherConsole("Le pseudo ne peut pas être vide.");
        }
    }

    /**
     * Mise en forme de la phrase du protocole pour déclarer la déconnexion. Cette méthode est appelée
     * par le bouton de fermeture de la fenêtre
     */
    public void envoyerDeconnexion() {
        if (pseudo != null && !pseudo.isEmpty()) {
            out.println("@DECONNEXION");
        } else {
            app.afficherConsole("Le pseudo ne peut pas être vide.");
        }
    }

    /**
     * Mise en forme de la phrase du protocole pour déclarer l'envoi d'un message public.
     * Cette méthode est appelée par le bouton "Public"
     * @param message C'est le contenu du la zone de message
     */
    public void envoyerMessagePublic(String message) {
        if (pseudo != null && !pseudo.isEmpty()) {
            out.println("@TO_ALL " + message);
        } else {
            app.afficherConsole("Vous devez être connecté pour envoyer un message.");
        }
    }

    /**
     * Mise en forme de la phrase du protocole pour déclarer l'envoi d'un message public.
     * Cette méthode est appelée par le bouton "Public". Si le pseudo est vide, alors on affiche
     * un message d'erreur dans la zone console
     * @param message C'est le contenu du la zone de message
     * @param pseudoDest C'est le pseudo du destinaire trouvé dans la zone pseudo
     */
    public void envoyerMessagePrive(String pseudoDest, String message) {
        if (pseudo != null && !pseudo.isEmpty()) {
            if (pseudoDest != null && !pseudoDest.isEmpty()) {
                out.println("@MP_TO " + pseudoDest + " " + message);
            } else {
                app.afficherConsole("Le pseudo du destinataire ne peut pas être vide.");
            }
        } else {
            app.afficherConsole(" Vous devez être connecté pour envoyer un message.");
        }
    }
}
