/**
 * Created by c2444781 on 19/06/2017.
 */
let config = require('./config');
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
    let components = require('./component')(localConfig)
    return {
        testAPITestJob: {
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
                            "do": components.Alert("pipeline").concat(components.AddJIRAComment("Test API on the Test Environment Failed "))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": components.AddJIRAComment("Test environment API test successful")
                        }
                    }
                }]
        },
        stageAPITestJob: {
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
                            "do": components.Alert("pipeline").concat(components.AddJIRAComment("Test API on the Test Environment Failed"))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": components.AddJIRAComment("Test environment API test successful")
                        }
                    }
                }]
        },
        testPrMergeJob: {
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
        },
        devAPITestJob: {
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
                            "do": components.Alert("pipeline").concat(components.AddJIRAComment("Test API on the Dev Environment Failed"))
                        }
                    },
                    "on_success": {
                        "try": {
                            "do": components.AddJIRAComment("Environment DEV API test successful")
                        }
                    }
                }]
        },
        stackTestJob: {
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
                    "params": params,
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
                        "do": components.Alert("pipeline")
                    }
                }
            ]
        },
        jmeterJob: {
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
                    "params": params,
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
                        "do": components.Alert("perfops")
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
        testPrsJob: function(subSet) {
            return {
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
                            }].concat(components.Alert("dev"))
                        },
                        "on_success": {
                            "do": [{
                                "put": "pull-request",
                                "params": {"path": "git-repo", "status": "success"}
                            }]
                        }
                    }]
            };
        },
        unitAcceptTestJob: function(subSet) {
            return {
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
                            "do": components.Alert("pipeline")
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
            };
        },
        intergrationTestJob: function(subSet) {
            return {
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
                            "do": components.Alert("pipeline")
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
            };
        },
        buildDockerJob: function(subSet) {
            return {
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
                            "params": paramsDocker,
                            "run": {
                                "path": "bash",
                                "args": ["-ec", "./gradlew -PprojVersion=$(cat ../../version/number) dockerPushImage\n"],
                                "dir": "git-repo-prepared/" + subSet
                            },
                            "inputs": [{"name": "git-repo-prepared", "path": ""}, {"name": "version", "path": ""}]
                        },
                        "on_failure": {
                            "do": components.Alert("pipeline")
                        },
                        "timeout": "5m"
                    }]
            };
        },
        //TODO: CHECK IF DUPLICATES HERE
        deployKubeDevJob: function(subSet) {
            return {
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
                            "do": components.Alert("pipeline")
                        },
                        "on_success": {
                            "try": {
                                "do": components.AddJIRAComment("Success in deploying to kubernetes DEV cluster")
                            }
                        },
                        "timeout": "5m"
                    }]
            };
        },
        deployStageJob: function(subSet) {
            return {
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
                                "do": components.Alert("pipeline").concat(components.AddJIRAComment("Deployment to the Kubernetes Stage Cluster Failed"))
                            }
                        },
                        "on_success": {
                            "try": {
                                "do": components.AddJIRAComment("Success in deploying to kubernetes Test cluster")
                            }
                        },
                        "timeout": "5m"
                    }]
            };
        },
    };

}