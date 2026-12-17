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
        stage('Livraison') {
                    steps {
                        echo 'Livraison (démonstration) : la Quality Gate est passée, le JAR peut être livré.'
                        archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                    }
        }
    }
}