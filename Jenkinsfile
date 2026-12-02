pipeline {
    agent any
    
    tools {
        maven 'Maven-3.8'
        jdk 'JDK-17'
    }
    
    environment {
        DEPLOY_PATH = '/opt/mentor-management'
        BACKUP_PATH = '/opt/mentor-management/backup'
        LOG_PATH = '/opt/mentor-management/logs'
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out code from repository...'
                checkout scm
            }
        }
        
        stage('Build All Services') {
            parallel {
                stage('Build Eureka Server') {
                    steps {
                        dir('eureka-server') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build API Gateway') {
                    steps {
                        dir('api-gateway') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build User Service') {
                    steps {
                        dir('user-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Student Service') {
                    steps {
                        dir('student-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Mentor Service') {
                    steps {
                        dir('mentor-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Session Service') {
                    steps {
                        dir('session-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Feedback Service') {
                    steps {
                        dir('feedback-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Rating Service') {
                    steps {
                        dir('rating-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Session Notes Service') {
                    steps {
                        dir('session-notes-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Admin Service') {
                    steps {
                        dir('admin-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Notification Service') {
                    steps {
                        dir('notification-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Build Report Service') {
                    steps {
                        dir('report-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
            }
        }
        
        stage('Stop Running Services') {
            steps {
                echo 'Stopping all running services...'
                script {
                    sh '''
                        # Stop services gracefully
                        pkill -f "eureka-server" || true
                        pkill -f "api-gateway" || true
                        pkill -f "user-service" || true
                        pkill -f "student-service" || true
                        pkill -f "mentor-service" || true
                        pkill -f "session-service" || true
                        pkill -f "feedback-service" || true
                        pkill -f "rating-service" || true
                        pkill -f "session-notes-service" || true
                        pkill -f "admin-service" || true
                        
                        # Wait for services to stop
                        sleep 10
                    '''
                }
            }
        }
        
        stage('Backup Previous Version') {
            steps {
                echo 'Backing up previous deployment...'
                script {
                    sh """
                        mkdir -p ${BACKUP_PATH}
                        timestamp=\$(date +%Y%m%d_%H%M%S)
                        
                        if [ -d ${DEPLOY_PATH} ]; then
                            cp -r ${DEPLOY_PATH} ${BACKUP_PATH}/backup_\${timestamp}
                            # Keep only last 3 backups
                            cd ${BACKUP_PATH}
                            ls -t | tail -n +4 | xargs rm -rf
                        fi
                    """
                }
            }
        }
        
        stage('Deploy Services') {
            steps {
                echo 'Deploying services...'
                script {
                    sh """
                        mkdir -p ${DEPLOY_PATH}
                        mkdir -p ${LOG_PATH}
                        
                        # Copy JAR files
                        cp eureka-server/target/*.jar ${DEPLOY_PATH}/eureka-server.jar
                        cp api-gateway/target/*.jar ${DEPLOY_PATH}/api-gateway.jar
                        cp user-service/target/*.jar ${DEPLOY_PATH}/user-service.jar
                        cp student-service/target/*.jar ${DEPLOY_PATH}/student-service.jar
                        cp mentor-service/target/*.jar ${DEPLOY_PATH}/mentor-service.jar
                        cp session-service/target/*.jar ${DEPLOY_PATH}/session-service.jar
                        cp feedback-service/target/*.jar ${DEPLOY_PATH}/feedback-service.jar
                        cp rating-service/target/*.jar ${DEPLOY_PATH}/rating-service.jar
                        cp session-notes-service/target/*.jar ${DEPLOY_PATH}/session-notes-service.jar
                        cp admin-service/target/*.jar ${DEPLOY_PATH}/admin-service.jar
                        cp notification-service/target/*.jar ${DEPLOY_PATH}/notification-service.jar
                        cp report-service/target/*.jar ${DEPLOY_PATH}/report-service.jar
                    """
                }
            }
        }
        
        stage('Start Eureka Server') {
            steps {
                echo 'Starting Eureka Server...'
                script {
                    sh """
                        cd ${DEPLOY_PATH}
                        nohup java -jar eureka-server.jar > ${LOG_PATH}/eureka-server.log 2>&1 &
                        echo \$! > eureka-server.pid
                        
                        # Wait for Eureka to start
                        sleep 30
                    """
                }
            }
        }
        
        stage('Start API Gateway') {
            steps {
                echo 'Starting API Gateway...'
                script {
                    sh """
                        cd ${DEPLOY_PATH}
                        nohup java -jar api-gateway.jar > ${LOG_PATH}/api-gateway.log 2>&1 &
                        echo \$! > api-gateway.pid
                        sleep 10
                    """
                }
            }
        }
        
        stage('Start Core Services') {
            parallel {
                stage('Start User Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar user-service.jar > ${LOG_PATH}/user-service.log 2>&1 &
                                echo \$! > user-service.pid
                            """
                        }
                    }
                }
                stage('Start Student Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar student-service.jar > ${LOG_PATH}/student-service.log 2>&1 &
                                echo \$! > student-service.pid
                            """
                        }
                    }
                }
                stage('Start Mentor Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar mentor-service.jar > ${LOG_PATH}/mentor-service.log 2>&1 &
                                echo \$! > mentor-service.pid
                            """
                        }
                    }
                }
                stage('Start Session Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar session-service.jar > ${LOG_PATH}/session-service.log 2>&1 &
                                echo \$! > session-service.pid
                            """
                        }
                    }
                }
                stage('Start Feedback Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar feedback-service.jar > ${LOG_PATH}/feedback-service.log 2>&1 &
                                echo \$! > feedback-service.pid
                            """
                        }
                    }
                }
                stage('Start Rating Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar rating-service.jar > ${LOG_PATH}/rating-service.log 2>&1 &
                                echo \$! > rating-service.pid
                            """
                        }
                    }
                }
                stage('Start Session Notes Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar session-notes-service.jar > ${LOG_PATH}/session-notes-service.log 2>&1 &
                                echo \$! > session-notes-service.pid
                            """
                        }
                    }
                }
                stage('Start Admin Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar admin-service.jar > ${LOG_PATH}/admin-service.log 2>&1 &
                                echo \$! > admin-service.pid
                            """
                        }
                    }
                }
                stage('Start Notification Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar notification-service.jar > ${LOG_PATH}/notification-service.log 2>&1 &
                                echo \$! > notification-service.pid
                            """
                        }
                    }
                }
                stage('Start Report Service') {
                    steps {
                        script {
                            sh """
                                cd ${DEPLOY_PATH}
                                nohup java -jar report-service.jar > ${LOG_PATH}/report-service.log 2>&1 &
                                echo \$! > report-service.pid
                            """
                        }
                    }
                }
            }
        }
        
        stage('Health Check') {
            steps {
                echo 'Performing health checks...'
                script {
                    sleep 60 // Wait for all services to start
                    
                    def services = [
                        'Eureka Server': 'http://localhost:8761/actuator/health',
                        'API Gateway': 'http://localhost:8080/actuator/health',
                        'User Service': 'http://localhost:8081/actuator/health',
                        'Student Service': 'http://localhost:8082/actuator/health',
                        'Mentor Service': 'http://localhost:8084/actuator/health',
                        'Session Service': 'http://localhost:8083/actuator/health',
                        'Feedback Service': 'http://localhost:8085/actuator/health',
                        'Rating Service': 'http://localhost:8086/actuator/health',
                        'Session Notes Service': 'http://localhost:8087/actuator/health',
                        'Admin Service': 'http://localhost:8088/actuator/health'
                    ]
                    
                    def failedServices = []
                    
                    services.each { name, url ->
                        try {
                            def response = sh(script: "curl -s -o /dev/null -w '%{http_code}' ${url}", returnStdout: true).trim()
                            if (response != '200') {
                                failedServices.add(name)
                                echo "${name}: FAILED (HTTP ${response})"
                            } else {
                                echo "${name}: OK"
                            }
                        } catch (Exception e) {
                            failedServices.add(name)
                            echo "${name}: FAILED (${e.message})"
                        }
                    }
                    
                    if (failedServices.size() > 0) {
                        error("Health check failed for: ${failedServices.join(', ')}")
                    }
                }
            }
        }
        
        stage('Verify Eureka Registration') {
            steps {
                echo 'Verifying service registration with Eureka...'
                script {
                    sleep 30
                    sh """
                        curl -s http://localhost:8761/eureka/apps | grep -o '<name>[^<]*</name>' || echo 'No services registered yet'
                    """
                }
            }
        }
    }
    
    post {
        success {
            echo 'Deployment successful!'
            emailext (
                subject: "SUCCESS: Mentor Management System Deployment",
                body: """
                    Deployment completed successfully!
                    
                    Build Number: ${BUILD_NUMBER}
                    Build URL: ${BUILD_URL}
                    
                    All services are running and healthy.
                    
                    Access Points:
                    - Eureka Dashboard: http://localhost:8761
                    - API Gateway: http://localhost:8080
                    
                    Logs: ${LOG_PATH}
                """,
                to: 'team@example.com'
            )
        }
        failure {
            echo 'Deployment failed!'
            emailext (
                subject: "FAILURE: Mentor Management System Deployment",
                body: """
                    Deployment failed!
                    
                    Build Number: ${BUILD_NUMBER}
                    Build URL: ${BUILD_URL}
                    
                    Please check the logs for details.
                    
                    Logs: ${LOG_PATH}
                """,
                to: 'team@example.com'
            )
            
            // Rollback on failure
            script {
                echo 'Rolling back to previous version...'
                sh """
                    # Stop failed deployment
                    pkill -f "java -jar" || true
                    sleep 5
                    
                    # Restore from backup
                    latest_backup=\$(ls -t ${BACKUP_PATH} | head -1)
                    if [ -n "\$latest_backup" ]; then
                        cp -r ${BACKUP_PATH}/\$latest_backup/* ${DEPLOY_PATH}/
                        
                        # Restart services from backup
                        cd ${DEPLOY_PATH}
                        nohup java -jar eureka-server.jar > ${LOG_PATH}/eureka-server.log 2>&1 &
                        sleep 30
                        nohup java -jar api-gateway.jar > ${LOG_PATH}/api-gateway.log 2>&1 &
                        sleep 10
                        
                        # Start other services
                        for jar in user-service.jar student-service.jar mentor-service.jar session-service.jar feedback-service.jar rating-service.jar session-notes-service.jar admin-service.jar; do
                            nohup java -jar \$jar > ${LOG_PATH}/\${jar%.jar}.log 2>&1 &
                        done
                    fi
                """
            }
        }
        always {
            echo 'Cleaning up workspace...'
            cleanWs()
        }
    }
}
