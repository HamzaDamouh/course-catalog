# course-catalog

Petit service REST Java (JDK `HttpServer`, sans framework) servant un catalogue de cours lu
dans un fichier YAML. Il sert de cas d'étude pour la sécurité de la chaîne de dépendances Maven :
inventaire (SBOM CycloneDX), détection des CVE (OWASP Dependency-Check / NVD), remédiation et CI.

La branche `main` contient volontairement des versions de 2022 vulnérables. La correction est
fournie sous forme de patch dans `remediation/`.

## Prérequis

- JDK 17 ou 21 (le code cible Java 11 via `maven.compiler.release`)
- Maven 3.9 ou plus récent
- Optionnel : une clé API NVD (https://nvd.nist.gov/developers/request-an-api-key)

## Commandes

| Objectif | Commande |
|---|---|
| Compiler, tester, produire le SBOM | `mvn verify` → `target/bom.json` |
| Lancer l'API (port 8080) | `mvn -q exec:java` puis `curl localhost:8080/api/courses` |
| Voir l'arbre des dépendances | `mvn dependency:tree` |
| Télécharger / mettre à jour la base NVD | `NVD_API_KEY=... mvn dependency-check:update-only` |
| Même chose sans clé (miroir) | `mvn dependency-check:update-only "-DnvdDatafeedUrl=https://dependency-check.github.io/DependencyCheck_Builder/nvd_cache/nvdcve-{0}.json.gz"` |
| Analyser les dépendances | `mvn dependency-check:check` → `target/dependency-check-report.html` |
| Analyser sans réseau (base déjà en local) | `mvn dependency-check:check -DautoUpdate=false` |
| Notes OpenSSF Scorecard des projets amont | `./scripts/scorecard.sh` |
| Préparer le plan B de la démo | `./scripts/preparer-demo.sh` |

Le build échoue (`BUILD FAILURE`) dès qu'une vulnérabilité atteint un score CVSS de 7.0
(propriété `cvss.seuil` du `pom.xml`). Les faux positifs acceptés sont dans
`dependency-check-suppressions.xml`, chacun avec une justification et une date d'expiration.

## Contenu

```
pom.xml                               version initiale (vulnérable)
dependency-check-suppressions.xml     faux positifs documentés
.github/workflows/security-check.yml  pipeline GitHub Actions
src/                                  code et tests (JUnit 5)
remediation/
  pom-corrige.xml                     pom après remédiation
  remediation.patch                   patch complet (pom + code), à appliquer avec git apply
  experiences.md                      essais de remédiation et résultats observés
resultats-attendus/                   SBOM (extrait), arbre des dépendances, CVE, Scorecard
scripts/                              scorecard.sh, preparer-demo.sh
```

## Appliquer la remédiation

```bash
git checkout -b fix/dependances
git apply remediation/remediation.patch
mvn verify && mvn dependency-check:check
```
