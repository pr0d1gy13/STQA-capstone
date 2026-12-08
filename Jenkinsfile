pipeline {
    agent any

    environment {
        PATH = "/opt/homebrew/bin:/usr/local/bin:${env.PATH}"
    }

    stages {
        stage('Start TaskFlow App') {
            steps {
                dir('app') {
                    sh '''
                        npm install --silent
                        nohup node server.js > app.log 2>&1 &
                        echo $! > app.pid
                        sleep 3
                    '''
                }
            }
        }

        stage('Run Selenium POM Suite') {
            steps {
                dir('selenium-tests') {
                    sh 'mvn clean test -Dheadless=true'
                }
            }
        }

        stage('Run Cypress E2E Test') {
            steps {
                dir('cypress-tests') {
                    sh 'npm install --silent && npx cypress run'
                }
            }
        }

        stage('Run JMeter Load Tests') {
            steps {
                sh '''
                    rm -rf jmeter/results/result.jtl jmeter/html-report
                    mkdir -p jmeter/results jmeter/html-report
                    jmeter -n -t jmeter/taskflow_load_test.jmx -l jmeter/results/result.jtl -e -o jmeter/html-report
                '''
            }
        }
    }

    post {
        always {
            sh '''
                if [ -f app/app.pid ]; then
                    kill $(cat app/app.pid) || true
                    rm -f app/app.pid
                fi
            '''
            archiveArtifacts artifacts: 'selenium-tests/reports/**, selenium-tests/logs/**, jmeter/html-report/**, jmeter/results/**', allowEmptyArchive: true
        }
    }
}