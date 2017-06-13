/**
 * Created by c2444781 on 13/06/2017.
 */
const blackbox = require('node-blackbox');
module.exports = {
     GITPRIVATEKEY : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "GIT_PRIVATE_KEY"),
     GIT_ACCESS_TOKEN : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "GIT_ACCESS_TOKEN"),
     GPG_PRIVATE_KEY : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "GPG_PRIVATE_KEY"),
     GIT_BRANCH : "master",
     DOCKER_REGISTRY_PASSWORD : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "DOCKER_REGISTRY_PASSWORD"),
     DOCKER_SUPPORT_KEY : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "DOCKER_SUPPORT_KEY"),
     DOCKER_SUPPORT_CA : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "DOCKER_SUPPORT_CA"),
     DOCKER_SUPPORT_CERT : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "DOCKER_SUPPORT_CERT"),
     REPORTS_SERVER_RSA : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "REPORTS_SERVER_RSA"),
     DOCKER_REGISTRY_URL : "registry.pulp.devops.mnscorp.net",
     DOCKER_REGISTRY_USERNAME : "admin",
     DOCKER_HOST : "tcp://concourse-docker-support.ci.apis.devops.mnscorp.net:2376",
     CONCOURSE_JAVA_DOCKER_IMAGE_NAME : "build-infra/build-using-java-docker",
     JIRA_PWD : blackbox.loadEncryptedProperty("../credentials.yml.gpg", "JIRA_PWD"),
     JIRA_URL : "https://jira.devops.mnscorp.net/rest/api/2/issue",
     JIRA_USER : "atf.bdd",
};



