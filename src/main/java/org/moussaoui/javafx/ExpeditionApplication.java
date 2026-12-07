
package org.moussaoui.javafx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import org.moussaoui.model.*;
import org.moussaoui.strategy.*;
import org.moussaoui.adapter.*;
import org.moussaoui.decorator.*;
import org.moussaoui.security.*;
import org.moussaoui.builder.*;
import org.moussaoui.singleton.*;

import java.util.List;

public class ExpeditionApplication extends Application {

    private Expedition expedition;

    // Singleton

    private final GestionnaireExpeditions gestionnaire =
            GestionnaireExpeditions.getInstance();

    // Composants graphiques

    private final TextField reference =
            new TextField("COL-001");

    private final TextField poids =
            new TextField("5");

    private final ComboBox<Role> roles = new ComboBox<>();

    private final ComboBox<String> tarif1 = new ComboBox<>();

    private final ComboBox<String> tarif2 = new ComboBox<>();

    private final CheckBox suivi =
            new CheckBox("Suivi renforce (+3 DH)");

    private final CheckBox manutention =
            new CheckBox("Manutention speciale (+7 DH)");

    private final Label cout = new Label("Cout : --");

    private final Label etat =
            new Label("Etat : aucune expedition");

    private final Label message = new Label();

    private final Label nombreExpeditions = new Label();

    private final TextArea notifications = new TextArea();

    // Sites

    private final Site casablanca = new Site(
            "CAS", "Casablanca", TypeSite.DEPOT);

    private final Site rabat = new Site(
            "RAB", "Rabat", TypeSite.CENTRE_TRI);

    private final Site kenitra = new Site(
            "KEN", "Kenitra", TypeSite.POINT_RELAIS);

    @Override
    public void start(Stage stage) {

        roles.getItems().addAll(Role.AGENT, Role.CLIENT);
        roles.setValue(Role.AGENT);

        tarif1.getItems().addAll(
                "Standard", "Express", "Adapter");

        tarif2.getItems().addAll(
                "Standard", "Express", "Adapter");

        tarif1.setValue("Standard");
        tarif2.setValue("Express");

        suivi.setSelected(true);
        manutention.setSelected(true);

        notifications.setEditable(false);
        notifications.setWrapText(true);
        notifications.setPrefRowCount(5);

        message.setWrapText(true);

        // Titre

        Label titre = new Label(
                "GESTION DES EXPEDITIONS");

        titre.setStyle(
                "-fx-font-size: 24px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #17365d;"
        );

        Label auteur = new Label(
                "Wahiba Moussaoui - ENSET - Design Patterns");

        cout.setStyle(
                "-fx-font-size: 22px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #15803d;"
        );

        etat.setStyle(
                "-fx-font-size: 17px;"
                        + "-fx-font-weight: bold;"
        );

        // Formulaire

        GridPane formulaire = new GridPane();

        formulaire.setHgap(20);
        formulaire.setVgap(12);

        formulaire.add(new Label("Reference"), 0, 0);
        formulaire.add(reference, 1, 0);

        formulaire.add(new Label("Poids (kg)"), 0, 1);
        formulaire.add(poids, 1, 1);

        formulaire.add(new Label("Role"), 0, 2);
        formulaire.add(roles, 1, 2);

        formulaire.add(
                new Label("Casablanca -> Rabat (90 km)"),
                0, 3);

        formulaire.add(tarif1, 1, 3);

        formulaire.add(suivi, 1, 4);
        formulaire.add(manutention, 1, 5);

        formulaire.add(
                new Label("Rabat -> Kenitra (45 km)"),
                0, 6);

        formulaire.add(tarif2, 1, 6);

        // Boutons

        Button preparer = new Button("Preparer");
        Button estimer = new Button("Estimer");
        Button expedier = new Button("Expedier");
        Button livrer = new Button("Livrer");
        Button nouvelle = new Button("Nouvelle");

        preparer.setOnAction(e ->
                executer(this::preparerExpedition));

        estimer.setOnAction(e ->
                executer(this::estimerCout));

        expedier.setOnAction(e ->
                executer(() -> {

                    verifierExpedition();

                    expedition.expedier();

                    message.setText("Expedition reussie");
                }));

        livrer.setOnAction(e ->
                executer(() -> {

                    verifierExpedition();

                    expedition.confirmerLivraison();

                    message.setText("Livraison confirmee");
                }));

        nouvelle.setOnAction(e ->
                nouvelleExpedition());

        String styleBouton =
                "-fx-background-color: #17365d;"
                        + "-fx-text-fill: white;"
                        + "-fx-padding: 10px 18px;"
                        + "-fx-cursor: hand;";

        for (Button bouton : List.of(
                preparer, estimer, expedier,
                livrer, nouvelle)) {

            bouton.setStyle(styleBouton);
        }

        FlowPane actions = new FlowPane(
                10, 10,
                preparer, estimer,
                expedier, livrer, nouvelle
        );

        // Mise en page

        VBox root = new VBox(
                14,
                titre,
                auteur,
                new Separator(),
                formulaire,
                actions,
                new Separator(),
                cout,
                etat,
                message,
                new Label("Notifications"),
                notifications,
                nombreExpeditions
        );

        root.setPadding(new Insets(25));

        root.setStyle(
                "-fx-background-color: #f8fafc;");

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        actualiserAffichage();

        Scene scene = new Scene(scroll, 750, 720);

        stage.setTitle("ENSET - Gestion des expeditions");

        stage.setScene(scene);

        stage.show();
    }

    // Strategy et Adapter

    private PolitiqueTarifaire creerTarif(String choix) {

        return switch (choix) {

            case "Express" -> new TarifExpress();

            case "Adapter" ->
                    new AncienCalculateurAdapter(
                            new AncienCalculateur());

            default -> new TarifStandard();
        };
    }

    // Preparation de l'expedition

    private void preparerExpedition() {

        Colis colis = new Colis(
                reference.getText(),
                Double.parseDouble(
                        poids.getText().replace(',', '.'))
        );

        PolitiqueTarifaire p1 =
                creerTarif(tarif1.getValue());

        // Decorator

        if (suivi.isSelected()) {

            p1 = new SuiviRenforce(p1);
        }

        if (manutention.isSelected()) {

            p1 = new ManutentionSpeciale(p1);
        }

        PolitiqueTarifaire p2 =
                creerTarif(tarif2.getValue());

        Troncon t1 = new Troncon(
                casablanca, rabat, 90, p1);

        Troncon t2 = new Troncon(
                rabat, kenitra, 45, p2);

        if (expedition == null) {

            // Builder

            expedition = new ExpeditionBuilder()
                    .avecColis(colis)
                    .ajouterTroncon(t1)
                    .ajouterTroncon(t2)
                    .build();

            // Observer : tableau de bord

            expedition.abonner((e, ancien, nouveau) ->
                    notifications.appendText(
                            "[TABLEAU DE BORD] "
                                    + ancien + " -> " + nouveau
                                    + "\n"
                    ));

            // Observer : information client

            expedition.abonner((e, ancien, nouveau) ->
                    notifications.appendText(
                            "[CLIENT] Colis "
                                    + e.getColis().getReference()
                                    + " : " + nouveau + "\n"
                    ));

            // Singleton

            gestionnaire.enregistrer(expedition);

        } else {

            // Verification du colis

            if (!expedition.getColis().getReference()
                    .equals(colis.getReference())
                    || Double.compare(
                    expedition.getColis().getPoids(),
                    colis.getPoids()) != 0) {

                throw new IllegalArgumentException(
                        "Cliquez sur Nouvelle pour changer le colis"
                );
            }

            // State controle la modification

            expedition.modifierItineraire(
                    List.of(t1, t2)
            );
        }

        estimerCout();

        message.setText("Itineraire valide");
    }

    // Estimation

    private void estimerCout() {

        verifierExpedition();

        cout.setText(String.format(
                "Cout : %.2f DH",
                expedition.estimerCout()
        ));

        message.setText("Estimation reussie");
    }

    private void verifierExpedition() {

        if (expedition == null) {

            throw new IllegalStateException(
                    "Preparez d'abord l'expedition");
        }
    }

    // Actualisation de l'affichage

    private void actualiserAffichage() {

        if (expedition != null) {

            etat.setText(
                    "Etat : " + expedition.getEtat());

        } else {

            etat.setText("Etat : aucune expedition");
        }

        nombreExpeditions.setText(
                "Expeditions enregistrees : "
                        + gestionnaire.getExpeditions().size()
        );
    }

    // AOP : contexte de securite

    private void executer(Runnable operation) {

        ContexteSecurite.setUtilisateur(
                new Utilisateur(
                        "Utilisateur JavaFX",
                        roles.getValue()
                )
        );

        try {

            operation.run();

            message.setStyle(
                    "-fx-text-fill: #15803d;");

        } catch (RuntimeException e) {

            message.setText(
                    "Erreur : " + e.getMessage());

            message.setStyle(
                    "-fx-text-fill: #dc2626;");

        } finally {

            ContexteSecurite.clear();

            actualiserAffichage();
        }
    }

    // Nouvelle expedition

    private void nouvelleExpedition() {

        expedition = null;

        reference.clear();

        poids.setText("5");

        notifications.clear();

        cout.setText("Cout : --");

        message.setText("Nouvelle expedition");

        message.setStyle(
                "-fx-text-fill: #15803d;");

        actualiserAffichage();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
