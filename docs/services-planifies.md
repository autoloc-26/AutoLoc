# Services Planifiés - AutoLoc

Ce document décrit les services planifiés (scheduled tasks) mis en place dans l'application AutoLoc.

## 📋 Configuration

Les services planifiés sont activés dans la classe principale `AutoLocApplication` via l'annotation `@EnableScheduling`.

## 🕐 Services Implémentés

### 1. ContratSchedulerService

**Objectif** : Identifier les contrats arrivant à échéance sous 48 heures

**Planification** : Tous les jours de la semaine (Lundi à Vendredi) à 7h00 du matin

**Expression Cron** : `0 0 7 * * MON-FRI`

**Fonctionnement** :
- Parcourt tous les contrats valides
- Vérifie si la date de fin de réservation est dans les 48 prochaines heures
- Génère des logs d'avertissement pour chaque contrat concerné
- Affiche un résumé du nombre de contrats arrivant à échéance

**Logs générés** :
```
⚠️ Contrat #123 arrive à échéance le 2026-11-29 (Réservation #456, Client: Dupont)
✓ 3 contrat(s) arrivent à échéance dans les 48 prochaines heures
```

### 2. VehiculeSchedulerService

**Objectif** : Automatiser la gestion de fin de location

**Planification** : Tous les jours à 1h00 du matin

**Expression Cron** : `0 0 1 * * *`

**Fonctionnement** :
1. Identifie toutes les réservations avec statut `CONFIRMEE` dont la date de fin est atteinte ou dépassée
2. Met à jour le statut de ces réservations à `TERMINEE`
3. Libère les véhicules concernés en remettant leur statut à `DISPONIBLE` (si actuellement `LOUE`)
4. Affiche un résumé des opérations effectuées

**Logs générés** :
```
✓ Réservation #456 terminée (Date fin: 2026-11-27)
✓ Véhicule #789 (Renault Clio) maintenant DISPONIBLE
=== Résumé de la mise à jour ===
✓ 2 réservation(s) terminée(s)
✓ 2 véhicule(s) remis à DISPONIBLE
```

## 🔧 Format des Expressions Cron

Format Spring Cron : `secondes minutes heures jour mois jour-semaine`

Exemples :
- `0 0 7 * * MON-FRI` : 7h du matin, du lundi au vendredi
- `0 0 1 * * *` : 1h du matin, tous les jours
- `0 */30 * * * *` : Toutes les 30 minutes
- `0 0 12 * * SUN` : Midi tous les dimanches

## 📊 Monitoring

Les services utilisent le système de logging SLF4J avec des niveaux appropriés :
- **INFO** : Début/fin d'exécution et résumés
- **WARN** : Alertes pour les contrats arrivant à échéance

Pour ajuster le niveau de log, modifiez `application.properties` :
```properties
logging.level.esprit.tn.autoloc.services=INFO
```

## 🚀 Utilisation

Les services s'exécutent automatiquement une fois l'application démarrée. Aucune configuration supplémentaire n'est nécessaire.

Pour désactiver temporairement le scheduling, commentez `@EnableScheduling` dans `AutoLocApplication.java`.

## 🧪 Tests Manuels

Pour tester les services sans attendre l'heure planifiée, vous pouvez :
1. Modifier temporairement l'expression cron pour une exécution immédiate
2. Appeler directement les méthodes depuis un contrôleur REST (non recommandé en production)
3. Utiliser les outils de débogage Spring pour déclencher manuellement les tâches

## ⚠️ Points d'Attention

1. **Transactions** : Le service VehiculeSchedulerService utilise `@Transactional` pour garantir la cohérence des données
2. **Performance** : Le service ContratSchedulerService utilise `@Transactional(readOnly = true)` pour optimiser les lectures
3. **Timezone** : Les heures sont basées sur le fuseau horaire du serveur. Configurez `spring.jmx.default-timezone` si nécessaire
4. **Redémarrage** : Si l'application est arrêtée pendant l'heure d'exécution planifiée, la tâche ne sera PAS exécutée (pas de rattrapage automatique)
