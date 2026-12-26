#!/bin/sh
# Score de qualite pondere calcule a partir des mesures exportees par l API SonarQube.
# Usage : quality-gate.sh mesure1,m2,... cle1:nom1 cle2:nom2 ...
set -u

if [ "$#" -lt 2 ]; then
    echo "Usage : quality-gate.sh mesures cle:nom ..." >&2
    exit 2
fi

METRIQUES="$1"
shift

SEUIL_ROUGE="${SEUIL_ROUGE:-60}"
SEUIL_ORANGE="${SEUIL_ORANGE:-80}"

valeur() {
    metric=$2
    printf "%s" "$1" | tr "{" "\n" | grep "\"metric\":\"$metric\"" | sed -n "s/.*\"value\":\"\([^\"]*\)\".*/\1/p"
}

note_finale=100

for couple in "$@"; do
    cle=$(printf "%s" "$couple" | cut -d: -f1)
    nom=$(printf "%s" "$couple" | cut -d: -f2)

    if [ ! -f "sonar-$cle.json" ]; then
        echo "Mesures absentes pour $nom" >&2
        exit 1
    fi
    reponse=$(cat "sonar-$cle.json")

    bugs=$(valeur "$reponse" bugs); bugs=${bugs:-0}
    vulnerabilites=$(valeur "$reponse" vulnerabilities); vulnerabilites=${vulnerabilites:-0}
    code_smells=$(valeur "$reponse" code_smells); code_smells=${code_smells:-0}
    duplication=$(valeur "$reponse" duplicated_lines_density); duplication=${duplication:-0}
    couverture=$(valeur "$reponse" coverage)
    if [ -z "$couverture" ]; then
        echo "Couverture absente pour $nom" >&2
        exit 1
    fi

    note=$(awk -v b="$bugs" -v v="$vulnerabilites" -v c="$code_smells" -v cov="$couverture" -v dup="$duplication" 'BEGIN {
        p = b * 8 + v * 15 + c * 0.4 + (100 - cov) * 0.35 + dup * 1.2;
        if (p > 100) p = 100;
        printf "%.1f", 100 - p
    }')

    echo "$nom : bugs=$bugs vulnerabilites=$vulnerabilites code_smells=$code_smells couverture=$couverture% duplication=$duplication% -> note=$note/100"
    note_finale=$(awk -v a="$note_finale" -v b="$note" 'BEGIN { printf "%.1f", (a < b) ? a : b }')
done

echo "Score qualite global (plus faible des services) : $note_finale/100"

if awk -v n="$note_finale" -v s="$SEUIL_ROUGE" 'BEGIN { exit !(n < s) }'; then
    echo "ECHEC : score inferieur au seuil rouge ($SEUIL_ROUGE)"
    exit 1
fi

if awk -v n="$note_finale" -v s="$SEUIL_ORANGE" 'BEGIN { exit !(n < s) }'; then
    echo "AVERTISSEMENT : score inferieur au seuil orange ($SEUIL_ORANGE)"
    exit 0
fi

echo "SUCCES : score au-dessus du seuil orange"
