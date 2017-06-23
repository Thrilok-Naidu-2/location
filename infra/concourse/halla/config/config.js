/**
 * Created by c2444781 on 13/06/2017.
 */
const blackbox = require('node-blackbox');
const blacboxFix = require('../utils/blackbox_fix'); //Remove if node-blackbox removes issue
const credfile = "config/credentials.properties.gpg";
const keysfolder= "config/keys/";
module.exports = {
     GITPRIVATEKEY : blacboxFix.loadEncryptedContent(keysfolder + "git.key.gpg"),
     GIT_ACCESS_TOKEN : blackbox.loadEncryptedProperty(credfile, "GIT_ACCESS_TOKEN"),
     GPG_PRIVATE_KEY : blacboxFix.loadEncryptedContent(keysfolder + "gpg.key.gpg"),
     GIT_BRANCH : "master",
     DOCKER_REGISTRY_PASSWORD : blackbox.loadEncryptedProperty(credfile, "DOCKER_REGISTRY_PASSWORD"),
     DOCKER_SUPPORT_KEY : blacboxFix.loadEncryptedContent(keysfolder + "docker_support.key.gpg"),
     DOCKER_SUPPORT_CA : blacboxFix.loadEncryptedContent(keysfolder + "docker_support.ca.gpg"),
     DOCKER_SUPPORT_CERT : blacboxFix.loadEncryptedContent(keysfolder + "docker_support.cert.gpg"),
     REPORTS_SERVER_RSA : blacboxFix.loadEncryptedContent(keysfolder + "reports.key.gpg"),
     DOCKER_REGISTRY_URL : "registry.pulp.devops.mnscorp.net",
     DOCKER_REGISTRY_USERNAME : "admin",
     DOCKER_HOST : "tcp://concourse-docker-support.ci.apis.devops.mnscorp.net:2376",
     CONCOURSE_JAVA_DOCKER_IMAGE_NAME : "/build-infra/build-using-java-docker",
     JIRA_PWD : blackbox.loadEncryptedProperty(credfile, "JIRA_PWD"),
     JIRA_URL : "https://jira.devops.mnscorp.net/rest/api/2/issue",
     JIRA_USER : "atf.bdd",
};



