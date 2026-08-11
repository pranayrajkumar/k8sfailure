pipeline {
  agent any
  environment {
    KUBECONFIG = '/var/jenkins_home/.kube/config'
    SLACK_CHANNEL = '#devops-alerts'
    SLACK_TOKEN = credentials('slack-token')
  }

  stages {
    stage('Deploy Pod') {
      steps {
        echo "🚀 Applying deployment.yaml"
        sh 'kubectl apply -f deployment.yaml'
      }
    }

    stage('Check for CrashLoopBackOff') {
      steps {
        script {
          sleep 15 // allow pod to start and fail if misconfigured

          def crashDetected = sh(
            script: "kubectl get pods -l app=crash-app --no-headers | grep -q CrashLoopBackOff && echo true || echo false",
            returnStdout: true
          ).trim()

          echo "CrashLoopBackOff detected? ${crashDetected}"

          if (crashDetected == "true") {
            slackSend(channel: SLACK_CHANNEL,
                      color: '#FF0000',
                      message: "*🚨 CrashLoopBackOff detected:* Fix `deployment.yaml` and push the fix to trigger redeploy.")
            error("CrashLoopBackOff — Awaiting code fix")
          }
        }
      }
    }

    stage('Verify') {
      steps {
        script {
          sleep 5
          def status = sh(script: "kubectl get pods -l app=crash-app -o jsonpath='{.items[0].status.phase}'", returnStdout: true).trim()
          if (status == "Running") {
            slackSend(channel: SLACK_CHANNEL,
                      color: '#36a64f',
                      message: "*✅ Success:* Payment Service is now running.")
          } else {
            error("Payment Service not running")
          }
        }
      }
    }
  }

  post {
    failure {
      slackSend(channel: SLACK_CHANNEL,
                color: '#FF0000',
                message: "*❌ Pipeline failed:* Check Jenkins and deployment.yaml")
    }
  }
}
