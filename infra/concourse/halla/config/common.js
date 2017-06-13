/**
 * Created by c2444781 on 13/06/2017.
 */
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
    let Alert = function (type) {
        return [{
            "put": "slack-" + type + "-alert",
            "params": {
                "icon_emoji": ":loading:",
                "silent": true,
                "text": "$BUILD_PIPELINE_NAME on $BUILD_JOB_NAME job. <$ATC_EXTERNAL_URL/teams/mainframe-services/pipelines/$BUILD_PIPELINE_NAME/jobs/$BUILD_JOB_NAME/builds/$BUILD_NAME|Click here> for details!",
                "username": "mf"
            }
        }, {
            "put": "teams-alert",
            "params": {
                "text": "$BUILD_PIPELINE_NAME on $BUILD_JOB_NAME job. [Click here]($ATC_EXTERNAL_URL/teams/mainframe-services/pipelines/$BUILD_PIPELINE_NAME/jobs/$BUILD_JOB_NAME/builds/$BUILD_NAME) for details!",
                "title": "$BUILD_PIPELINE_NAME - $BUILD_JOB_NAME - FAIL"
            }
        }];
    };
    let GitSource = function (subSet) {
        let obj = {
            "access_token": config.GIT_ACCESS_TOKEN,
            "base": config.GIT_BRANCH,
            "private_key": config.GITPRIVATEKEY,
            "repo": localConfig.GIT_PROJECT,
            "uri": localConfig.GIT_REPO
        };
        if (subSet) {
            obj.path = [subSet];
        }
        return obj;
    };
    let AddJIRAComment = function (comment) {
        return [{
            "task": "add-jira-comment",
            "config": {
                "platform": "linux",
                "image_resource": {
                    "type": "docker-image",
                    "source": {
                        "password": config.DOCKER_REGISTRY_PASSWORD,
                        "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                        "tag": "1.0.37",
                        "username": "admin"
                    }
                },
                "params": {
                    "ID_PATH": "JIRA_ID.txt",
                    "JIRA_PWD": config.JIRA_PWD,
                    "JIRA_URL": config.JIRA_URL,
                    "JIRA_USER": config.JIRA_USER
                },
                "run": {
                    "path": "sh",
                    "args": ["-c", "sh scripts/jira-add-comment.sh \"" + comment + "- `(cat ../metadata/build-pipeline-name)` on `(cat ../metadata/build-job-name)` job. `(cat ../metadata/atc-external-url)`/teams/mainframe-services/pipelines/`(cat ../metadata/build-pipeline-name)`/jobs/`(cat ../metadata/build-job-name)`/builds/`(cat ../metadata/build-name)` for details!\"\n"],
                    "dir": "git-repo-prepared"
                },
                "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "metadata", "path": ""}]
            }
        }]
    };
    return {
        Alert: Alert,
        GitSource: GitSource,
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
                    "source": GitSource(subSet + "/**")
                }, {
                    "name": "merge-pull-requests",
                    "type": "pull-request-test",
                    "source": GitSource()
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
                    "name": "teams-alert",
                    "type": "teams-notification",
                    "source": {"url": "https://outlook.office.com/webhook/0a2d2b5b-b674-4c36-ac86-d52282efdc2a@bd5c6713-7399-4b31-be79-78f2d078e543/IncomingWebhook/55085f11d72b44488b1947103add5a37/b7ed8980-defd-4d20-9817-dc4cb544f3c5"}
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
                }];

            if (perf) {
                common = common.concat([{
                    "name": "slack-perfops-alert",
                    "type": "slack-notification",
                    "source": {"url": "https://hooks.slack.com/services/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"}
                }]);
            }
            return common;
        },
        CommonJobs: function (subSet) {
            return [{
                "name": "test-prs",
                "plan": [
                    {
                        "get": "git-repo",
                        "trigger": true,
                        "resource": "pull-request",
                        "version": "every"
                    },
                    {
                        "put": "pull-request",
                        "params": {"path": "git-repo", "status": "pending"}
                    },
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                        "aggregate": [{
                            "task": "unit",
                            "config": {
                                "platform": "linux",
                                "image_resource": {
                                    "type": "docker-image",
                                    "source": {"repository": "java", "tag": "8u111-jdk"}
                                },
                                "params": {
                                    "GRADLE_OPTS": "-Dorg.gradle.native=false",
                                    "GRADLE_USER_HOME": "../git-repo-prepared/.gradle",
                                    "TERM": "dumb"
                                },
                                "run": {
                                    "path": "./gradlew",
                                    "args": ["test", "-Dspring.profiles.active=prod"],
                                    "dir": "git-repo-prepared/" + subSet
                                },
                                "inputs": [{"name": "git-repo-prepared", "path": ""}]
                            }
                        }, {
                            "task": "acceptance",
                            "config": {
                                "platform": "linux",
                                "image_resource": {
                                    "type": "docker-image",
                                    "source": {"repository": "java", "tag": "8u111-jdk"}
                                },
                                "params": {
                                    "GRADLE_OPTS": "-Dorg.gradle.native=false",
                                    "GRADLE_USER_HOME": "../git-repo-prepared/.gradle",
                                    "TERM": "dumb"
                                },
                                "run": {
                                    "path": "./gradlew",
                                    "args": ["acceptanceTest", "-Dspring.profiles.active=prod"],
                                    "dir": "git-repo-prepared/" + subSet
                                },
                                "inputs": [{"name": "git-repo-prepared", "path": ""}]
                            }
                        }],
                        "on_failure": {
                            "do": [{
                                "put": "pull-request",
                                "params": {"path": "git-repo", "status": "failure"}
                            }].concat(Alert("dev"))
                        },
                        "on_success": {
                            "do": [{
                                "put": "pull-request",
                                "params": {"path": "git-repo", "status": "success"}
                            }]
                        }
                    }]
            }, {
                "name": "test-pr-merge",
                "plan": [{
                    "get": "pull-request",
                    "passed": ["test-prs"]
                }, {"get": "merge-pull-requests"}, {
                    "put": "merge-pull-requests",
                    "params": {
                        "merge": {"commit_msg": "merge-pull-requests/pr.md", "method": "merge"},
                        "path": "merge-pull-requests",
                        "status": "success"
                    }
                }]
            }, {
                "name": "unit-and-acceptance-test",
                "plan": [
                    {"get": "git-repo", "trigger": true},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "put": "version", "params": {"bump": "patch"}
                    },
                    {
                    "task": "unit-and-acceptancetest",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {"repository": "java", "tag": "8u111-jdk"}
                        },
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {
                            "path": "sh",
                            "args": ["-c", "./gradlew test acceptanceTest -Dspring.profiles.active=prod\nexitStatus=`echo $?`\ncd ../..\ncp -a git-repo-prepared/" + subSet + "/build/. git-repo-prepared-reports/build/\nexit $exitStatus\n"],
                            "dir": "git-repo-prepared/" + subSet
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}],
                        "outputs": [{"name": "git-repo-prepared-reports", "path": ""}]
                    },
                    "on_failure": {
                        "do": Alert("pipeline")
                    },
                    "ensure": {
                        "try": {
                            "do": [{
                                "task": "upload-unit-test-reports",
                                "config": {
                                    "platform": "linux",
                                    "image_resource": {
                                        "type": "docker-image",
                                        "source": {
                                            "password": config.DOCKER_REGISTRY_PASSWORD,
                                            "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                                            "tag": "1.0.37",
                                            "username": "admin"
                                        }
                                    },
                                    "params": {
                                        "REPORTS_SERVER_RSA": config.REPORTS_SERVER_RSA,
                                        "SERVICE_NAME": "\"" + localConfig.RELEASE_NAME + "\"-" + subSet,
                                        "TEST_NAME_IN": "test",
                                        "TEST_NAME_OUT": "ut"
                                    },
                                    "run": {
                                        "path": "bash",
                                        "args": ["../git-repo-prepared/scripts/upload-report-files.sh", "../version/number"],
                                        "dir": "git-repo-prepared-reports"
                                    },
                                    "inputs": [{"name": "git-repo-prepared", "path": ""}, {
                                        "name": "git-repo-prepared-reports",
                                        "path": ""
                                    }, {"name": "version", "path": ""}]
                                },
                                "timeout": "10s"
                            }, {
                                "task": "upload-acceptance-test-reports",
                                "config": {
                                    "platform": "linux",
                                    "image_resource": {
                                        "type": "docker-image",
                                        "source": {
                                            "password": config.DOCKER_REGISTRY_PASSWORD,
                                            "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                                            "tag": "1.0.37",
                                            "username": "admin"
                                        }
                                    },
                                    "params": {
                                        "REPORTS_SERVER_RSA": config.REPORTS_SERVER_RSA,
                                        "SERVICE_NAME": "\"" + localConfig.RELEASE_NAME + "\"-" + subSet,
                                        "TEST_NAME_IN": "acceptanceTest",
                                        "TEST_NAME_OUT": "at"
                                    },
                                    "run": {
                                        "path": "bash",
                                        "args": ["../git-repo-prepared/scripts/upload-report-files.sh", "../version/number"],
                                        "dir": "git-repo-prepared-reports"
                                    },
                                    "inputs": [{"name": "git-repo-prepared", "path": ""}, {
                                        "name": "git-repo-prepared-reports",
                                        "path": ""
                                    }, {"name": "version", "path": ""}]
                                },
                                "timeout": "20s"
                            }]
                        }
                    }
                }]
            }, {
                "name": "Integration-test",
                "plan": [
                    {
                        "get": "git-repo",
                        "passed": ["unit-and-acceptance-test"],
                        "trigger": true
                    },
                    {"get": "version"},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "IntegrationTest",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {"repository": "java", "tag": "8u111-jdk"}
                        },
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {
                            "path": "sh",
                            "args": ["-c", "./gradlew integrationTest -Dspring.profiles.active=prod\nexitStatus=`echo $?`\ncd ../..\ncp -a git-repo-prepared/" + subSet + "/build/. git-repo-prepared-reports/build/\nexit $exitStatus\n"],
                            "dir": "git-repo-prepared/" + subSet
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}],
                        "outputs": [{"name": "git-repo-prepared-reports", "path": ""}]
                    },
                    "on_failure": {
                        "do": Alert("pipeline")
                    },
                    "ensure": {
                        "try": {
                            "do": [{
                                "task": "upload-integration-test-reports",
                                "config": {
                                    "platform": "linux",
                                    "image_resource": {
                                        "type": "docker-image",
                                        "source": {
                                            "password": config.DOCKER_REGISTRY_PASSWORD,
                                            "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                                            "tag": "1.0.37",
                                            "username": "admin"
                                        }
                                    },
                                    "params": {
                                        "REPORTS_SERVER_RSA": config.REPORTS_SERVER_RSA,
                                        "SERVICE_NAME": "\"" + localConfig.RELEASE_NAME + "\"-" + subSet,
                                        "TEST_NAME_IN": "integrationTest",
                                        "TEST_NAME_OUT": "it"
                                    },
                                    "run": {
                                        "path": "bash",
                                        "args": ["../git-repo-prepared/scripts/upload-report-files.sh", "../version/number"],
                                        "dir": "git-repo-prepared-reports"
                                    },
                                    "inputs": [{"name": "git-repo-prepared", "path": ""}, {
                                        "name": "git-repo-prepared-reports",
                                        "path": ""
                                    }, {"name": "version", "path": ""}]
                                },
                                "timeout": "20s"
                            }]
                        }
                    }
                }]
            }, {
                "name": "build-and-push-docker-image",
                "serial": true,
                "serial_groups": ["version"],
                "plan": [
                    {
                        "get": "git-repo",
                        "passed": ["Integration-test"],
                        "trigger": true
                    },
                    {"get": "version"},
                    {
                        "put": "git-repo",
                        "params": {
                            "only_tag": true,
                            "repository": "git-repo",
                            "tag": "version/version",
                            "tag_prefix": subSet.toUpperCase() + "-"
                        }
                    },
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "build-docker-image",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {
                                "password": config.DOCKER_REGISTRY_PASSWORD,
                                "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                                "tag": "latest",
                                "username": "admin"
                            }
                        },
                        "params": config.paramsDocker,
                        "run": {
                            "path": "bash",
                            "args": ["-ec", "./gradlew -PprojVersion=$(cat ../../version/number) dockerPushImage\n"],
                            "dir": "git-repo-prepared/" + subSet
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "version", "path": ""}]
                    },
                    "on_failure": {
                        "do": Alert("pipeline")
                    },
                    "timeout": "5m"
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
                    {"get": "metadata"},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "deploy-to-cluster",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {
                                "password": config.DOCKER_REGISTRY_PASSWORD,
                                "repository": config.DOCKER_REGISTRY_URL + "/build-infra/helm-bash",
                                "tag": "latest",
                                "username": "admin"
                            }
                        },
                        "run": {
                            "path": "bash",
                            "args": ["git-repo-prepared/infra/helm/helm_deploy.sh", "-i version/number", "-r " + localConfig.RELEASE_NAME + "-" + subSet, "-c " + localConfig.RELEASE_NAME + "-" + subSet, "-v values_dev.yaml", "-e dev"],
                            "dir": ""
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "version", "path": ""}]
                    },
                    "on_failure": {
                        "do": Alert("pipeline")
                    },
                    "on_success": {
                        "try": {
                            "do": AddJIRAComment("Success in deploying to kubernetes DEV cluster")
                        }
                    },
                    "timeout": "5m"
                }]
            }, {
                "name": "dev-api-test",
                "plan": [
                    {
                        "get": "git-repo",
                        "passed": ["deploy-to-kube-dev"],
                        "trigger": true
                    },
                    {"get": "metadata"},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "SoapUI-test",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {"repository": "java", "tag": "8u111-jdk"}
                        },
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {
                            "path": "../gradlew",
                            "args": ["soaptest", "-Phost=" + localConfig.RELEASE_NAME + ".dev.platform.mnscorp.net"],
                            "dir": "git-repo-prepared/soapui"
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}]
                    },
                    "on_failure": {
                        "try": {
                            "do": Alert("pipeline").concat(AddJIRAComment("Test API on the Dev Environment Failed"))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": AddJIRAComment("Environment DEV API test successful")
                        }
                    }
                }]
            }, {
                "name": "test-api-test",
                "plan": [
                    {
                        "get": "git-repo",
                        "passed": ["deploy-to-kube-test"],
                        "trigger": true
                    },
                    {"get": "metadata"},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "SoapUI-test",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {"repository": "java", "tag": "8u111-jdk"}
                        },
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {
                            "path": "../gradlew",
                            "args": ["soaptest", "-Phost=" + localConfig.RELEASE_NAME + ".testk8s.mnsdigital.io"],
                            "dir": "git-repo-prepared/soapui"
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}]
                    },
                    "on_failure": {
                        "try": {
                            "do": Alert("pipeline").concat(AddJIRAComment("Test API on the Test Environment Failed "))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": AddJIRAComment("Test environment API test successful")
                        }
                    }
                }]
            }, {
                "name": "deploy-to-kube-stage",
                "plan": [
                    {
                        "get": "git-repo",
                        "passed": ["deploy-to-kube-dev"],
                        "trigger": true
                    },
                    {"get": "version"},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "deploy-to-cluster",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {
                                "password": config.DOCKER_REGISTRY_PASSWORD,
                                "repository": config.DOCKER_REGISTRY_URL + "/build-infra/helm-bash",
                                "tag": "latest",
                                "username": "admin"
                            }
                        },
                        "run": {
                            "path": "bash",
                            "args": ["git-repo-prepared/infra/helm/helm_deploy.sh", "-i version/number", "-r " + localConfig.RELEASE_NAME + "-" + subSet + "-stage", "-c " + localConfig.RELEASE_NAME + "-" + subSet, "-v values_stage.yaml", "-e dev"],
                            "dir": ""
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "version", "path": ""}]
                    },
                    "on_failure": {
                        "try": {
                            "do": Alert("pipeline").concat(AddJIRAComment("Deployment to the Kubernetes Stage Cluster Failed"))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": AddJIRAComment("Success in deploying to kubernetes Test cluster")
                        }
                    },
                    "timeout": "5m"
                }]
            }, {
                "name": "stage-api-test",
                "plan": [
                      {
                        "get": "git-repo",
                        "passed": ["deploy-to-kube-stage"],
                        "trigger": true
                    },
                    {"get": "metadata"},
                    {"get": "docker-java-builder"},
                    {
                        "task": "decrypt-files",
                        "file": "git-repo/infra/concourse/decrypt-files.yml",
                        "params": params,
                        "image": "docker-java-builder"
                    },
                    {
                    "task": "SoapUI-test",
                    "config": {
                        "platform": "linux",
                        "image_resource": {
                            "type": "docker-image",
                            "source": {"repository": "java", "tag": "8u111-jdk"}
                        },
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {
                            "path": "../gradlew",
                            "args": ["soaptest", "-Phost=" + localConfig.RELEASE_NAME + "-stage.dev.platform.mnscorp.net"],
                            "dir": "git-repo-prepared/soapui"
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}]
                    },
                    "on_failure": {
                        "try": {
                            "do": Alert("pipeline").concat(AddJIRAComment("Test API on the Test Environment Failed"))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": AddJIRAComment("Test environment API test successful")
                        }
                    }
                }]
            }]
        },
        AddJIRAComment: AddJIRAComment,
        stackTest: {
            "name": "StackTest-dev",
            "plan": [
                {
                    "get": "git-repo",
                    "passed": ["deploy-to-kube-dev"],
                    "trigger": true
                },
                {"get": "docker-java-builder"},
                {
                    "task": "decrypt-files",
                    "file": "git-repo/infra/concourse/decrypt-files.yml",
                    "params": config.params,
                    "image": "docker-java-builder"
                },
                {
                    "task": "StackTest",
                    "config": {
                        "platform": "linux",
                        "image_resource": {"type": "docker-image", "source": {"repository": "java", "tag": "8u111-jdk"}},
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {"path": "../gradlew", "args": ["stackTest"], "dir": "git-repo-prepared/stackTest"},
                        "inputs": [{"name": "git-repo-prepared", "path": ""}]
                    },
                    "on_failure": {
                        "do": Alert("pipeline")
                    }
                }
            ]
        },
        jmeter: {
            "name": "jmeter-benchmark",
            "plan": [
                {
                    "get": "my-timer",
                    "trigger": true
                },
                {"get": "git-repo"},
                {"get": "docker-java-builder"},
                {
                    "task": "decrypt-files",
                    "file": "git-repo/infra/concourse/decrypt-files.yml",
                    "params": config.params,
                    "image": "docker-java-builder"
                },
                {
                    "task": "jmeter-test",
                    "config": {
                        "platform": "linux",
                        "image_resource": {"type": "docker-image", "source": {"repository": "java", "tag": "8u111-jdk"}},
                        "params": {"GRADLE_USER_HOME": "../git-repo-prepared/.gradle"},
                        "run": {
                            "path": "sh",
                            "args": ["-c", "../gradlew jmRun -Phostn:api-dev.marksandspencer.com --info\nexitStatus:`echo $?`\ncd ../..\ncp -a git-repo-prepared/jmeter/. git-repo-prepared-jmeter-raw/jmeter/\nexit $exitStatus\n"],
                            "dir": "git-repo-prepared/jmeter"
                        },
                        "inputs": [{"name": "git-repo-prepared", "path": ""}],
                        "outputs": [{"name": "git-repo-prepared-jmeter-raw", "path": ""}]
                    },
                    "on_failure": {
                        "do": Alert("perfops")
                    },
                    "ensure": {
                        "try": {
                            "do": [{
                                "task": "upload-test-reports",
                                "config": {
                                    "platform": "linux",
                                    "image_resource": {
                                        "type": "docker-image",
                                        "source": {
                                            "password": config.DOCKER_REGISTRY_PASSWORD,
                                            "repository": config.DOCKER_REGISTRY_URL + config.CONCOURSE_JAVA_DOCKER_IMAGE_NAME,
                                            "tag": "1.0.37",
                                            "username": "admin"
                                        }
                                    },
                                    "params": {
                                        "REPORTS_SERVER_RSA": config.REPORTS_SERVER_RSA,
                                        "SERVICE_NAME": "\"" + localConfig.RELEASE_NAME + "\"-webservice",
                                        "TEST_NAME_OUT": "jt"
                                    },
                                    "run": {
                                        "path": "sh",
                                        "args": ["-c", "cd git-repo-prepared-jmeter-raw/jmeter\n../../git-repo-prepared/gradlew jmReport -Phostn:" + localConfig.RELEASE_NAME + ".devk8s.mnsdigital.io --info\nexitStatus:`echo $?`\ncd ..\nsh ../git-repo-prepared/scripts/upload-jmeter-report-files.sh\nexit $exitStatus\n"],
                                        "dir": ""
                                    },
                                    "inputs": [{
                                        "name": "git-repo-prepared",
                                        "path": ""
                                    }, {"name": "git-repo-prepared-jmeter-raw", "path": ""}]
                                }
                            }]
                        }
                    }
                }
            ]
        },
        commonResourceTypes: commonResourceTypes,
        paramsDocker: paramsDocker,
        params: params,
        config: config
    }
};