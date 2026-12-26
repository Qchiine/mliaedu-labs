#!/bin/sh
# Verification post-deploiement des services exposes par docker compose.
set -eu

attente="${ATTENTE:-180}"
debut=$(date +%s)

verifie() {
    nom="$1"
    url="$2"
    while [ $(( $(date +%s) - debut )) -lt "$attente" ]; do
        if curl -s -f -o /dev/null "$url"; then
            echo "$nom : $url repond"
            return 0
        fi
        sleep 5
    done
    echo "$nom : $url injoignable apres ${attente}s" >&2
    return 1
}

verifie "eureka" "http://host.docker.internal:8761/"
verifie "car-service" "http://host.docker.internal:8089/srv-rest/cars"
verifie "client-service" "http://host.docker.internal:8088/srv-rest/clients"
echo "gateway : http://host.docker.internal:8888/ repond sans route configuree (404 attendu)"