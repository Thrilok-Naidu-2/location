'use strict';
let pipelines = {};
let RELEASE_NAME = "location-service";
let GIT_PROJECT = "DigitalInnovation/" + RELEASE_NAME;
let config = {
    RELEASE_NAME: RELEASE_NAME,
    GIT_PROJECT: GIT_PROJECT,
    GIT_REPO: "git@github.com:"+GIT_PROJECT+".git"
};
let common = require("../config/common")(config);


let subSet = "webservice";
pipelines[""+config.RELEASE_NAME+"-webservice"] = {
    "resources": common.commonResource(true,subSet).concat([
        {"name": "my-timer", "type": "time", "source": {"interval": "1440m"}}]),
    "resource_types": common.commonResourceTypes,
    "jobs": common.CommonJobs(subSet).concat([common.jobs.stackTestJob,common.jobs.jmeterJob])
};
subSet = "extractor";
pipelines[""+config.RELEASE_NAME+"-extractor"] = {
    "resources": common.commonResource(false,subSet),
    "resource_types": common.commonResourceTypes,
    "jobs": common.CommonJobs(subSet).concat([common.jobs.stackTestJob])
};
subSet = "dataextract";
pipelines[""+config.RELEASE_NAME+"-dataextract"] = {
    "resources":common.commonResource(false,subSet),
    "resource_types": common.commonResourceTypes,
    "jobs": common.CommonJobs(subSet)
};

//TODO: NEED TO REFACTOR
pipelines[""+config.RELEASE_NAME+"-flume"] = {
    "resources": [{
        "name": "docker-java-builder",
        "type": "docker-image",
        "source": {
            "password": common.config.DOCKER_REGISTRY_PASSWORD,
            "repository": common.config.DOCKER_REGISTRY_URL + common.config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
            "tag": "1.0.37",
            "username": "admin"
        }
    }, {
        "name": "git-repo",
        "type": "git",
        "source": {
            "branch": common.config.GIT_BRANCH,
            "paths": ["flume/**", "pr.md"],
            "private_key": common.config.GITPRIVATEKEY,
            "uri": config.GIT_REPO
        }
    }, {
        "name": "slack-pipeline-alert",
        "type": "slack-notification",
        "source": {"url": "https://hooks.slack.com/services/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"}
    }, {
        "name": "teams-alert",
        "type": "teams-notification",
        "source": {"url": "https://outlook.office.com/webhook/0a2d2b5b-b674-4c36-ac86-d52282efdc2a@bd5c6713-7399-4b31-be79-78f2d078e543/IncomingWebhook/55085f11d72b44488b1947103add5a37/b7ed8980-defd-4d20-9817-dc4cb544f3c5"}
    }, {
        "name": "version",
        "type": "semver",
        "source": {
            "branch": "version-flume",
            "driver": "git",
            "file": "version",
            "initial_version": "1.0.0",
            "private_key": common.config.GITPRIVATEKEY,
            "uri": config.GIT_REPO
        }
    }, {
        "name": "docker-image",
        "type": "docker-image",
        "source": {
            "password": common.config.DOCKER_REGISTRY_PASSWORD,
            "repository": common.config.DOCKER_REGISTRY_URL + "/services/location-flume",
            "username": "admin"
        }
    }],
    "resource_types": [{
        "name": "slack-notification",
        "type": "docker-image",
        "source": {"repository": "cfcommunity/slack-notification-resource", "tag": "v1.0.1"}
    }, {
        "name": "teams-notification",
        "type": "docker-image",
        "source": {"repository": "navicore/teams-notification-resource", "tag": "latest"}
    }],
    "jobs": [{
        "name": "build-and-push-docker-image",
        "plan": [
            {"get": "git-repo", "trigger": true},
            {"get": "version"},
            {"put": "version", "params": {"bump": "patch"}},
            {
            "put": "docker-image",
            "params": {"build": "git-repo/flume", "tag": "version/version"},
            "on_failure": {
                "do": common.components.Alert("pipeline")
            }
        }]
    }, {
        "name": "deploy-to-kube-dev",
        "plan": [
            {
                "get": "git-repo",
                "passed": ["build-and-push-docker-image"],
                "trigger": true
            },
            {"get": "version"},
            {"get": "docker-java-builder"},
            {
                "task": "decrypt-files",
                "file": "git-repo/infra/concourse/decrypt-files.yml",
                "params": common.params,
                "image": "docker-java-builder"
            },
            {
            "task": "deploy-to-cluster",
            "config": {
                "platform": "linux",
                "image_resource": {
                    "type": "docker-image",
                    "source": {
                        "password": common.config.DOCKER_REGISTRY_PASSWORD,
                        "repository": common.config.DOCKER_REGISTRY_URL + "/build-infra/helm-bash",
                        "tag": "latest",
                        "username": "admin"
                    }
                },
                "run": {
                    "path": "bash",
                    "args": ["git-repo-prepared/infra/helm/helm_deploy.sh", "-i version/number", "-r location-jmsbridge", "-c location-jmsbridge", "-v values_dev.yaml", "-e dev"],
                    "dir": ""
                },
                "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "version", "path": ""}]
            },
            "on_failure": {
                "do": common.components.Alert("pipeline")
            },
            "timeout": "5m"
        }]
    }, {
        "name": "deploy-to-kube-stage",
        "plan": [
            {
                "get": "git-repo",
                "passed": ["build-and-push-docker-image"],
                "trigger": true
            },
            {"get": "version"},
            {"get": "docker-java-builder"},
            {
                "task": "decrypt-files",
                "file": "git-repo/infra/concourse/decrypt-files.yml",
                "params": common.params,
                "image": "docker-java-builder"
            },
            {
            "task": "deploy-to-cluster",
            "config": {
                "platform": "linux",
                "image_resource": {
                    "type": "docker-image",
                    "source": {
                        "password": common.config.DOCKER_REGISTRY_PASSWORD,
                        "repository": common.config.DOCKER_REGISTRY_URL + "/build-infra/helm-bash",
                        "tag": "latest",
                        "username": "admin"
                    }
                },
                "run": {
                    "path": "bash",
                    "args": ["git-repo-prepared/infra/helm/helm_deploy.sh", "-i version/number", "-r location-jmsbridge-stage", "-c location-jmsbridge", "-v values_stage.yaml", "-e staging"],
                    "dir": ""
                },
                "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "version", "path": ""}]
            },
            "on_failure": {
                "do": common.components.Alert("pipeline")
            },
            "timeout": "5m"
        }]
    }]
};

module.exports = pipelines;

