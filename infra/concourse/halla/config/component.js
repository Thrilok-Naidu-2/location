/**
 * Created by c2444781 on 19/06/2017.
 */
let config = require('./config');
module.exports = (localConfig) => {
    let Alert = function (type) {
    const message = "Job $BUILD_JOB_NAME Failed on pipeline $BUILD_PIPELINE_NAME."
        return [{
            "put": "slack-" + type + "-alert",
            "params": {
                "icon_emoji": ":loading:",
                "silent": true,
                "text": message +" <$ATC_EXTERNAL_URL/teams/mainframe-services/pipelines/$BUILD_PIPELINE_NAME/jobs/$BUILD_JOB_NAME/builds/$BUILD_NAME|Click here> for details!",
                "username": "mf"
            }
        }, {
            "put": "teams-"+ type +"-alert",
            "params": {
                "text": message+" [Click here]($ATC_EXTERNAL_URL/teams/mainframe-services/pipelines/$BUILD_PIPELINE_NAME/jobs/$BUILD_JOB_NAME/builds/$BUILD_NAME) for details!",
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
        AddJIRAComment: AddJIRAComment
    }

}