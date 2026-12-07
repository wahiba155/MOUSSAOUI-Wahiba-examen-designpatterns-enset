
package org.moussaoui;

import org.moussaoui.model.*;
import org.moussaoui.strategy.*;
import org.moussaoui.adapter.*;
import org.moussaoui.decorator.*;
import java.util.List;
import org.moussaoui.observer.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.moussaoui.security.*;
import org.moussaoui.builder.*;
import org.moussaoui.singleton.*;

public class Main {

    public static void main(String[] args) {

        ContexteSecurite.setUtilisateur(
                new Utilisateur("Agent Test", Role.AGENT)
        );

        System.out.println("===== TEST MODELE =====");

        Site casablanca = new Site(
                "CAS", "Casablanca", TypeSite.DEPOT);

        Site rabat = new Site(
                "RAB", "Rabat", TypeSite.CENTRE_TRI);

        Site kenitra = new Site(
                "KEN", "Kenitra", TypeSite.POINT_RELAIS);

        Colis colis = new Colis("COL-001", 5);

        System.out.println(casablanca);
        System.out.println(rabat);
        System.out.println(kenitra);
        System.out.println(colis);

        System.out.println("===== TEST STRATEGY =====");

        // TEST 1 : tarif standard
        Troncon t1 = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        double cout1 = t1.calculerCout(colis.getPoids());

        verifier(cout1, 19.70);

        System.out.printf(
                "Tarif standard : %.2f DH - OK%n", cout1);

        // TEST 2 : tarif express
        Troncon t2 = new Troncon(
                rabat,
                kenitra,
                45,
                new TarifExpress()
        );

        double cout2 = t2.calculerCout(colis.getPoids());

        verifier(cout2, 25.40);

        System.out.printf(
                "Tarif express : %.2f DH - OK%n", cout2);

        // TEST 3 : changement dynamique de strategie
        Troncon t1Express =
                t1.avecPolitique(new TarifExpress());

        double nouveauCout =
                t1Express.calculerCout(colis.getPoids());

        verifier(nouveauCout, 30.80);

        System.out.printf(
                "Changement de strategie : %.2f DH - OK%n",
                nouveauCout);

        verifier(t1.calculerCout(colis.getPoids()), 19.70);

        // TEST 4 : poids invalide
        testerRefus("Poids negatif",
                () -> new Colis("COL-002", -5));

        // TEST 5 : poids nul
        testerRefus("Poids nul",
                () -> new Colis("COL-003", 0));

        // TEST 6 : distance invalide
        testerRefus("Distance negative",
                () -> new Troncon(
                        casablanca,
                        rabat,
                        -90,
                        new TarifStandard()));

        // TEST 7 : distance nulle
        testerRefus("Distance nulle",
                () -> new Troncon(
                        casablanca,
                        rabat,
                        0,
                        new TarifStandard()));

        System.out.println(
                "===== TOUS LES TESTS STRATEGY OK =====");

        testerAdapter(casablanca, rabat);
        testerDecorator(casablanca, rabat);
        testerExpedition(casablanca, rabat, kenitra);
        testerState(casablanca, rabat, kenitra);
        testerObserver(casablanca, rabat, kenitra);
        testerJournalisation(casablanca, rabat);
        testerSecurite(casablanca, rabat);

        ContexteSecurite.clear();

        testerBuilder(casablanca, rabat, kenitra);

        testerSingleton(casablanca, rabat);

        testerGlobal(casablanca, rabat, kenitra);

    }

    private static void verifier(
            double resultat, double attendu) {

        if (!Double.isFinite(resultat)
                || Math.abs(resultat - attendu) > 0.000001) {

            throw new IllegalStateException(
                    "Attendu : " + attendu
                            + ", obtenu : " + resultat);
        }
    }

    private static void testerRefus(
            String nom, Runnable operation) {

        try {
            operation.run();

            throw new IllegalStateException(
                    nom + " : TEST ECHEC");

        } catch (IllegalArgumentException e) {

            System.out.println(nom + " : REFUS OK");
        }

    }
    private static void testerAdapter(
            Site casablanca, Site rabat) {

        System.out.println("\n===== TEST ADAPTER =====");

        AncienCalculateur ancienCalculateur =
                new AncienCalculateur();

        PolitiqueTarifaire adapter =
                new AncienCalculateurAdapter(
                        ancienCalculateur);

        // TEST 1 : ancien calculateur directement

        int prixCentimes =
                ancienCalculateur.prixCentimes(5000, 90);

        verifier(prixCentimes, 2400);

        System.out.println(
                "Ancien calculateur : "
                        + prixCentimes + " centimes - OK");

        // TEST 2 : utilisation de l'adaptateur

        double prixDH = adapter.calculerCout(5, 90);

        verifier(prixDH, 24.00);

        System.out.printf(
                "Adapter : %.2f DH - OK%n", prixDH);

        // TEST 3 : poids decimal et arrondi

        double prixDecimal =
                adapter.calculerCout(2.3456, 90);

        verifier(prixDecimal, 18.69);

        System.out.printf(
                "Poids decimal : %.2f DH - OK%n",
                prixDecimal);

        // TEST 4 : verification exacte des conversions

        AncienCalculateur calculateurTest =
                new AncienCalculateur() {

                    @Override
                    public int prixCentimes(
                            int poidsGrammes,
                            double distanceKm) {

                        verifier(poidsGrammes, 2346);
                        verifier(distanceKm, 90);

                        return 1234;
                    }
                };

        PolitiqueTarifaire adapterTest =
                new AncienCalculateurAdapter(calculateurTest);

        verifier(adapterTest.calculerCout(2.3456, 90),
                12.34);

        System.out.println(
                "Conversion kg vers grammes : OK");

        System.out.println(
                "Conversion centimes vers DH : OK");

        // TEST 5 : utilisation dans un troncon

        Troncon troncon = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        Troncon tronconAdapte =
                troncon.avecPolitique(adapter);

        verifier(troncon.calculerCout(5), 19.70);
        verifier(tronconAdapte.calculerCout(5), 24.00);

        System.out.printf(
                "Troncon avec Strategy : %.2f DH - OK%n",
                troncon.calculerCout(5));

        System.out.printf(
                "Troncon avec Adapter : %.2f DH - OK%n",
                tronconAdapte.calculerCout(5));

        System.out.println(
                "===== TOUS LES TESTS ADAPTER OK =====");
    }

    private static void testerDecorator(
            Site casablanca, Site rabat) {

        System.out.println("\n===== TEST DECORATOR =====");

        double poids = 5;
        double distance = 90;

        // TEST 1 : Tarif sans option

        PolitiqueTarifaire standard =
                new TarifStandard();

        double coutStandard =
                standard.calculerCout(poids, distance);

        verifier(coutStandard, 19.70);

        System.out.printf(
                "Tarif standard : %.2f DH - OK%n",
                coutStandard
        );

        // TEST 2 : Option suivi renforce

        PolitiqueTarifaire suivi =
                new SuiviRenforce(standard);

        double coutSuivi =
                suivi.calculerCout(poids, distance);

        verifier(coutSuivi, 22.70);

        System.out.printf(
                "Standard + suivi : %.2f DH - OK%n",
                coutSuivi
        );

        // TEST 3 : Option manutention speciale

        PolitiqueTarifaire manutention =
                new ManutentionSpeciale(standard);

        double coutManutention =
                manutention.calculerCout(poids, distance);

        verifier(coutManutention, 26.70);

        System.out.printf(
                "Standard + manutention : %.2f DH - OK%n",
                coutManutention
        );

        // TEST 4 : Cumul des deux options

        PolitiqueTarifaire deuxOptions =
                new ManutentionSpeciale(
                        new SuiviRenforce(standard)
                );

        double coutDeuxOptions =
                deuxOptions.calculerCout(poids, distance);

        verifier(coutDeuxOptions, 29.70);

        System.out.printf(
                "Standard + deux options : %.2f DH - OK%n",
                coutDeuxOptions
        );

        // TEST 5 : Decorator avec Strategy Express

        PolitiqueTarifaire expressDecore =
                new ManutentionSpeciale(
                        new SuiviRenforce(
                                new TarifExpress()
                        )
                );

        double coutExpress =
                expressDecore.calculerCout(poids, distance);

        verifier(coutExpress, 40.80);

        System.out.printf(
                "Express + deux options : %.2f DH - OK%n",
                coutExpress
        );

        // TEST 6 : Decorator avec Adapter

        PolitiqueTarifaire adapterDecore =
                new SuiviRenforce(
                        new AncienCalculateurAdapter(
                                new AncienCalculateur()
                        )
                );

        double coutAdapter =
                adapterDecore.calculerCout(poids, distance);

        verifier(coutAdapter, 27.00);

        System.out.printf(
                "Adapter + suivi : %.2f DH - OK%n",
                coutAdapter
        );

        // TEST 7 : Utilisation dans un troncon

        Troncon troncon = new Troncon(
                casablanca,
                rabat,
                distance,
                standard
        );

        Troncon tronconAvecOptions =
                troncon.avecPolitique(deuxOptions);

        verifier(troncon.calculerCout(poids), 19.70);

        verifier(
                tronconAvecOptions.calculerCout(poids),
                29.70
        );

        System.out.printf(
                "Troncon sans option : %.2f DH - OK%n",
                troncon.calculerCout(poids)
        );

        System.out.printf(
                "Troncon avec options : %.2f DH - OK%n",
                tronconAvecOptions.calculerCout(poids)
        );

        System.out.println(
                "===== TOUS LES TESTS DECORATOR OK ====="
        );
    }


    private static void testerExpedition(
            Site casablanca, Site rabat, Site kenitra) {

        System.out.println("\n===== TEST EXPEDITION =====");

        Colis colis = new Colis("COL-004", 5);

        Expedition expedition = new Expedition(colis);

        // TEST 1 : itineraire initial vide

        if (expedition.itineraireValide()) {
            throw new IllegalStateException("TEST ECHEC");
        }

        System.out.println("Itineraire initial vide : OK");

        // TEST 2 : estimation sans itineraire

        boolean estimationRefusee = false;

        try {
            expedition.estimerCout();

        } catch (IllegalStateException e) {

            estimationRefusee = true;
        }

        if (!estimationRefusee) {
            throw new IllegalStateException("TEST ECHEC");
        }

        System.out.println(
                "Estimation sans itineraire : REFUS OK");

        // TEST 3 : creation des troncons

        Troncon t1 = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        Troncon t2 = new Troncon(
                rabat,
                kenitra,
                45,
                new TarifExpress()
        );

        expedition.modifierItineraire(List.of(t1, t2));

        if (!expedition.itineraireValide()) {
            throw new IllegalStateException("TEST ECHEC");
        }

        System.out.println("Itineraire valide : OK");

        // TEST 4 : cout total sans options

        double total = expedition.estimerCout();

        verifier(total, 45.10);

        System.out.printf(
                "Cout total sans options : %.2f DH - OK%n",
                total
        );

        // TEST 5 : ajout des options

        Troncon t1AvecOption = t1.avecPolitique(
                new SuiviRenforce(new TarifStandard())
        );

        Troncon t2AvecOption = t2.avecPolitique(
                new ManutentionSpeciale(new TarifExpress())
        );

        expedition.modifierItineraire(
                List.of(t1AvecOption, t2AvecOption)
        );

        double totalOptions = expedition.estimerCout();

        verifier(totalOptions, 55.10);

        System.out.printf(
                "Cout total avec options : %.2f DH - OK%n",
                totalOptions
        );

        // TEST 6 : itineraire discontinu

        testerRefus(
                "Itineraire discontinu",
                () -> expedition.modifierItineraire(
                        List.of(t2, t1))
        );

        // TEST 7 : itineraire vide

        testerRefus(
                "Modification avec itineraire vide",
                () -> expedition.modifierItineraire(
                        List.of())
        );

        // TEST 8 : ancien itineraire conserve

        verifier(expedition.estimerCout(), 55.10);

        System.out.println(
                "Ancien itineraire conserve : OK");

        // TEST 9 : protection de la liste

        boolean modificationRefusee = false;

        try {

            expedition.getItineraire().clear();

        } catch (UnsupportedOperationException e) {

            modificationRefusee = true;
        }

        if (!modificationRefusee) {
            throw new IllegalStateException("TEST ECHEC");
        }

        System.out.println(
                "Protection de l'itineraire : OK");

        System.out.println(
                "===== TOUS LES TESTS EXPEDITION OK =====");
    }



    private static void testerState(
            Site casablanca, Site rabat, Site kenitra) {

        System.out.println("\n===== TEST STATE =====");

        Colis colis = new Colis("COL-005", 5);

        Expedition expedition = new Expedition(colis);

        Troncon t1 = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        Troncon t2 = new Troncon(
                rabat,
                kenitra,
                45,
                new TarifExpress()
        );

        // =====================================
        // ETAT 1 : PREPARATION
        // =====================================

        System.out.println("\n--- PREPARATION ---");

        verifierEtat(expedition, "PREPARATION");

        testerTransitionInterdite(
                "Expedition sans itineraire",
                expedition,
                expedition::expedier
        );

        testerTransitionInterdite(
                "Livraison en preparation",
                expedition,
                expedition::confirmerLivraison
        );

        expedition.modifierItineraire(
                List.of(t1, t2)
        );

        verifier(expedition.estimerCout(), 45.10);

        System.out.println(
                "Modification en preparation : OK");

        // =====================================
        // TRANSITION : PREPARATION -> EN TRANSIT
        // =====================================

        expedition.expedier();

        System.out.println(
                "Transition PREPARATION -> EN_TRANSIT : OK");

        verifierEtat(expedition, "EN_TRANSIT");

        // =====================================
        // ETAT 2 : EN TRANSIT
        // =====================================

        System.out.println("\n--- EN TRANSIT ---");

        testerTransitionInterdite(
                "Modification en transit",
                expedition,
                () -> expedition.modifierItineraire(
                        List.of(t1))
        );

        testerTransitionInterdite(
                "Deuxieme expedition",
                expedition,
                expedition::expedier
        );

        verifier(expedition.estimerCout(), 45.10);

        System.out.println(
                "Estimation en transit : OK");

        // =====================================
        // TRANSITION : EN TRANSIT -> LIVREE
        // =====================================

        expedition.confirmerLivraison();

        System.out.println(
                "Transition EN_TRANSIT -> LIVREE : OK");

        verifierEtat(expedition, "LIVREE");

        // =====================================
        // ETAT 3 : LIVREE
        // =====================================

        System.out.println("\n--- LIVREE ---");

        testerTransitionInterdite(
                "Modification apres livraison",
                expedition,
                () -> expedition.modifierItineraire(
                        List.of(t1))
        );

        testerTransitionInterdite(
                "Expedition apres livraison",
                expedition,
                expedition::expedier
        );

        testerTransitionInterdite(
                "Deuxieme livraison",
                expedition,
                expedition::confirmerLivraison
        );

        verifier(expedition.estimerCout(), 45.10);

        System.out.println(
                "Estimation apres livraison : OK");

        verifierEtat(expedition, "LIVREE");

        System.out.println(
                "\n===== TOUS LES TESTS STATE OK =====");
    }

    private static void verifierEtat(
            Expedition expedition,
            String attendu) {

        if (!attendu.equals(expedition.getEtat())) {

            throw new IllegalStateException(
                    "Etat attendu : " + attendu
                            + ", obtenu : "
                            + expedition.getEtat()
            );
        }

        System.out.println(
                "Etat " + attendu + " : OK");
    }
    private static void testerTransitionInterdite(
            String nom,
            Expedition expedition,
            Runnable operation) {

        String ancienEtat = expedition.getEtat();

        List<Troncon> ancienItineraire =
                expedition.getItineraire();

        boolean refusee = false;

        try {

            operation.run();

        } catch (IllegalStateException e) {

            refusee = true;

            System.out.println(nom + " : REFUS OK");
        }

        if (!refusee) {

            throw new IllegalStateException(
                    nom + " : TEST ECHEC");
        }

        if (!ancienEtat.equals(expedition.getEtat())) {

            throw new IllegalStateException(
                    "L'etat a ete modifie illegalement");
        }

        if (!ancienItineraire.equals(
                expedition.getItineraire())) {

            throw new IllegalStateException(
                    "L'itineraire a ete modifie illegalement");
        }

        System.out.println(
                "Etat et itineraire inchanges : OK");
    }


    private static void testerObserver(
            Site casablanca, Site rabat, Site kenitra) {

        System.out.println("\n===== TEST OBSERVER =====");

        Colis colis = new Colis("COL-006", 5);

        Expedition expedition = new Expedition(colis);

        TableauDeBord tableauDeBord =
                new TableauDeBord();

        ServiceInformationClient serviceClient =
                new ServiceInformationClient();

        // TEST 1 : abonnement

        System.out.println("\n--- TEST 1 : ABONNEMENT ---");

        expedition.abonner(tableauDeBord);
        expedition.abonner(serviceClient);

        // Tentative de double abonnement

        expedition.abonner(tableauDeBord);

        verifier(tableauDeBord.getNombreNotifications(), 0);
        verifier(serviceClient.getNombreNotifications(), 0);

        System.out.println("Abonnement : OK");

        // TEST 2 : transition interdite

        System.out.println(
                "\n--- TEST 2 : TRANSITION INTERDITE ---");

        testerTransitionInterdite(
                "Expedition sans itineraire",
                expedition,
                expedition::expedier
        );

        verifier(tableauDeBord.getNombreNotifications(), 0);
        verifier(serviceClient.getNombreNotifications(), 0);

        System.out.println(
                "Aucune notification apres refus : OK");

        // TEST 3 : preparation de l'itineraire

        System.out.println(
                "\n--- TEST 3 : ITINERAIRE ---");

        Troncon t1 = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        Troncon t2 = new Troncon(
                rabat,
                kenitra,
                45,
                new TarifExpress()
        );

        expedition.modifierItineraire(
                List.of(t1, t2)
        );

        verifier(tableauDeBord.getNombreNotifications(), 0);
        verifier(serviceClient.getNombreNotifications(), 0);

        System.out.println(
                "Modification sans notification : OK");

        // TEST 4 : changement d'etat reussi

        System.out.println(
                "\n--- TEST 4 : EXPEDITION ---");

        expedition.expedier();

        verifierEtat(expedition, "EN_TRANSIT");

        verifier(tableauDeBord.getNombreNotifications(), 1);
        verifier(serviceClient.getNombreNotifications(), 1);

        System.out.println(
                "Notification des deux observateurs : OK");

        System.out.println(
                "Absence de notification en double : OK");

        // TEST 5 : nouvelle expedition interdite

        System.out.println(
                "\n--- TEST 5 : NOUVEAU REFUS ---");

        testerTransitionInterdite(
                "Deuxieme expedition",
                expedition,
                expedition::expedier
        );

        verifier(tableauDeBord.getNombreNotifications(), 1);
        verifier(serviceClient.getNombreNotifications(), 1);

        System.out.println(
                "Compteurs inchanges apres refus : OK");

        // TEST 6 : desabonnement

        System.out.println(
                "\n--- TEST 6 : DESABONNEMENT ---");

        expedition.desabonner(serviceClient);

        System.out.println(
                "Service Information Client desabonne");

        // TEST 7 : confirmation de livraison

        System.out.println(
                "\n--- TEST 7 : LIVRAISON ---");

        expedition.confirmerLivraison();

        verifierEtat(expedition, "LIVREE");

        verifier(tableauDeBord.getNombreNotifications(), 2);
        verifier(serviceClient.getNombreNotifications(), 1);

        System.out.println(
                "Notification du tableau de bord : OK");

        System.out.println(
                "Respect du desabonnement : OK");

        // Bilan

        System.out.println("\n--- BILAN ---");

        System.out.println(
                "Notifications TableauDeBord : "
                        + tableauDeBord.getNombreNotifications());

        System.out.println(
                "Notifications ServiceInformationClient : "
                        + serviceClient.getNombreNotifications());

        System.out.println(
                "\n===== TOUS LES TESTS OBSERVER OK =====");
    }


    private static void testerJournalisation(
            Site casablanca, Site rabat) {

        System.out.println(
                "\n===== TEST AOP JOURNALISATION =====");

        ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

        PrintStream consoleOriginale = System.out;

        PrintStream capture = new PrintStream(
                buffer, true, StandardCharsets.UTF_8);

        try {

            System.setOut(capture);

            Colis colis = new Colis("COL-007", 5);

            Expedition expedition = new Expedition(colis);

            // TEST 1 : Expedition interdite

            testerTransitionInterdite(
                    "Expedition sans itineraire",
                    expedition,
                    expedition::expedier
            );

            // TEST 2 : Itineraire valide

            Troncon t1 = new Troncon(
                    casablanca,
                    rabat,
                    90,
                    new TarifStandard()
            );

            expedition.modifierItineraire(List.of(t1));

            // TEST 3 : Estimation du cout

            verifier(expedition.estimerCout(), 19.70);

            // TEST 4 : Expedition reussie

            expedition.expedier();

            verifierEtat(expedition, "EN_TRANSIT");

            // TEST 5 : Livraison reussie

            expedition.confirmerLivraison();

            verifierEtat(expedition, "LIVREE");

        } finally {

            System.setOut(consoleOriginale);
            capture.close();
        }

        String logs = buffer.toString(
                StandardCharsets.UTF_8);

        System.out.println(logs);

        verifierLog(logs,
                "[LOG] Expedition.expedier : EXCEPTION");

        verifierLog(logs,
                "[LOG] Expedition.modifierItineraire : SUCCES");

        verifierLog(logs,
                "[LOG] Expedition.estimerCout : SUCCES");

        verifierLog(logs,
                "[LOG] TarifStandard.calculerCout : SUCCES");

        verifierLog(logs,
                "[LOG] Expedition.expedier : SUCCES");

        verifierLog(logs,
                "[LOG] Expedition.confirmerLivraison : SUCCES");

        verifierLog(logs,
                "[LOG] Expedition.verifierItineraire : SUCCES");

        System.out.println(
                "===== TOUS LES TESTS JOURNALISATION OK =====");
    }



    private static void verifierLog(
            String logs, String attendu) {

        if (!logs.contains(attendu)) {

            throw new IllegalStateException(
                    "Log manquant : " + attendu);
        }

        System.out.println(
                "Log verifie : " + attendu + " - OK");
    }


    private static void testerSecurite(
            Site casablanca, Site rabat) {

        System.out.println("\n===== TEST AOP SECURITE =====");

        Utilisateur agent =
                new Utilisateur("Wahiba", Role.AGENT);

        Utilisateur client =
                new Utilisateur("Client Test", Role.CLIENT);

        Colis colis = new Colis("COL-008", 5);

        Expedition expedition = new Expedition(colis);

        TableauDeBord tableauDeBord = new TableauDeBord();

        expedition.abonner(tableauDeBord);

        Troncon troncon = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        expedition.modifierItineraire(List.of(troncon));

        // TEST 1 : CLIENT ne peut pas expedier

        System.out.println("\n--- TEST 1 : CLIENT ---");

        ContexteSecurite.setUtilisateur(client);

        testerAccesRefuse(
                "Expedition par CLIENT",
                expedition,
                expedition::expedier
        );

        verifierEtat(expedition, "PREPARATION");

        verifier(tableauDeBord.getNombreNotifications(), 0);

        // TEST 2 : Aucun utilisateur connecte

        System.out.println("\n--- TEST 2 : NON CONNECTE ---");

        ContexteSecurite.clear();

        testerAccesRefuse(
                "Expedition sans utilisateur",
                expedition,
                expedition::expedier
        );

        verifierEtat(expedition, "PREPARATION");

        verifier(tableauDeBord.getNombreNotifications(), 0);

        // TEST 3 : AGENT autorise a expedier

        System.out.println("\n--- TEST 3 : AGENT ---");

        ContexteSecurite.setUtilisateur(agent);

        expedition.expedier();

        verifierEtat(expedition, "EN_TRANSIT");

        verifier(tableauDeBord.getNombreNotifications(), 1);

        System.out.println("Expedition par AGENT : OK");

        // TEST 4 : CLIENT ne peut pas livrer

        System.out.println("\n--- TEST 4 : LIVRAISON CLIENT ---");

        ContexteSecurite.setUtilisateur(client);

        testerAccesRefuse(
                "Livraison par CLIENT",
                expedition,
                expedition::confirmerLivraison
        );

        verifierEtat(expedition, "EN_TRANSIT");

        verifier(tableauDeBord.getNombreNotifications(), 1);

        // TEST 5 : Livraison sans utilisateur

        ContexteSecurite.clear();

        testerAccesRefuse(
                "Livraison sans utilisateur",
                expedition,
                expedition::confirmerLivraison
        );

        verifier(tableauDeBord.getNombreNotifications(), 1);

        // TEST 6 : AGENT autorise a livrer

        System.out.println("\n--- TEST 6 : LIVRAISON AGENT ---");

        ContexteSecurite.setUtilisateur(agent);

        expedition.confirmerLivraison();

        verifierEtat(expedition, "LIVREE");

        verifier(tableauDeBord.getNombreNotifications(), 2);

        System.out.println("Livraison par AGENT : OK");

        // TEST 7 : Estimation accessible au CLIENT

        ContexteSecurite.setUtilisateur(client);

        verifier(expedition.estimerCout(), 19.70);

        System.out.println("Estimation par CLIENT : OK");

        // Bilan

        System.out.println(
                "Notifications totales : "
                        + tableauDeBord.getNombreNotifications());

        ContexteSecurite.clear();

        System.out.println(
                "\n===== TOUS LES TESTS SECURITE OK =====");
    }


    private static void testerAccesRefuse(
            String nom,
            Expedition expedition,
            Runnable operation) {

        String ancienEtat = expedition.getEtat();

        List<Troncon> ancienItineraire =
                expedition.getItineraire();

        boolean refuse = false;

        ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

        PrintStream consoleOriginale = System.out;

        PrintStream capture = new PrintStream(
                buffer, true, StandardCharsets.UTF_8);

        try {

            System.setOut(capture);

            operation.run();

        } catch (SecurityException e) {

            refuse = true;

        } finally {

            System.setOut(consoleOriginale);
            capture.close();
        }

        String logs = buffer.toString(StandardCharsets.UTF_8);

        System.out.println(logs);

        if (!refuse) {

            throw new IllegalStateException(
                    nom + " : TEST ECHEC");
        }

        if (!ancienEtat.equals(expedition.getEtat())) {

            throw new IllegalStateException(
                    "Etat modifie illegalement");
        }

        if (!ancienItineraire.equals(
                expedition.getItineraire())) {

            throw new IllegalStateException(
                    "Itineraire modifie illegalement");
        }

        verifierLog(logs, "[SECURITE] ACCES REFUSE");

        String methode = nom.startsWith("Expedition")
                ? "expedier" : "confirmerLivraison";

        verifierLog(
                logs,
                "[LOG] Expedition." + methode
                        + " : EXCEPTION"
        );

        System.out.println(nom + " : REFUS OK");

        System.out.println(
                "Etat et itineraire inchanges : OK");
    }



    private static void testerGlobal(
            Site casablanca, Site rabat, Site kenitra) {

        System.out.println("\n===== TEST GLOBAL =====");

        Utilisateur agent =
                new Utilisateur("Wahiba", Role.AGENT);

        Utilisateur client =
                new Utilisateur("Client Test", Role.CLIENT);

        ContexteSecurite.setUtilisateur(agent);

        try {

            // STRATEGY + DECORATOR

            PolitiqueTarifaire p1 =
                    new ManutentionSpeciale(
                            new SuiviRenforce(
                                    new TarifStandard()
                            )
                    );

            Troncon t1 = new Troncon(
                    casablanca, rabat, 90, p1);

            // ADAPTER

            PolitiqueTarifaire p2 =
                    new AncienCalculateurAdapter(
                            new AncienCalculateur());

            Troncon t2 = new Troncon(
                    rabat, kenitra, 45, p2);

            // BUILDER

            Expedition expedition = new ExpeditionBuilder()
                    .avecColis(new Colis("COL-GLOBAL", 5))
                    .ajouterTroncon(t1)
                    .ajouterTroncon(t2)
                    .build();

            verifierEtat(expedition, "PREPARATION");

            verifier(expedition.estimerCout(), 49.20);

            System.out.println(
                    "Cout avec Adapter : 49.20 DH - OK");

            // SINGLETON

            GestionnaireExpeditions gestionnaire =
                    GestionnaireExpeditions.getInstance();

            gestionnaire.enregistrer(expedition);

            if (!GestionnaireExpeditions.getInstance()
                    .getExpeditions().contains(expedition)) {

                throw new IllegalStateException(
                        "Enregistrement impossible");
            }

            System.out.println(
                    "Enregistrement Singleton : OK");

            // CHANGEMENT STRATEGY

            Troncon t2Express =
                    t2.avecPolitique(new TarifExpress());

            expedition.modifierItineraire(
                    List.of(t1, t2Express)
            );

            verifier(expedition.estimerCout(), 55.10);

            System.out.println(
                    "Cout final : 55.10 DH - OK");

            // OBSERVER

            TableauDeBord tableau = new TableauDeBord();

            ServiceInformationClient serviceClient =
                    new ServiceInformationClient();

            expedition.abonner(tableau);
            expedition.abonner(serviceClient);

            // SECURITE : CLIENT REFUSE

            ContexteSecurite.setUtilisateur(client);

            testerAccesRefuse(
                    "Expedition globale par CLIENT",
                    expedition,
                    expedition::expedier
            );

            verifierEtat(expedition, "PREPARATION");

            verifier(tableau.getNombreNotifications(), 0);
            verifier(serviceClient.getNombreNotifications(), 0);

            // STATE : EXPEDITION PAR AGENT

            ContexteSecurite.setUtilisateur(agent);

            expedition.expedier();

            verifierEtat(expedition, "EN_TRANSIT");

            verifier(tableau.getNombreNotifications(), 1);
            verifier(serviceClient.getNombreNotifications(), 1);

            // Modification interdite en transit

            testerTransitionInterdite(
                    "Modification en transit",
                    expedition,
                    () -> expedition.modifierItineraire(
                            List.of(t1))
            );

            // SECURITE : LIVRAISON CLIENT REFUSEE

            ContexteSecurite.setUtilisateur(client);

            testerAccesRefuse(
                    "Livraison globale par CLIENT",
                    expedition,
                    expedition::confirmerLivraison
            );

            verifierEtat(expedition, "EN_TRANSIT");

            verifier(tableau.getNombreNotifications(), 1);
            verifier(serviceClient.getNombreNotifications(), 1);

            // Livraison par AGENT

            ContexteSecurite.setUtilisateur(agent);

            expedition.confirmerLivraison();

            verifierEtat(expedition, "LIVREE");

            verifier(tableau.getNombreNotifications(), 2);
            verifier(serviceClient.getNombreNotifications(), 2);

            verifier(expedition.estimerCout(), 55.10);

            // BILAN GLOBAL

            System.out.println("\n===== BILAN GLOBAL =====");

            System.out.println("Colis : "
                    + expedition.getColis().getReference());

            System.out.println("Etat final : "
                    + expedition.getEtat());

            System.out.printf("Cout final : %.2f DH%n",
                    expedition.estimerCout());

            System.out.println("Notifications Tableau : "
                    + tableau.getNombreNotifications());

            System.out.println("Notifications Client : "
                    + serviceClient.getNombreNotifications());

            System.out.println(
                    "===== TOUS LES TESTS GLOBAUX OK =====");

        } finally {

            ContexteSecurite.clear();
        }
    }


    private static void testerBuilder(
            Site casablanca, Site rabat, Site kenitra) {

        System.out.println("\n===== TEST BUILDER =====");

        Colis colis = new Colis("COL-BUILDER", 5);

        Troncon t1 = new Troncon(
                casablanca, rabat, 90,
                new TarifStandard()
        );

        Troncon t2 = new Troncon(
                rabat, kenitra, 45,
                new TarifExpress()
        );

        // Construction avec Builder

        Expedition expedition = new ExpeditionBuilder()
                .avecColis(colis)
                .ajouterTroncon(t1)
                .ajouterTroncon(t2)
                .build();

        verifier(expedition.getItineraire().size(), 2);

        verifier(expedition.estimerCout(), 45.10);

        verifierEtat(expedition, "PREPARATION");

        System.out.println("Construction avec Builder : OK");

        System.out.printf("Cout total : %.2f DH - OK%n",
                expedition.estimerCout());

        // Test sans colis

        testerRefus(
                "Builder sans colis",
                () -> new ExpeditionBuilder()
                        .ajouterTroncon(t1)
                        .build()
        );

        // Test sans itineraire

        testerRefus(
                "Builder sans itineraire",
                () -> new ExpeditionBuilder()
                        .avecColis(colis)
                        .build()
        );

        // Test itineraire discontinu

        testerRefus(
                "Builder avec itineraire discontinu",
                () -> new ExpeditionBuilder()
                        .avecColis(colis)
                        .ajouterTroncon(t2)
                        .ajouterTroncon(t1)
                        .build()
        );

        System.out.println(
                "===== TOUS LES TESTS BUILDER OK =====");
    }

    private static void testerSingleton(
            Site casablanca, Site rabat) {

        System.out.println("\n===== TEST SINGLETON =====");

        GestionnaireExpeditions g1 =
                GestionnaireExpeditions.getInstance();

        GestionnaireExpeditions g2 =
                GestionnaireExpeditions.getInstance();

        // TEST 1 : meme instance

        if (g1 != g2) {

            throw new IllegalStateException(
                    "Singleton non respecte");
        }

        System.out.println("Instance unique : OK");

        // TEST 2 : creation d'une expedition

        Expedition expedition = new ExpeditionBuilder()
                .avecColis(new Colis("COL-SINGLETON", 5))
                .ajouterTroncon(new Troncon(
                        casablanca,
                        rabat,
                        90,
                        new TarifStandard()
                ))
                .build();

        int nombreInitial = g1.getExpeditions().size();

        // Enregistrement depuis g1

        g1.enregistrer(expedition);

        // Consultation depuis g2

        verifier(
                g2.getExpeditions().size(),
                nombreInitial + 1
        );

        if (!g2.getExpeditions().contains(expedition)) {

            throw new IllegalStateException(
                    "Expedition non partagee");
        }

        System.out.println("Liste partagee : OK");

        // TEST 3 : eviter le double enregistrement

        g2.enregistrer(expedition);

        verifier(
                g1.getExpeditions().size(),
                nombreInitial + 1
        );

        System.out.println(
                "Absence de double enregistrement : OK");

        System.out.println(
                "===== TOUS LES TESTS SINGLETON OK =====");
    }



}
