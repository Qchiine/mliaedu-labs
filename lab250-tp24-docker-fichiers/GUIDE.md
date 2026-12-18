# TP 24 - Conteneurisation Spring Angular

Ce depot contient les livrables du TP 24 : les fichiers Docker ajoutes au projet `lachgar/smarthouse`, sans republier le code source d origine.

## Application conteneurisee

Deux projets existants :

- `Smart_Home_back` : backend Spring Boot 3.1.5, Java 17, MySQL
- `smartHome-front` : frontend Angular 14, servi par Nginx

## Mise en place

```bash
git clone https://github.com/lachgar/smarthouse.git
cd smarthouse

# copier les fichiers de ce depot aux emplacements attendus
cp ../docker-compose.yml .
cp ../docker/Smart_Home_back/Dockerfile Smart_Home_back/
cp ../docker/Smart_Home_back/.dockerignore Smart_Home_back/
cp ../docker/smartHome-front/Dockerfile smartHome-front/
cp ../docker/smartHome-front/.dockerignore smartHome-front/
cp ../docker/smartHome-front/nginx.conf smartHome-front/
```

## Lancement

```bash
docker compose build
docker compose up -d
docker compose ps
```

## Acces

| URL | Service |
| --- | --- |
| http://localhost | frontend Angular via Nginx |
| http://localhost:8085/api/controller/appareil/ | API backend |
| http://localhost:8081 | phpMyAdmin |

## Tests

Les tests se copient dans le backend :

```bash
cp ../tests/*.java Smart_Home_back/src/test/java/com/example/appareil/
mkdir -p Smart_Home_back/src/test/resources
cp ../tests/application-test.properties Smart_Home_back/src/test/resources/
cd Smart_Home_back && mvn test
```

Ils utilisent H2 en `MODE=MySQL`, donc aucune base externe n est requise.

## Captures

Voir le dossier `screenshots/`.