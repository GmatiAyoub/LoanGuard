# LoanGuard – API REST de demande de prêt

## Lancer le projet (Eclipse + Tomcat 9)
1. File > Import > Maven > Existing Maven Projects, choisir le dossier `LoanGuard`.
2. Clic droit sur le projet > Maven > Update Project (Internet requis la première fois).
3. Clic droit > Run As > Run on Server > Tomcat v9.0.
4. Ouvrir http://localhost:8080/LoanGuard/
5. Vérifier http://localhost:8080/LoanGuard/api/loan/history (doit répondre `[]` au début).

Sans Eclipse : `mvn clean package`, puis copier `target/LoanGuard.war` dans `tomcat/webapps`.

La base est créée dans `<dossier utilisateur>/loanguard/loan.db`.

## Tests Postman / soapUI
POST `http://localhost:8080/LoanGuard/api/loan/request`, en-tête `Content-Type: application/json` :

    {"nom":"Fouleni","prenom":"Flen","sexe":"M","age":30,"salaire":1500,"montant":100000,"typePret":"PERSONNEL","dureeMois":36}

| Cas | Modification | Résultat attendu |
|---|---|---|
| Acceptée | aucune (limite = 360 000 DT) | 201, accepted=true |
| Âge | "age":66 | 201, refus limite d'âge |
| Salaire | "salaire":600 | 201, refus salaire |
| Montant | "montant":400000 | 201, refus capacité |
| Champ manquant | sans "nom" | 400 |

Puis GET `/api/loan/history`, `/api/loan/history/1`, `/api/loan/stats`, `/api/openapi.json`.

## Extensions REST
- `POST /api/loan/request` accepte aussi `typePret` (`PERSONNEL`, `IMMOBILIER`, `AUTOMOBILE`) et `dureeMois` (6 à 360).
- `GET /api/loan/history/filter?status=ACCEPTEE&type=IMMOBILIER` filtre les demandes.
- `PUT /api/loan/history/{id}/status` change le statut parmi `EN_COURS`, `ACCEPTEE`, `REFUSEE` ou `ANNULEE`.
- `DELETE /api/loan/history/{id}` supprime une demande.

## Exposé oral (2 minutes)
1. Le formulaire envoie un POST JSON avec `fetch`.
2. `LoanResource.submit()` valide le format (400 si invalide).
3. `ExchangeRateService.getRate()` appelle open.er-api.com (HttpURLConnection, délai de 3 s).
4. `LoanEvaluator.evaluate()` applique : âge (18 à 65), salaire (> 600 DT), limite.
5. `LoanDAO.save()` enregistre la demande, la décision et le taux.
6. La réponse 201 revient en JSON et la page l'affiche en vert ou en rouge.

## Questions probables
- **Où est la limite d'âge ?** `LoanEvaluator.checkAge()`, appelée par `evaluate()`.
- **Si l'API de change tombe ?** Taux par défaut 1.0, `rateFallback=true`, message dans le journal. La page n'affiche pas de conversion fausse.
- **Le taux change-t-il la décision ?** Non : il sert à la conversion en EUR et à la traçabilité.
- **Pourquoi REST et pas SOAP ?** Plus léger, utilise HTTP directement, JSON simple à consommer en JavaScript. Ici POST crée une demande et GET la lit.
- **Pourquoi un refus renvoie 201 ?** La requête est valide et la demande est bien enregistrée. 400 est réservé aux données invalides.

## Hypothèse à confirmer
Le salaire saisi est **mensuel** : salaire annuel = salaire × 12.
