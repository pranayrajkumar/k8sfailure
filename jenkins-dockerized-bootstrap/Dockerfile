FROM jenkins/jenkins:lts

USER root

# Set tested kubectl version
ENV KUBECTL_VERSION=v1.29.3

# Install CLI tools and kubectl
RUN apt-get update && \
    apt-get install -y git curl ca-certificates gnupg && \
    curl -Lo kubectl https://dl.k8s.io/release/${KUBECTL_VERSION}/bin/linux/amd64/kubectl && \
    install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl && \
    rm kubectl && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

# Jenkins plugins
COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt

# Skip setup wizard
RUN mkdir -p /usr/share/jenkins/ref/secrets && \
    echo "admin" > /usr/share/jenkins/ref/secrets/initialAdminPassword && \
    mkdir -p /usr/share/jenkins/ref/jenkins.install.UpgradeWizard.state && \
    echo "2.414" > /usr/share/jenkins/ref/jenkins.install.UpgradeWizard.state/jenkins.install.InstallUtil.lastExecVersion

# Jenkins config
COPY config.xml /usr/share/jenkins/ref/config.xml
COPY init.groovy.d /usr/share/jenkins/ref/init.groovy.d/

USER jenkins
