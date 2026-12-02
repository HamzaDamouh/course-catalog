# OpenSSF Scorecard des projets amont

Relevé du 1er décembre 2026 via l'API publique (`./scripts/scorecard.sh`).
Scorecard évalue les pratiques d'un dépôt (sur 10), pas la sécurité d'une version précise.

| Dépôt | Utilisé pour | Score | Date de l'analyse | Points notables |
|---|---|---|---|---|
| github.com/apache/commons-text | commons-text | 8.4 | 30/11/2026 | Maintained 10, Fuzzing 10, SAST 10, Code-Review 0 |
| github.com/FasterXML/jackson-databind | jackson-databind | 7.8 | 30/11/2026 | Maintained 10, Fuzzing 10, Security-Policy 10, Code-Review 0 |
| github.com/FasterXML/jackson-dataformats-text | jackson-dataformat-yaml | 7.1 | 30/11/2026 | Maintained 10, Fuzzing 10, Code-Review 1, SAST 0 |
| github.com/apache/logging-log4j2 | log4j-api, log4j-core | 8.3 | 22/04/2024 | Résultat publié ancien : à relancer avec la CLI Scorecard |
| bitbucket.org/snakeyaml/snakeyaml | snakeyaml | aucun | — | Bitbucket n'est pas couvert par Scorecard |

Lecture :

- Les trois projets notés récemment sont activement maintenus (Maintained 10) et fuzzés
  en continu (Fuzzing 10). Le risque de nos dépendances vient de notre retard de mise à jour,
  pas d'un abandon des projets amont.
- Code-Review à 0 ou 1 : les mainteneurs fusionnent souvent sans revue formelle d'un tiers.
  C'est un signal sur la chaîne amont (un compte compromis suffit), pas une vulnérabilité.
- Signed-Releases vaut -1 (non évaluable) : le contrôle cherche des releases GitHub avec
  artefacts, alors que ces projets publient leurs binaires sur Maven Central.
- Le composant le plus exposé de notre arbre (snakeyaml, 7 CVE) est précisément celui
  que Scorecard ne sait pas évaluer : l'outil a un angle mort.
