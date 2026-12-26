# MLIAEdu - Labs Architecture Microservices

Travaux pratiques du cours **Architecture Microservices : Conception, Deploiement et Orchestration**.

Chaque dossier contient le code source du TP, ses captures d ecran et son propre README.

## Sommaire

| Lab | TP | Sujet | Technologies | Captures |
| --- | --- | --- | --- | --- |
| [lab166](lab166-tp13-soap-jaxws) | TP 13 | Web Service SOAP bancaire | Spring Boot, Apache CXF, JAX-WS, H2 | 8 |
| [lab167](lab167-tp14-soap-android-ksoap) | TP 14 | Client Android SOAP | Kotlin, KSOAP2, RecyclerView | 8 |
| [lab168](lab168-tp15-graphql-spring) | TP 15 | Service GraphQL bancaire | Spring for GraphQL, JPA, H2 | 14 |
| [lab176](lab176-tp16-react-apollo) | TP 16 | Client web GraphQL | React 19, Apollo Client, Tailwind | 9 |
| [lab245](lab245-tp17-json-xml-protobuf) | TP 17 | Comparaison des formats de serialisation | Node.js, xml-js, protobufjs | 11 |
| [lab177](lab177-tp18-grpc-spring) | TP 18 | Service gRPC bancaire | Spring Boot, gRPC, Protocol Buffers | 10 |
| [lab247](lab247-tp20-microservices-resttemplate) | TP 20 | Microservices et passerelle | Eureka, Spring Cloud Gateway, RestTemplate | 10 |
| [lab261](lab261-tp21-microservices-webclient) | TP 21 | Microservices reactifs | Eureka, WebClient, LoadBalancer | 11 |
| [lab250](lab250-tp24-docker-spring-angular) | TP 24 | Conteneurisation Spring et Angular | Docker, Docker Compose, Nginx | 11 |
| [lab250](lab250-tp24-docker-fichiers) | TP 24 | Fichiers Docker du projet smarthouse | Dockerfile, Nginx, Compose | 11 |
| [lab271](lab271-tp27-load-testing-resilience) | TP 27 | Test de charge et resilience | Resilience4j, verrou JPA, Actuator | 10 |
| [lab272](lab272-tp28-sonarqube) | TP 28 | Analyse qualite du code | SonarQube, Maven, JaCoCo | 9 |
| [lab279](lab279-tp29-rabbitmq) | TP 29 | Messagerie asynchrone | RabbitMQ, Docker, AMQP | 8 |
| [lab273](lab273-tp30-jenkins-cicd) | TP 30 | Pipeline CI/CD | Jenkins, Docker, GitHub, Maven | 11 |
| [lab292](lab292-tp32-cicd-microservices) | TP 32 | Pipeline CI/CD microservices | Jenkins, SonarQube, Docker Compose | 11 |

## Prerequis communs

- JDK 17 ou 21
- Maven 3.9
- Node.js 18 ou plus
- Docker Desktop (TP 24, 27, 28, 29, 30)
- Android SDK et un emulateur (TP 14)

## Conventions

- Chaque TP demarre par la lecture de son `README.md`.
- Les captures d ecran servent de preuve d execution : elles proviennent de services reellement lances.
- Aucun secret n est versionne : jetons et mots de passe passent par des variables d environnement.

## Notes d environnement

Deux ecarts ont ete assumes et documentes dans les TP concernes :

- **MySQL** n etait pas disponible : les TP 20, 21, 24 et 27 utilisent H2 en `MODE=MySQL` avec des bases separees par service, ce qui preserve l etude du decoupage.
- **Jenkins sous Windows** a ete remplace par un conteneur Docker integrant Maven et le CLI Docker (TP 30).