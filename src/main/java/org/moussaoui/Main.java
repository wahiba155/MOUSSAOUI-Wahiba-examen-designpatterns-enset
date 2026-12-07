
package org.moussaoui;

import org.moussaoui.model.*;
import org.moussaoui.strategy.*;

public class Main {

    public static void main(String[] args) {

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
}
