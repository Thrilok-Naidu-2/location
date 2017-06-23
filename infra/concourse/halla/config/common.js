let config = require('./config');
let commonResourceTypes = [
        {
            "name": "gradle-cache",
            "type": "docker-image",
            "source": {"repository": "projectfalcon/gradle-cache-resource", "tag": "latest"}
        }, {
            "name": "old-cache",
            "type": "docker-image",
            "source": {"repository": "marksandspencer/gradle-cache-resource", "tag": "1.0.2"}
        }, {
            "name": "slack-notification",
            "type": "docker-image",
            "source": {"repository": "cfcommunity/slack-notification-resource", "tag": "v1.0.1"}
        }, {
            "name": "teams-notification",
            "type": "docker-image",
            "source": {"repository": "navicore/teams-notification-resource", "tag": "latest"}
        }, {
            "name": "pull-request",
            "type": "docker-image",
            "source": {"repository": "jtarchie/pr", "tag": "v20"}
        }, {
            "name": "pull-request-test",
            "type": "docker-image",
            "source": {"repository": "jtarchie/pr", "tag": "test"}
        }, {
            "name": "http-api",
            "type": "docker-image",
            "source": {"repository": "aequitas/http-api-resource", "tag": "latest"}
        }, {
            "name": "build-metadata",
            "type": "docker-image",
            "source": {"repository": "mastertinner/build-metadata-resource"}
        }];
let paramsDocker = {
            "DOCKER_HOST": config.DOCKER_HOST,
            "DOCKER_REGISTRY_PASSWORD": config.DOCKER_REGISTRY_PASSWORD,
            "DOCKER_REGISTRY_USERNAME": config.DOCKER_REGISTRY_USERNAME,
            "DOCKER_SUPPORT_CA": config.DOCKER_SUPPORT_CA,
            "DOCKER_SUPPORT_CERT": config.DOCKER_SUPPORT_CERT,
            "DOCKER_SUPPORT_KEY": config.DOCKER_SUPPORT_KEY
        };
let params = {"GPG_PRIVATE_KEY": config.GPG_PRIVATE_KEY};
module.exports = (localConfig) => {
    let jobs = require("./jobs")(localConfig);
    let components = require("./component")(localConfig);
    //Return
    return {
        commonResource: function (perf, subSet) {
            let common = [{
                "name": "docker-java-builder",
                "type": "docker-image",
                "source": {
                    "password": config.DOCKER_REGISTRY_PASSWORD,
                    "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                    "tag": "1.0.37",
                    "username": "admin"
                }
            },
                {
                    "name": "pull-request",
                    "type": "pull-request",
                    "source": components.GitSource(subSet + "/**")
                }, {
                    "name": "merge-pull-requests",
                    "type": "pull-request-test",
                    "source": components.GitSource()
                }, {
                    "name": "git-repo",
                    "type": "git",
                    "source": {
                        "branch": config.GIT_BRANCH,
                        "paths": [subSet + "/**"],
                        "private_key": config.GITPRIVATEKEY,
                        "uri": localConfig.GIT_REPO
                    }
                }, {
                    "name": "slack-dev-alert",
                    "type": "slack-notification",
                    "source": {"url": "https://hooks.slack.com/services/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"}
                }, {
                    "name": "slack-pipeline-alert",
                    "type": "slack-notification",
                    "source": {"url": "https://hooks.slack.com/services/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"}
                }, {
                    "name": "teams-dev-alert",
                    "type": "teams-notification",
                    "source": {"url": "https://outlook.office.com/webhook/0a2d2b5b-b674-4c36-ac86-d52282efdc2a@bd5c6713-7399-4b31-be79-78f2d078e543/IncomingWebhook/a0aa4e4ecfdf44fcb51e886ed800b964/05909f7d-f749-4bd9-bc13-b0cc3537d0d7"}
                }, {
                    "name": "teams-pipeline-alert",
                    "type": "teams-notification",
                    "source": {"url": "https://outlook.office.com/webhook/0a2d2b5b-b674-4c36-ac86-d52282efdc2a@bd5c6713-7399-4b31-be79-78f2d078e543/IncomingWebhook/3c17406d204c406ea1a252546a8d495e/05909f7d-f749-4bd9-bc13-b0cc3537d0d7"}
                }, {
                    "name": "version",
                    "type": "semver",
                    "source": {
                        "branch": "version-" + subSet,
                        "driver": "git",
                        "file": "version",
                        "initial_version": "1.0.0",
                        "private_key": config.GITPRIVATEKEY,
                        "uri": localConfig.GIT_REPO
                    }
                },
                {
                    "name":"metadata",
                    "type":"build-metadata"
                }];

            if (perf) {
                common = common.concat([{
                    "name": "slack-perfops-alert",
                    "type": "slack-notification",
                    "source": {"url": "https://hooks.slack.com/services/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"}
                }, {
                    "name": "teams-perfops-alert",
                    "type": "teams-notification",
                    "source": {"url": "https://outlook.office.com/webhook/0a2d2b5b-b674-4c36-ac86-d52282efdc2a@bd5c6713-7399-4b31-be79-78f2d078e543/IncomingWebhook/0f1acff5f241477f81b2c856d9c1b0a4/05909f7d-f749-4bd9-bc13-b0cc3537d0d7"}
                }]);
            }
            return common;
        },
        CommonJobs: function (subSet) {
            return [
                jobs.testPrsJob(subSet),
                jobs.testPrMergeJob,
                jobs.unitAcceptTestJob(subSet),
                jobs.integrationTestJob(subSet),
                jobs.buildDockerJob(subSet),
                jobs.deployKubeDevJob(subSet),
                jobs.devAPITestJob,
                jobs.deployStageJob(subSet),
                jobs.stageAPITestJob
            ]
        },
        commonResourceTypes: commonResourceTypes,
        paramsDocker: paramsDocker,
        params: params,
        config: config,
        components: components,
        jobs: jobs
    }
};