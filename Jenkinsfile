pipeline {
    agent any
    options { skipDefaultCheckout() }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Vérification Maven') {
            steps { sh 'mvn -B clean verify' }
            post {
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }
    }
}