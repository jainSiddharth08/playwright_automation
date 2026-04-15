pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        choice(name: 'TEST_SUITE', choices: ['smoke', 'regression'], description: 'Select the TestNG suite to execute.')
        choice(name: 'BROWSER', choices: ['chromium', 'firefox', 'webkit'], description: 'Select the browser for the execution.')
        booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Run the suite in headless mode.')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Install Playwright Browsers') {
            steps {
                script {
                    runGradle('installBrowsers')
                }
            }
        }

        stage('Execute Suite') {
            steps {
                script {
                    runGradle("${params.TEST_SUITE} -Dbrowser=${params.BROWSER} -Dheadless=${params.HEADLESS}")
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'build/test-results/**/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'build/reports/**,build/test-results/**,build/artifacts/**'
        }
    }
}

void runGradle(String arguments) {
    if (isUnix()) {
        sh "./gradlew ${arguments}"
    } else {
        bat "gradlew.bat ${arguments}"
    }
}
