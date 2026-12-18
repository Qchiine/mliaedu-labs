pipeline {
    agent any

    tools {
        maven 'maven'
    }

    stages {
        stage('Git Clone') {
            steps {
                checkout scm
                echo "commit ${env.GIT_COMMIT}"
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B clean package'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t qchiine/ci-cd-demo:${BUILD_NUMBER} -t qchiine/ci-cd-demo:latest .'
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f ci-cd-demo || true
                    docker run -d --name ci-cd-demo -p 8585:8082 qchiine/ci-cd-demo:latest
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    # Jenkins tourne dans un conteneur : localhost ne designe pas la machine hote.
                    # On interroge l application via l adresse de la passerelle Docker.
                    GATEWAY_IP=$(getent hosts host.docker.internal | awk '{print $1}')
                    [ -z "$GATEWAY_IP" ] && GATEWAY_IP=host.docker.internal
                    echo "verification sur $GATEWAY_IP:8585"
                    for i in $(seq 1 30); do
                        if curl -sf "http://$GATEWAY_IP:8585/actuator/health" > /tmp/health.json; then
                            echo "application UP"
                            cat /tmp/health.json
                            exit 0
                        fi
                        sleep 2
                    done
                    echo "application DOWN"
                    docker logs ci-cd-demo
                    exit 1
                '''
            }
        }
    }
}
