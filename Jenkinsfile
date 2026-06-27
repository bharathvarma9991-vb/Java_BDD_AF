pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk 'JDK-21'
    }

    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['smoke', 'regression', 'api', 'ui', 'sanity'],
            description: 'Select the test suite to execute'
        )
        choice(
            name: 'ENVIRONMENT',
            choices: ['qa', 'staging', 'uat', 'prod'],
            description: 'Target environment'
        )
        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox', 'edge'],
            description: 'Browser for UI tests'
        )
        booleanParam(
            name: 'HEADLESS',
            defaultValue: true,
            description: 'Run browser in headless mode'
        )
        string(
            name: 'TAGS',
            defaultValue: '',
            description: 'Custom Cucumber tags (overrides TEST_SUITE). E.g., @smoke and @api'
        )
    }

    environment {
        ALLURE_RESULTS = 'target/allure-results'
        MAVEN_OPTS = '-Xmx1024m'
    }

    options {
        timeout(time: 60, unit: 'MINUTES')
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '30'))
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo "Branch: ${env.BRANCH_NAME ?: 'main'}"
                echo "Build: ${env.BUILD_NUMBER}"
            }
        }

        stage('Setup') {
            steps {
                echo "Environment: ${params.ENVIRONMENT}"
                echo "Test Suite: ${params.TEST_SUITE}"
                echo "Browser: ${params.BROWSER}"

                // Load environment-specific config
                script {
                    def configFile = "src/test/resources/config-${params.ENVIRONMENT}.properties"
                    if (fileExists(configFile)) {
                        echo "Loading config: ${configFile}"
                    }
                }
            }
        }

        stage('Compile') {
            steps {
                bat 'mvn clean compile test-compile -q'
            }
            post {
                failure {
                    error "Compilation failed - aborting pipeline"
                }
            }
        }

        stage('Smoke Tests - Quality Gate') {
            when {
                expression { params.TEST_SUITE == 'regression' }
            }
            steps {
                echo "Running smoke tests as quality gate before regression..."
                bat """
                    mvn test -Psmoke ^
                    -Dbrowser=${params.BROWSER} ^
                    -Dheadless=${params.HEADLESS} ^
                    -Denvironment=${params.ENVIRONMENT} ^
                    -Dallure.results.directory=${ALLURE_RESULTS}/smoke
                """
            }
            post {
                failure {
                    echo "QUALITY GATE FAILED: Smoke tests failed. Regression suite will NOT execute."
                    error "Smoke test quality gate failed"
                }
                success {
                    echo "QUALITY GATE PASSED: Smoke tests passed. Proceeding with regression."
                }
            }
        }

        stage('Execute Tests') {
            steps {
                script {
                    def tags = params.TAGS ?: ''
                    def profileArg = tags ? "-Dcucumber.filter.tags=\"${tags}\"" : "-P${params.TEST_SUITE}"

                    bat """
                        mvn test ${profileArg} ^
                        -Dbrowser=${params.BROWSER} ^
                        -Dheadless=${params.HEADLESS} ^
                        -Denvironment=${params.ENVIRONMENT} ^
                        -Dallure.results.directory=${ALLURE_RESULTS}
                    """
                }
            }
            post {
                always {
                    echo "Test execution completed"
                }
            }
        }

        stage('Generate Allure Report') {
            steps {
                allure([
                    includeProperties: true,
                    jdk: '',
                    properties: [],
                    reportBuildPolicy: 'ALWAYS',
                    results: [[path: "${ALLURE_RESULTS}"]]
                ])
            }
        }

        stage('Quality Gate - Results Analysis') {
            steps {
                script {
                    // Parse test results for quality gate
                    def testResults = junit testResults: 'target/surefire-reports/*.xml',
                                           allowEmptyResults: true

                    def totalTests = testResults.totalCount
                    def failedTests = testResults.failCount
                    def passRate = totalTests > 0 ? ((totalTests - failedTests) * 100 / totalTests) : 0

                    echo "═══════════════════════════════════════"
                    echo "  TEST RESULTS SUMMARY"
                    echo "═══════════════════════════════════════"
                    echo "  Total Tests:  ${totalTests}"
                    echo "  Passed:       ${totalTests - failedTests}"
                    echo "  Failed:       ${failedTests}"
                    echo "  Pass Rate:    ${passRate}%"
                    echo "═══════════════════════════════════════"

                    // Quality gate thresholds
                    def smokeThreshold = 100  // Smoke must be 100%
                    def regressionThreshold = 95  // Regression allows 5% failure

                    def threshold = (params.TEST_SUITE == 'smoke') ? smokeThreshold : regressionThreshold

                    if (passRate < threshold) {
                        currentBuild.result = 'UNSTABLE'
                        echo "⚠️ QUALITY GATE WARNING: Pass rate ${passRate}% is below threshold ${threshold}%"
                    } else {
                        echo "✅ QUALITY GATE PASSED: Pass rate ${passRate}% meets threshold ${threshold}%"
                    }
                }
            }
        }
    }

    post {
        always {
            // Archive test artifacts
            archiveArtifacts artifacts: 'target/cucumber-reports/**', allowEmptyArchive: true
            archiveArtifacts artifacts: 'target/allure-results/**', allowEmptyArchive: true
            archiveArtifacts artifacts: 'target/logs/**', allowEmptyArchive: true

            // Publish Cucumber reports
            cucumber buildStatus: 'UNCHANGED',
                     fileIncludePattern: 'target/cucumber-reports/cucumber.json',
                     jsonReportDirectory: 'target/cucumber-reports'

            // Clean workspace
            cleanWs()
        }

        success {
            echo "✅ Pipeline completed successfully!"
            // Uncomment for Slack/Teams notifications:
            // slackSend channel: '#qa-automation', color: 'good',
            //     message: "✅ ${params.TEST_SUITE} tests PASSED on ${params.ENVIRONMENT} - Build #${env.BUILD_NUMBER}"
        }

        failure {
            echo "❌ Pipeline failed!"
            // slackSend channel: '#qa-automation', color: 'danger',
            //     message: "❌ ${params.TEST_SUITE} tests FAILED on ${params.ENVIRONMENT} - Build #${env.BUILD_NUMBER}"
        }

        unstable {
            echo "⚠️ Pipeline unstable - some tests failed"
            // slackSend channel: '#qa-automation', color: 'warning',
            //     message: "⚠️ ${params.TEST_SUITE} tests UNSTABLE on ${params.ENVIRONMENT} - Build #${env.BUILD_NUMBER}"
        }
    }
}

