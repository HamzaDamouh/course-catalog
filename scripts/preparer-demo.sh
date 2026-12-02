#!/usr/bin/env bash
# À lancer la veille de la soutenance, avec une bonne connexion.
# 1. met à jour la base NVD locale (~/.dependency-check-data)
# 2. produit le SBOM et le rapport Dependency-Check
# 3. copie le tout dans demo-backup/ (plan B si le réseau de la salle est mauvais)
#
# Usage : NVD_API_KEY=xxxx ./scripts/preparer-demo.sh
#     ou  ./scripts/preparer-demo.sh --miroir   (sans clé NVD)

set -uo pipefail
cd "$(dirname "$0")/.."

FEED=()
if [ "${1:-}" = "--miroir" ]; then
  FEED=("-DnvdDatafeedUrl=https://dependency-check.github.io/DependencyCheck_Builder/nvd_cache/nvdcve-{0}.json.gz")
fi

mvn -B -ntp dependency-check:update-only ${FEED[@]+"${FEED[@]}"} || exit 1
mvn -B -ntp verify || exit 1
# L'analyse doit échouer sur la version vulnérable : on ne s'arrête pas sur son code retour.
mvn -B -ntp dependency-check:check -DautoUpdate=false | tee target/dependency-check-console.txt

mkdir -p demo-backup
cp target/bom.json target/dependency-check-report.html target/dependency-check-report.json \
   target/dependency-check-console.txt demo-backup/
echo
echo "Plan B prêt dans demo-backup/ :"
ls -1 demo-backup
