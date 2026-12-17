FROM jenkins/jenkins:lts-jdk17

USER root

# Maven 3.9 (le README demande Maven 3.9+)
ARG MAVEN_VERSION=3.9.11
RUN curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz \
      | tar -xz -C /opt \
 && ln -s /opt/apache-maven-${MAVEN_VERSION}/bin/mvn /usr/local/bin/mvn

USER jenkins

# Plugins utilisés par les TP 1 à 4
RUN jenkins-plugin-cli --plugins \
    workflow-aggregator \
    pipeline-stage-view \
    git \
    junit \
    coverage \
    github-branch-source \
    workflow-multibranch \
    sonar