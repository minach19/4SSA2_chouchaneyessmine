pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    stages {
        stage('Récupération du projet') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/minach19/4SSA2_chouchaneyessmine.git',
                    credentialsId: 'github-credentials'
            }
        }

        stage('Génération du livrable') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Analyse qualité de code (SonarQube)') {
            steps {
                dir('backend') {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        sh """
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                              -Dsonar.projectKey=gestion-projets-backend \
                              -Dsonar.host.url=http://localhost:9000 \
                              -Dsonar.token=${SONAR_TOKEN}
                        """
                    }
                }
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'backend/**/target/*.jar', fingerprint: true
            echo 'Build réussi : le livrable .jar est généré dans target/'
        }
    }
}
