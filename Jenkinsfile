pipeline {
  agent any

  environment {
    DOCKERHUB_CREDENTIALS = credentials('DOCKER_HUB_CREDENTIAL')
    SONAR_TOKEN           = credentials('SONAR_TOKEN')
    SONAR_HOST_URL        = 'http://18.225.184.203:9000'
    SONAR_COMPONENT_KEY   = 'com.codeDecode:RestaurentListing'
    IMAGE_NAME            = 'hritheshreddy/restaurant-listing-service'
    VERSION               = "${env.BUILD_ID}"
  }

  tools {
    maven "Maven"
  }

  stages {

    stage('Maven Build') {
      steps {
        sh 'mvn clean package -DskipTests'
      }
    }

    stage('Run Tests') {
      steps {
        sh 'mvn test'
      }
    }

    stage('SonarQube Analysis') {
      steps {
        sh 'mvn clean org.jacoco:jacoco-maven-plugin:prepare-agent install sonar:sonar -Dsonar.host.url=$SONAR_HOST_URL -Dsonar.token=$SONAR_TOKEN'
      }
    }

    stage('Check code coverage') {
      steps {
        script {
          def coverageThreshold = 80.0

          def coverage = sh(
            script: '''
              curl -s -H "Authorization: Bearer $SONAR_TOKEN" \
                "$SONAR_HOST_URL/api/measures/component?component=$SONAR_COMPONENT_KEY&metricKeys=coverage" \
                | jq -r '.component.measures[0].value'
            ''',
            returnStdout: true
          ).trim().toDouble()

          echo "Coverage: ${coverage}"

          if (coverage < coverageThreshold) {
            error "Coverage is below the threshold of ${coverageThreshold}%. Aborting the pipeline."
          }
        }
      }
    }

    stage('Docker Build and Push') {
      steps {
        sh 'echo $DOCKERHUB_CREDENTIALS_PSW | docker login -u $DOCKERHUB_CREDENTIALS_USR --password-stdin'
        sh 'docker build -t $IMAGE_NAME:$VERSION .'
        sh 'docker push $IMAGE_NAME:$VERSION'
      }
    }

    stage('Cleanup Workspace') {
      steps {
        deleteDir()
      }
    }

    stage('Update Image Tag in GitOps') {
      steps {
        checkout scmGit(branches: [[name: '*/master']], extensions: [], userRemoteConfigs: [[credentialsId: 'git-ssh', url: 'git@github.com:udemy-dev-withK8s-AWS-codedecode/deployment-folder.git']])
        script {
          sh '''
            sed -i "s|image:.*|image: $IMAGE_NAME:$VERSION|" aws/restaurant-manifest.yml
          '''
          sh 'git checkout master'
          sh 'git add .'
          sh 'git commit -m "Update image tag"'
          sshagent(['git-ssh']) {
            sh('git push')
          }
        }
      }
    }

  }
}
