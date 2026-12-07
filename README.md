# Gestion des expéditions — Design Patterns

Projet réalisé dans le cadre de l'examen de Design Patterns à l'ENSET.

**Réalisé par :** Wahiba Moussaoui  
**Filière :** GLSID  
**Encadrant :** Pr. Youssfi

## 1. Objectif

L'application permet de gérer les expéditions de colis, de construire un itinéraire, de calculer le coût du transport et de suivre les changements d'état jusqu'à la livraison.

## 2. Technologies utilisées

- Java (JDK 27, cible Java 21)
- Maven
- AspectJ 1.9.25.1
- JavaFX
- Git et GitHub

## 3. Design Patterns utilisés

| Pattern | Rôle |
| --- | --- |
| Strategy | Choisir et remplacer la politique tarifaire. |
| Adapter | Intégrer l'ancien calculateur de prix. |
| Decorator | Ajouter les options de suivi et de manutention. |
| State | Gérer les états : PREPARATION, EN_TRANSIT et LIVREE. |
| Observer | Notifier les abonnés lors des changements d'état. |
| Builder | Construire progressivement une expédition. |
| Singleton | Centraliser les expéditions dans un gestionnaire unique. |

La programmation orientée aspect (AOP) assure la journalisation des méthodes et le contrôle d'accès. Seul le rôle AGENT peut expédier un colis ou confirmer sa livraison.

## 4. Structure du projet

```text
src/main/java/org/moussaoui/
├── model/       # Classes métier et états
├── strategy/    # Politiques tarifaires
├── adapter/     # Ancien calculateur
├── decorator/   # Options supplémentaires
├── observer/    # Notifications
├── aspects/     # Journalisation et sécurité
├── security/    # Utilisateurs et rôles
├── builder/     # Construction des expéditions
├── singleton/   # Gestionnaire des expéditions
├── javafx/      # Interface graphique
└── Main.java    # Tests
```

## 5. Exécution

Lancer les commandes suivantes depuis la racine du projet avec Maven, ou depuis Run Anything dans IntelliJ.

### Tests du modèle

```bash
mvn clean compile exec:java
```

### Interface JavaFX

```bash
mvn clean compile javafx:run
```

Sous Windows, si Maven Wrapper est présent, remplacer `mvn` par `.\mvnw.cmd` dans ces commandes.

La compilation Maven permet d'effectuer le tissage des aspects avant l'exécution.

## 6. Résultat des tests

Le scénario global utilise un colis de 5 kg sur le trajet Casablanca – Rabat – Kénitra.

- Coût final avec les deux options : 55,10 DH.
- État final : LIVREE.
- Deux notifications pour chaque observateur du test global.
- Refus des opérations sensibles pour le rôle CLIENT.
- Validation des tests des patterns et des aspects.

## 7. Interface graphique

L'interface JavaFX permet de préparer une expédition, d'estimer son coût, de l'expédier, de confirmer sa livraison et d'afficher les notifications.

Les rôles sont simulés et les expéditions sont conservées en mémoire, sans base de données.
