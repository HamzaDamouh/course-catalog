#!/usr/bin/env bash
# Interroge l'API publique OpenSSF Scorecard pour les dépôts amont de nos dépendances.
# Prérequis : curl et jq. Usage : ./scripts/scorecard.sh
#
# Remarque : Scorecard note les pratiques d'un DÉPÔT (revue de code, fuzzing,
# politique de sécurité...), pas la présence de CVE dans une VERSION donnée.
# SnakeYAML est hébergé sur Bitbucket, plateforme non couverte par Scorecard.

set -euo pipefail

API="https://api.scorecard.dev/projects"
REPOS=(
  "github.com/FasterXML/jackson-databind"
  "github.com/FasterXML/jackson-dataformats-text"
  "github.com/apache/commons-text"
  "github.com/apache/logging-log4j2"
)

for repo in "${REPOS[@]}"; do
  if json=$(curl -fsS "$API/$repo"); then
    echo "$json" | jq -r '"\(.repo.name)  score=\(.score)  date=\(.date)"'
    echo "$json" | jq -r '.checks[] | select(.name=="Maintained" or .name=="Code-Review" or .name=="Fuzzing" or .name=="Security-Policy" or .name=="Signed-Releases") | "    \(.name): \(.score)"'
  else
    echo "$repo : pas de résultat publié"
  fi
done
