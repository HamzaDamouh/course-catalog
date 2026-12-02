# Résultats attendus

Ce dossier sert de référence pour vérifier ce que vous obtenez, et de secours pour la démo.

| Fichier | Contenu |
|---|---|
| `arbre-dependances.txt` | `mvn dependency:tree` attendu, avant et après remédiation |
| `sbom-extrait.json` | Extrait du SBOM CycloneDX 1.6 de la version initiale : les 9 composants et le graphe de dépendances. Le fichier complet produit par `mvn package` (`target/bom.json`) contient en plus les empreintes (hashes), descriptions et références externes. L'extrait est valide au regard du schéma CycloneDX 1.6. |
| `cve-synthese.md` | Liste des CVE par composant, scores, versions corrigées, lecture pour notre code |
| `scorecard.md` | Notes OpenSSF Scorecard des dépôts amont |
| `scan-reference-cli/` | Rapport HTML et JSON réel de Dependency-Check 13.0.0 (CLI) sur les mêmes JAR, avec le fichier de suppressions du projet. Seule différence : commons-lang3 3.12.0 a été analysé à la place de 3.11 (même CVE, même score). Ce rapport ne remplace pas celui que vous générerez vous-mêmes avec `scripts/preparer-demo.sh`. |

Date de référence : 1er décembre 2026 (données NVD du 30 novembre 2026).
Si vos chiffres diffèrent, c'est d'abord parce que la base NVD a évolué : relevez vos propres
valeurs et mettez à jour les diapositives 4 et 6.
