package tp.client;

import java.io.IOException;

@Override
    public void run() {
        while (true) {
            // Lecture des messages envoyés par le serveur
            try {
                String message = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (message != null) {
                // Si un message est reçu, on l'affiche dans l'interface cliente
                client.afficherMessage(message);
            } else {
                // Si le message est null, la connexion est fermée
                System.out.println("Connexion au serveur fermée.");
                break;
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du message : " + e.getMessage());
            break;
        }
    }
}
}