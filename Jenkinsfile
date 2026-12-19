pipeline {
    agent any
    stages {
        stage('Build') {
            steps {
                script {
                    if (isUnix()) { sh 'mvn -B clean compile' }
                    else { bat 'mvn -B clean compile' }
                }
            }
        }

        stage('Test') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            set -eu
                            java -cp target/classes bookvault.app.BookVaultApplication > app.log 2>&1 &
                            APP_PID=$!
                            trap 'kill "$APP_PID" 2>/dev/null || true' EXIT
                            for i in $(seq 1 30); do
                                if curl -fsS http://127.0.0.1:8000/health; then break; fi
                                sleep 1
                            done
                            curl -fsS http://127.0.0.1:8000/health
                            mvn -B test -Pall -Dheadless=true
                            mvn -B compile exec:java -Dexec.mainClass=bookvault.etl.CatalogEtl
                        '''
                    } else {
                        powershell '''
                            $app = Start-Process java -ArgumentList '-cp','target/classes','bookvault.app.BookVaultApplication' -PassThru -RedirectStandardOutput app.log -RedirectStandardError app-error.log
                            try {
                                $ready = $false
                                for ($i = 0; $i -lt 30; $i++) {
                                    try {
                                        Invoke-WebRequest -UseBasicParsing http://127.0.0.1:8000/health -ErrorAction Stop | Out-Null
                                        $ready = $true
                                        break
                                    } catch { Start-Sleep -Seconds 1 }
                                }
                                if (-not $ready) { throw "BookVault server did not start" }
                                & mvn.cmd -B test -Pall "-Dheadless=true"
                                if ($LASTEXITCODE -ne 0) { throw "Tests failed" }
                                & mvn.cmd -B compile exec:java "-Dexec.mainClass=bookvault.etl.CatalogEtl"
                                if ($LASTEXITCODE -ne 0) { throw "ETL failed" }
                            } finally {
                                if (-not $app.HasExited) { Stop-Process -Id $app.Id -Force }
                            }
                        '''
                    }
                }
            }
        }

        stage('Package') {
            steps {
                script {
                    if (isUnix()) { sh 'mvn -B package -DskipTests' }
                    else { bat 'mvn -B package -DskipTests' }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/*.jar,target/surefire-reports/**,target/cucumber-report.*,target/etl/*.report.json,app*.log'
        }
    }
}
