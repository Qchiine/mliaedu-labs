pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 40, unit: 'MINUTES')
    }

    environment {
        SONAR_HOST = 'http://host.docker.internal:9999'
        SONAR_METRICS = 'bugs,vulnerabilities,code_smells,coverage,duplicated_lines_density'
        COMPOSE_DIR = 'deploy'
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm
                sh 'git rev-parse --short HEAD'
            }
        }

        stage('Build services') {
            steps {
                script {
                    def builds = [:]
                    ['server_eureka', 'gateway', 'car', 'client'].each { module ->
                        builds[module] = {
                            dir(module) { sh 'mvn -B -ntp -DskipTests clean package' }
                        }
                    }
                    parallel builds
                }
            }
        }

        stage('Analyse SonarQube') {
            steps {
                script {
                    def analyses = [:]
                    [
                        [module: 'car', key: 'qchiine-car', credential: 'sonar-car-token'],
                        [module: 'client', key: 'qchiine-client', credential: 'sonar-client-token']
                    ].each { target ->
                        analyses[target.module] = {
                            withCredentials([string(credentialsId: target.credential, variable: 'SONAR_TOKEN')]) {
                                dir(target.module) {
                                    sh "mvn -B -ntp org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar -Dsonar.host.url=${SONAR_HOST} -Dsonar.login=\$SONAR_TOKEN -Dsonar.projectKey=${target.key} -Dsonar.projectName=${target.module}-service"
                                }
                            }
                        }
                    }
                    parallel analyses
                }
            }
        }

        stage('Quality gate') {
            steps {
                withCredentials([
                    string(credentialsId: 'sonar-car-token', variable: 'SONAR_TOKEN_CAR'),
                    string(credentialsId: 'sonar-client-token', variable: 'SONAR_TOKEN_CLIENT')
                ]) {
                    sh 'sh scripts/collecter-metriques.sh qchiine-car:car "$SONAR_TOKEN_CAR" qchiine-client:client "$SONAR_TOKEN_CLIENT"'
                }
                sh 'sh scripts/quality-gate.sh "$SONAR_METRICS" qchiine-car:car qchiine-client:client'
            }
        }

        stage('Livraison Docker Compose') {
            steps {
                dir(COMPOSE_DIR) {
                    sh 'docker compose down --remove-orphans || true'
                    sh 'docker compose up -d --build'
                    sh 'docker compose ps'
                }
            }
        }

        stage('Smoke test') {
            steps {
                sh 'sh scripts/smoke-test.sh'
            }
        }
    }

    post {
        success {
            echo 'Pipeline CI/CD termine avec succes'
        }
        unstable {
            echo 'Pipeline termine mais le seuil de qualite est en zone orange'
        }
        failure {
            sh 'docker compose -f deploy/docker-compose.yml ps || true'
        }
    }
}
