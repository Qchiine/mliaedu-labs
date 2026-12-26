# TP 32 - Pipeline CI/CD microservices

Pipeline Jenkins complet pour quatre services Spring Boot (registre Eureka, passerelle, service voiture, service client) : compilation, analyse SonarQube, calcul d un score qualite pondere, livraison Docker Compose et verification post-deploiement.

## Captures

### Jenkins

![Tableau de bord Jenkins](./captures/01-jenkins-dashboard.png)

![Job pipeline](./captures/02-job-pipeline.png)

![Console du build 14](./captures/03-build-console.png)

![Graphe des etapes](./captures/04-stage-view.png)

![Identifiants SonarQube declares](./captures/05-credentials.png)

![Serveurs SonarQube dans la configuration globale](./captures/06-sonar-config.png)

### SonarQube

![Projets analyses](./captures/10-sonar-projects.png)

![Tableau de bord du service voiture](./captures/07-sonar-car-dashboard.png)

![Vue d ensemble des mesures](./captures/12-sonar-car-overview.png)

![Tableau de bord du service client](./captures/08-sonar-client-dashboard.png)

![Anomalies ouvertes du service voiture](./captures/09-sonar-car-issues.png)

## Contenu du dossier

| Chemin | Role |
| --- | --- |
| `config/Jenkinsfile` | Pipeline declaratif : checkout, build parallele, analyse, quality gate, livraison, smoke test |
| `config/docker-compose.yml` | Pile de deploiement : MySQL, Consul, Eureka, passerelle, services, phpMyAdmin |
| `config/sonarqube-compose.yml` | SonarQube 9.9.8 et PostgreSQL 16 |
| `scripts/collecter-metriques.sh` | Export des mesures SonarQube vers `sonar-<cle>.json` |
| `scripts/quality-gate.sh` | Score pondere et seuils orange et rouge |
| `scripts/smoke-test.sh` | Verification des URL publiees apres deploiement |

## Code source

Le projet multi-services, les Dockerfiles et les scripts sont versionnes sur https://github.com/Qchiine/cicd-microservices

## Secrets

Les jetons SonarQube sont stockes dans les identifiants Jenkins (`sonar-car-token`, `sonar-client-token`) et ne sont jamais ecrits dans le depot.
