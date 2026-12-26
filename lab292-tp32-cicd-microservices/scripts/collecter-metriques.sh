#!/bin/sh
# Recupere les mesures SonarQube de chaque service dans sonar-<cle>.json.
# Usage : collecter-metriques.sh cle1:nom1 jeton1 cle2:nom2 jeton2 ...
set -eu

SONAR_HOST="${SONAR_HOST:-http://host.docker.internal:9999}"

if [ "$#" -lt 2 ]; then
    echo "Usage : collecter-metriques.sh cle:nom jeton ..." >&2
    exit 2
fi

while [ "$#" -ge 2 ]; do
    cle=$(printf "%s" "$1" | cut -d: -f1)
    nom=$(printf "%s" "$1" | cut -d: -f2)
    jeton="$2"
    shift 2

    if ! curl -s -f -u "$jeton:" -G "$SONAR_HOST/api/measures/component" \
        --data-urlencode "component=$cle" \
        --data-urlencode "metricKeys=${SONAR_METRICS:-bugs,vulnerabilities,code_smells,coverage,duplicated_lines_density}" \
        -o "sonar-$cle.json"; then
        echo "Recuperation impossible pour $nom" >&2
        exit 1
    fi
    echo "Mesures recuperees pour $nom"
done
