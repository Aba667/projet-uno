package tp.client;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * C'est l'application avec interface utilisateur. Toutefois, dans cette classe, on ne traite que des
 * communications de haut niveau. On utilise pas le protocole. C'est la classe ClientChat qui se chargera
 * de cà, grâce aux méthodes traiterXXX.
 * Cette classe est complète. En principe, vous n'avez pas à la modifier
 */
public class AppClient extends Application {
    VBox root = new VBox();
    TextArea console = new TextArea();
    Label lblTonPseudo = new Label("Ton pseudo :");
    TextField tfTonPseudo = new TextField();
    Button btnConnexion = new Button("Connexion!");
    Button bPublic = new Button("Public");
    Button bPrivate = new Button("Privé");
    Label lblPseudo = new Label("Pseudo : ");
    TextField tfPseudo = new TextField();
    Label lblMessage = new Label("Message :");
    TextField tfMessage = new TextField();

    ClientChat client = new ClientChat(this);

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(root, 500, 350);
        stage.setTitle("Client MiniChat");
        stage.setScene(scene);
        stage.show();
        stage.setOnCloseRequest(windowEvent -> traiterDeconnexion() );

        root.setSpacing(20);

        HBox boxConnexion = new HBox();
        boxConnexion.setAlignment(Pos.CENTER);
        boxConnexion.setSpacing(10);

        boxConnexion.getChildren().add(lblTonPseudo);
        boxConnexion.getChildren().add(tfTonPseudo);
        boxConnexion.getChildren().add(btnConnexion);

        root.getChildren().add(boxConnexion);

        root.getChildren().add(console);

        HBox boxBouton = new HBox();
        boxBouton.setAlignment(Pos.CENTER);
        boxBouton.setSpacing(10);

        boxBouton.getChildren().add(bPublic);
        boxBouton.getChildren().add(bPrivate);
        boxBouton.getChildren().add(lblPseudo);
        boxBouton.getChildren().add(tfPseudo);

        root.getChildren().add(boxBouton);


        HBox boxMessage = new HBox();
        boxMessage.setAlignment(Pos.CENTER);
        boxMessage.setSpacing(10);

        boxMessage.getChildren().add(lblMessage);
        boxMessage.getChildren().add(tfMessage);
        tfMessage.setPrefWidth(300);

        root.getChildren().add(boxMessage);

        console.setEditable(false);
        tfMessage.setEditable(false);
        tfPseudo.setEditable(false);
        bPublic.setDisable(true);
        bPrivate.setDisable(true);


        /*
            On s'occupe des contrôleurs des différents composants
            qui vont créer les messages du protocoles et les envoyer
            au serveur
         */
        btnConnexion.setOnAction(actionEvent -> traiterConnexion());
        bPublic.setOnAction(actionEvent -> traiterMessagePublic());
        bPrivate.setOnAction(actionEvent -> traiterMessagePrivate());

    }

    private void traiterMessagePrivate() {
        client.envoyerMessagePrive(tfPseudo.getText(),tfMessage.getText());
    }

    private void traiterMessagePublic() {
        client.envoyerMessagePublic(tfMessage.getText());
    }

    private void traiterDeconnexion() {
        client.envoyerDeconnexion();
    }

    private void traiterConnexion() {
        String tonPseudo = tfTonPseudo.getText();
        if (tonPseudo.trim().equals("")) {
            console.appendText("Ton pseudo ne doit pas être vide....");
        }
        else {
            client.setPseudo(tonPseudo);
            client.envoyerConnexion();

            console.setEditable(true);
            tfMessage.setEditable(true);
            tfPseudo.setEditable(true);
            bPublic.setDisable(false);
            bPrivate.setDisable(false);
            tfTonPseudo.setEditable(false);
            btnConnexion.setDisable(true);
        }
    }

    public void afficherConsole(String str) {
        console.appendText(str + "\n");
    }

}
