package serveur.metier;

import serveur.reseau.ConnexionUtilisateur;
import serveur.reseau.ThreadAcceptConnexion;

import java.util.ArrayList;

/**
 * La classe Serveur ne gère aucune socket. C'est une classe "métier" centrée sur la gestion
 * des utilisateurs connectés. Un utilisateur connecté est représenté par un objet de la
 * class ConnexionUtilisateur. Les messages sont traités à un haut niveau, qui ne connaît
 * absolument pas le protocole. Les méthodes principales sont 'messagePublic' qui assure
 * la censure éventuelle des mots tabous, et 'messagePrivé' qui ne fait pas de censure.
 *
 * Cette classe est complète. C'est une classe métier dont il faudra s'approprier les principales
 * méthodes pour s'en servir depuis ConnexionUtilisateur.
 */
public class Serveur {
    private int port;
    private ArrayList<ConnexionUtilisateur> utilisateurs = new ArrayList<>();


    public Serveur(int port) {
        this.port = port;

        // On fait ce qu'il faut pour la partie métier (ici, la censure)
        initCensure();

        // On lance le thread qui s'occupe de gérer les connexions qui arrivent sur le serveur
        new ThreadAcceptConnexion(this);
    }

    public int getPort() {
        return port;
    }

    public int size() {
        return utilisateurs.size();
    }

    public boolean add(ConnexionUtilisateur utilisateur) throws ServeurException {
        if (utilisateur == null)
            throw new ServeurException("La connexion utilisateur vaut null");

        return utilisateurs.add(utilisateur);
    }

    public boolean remove(ConnexionUtilisateur utilisateur) throws ServeurException {
        if (utilisateur == null)
            throw new ServeurException("La connexion utilisateur vaut null");

        return utilisateurs.remove(utilisateur);
    }

    /**
     * Il est parfois nécessaire que le serveur recherche la connexion correspondant à un pseudo donné. C'est
     * par exemple le cas lorsque que l'émetteur envoie un message privé. Il donne le pseudo du destinataire
     * mais ne sait pas s'il existe ou s'il est encore connecté. C'est le serveur qui le sait grâce à la méthode get.
     * @param pseudo Recherche un utilisateur avec ce pseudo
     * @return L'objet ConnexionUtilisateur correspondant à ce pseudo
     * @throws ServeurException Si personne ne correspond à ce pseudo
     */
    public ConnexionUtilisateur get(String pseudo) throws ServeurException {
        for (ConnexionUtilisateur utilisateur : utilisateurs) {
            if (pseudo.equals(utilisateur.getPseudo()))
                return utilisateur;
        }

        throw new ServeurException("L'utilisateur "+pseudo+" n'existe pas...");
    }

    /*
     * Le serveur contrôle les messages qui passent et applique la censure si le message
     * est public. Il ne connait pas les sockets ni le protocole. Tout ça est fait
     * dans la connexion, qui traite des aspects de plus bas niveau
     */

    public void messagePublic(ConnexionUtilisateur emetteur, String message) {
        // On remplace les mots tabous du message
        for (String mot : motsCensures) {
            message = message.replace(mot, censure);
        }

        // Et on parcours la liste des utilisateurs pour leur envoyer le message à chacun (sauf à soi-même)
        for (ConnexionUtilisateur utilisateur : utilisateurs) {
            if (utilisateur.equals(emetteur))
                continue;

            //utilisateur.envoyerMessagePublic(emetteur, message);
        }
    }

    public void messagePrive(ConnexionUtilisateur emetteur, String pseudoDestination, String message) throws ServeurException {
        ConnexionUtilisateur dest = get(pseudoDestination);

        //dest.envoyerMessagePrive(emetteur, message);
    }


    // ******* Partie "métier" *****
    // La censure est appliquée uniquement sur les messages publiques, pas dans les messages privés
    // Par exemple, ici on ne veut pas parler de politique, donc on censure les noms des principales
    // personnalités politique française (choisissez les mots tabous que vous voulez)

    public ArrayList<String> motsCensures = new ArrayList<>();
    public String censure = "@#$?!";

    private void initCensure() {
        motsCensures.add("BAYROU");
        motsCensures.add("MACRON");
        motsCensures.add("LE PEN");
        motsCensures.add("MELENCHON");
        motsCensures.add("RETAILLEAU");
        motsCensures.add("FAURE");
        motsCensures.add("TONDELLIER");
        motsCensures.add("ROUSSEL");
    }

}
