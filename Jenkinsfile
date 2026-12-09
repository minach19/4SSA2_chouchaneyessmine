
pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    stages {

        stage('Récupération du projet') {
            steps {
                echo '========== RECUPERATION DU PROJET =========='

                git branch: 'main',
                    url: 'https://github.com/minach19/4SSA2_chouchaneyessmine.git',
                    credentialsId: 'github-credentials'

                sh '''
                    echo "========== INFORMATIONS GIT =========="
                    echo "Commit actuel :"
                    git rev-parse HEAD

                    echo "Dernier commit :"
                    git log -1 --oneline

                    echo "Branche actuelle :"
                    git branch --show-current
                '''
            }
        }

        stage('Vérification du code source') {
            steps {
                dir('backend') {
                    sh '''
                        echo "========== BACKEND APPLICATION =========="

                        echo "Contenu de BackendApplication.java :"
                        cat src/main/java/tn/esprit/backend/BackendApplication.java

                        echo ""
                        echo "========== RECHERCHE DES IMPORTS JUNIT =========="

                        grep -R -nE \
                        "org\\.junit\\.jupiter\\.api|SpringBootTest" \
                        src/main/java || true

                        echo ""
                        echo "========== STRUCTURE DES TESTS =========="

                        find src/test -type f -name "*.java" -print 2>/dev/null || true

                        echo ""
                        echo "========== POM.XML =========="

                        grep -nE "sourceDirectory|testSourceDirectory|junit|spring-boot-starter-test" pom.xml || true
                    '''
                }
            }
        }

        stage('Génération du livrable') {
            steps {
                dir('backend') {
                    echo '========== COMPILATION MAVEN =========='

                    sh '''
                        echo "Version Java :"
                        java -version

                        echo ""
                        echo "Version Maven :"
                        mvn -version

                        echo ""
                        echo "========== MVN CLEAN PACKAGE =========="

                        mvn clean package -DskipTests
                    '''
                }
            }
        }

        stage('Analyse qualité de code (SonarQube)') {
            steps {
                dir('backend') {
                    withCredentials([
                        string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')
                    ]) {
                        echo '========== ANALYSE SONARQUBE =========='

                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                                -Dsonar.projectKey=gestion-projets-backend \
                                -Dsonar.host.url=http://localhost:9000 \
                                -Dsonar.token="$SONAR_TOKEN"
                        '''
                    }
                }
            }
        }
    }

    post {
        success {
            echo '========== BUILD REUSSI =========='
            archiveArtifacts artifacts: 'backend/**/target/*.jar',
                             fingerprint: true
            echo 'Le livrable .jar a été généré dans backend/target/'
        }

        failure {
            echo '========== BUILD ECHOUE =========='
            echo 'Consulte les logs de la première étape en échec.'
        }

        always {
            echo '========== FIN DU PIPELINE =========='
        }
    }
}
