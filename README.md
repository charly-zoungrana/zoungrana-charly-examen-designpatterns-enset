# Système de gestion des expéditions

Projet de conception d’un système Java de préparation et de suivi d’expéditions de colis entre différents sites.

## Diagramme de classes

Le diagramme ci-dessous présente le modèle proposé et les principaux liens entre ses classes. Il sert de référence pour l’implémentation ; les noms ou détails pourront être ajustés si l’implémentation révèle un besoin.

![Diagramme de classes UML du système d’expédition](captures-diagramme/diagramme_classes-1.jpg)

## Lecture du modèle

`Expedition` est l’objet central. Elle associe un `Colis`, un itinéraire ordonné composé d’un ou plusieurs `ITroncon`, un `EtatExpedition` courant et une liste d’`Observateur`s abonnés. Elle estime le coût en additionnant le coût de chaque tronçon, options comprises.

Chaque `ITroncon` fournit ses sites de départ et d’arrivée, sa distance et le calcul de son coût. `Troncon` est l’implémentation de base : il délègue la partie tarifaire à une `PolitiqueTarifaire`. Les tronçons d’un itinéraire doivent rester cohérents : l’arrivée d’un tronçon correspond au départ du suivant. Les poids et distances doivent être strictement positifs, conformément au sujet.

`Site` porte un code, un nom et un `TypeSite` (`DEPOT`, `CENTRE_TRI` ou `POINT_RELAIS`). `Colis` porte sa référence et son poids.

## Patterns retenus

### Strategy — politiques tarifaires

`PolitiqueTarifaire` définit le calcul d’un tarif à partir du poids et de la distance. `TarifStandard` et `TarifExpress` fournissent des calculs différents, tandis que `Troncon` conserve une référence vers l’interface et l’utilise sans connaître la formule concrète.

Ce choix encapsule les règles tarifaires et permet de remplacer la politique d’un tronçon à l’exécution sans modifier `Troncon`. Il permet aussi d’ajouter de nouveaux tarifs en créant une nouvelle implémentation de l’interface.

### Adapter — ancien calculateur

`AncienCalculateur` expose une méthode historique exprimée en grammes et en centimes. `AdaptateurCalculateur` implémente `PolitiqueTarifaire` et traduit l’appel : il convertit les kilogrammes en grammes en arrondissant au gramme le plus proche, appelle l’ancien calculateur, puis convertit les centimes en dirhams.

L’adaptateur rend le composant existant utilisable dans le nouveau modèle sans changer son code ni imposer son ancienne interface aux autres classes.

### Decorator — options de tronçon cumulables

`OptionDecorator` implémente `ITroncon` et enveloppe un autre tronçon. `OptionSuiviRenforce` ajoute 3 DH et `OptionManutentionSpeciale` ajoute 7 DH au coût calculé par le tronçon enveloppé.

Comme chaque option est un décorateur, plusieurs options peuvent être empilées dynamiquement. Le modèle évite ainsi de multiplier les sous-classes de tronçons pour couvrir toutes les combinaisons d’options.

### State — cycle de vie de l’expédition

`EtatExpedition` représente le comportement associé à l’état courant. `EtatPreparation`, `EtatEnTransit` et `EtatLivree` portent les règles des trois états du sujet. L’expédition délègue à son état courant les opérations de modification d’itinéraire, d’expédition et de confirmation de livraison.

La préparation autorise les changements d’itinéraire. L’expédition ne passe en transit que si son itinéraire est valide ; la confirmation fait passer une expédition en transit à l’état livrée. Une opération interdite doit être refusée sans modifier l’état.

### Observer — notifications de changement d’état

`Expedition` permet l’abonnement et le désabonnement d’`Observateur`s. `TableauDeBord` et `ServiceInfoClient` sont des exemples de composants abonnés, qui réagissent à une notification sans coupler directement l’expédition à leurs détails d’implémentation.

Les observateurs sont notifiés après une transition d’état réussie. Une opération refusée ne déclenche donc pas une notification de changement d’état.

## Aspects transversaux AspectJ

Le diagramme distingue deux aspects qui complètent les règles métier :

- **`JournalisationAspect`** intercepte les appels aux méthodes du modèle et consigne le nom de la méthode ainsi que l’issue de l’appel : succès ou exception.
- **`SecuriteAspect`** contrôle l’accès aux opérations sensibles. Seul un utilisateur ayant le rôle `AGENT` peut expédier un colis ou confirmer sa livraison. Le contrôle doit intervenir avant l’opération afin qu’un refus ne produise aucun changement d’état.

`SecuriteContext` fournit le contexte du rôle courant, notamment avec `estAgent()`. Les aspects évitent de répéter la journalisation et le contrôle d’accès dans chaque méthode métier.

## Organisation Java envisagée

Pour garder les responsabilités lisibles, le code peut être réparti en packages selon les rôles du modèle :

```text
net.zoungrana
├── modele       (Expedition, Colis, Site, Troncon, ITroncon)
├── tarif        (PolitiqueTarifaire, tarifs, ancien calculateur, adaptateur)
├── option       (OptionDecorator et options concrètes)
├── etat         (EtatExpedition et états concrets)
├── observation  (Observateur et abonnés)
├── securite     (SecuriteContext et gestion du rôle)
└── aspect       (JournalisationAspect et SecuriteAspect)
```

Cette organisation est une proposition de découpage ; elle sera alignée sur la structure retenue au début de l’implémentation.

## Règles métier à préserver

- Le poids du colis et la distance de chaque tronçon sont strictement positifs.
- Une expédition possède un itinéraire valide composé d’au moins un tronçon avant l’estimation de son coût et son expédition.
- Les tronçons successifs respectent la continuité entre site d’arrivée et site de départ.
- Le coût total comprend le tarif de chaque tronçon et toutes les options qui l’enveloppent.
- Les transitions d’état et les contrôles d’accès refusés laissent l’expédition inchangée.

