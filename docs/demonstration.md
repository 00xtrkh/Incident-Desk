# Démonstration en salle

Démarrer `./scripts/demo.sh`, ouvrir http://localhost:5173 et utiliser les comptes du README. Prévoir environ cinq minutes. Si une session expire, se reconnecter avec le même compte. Les dossiers restent en base.

| Étape | Manipulation | Observation |
| --- | --- | --- |
| 1 | Se connecter avec Salma. Déclarer « Coupures réseau en salle B12 » (Réseau, Haute) puis « Courriel suspect » (Hameçonnage, Critique). | Les deux références apparaissent dans **Mes incidents**. Relever la référence du dossier réseau. |
| 2 | Se déconnecter, ouvrir la session de Yanis et déclarer « Accès au portail RH interrompu ». | Sa liste ne contient que ses déclarations. Relever l’URL de cette nouvelle fiche. |
| 3 | Avec Salma, ouvrir directement l’URL de Yanis. | L’API répond 403. La fiche et ses notes restent inaccessibles. |
| 4 | Avec le compte administrateur, ouvrir **Tous les incidents**, choisir le dossier réseau puis affecter Lina. | Le technicien et l’événement d’affectation apparaissent. Le dossier est encore ouvert. |
| 5 | Avec Lina, ouvrir **Incidents affectés**. Faire passer le dossier à **En cours**, puis à **Résolu**. Ajouter « Cordon remplacé, liaison stable sur les deux postes ». | La note porte le nom de Lina. L’historique indique les deux transitions. |
| 6 | Revenir dans la session de Salma et ouvrir sa fiche. | Le statut résolu, l’affectation, la note et les quatre événements sont visibles. |
| 7 | Montrer la synthèse de la recette Postman et les requêtes S05 et S06. | Le contrôle du propriétaire et celui du technicien aboutissent tous deux à 403, pour des opérations différentes. |

La collection Postman réalise également les inscriptions des deux employés à chaque passage. Le profil de démonstration fournit le technicien et l’administrateur. Pour présenter l’expiration sans attendre cinq minutes, utiliser la dernière séquence de `./scripts/recette.sh`.
