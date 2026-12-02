# Essais de remédiation

Chaque essai part de la version initiale (Jackson 2.13.3, SnakeYAML 1.30, commons-text 1.9,
Log4j 2.17.2). Code compilé en Java 11 (`--release 11`), exécuté sur JDK 21, avec les 8 tests
JUnit du projet. Les tests qui comptent ici sont ceux qui lisent un fichier YAML
(`CatalogRepositoryTest`, et `ApiServerTest` qui charge le catalogue au démarrage).

| # | Essai | Compilation | Tests | Composants livrés | Retenu |
|---|---|---|---|---|---|
| E1 | Forcer SnakeYAML 2.5 seul | OK | Échec (`NoSuchMethodError`) | 9 | Non |
| E2 | Exclure SnakeYAML | OK | Échec (`NoClassDefFoundError`) | 8 | Non |
| E3 | Mettre à jour Jackson par le BOM 2.21.x | OK | 8/8 | 9 | Oui |
| E4 | Mettre à jour commons-text en 1.15.0 | OK | 8/8 | 9 | Possible |
| E5 | Remplacer commons-text par du code JDK | OK | 8/8 | 7 | Oui |
| E6 | Mettre à jour Log4j en 2.25.x | OK | 8/8 | 9 | Oui |
| E7 | Passer à Jackson 3.x | non tenté | — | — | Non |

## E1. Forcer la dépendance transitive

Réflexe courant : SnakeYAML est vulnérable, on impose la version 2.5 sans toucher à Jackson.

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.yaml</groupId>
      <artifactId>snakeyaml</artifactId>
      <version>2.5</version>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Le projet compile : notre code n'utilise pas SnakeYAML directement. Les tests YAML échouent :

```
java.lang.NoSuchMethodError: 'void org.yaml.snakeyaml.parser.ParserImpl.<init>(org.yaml.snakeyaml.reader.StreamReader)'
```

SnakeYAML 2.0 a supprimé ce constructeur. jackson-dataformat-yaml 2.13 a été compilé contre
SnakeYAML 1.x et l'appelle. Maven choisit une version, il ne vérifie pas la compatibilité binaire
entre les bibliothèques qu'il assemble. Sans test qui lit réellement du YAML, l'erreur
apparaîtrait en production, au premier chargement du catalogue.

## E2. Exclure la dépendance transitive

```xml
<dependency>
  <groupId>com.fasterxml.jackson.dataformat</groupId>
  <artifactId>jackson-dataformat-yaml</artifactId>
  <version>${jackson.version}</version>
  <exclusions>
    <exclusion>
      <groupId>org.yaml</groupId>
      <artifactId>snakeyaml</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

Compilation OK, puis :

```
java.lang.NoClassDefFoundError: org/yaml/snakeyaml/error/YAMLException
```

L'exclusion ne convient qu'à une dépendance réellement inutilisée à l'exécution
(dépendance « gonflée » au sens de Soto-Valero et al., 2021). SnakeYAML est le moteur
d'analyse du YAML : l'exclure supprime la fonctionnalité.

## E3. Mise à jour cohérente de Jackson

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>com.fasterxml.jackson</groupId>
      <artifactId>jackson-bom</artifactId>
      <version>2.21.9</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Les versions sont retirées des déclarations `jackson-databind` et `jackson-dataformat-yaml`.
SnakeYAML 2.5 arrive en transitif, dans la version contre laquelle Jackson a été compilé.
Aucune ligne de code modifiée, 8 tests sur 8.

Choix de la branche 2.21 : c'est une branche à support long (LTS) de Jackson, maintenue au moins
jusqu'en janvier 2028, compatible Java 8 et donc avec notre cible Java 11.

## E4 et E5. commons-text : mise à jour ou remplacement

Mise à jour en 1.15.0 : 8 tests sur 8, aucun changement de code. Mais commons-text n'est appelé
qu'à un seul endroit (`WelcomeMessage`), pour remplacer deux variables dans une chaîne.
Le garder, c'est garder 2 JAR (commons-text et commons-lang3, environ 590 classes)
et leurs futures CVE.

Remplacement : `WelcomeMessage` réécrit avec `java.util.regex` (15 lignes). 8 tests sur 8,
dont `leavesUnknownVariablesUntouched` qui fige le comportement attendu.
Perte assumée et documentée dans la Javadoc : plus de valeur par défaut (`${x:-y}`),
plus d'échappement (`$${x}`), plus de lookups (`${sys:...}`). Aucune n'était utilisée.

Contrepartie : ce code est désormais à nous. Il faudra le maintenir et le tester.

## E6. Log4j

2.17.2 vers 2.25.6 : aucune modification de code ni du fichier `log4j2.xml`.

## E7. Jackson 3.x (non retenu)

Jackson 3 impose Java 17 au minimum (notre cible de production est Java 11), change le groupId
et les paquetages (`com.fasterxml.jackson` devient `tools.jackson`, sauf les annotations),
rend les exceptions non vérifiées et l'`ObjectMapper` immuable. C'est une migration à planifier,
pas un correctif de sécurité.

## Contre-essai : versions récentes mais pas les dernières

Premier essai de version cible : Jackson 2.21.2 et Log4j 2.25.4. Tests 8/8, mais
Dependency-Check signale encore 8 vulnérabilités publiées en 2026 (CVE-2026-54512 à -54518
sur jackson-databind, CVE-2026-49844 sur log4j-core). Version finale : derniers correctifs
des mêmes branches, 2.21.9 et 2.25.6.

## Résultat

| | Avant | Après |
|---|---|---|
| Composants livrés | 9 | 7 |
| Vulnérabilités retenues | 23 | 0 attendue |
| Dont CVSS >= 7.0 | 9 | 0 |
| Lignes de code modifiées | — | 1 classe (WelcomeMessage) |
| Suppressions actives | 1 règle | 0 |

Le patch complet est `remediation.patch` (`git apply remediation/remediation.patch`).
