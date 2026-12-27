pipeline {
    agent any
    options { skipDefaultCheckout() }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Vérification Maven') {
            steps { sh 'mvn -B clean verify' }
            post {
                always { junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true }
                success {
                    recordCoverage(
                        tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']],
                        sourceDirectories: [[path: 'src/main/java']],
                        qualityGates: [
                            [threshold: 40.0, metric: 'LINE',   baseline: 'PROJECT', criticality: 'UNSTABLE'],
                            [threshold: 60.0, metric: 'BRANCH', baseline: 'PROJECT', criticality: 'UNSTABLE']
                        ])
                }
            }
        }
        stage('Analyse SonarQube') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                }
            }
        }

        stage('Quality Gate') {
                    steps {
                        timeout(time: 5, unit: 'MINUTES') {
                            waitForQualityGate abortPipeline: true
                        }
                    }
        }
        stage('Archivage du JAR') {
            steps {
                sh 'sha256sum target/reservations-1.0.0.jar'
                archiveArtifacts artifacts: 'target/reservations-1.0.0.jar', fingerprint: true
                stash name: 'jar', includes: 'target/reservations-1.0.0.jar'
            }
        }
        stage('Approbation') {
            when {
                beforeInput true
                branch 'main'
            }
            options { timeout(time: 5, unit: 'MINUTES') }
            input { message 'Livrer ce JAR ?' }
            steps { echo 'Livraison approuvée' }
        }
        stage('Livraison') {
            when { branch 'main' }
            steps {
                dir('livraison') {
                    unstash 'jar'
                    sh 'sha256sum target/reservations-1.0.0.jar'
                    sh 'java -jar target/reservations-1.0.0.jar 8085 > app.log 2>&1 & echo $! > app.pid'
                    sh 'curl -i --fail --retry 10 --retry-delay 1 --retry-connrefused http://127.0.0.1:8085/health'
                    sh 'curl -s http://127.0.0.1:8085/health | grep -x ok'
                }
            }
            post {
                always { sh 'kill $(cat livraison/app.pid)' }
            }
        }
    }
}
