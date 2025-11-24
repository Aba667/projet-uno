package serveur.reseau;

import serveur.metier.Serveur;
import serveur.metier.ServeurException;

import java.io.IOException;
import java.net.Socket;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * La classe ConnexionUtilisateur est une classe intermédiaire, entre la la classe métier Serveur, et la classe de bas
 * niveau ThreadConnexion. Cette classe s'occupe du protocole uniquement. Lorsqu'un message (une chaine de caractères)
 * est reçu de l'utilisateur (par la socket de cet utilisateur), on vérifie que ce message est conforme au protocole
 * (qu'il arrive au bon moment et qu'il a une syntaxe correcte). Lorsque le serveur envoie un message à l'utilisateur,
 * les informations du message (pseudo de l'emetteur et contenu du message) sont empaquetés conformément au protocole.
 * Le protocole :
 * @CONNEXION pseudo : c'est le message que doit envoyer le client distant pour être reconnu par le serveur
 * @DECONNEXION : lorsque l'utilisateur distant veut quitter la conversation
 * @MP_FROM emetteur contenu : lorsque l'utilisateur distant reçoit un message privé d'un autre utilisateur (l'emetteur)
 * @MP_TO destinataire contenu : lorsque l'utilisateur distant envoie un message privé à un destinataire
 * @PUBLIC_FROM emetteur contenu : lorsque l'utilisateur distant reçoit un message public de l'emetteur
 * @TO_ALL contenu : lorsque l'utilisateur envoie un message à tout le monde
 * @ERROR contenu : lorsque l'utilisateur reçoit un message d'erreur du serveur (lui, n'a pas la possibilité d'en envoyer)
 */
public class ConnexionUtilisateur {
    private serveur.reseau.ThreadConnexion threadConnexion = null;
    // Voir à la fin de la classe pour la manière de gérer le protocole


    private String pseudo;
    private Serveur serveur;
    private Socket socket;
    private boolean valide = false;

    /**
     * A ce stade, on a pas encore échangé avec l'utilisateur. Donc on a
     * pas encore son pseudo
     */
    public ConnexionUtilisateur(Socket socket, Serveur serveur) {
        // On ne fait pas de contrôle. C'est le serveur qui appelle ce constructeur et on fait l'hypothèse
        // qu'il n'est pas buggé...
        this.socket = socket;
        this.serveur = serveur;

        // Création du Thread qui va lire les messages de la socket
        this.threadConnexion = new serveur.reseau.ThreadConnexion(this, socket);

    }

    // ************* quelques méthodes standard d'une classe Java **********************

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public boolean estValide() {
        return valide;
    }

    public void setEstValide(boolean valide) {
        this.valide = valide;
    }

    public Serveur getServeur() {
        return serveur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ConnexionUtilisateur that = (ConnexionUtilisateur) o;
        return Objects.equals(pseudo, that.pseudo);
    }

    @Override
    public String toString() {
        return "ConnexionUtilisateur{" +
                "pseudo='" + pseudo + '\'' +
                '}';
    }

    // ********* gestion du protocole ***********

    // ********* Le protocole *************

    // Les messages reçus cotés serveur
    private final static String regexCONNEXION = "^@CONNEXION \\p{Alnum}+$";
    private final static String regexDECONNEXION = "^@DECONNEXION+$";
    private final static String regexMP_TO = "^@MP_TO \\p{Alnum}+ .*$"; // \p{Alnum}+ représente le pseudo, et .* c'est le contenu du message
    private final static String regexTO_ALL = "^@TO_ALL .*$";

    // Les messages envoyés par le serveur. Le client recevra ce type de message, mais le serveur lui ne peut pas les recevoir (il les ignorera)
    // Ces messages ne sont pas vérifiés coté serveur. Libre au client de les vérifier ou pas. Ici, on pourrait même les supprimer du code
    private final static String regexMP_FROM = "^@MP_FROM \\p{Alnum}+ .*$";
    private final static String regexPUBLIC_FROM = "^@PUBLIC_FROM \\p{Alnum}+ .*$";
    private final static String regexERROR = "^@ERROR .*$";

    private final static String[] protocole = {regexCONNEXION, regexDECONNEXION, regexMP_TO, regexTO_ALL}; // Liste des messages possiblement réçus

    public void traiterMessage(String message) {
        if (message == null) {
            valide = false;
            try {
                serveur.remove(this);
            } catch(ServeurException e) {}
            return;
        }
// etape 4
        if (!verifieProtocole(message)) {
            // Envoie un message d'erreur au client distant
            threadConnexion.envoyerMessage("@ERROR ce que vous dites n'a aucun sens. Votre message est ignoré");
            return;
        }

        // On récupère le premier mot pour savoir comment traiter le message
        String typeMessage = message.split(" ")[0];
        switch (typeMessage) {

            // ici, il faut déterminer le type du message. En fonction de ce type, il faudra appeler
            // la fonction appropriée. C'est à vous de l'écrire. Ce sera dans ces méthodes que
            // vous construirez le bon message avec les balises MP_FROM ou PUBLIC_FROM
            case "@CONNEXION" -> traiterConnexion(message);
            case "@DECONNEXION" -> traiterDeconnexion();
            case "@MP_TO" -> traiterMP_TO(message);
            case "@TO_ALL" -> traiterTO_ALL(message);

             default -> System.err.println("Ce type de message nexiste pas : "+typeMessage);
        }
    }
// ETAPE 6
    private void traiterTO_ALL(String message) {
        // Extrait le contenu du message (tout ce qui suit "@TO_ALL ")
        String contenu = message.substring("@TO_ALL ".length());

        // Appelle la méthode métier du serveur pour diffuser le message public
        serveur.messagePublic(this, contenu);
    }

    /**
     * L'utilisateur a émis un message privé vers un destinataire (par exemple Alice). C'est le serveur
     * qui sait si Alice est connecté ou pas et que fera le nécessaire. C'est pourquoi, il faut lui donner l'émetteur (this),
     * le destinatairte (connu par son pseudo stocké dans mots[1], et enfin le message proprement dit (les mots 2 à N)
     * @param message Par exemple "@MP_TP Alice Salut Alice, tu vas bien ?"
     */
  // ETAPE 7
    private void traiterMP_TO(String message) {
        String[] mots = message.split(" ");
        String destinataire = mots[1]; // Le destinataire est le deuxième mot du message
        String contenu = getContenu(Arrays.copyOfRange(mots, 2, mots.length)); // Le contenu est le reste du message
        try{
        // Appelle la méthode métier du serveur pour envoyer le message privé
        serveur.messagePrive(this, destinataire, contenu);

        }   catch(ServeurException e) {}
    }

    /**
     * L'émetteur signale qu'il se déconnecte. Donc le serveur doit le supprimé de sa liste, sa socket est close, et son
     * thread doit être arrêté.
     */
    private void traiterDeconnexion() {
        try {
            this.serveur.messagePublic(this, "Je suis parti"); // Pour que tiout le monde le sache
            this.serveur.remove(this);
            this.socket.close();
            this.threadConnexion.fin();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ServeurException e) {}
    }

// ETAPE 5
/**
     * Après avoir accepté la connexion, le serveur attend se message pour pouvoir initialiser le pseudo. Si un
     * autre utilisateur
     * @param message Par exemple "@CONNEXION Alice"
     */
private void traiterConnexion(String message) {
    String[] mots = message.split(" ");
    String pseudo = mots[1]; // Le pseudo est le deuxième mot du message

    try {
        serveur.get(pseudo);
        this.pseudo = pseudo;
        this.valide = true;
        serveur.add(this); // Ajoute l'utilisateur à la liste du serveur
        threadConnexion.envoyerMessage("@CONNEXION_is_OK");
    } catch (ServeurException e) {
        threadConnexion.envoyerMessage("@ERROR Le pseudo '" + pseudo + "' est déjà utilisé. Veuillez en choisir un autre.");
    }
}


    /**
     * Le contenu d'un message est sûrement composé de plusieurs mots séparés par des espaces. On regroupe tous ces mots
     * dans une seule et même chaine de caractères
     * @param mots le tableau contenant tous les mots du message. On reconstruit une seule et même String
     * @return la chaine de caractères construite
     */
    private String getContenu(String[] mots) {
        String contenu = "";
        for (int i=0; i<mots.length-1; i++) {
            contenu += mots[i]+" ";
        }
        contenu += mots[mots.length-1];
        return contenu;
    }

    /**
     * Le tableau de String 'protocole' définit précédemment contient tous les message susceptible d'être reçu d'un
     * utilisateur distant. On vérifie que le message correspond bienà l'un d'entre eux
     * @param message Le message dont on veut vérifier la conformité
     * @return true si ce message est conforme, false sinon
     */
    public boolean verifieProtocole(String message) {
        for (String phraseDuProtocole : protocole) {
            if (verifiePhraseDuProtocole(message, phraseDuProtocole))
                return true;
        }
        return false;
    }

    /**
     * Chaque phrase du protocol est définie par une expression régulière. Attention, si le principe est évidemment
     * le même qu'en shell, la syntaxe Java est parfois un peut différente... En plus, ici, on autorise les mots
     * clés en minuscule (@TO_ALL ou @TO_all ou @to_all, etc.)
     * @param message Le message à vérifier
     * @param phrase La phrase du protocole  à laquelle on compare le message
     * @return true si ça matche, false sinon
     */
    public boolean verifiePhraseDuProtocole(String message, String phrase) {
        Pattern pattern = Pattern.compile(phrase, Pattern.CASE_INSENSITIVE);
        return pattern.matcher(message).matches();
    }
}
