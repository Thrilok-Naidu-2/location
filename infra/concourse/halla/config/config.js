/**
 * Created by c2444781 on 13/06/2017.
 */
const blackbox = require('node-blackbox');
const credfile = "credentials.properties.gpg";
module.exports = {
     GITPRIVATEKEY : blackbox.loadEncryptedProperty("keys/git.key.gpg", "GIT_PRIVATE_KEY"),
     GIT_ACCESS_TOKEN : blackbox.loadEncryptedProperty(credfile, "GIT_ACCESS_TOKEN"),
     GPG_PRIVATE_KEY : blackbox.loadEncryptedProperty("keys/gpg.key.gpg", "GPG_PRIVATE_KEY"),
     GIT_BRANCH : "master",
     DOCKER_REGISTRY_PASSWORD : blackbox.loadEncryptedProperty(credfile, "DOCKER_REGISTRY_PASSWORD"),
     DOCKER_SUPPORT_KEY : blackbox.loadEncryptedProperty("keys/docker_support.key.gpg", "DOCKER_SUPPORT_KEY"),
     DOCKER_SUPPORT_CA : blackbox.loadEncryptedProperty("keys/docker_support.ca.gpg", "DOCKER_SUPPORT_CA"),
     DOCKER_SUPPORT_CERT : blackbox.loadEncryptedProperty("keys/docker_support.cert.gpg", "DOCKER_SUPPORT_CERT"),
     REPORTS_SERVER_RSA : blackbox.loadEncryptedProperty("keys/reports.key.g[g", "REPORTS_SERVER_RSA"),
     DOCKER_REGISTRY_URL : "registry.pulp.devops.mnscorp.net",
     DOCKER_REGISTRY_USERNAME : "admin",
     DOCKER_HOST : "tcp://concourse-docker-support.ci.apis.devops.mnscorp.net:2376",
     CONCOURSE_JAVA_DOCKER_IMAGE_NAME : "build-infra/build-using-java-docker",
     JIRA_PWD : blackbox.loadEncryptedProperty(credfile, "JIRA_PWD"),
     JIRA_URL : "https://jira.devops.mnscorp.net/rest/api/2/issue",
     JIRA_USER : "atf.bdd",
};



