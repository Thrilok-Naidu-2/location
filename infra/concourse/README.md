### setting the concourse context

```bash
fly --target tutorial login --concourse-url http://192.168.100.4:8080
fly --target tutorial sync
```



### Publishing the concourse pipeline

```bash
### from vars on command line for your laptop ; This will take your private key - so dont use this - only for test purposeß
fly set-pipeline --target dachs --config pipeline.yml --pipeline registry-service --var "GIT_PRIVATE_KEY=$(cat ~/.ssh/id_rsa)" --var "location" --non-interactive


## using credentials.yml
fly set-pipeline --target dachs \
--config pipeline.yml \
--pipeline registry-service \
--load-vars-from credentials.yml \
--load-vars-from params.yml \
--non-interactive

## destroy pipeline
fly destroy-pipeline -t dachs --pipeline registry-service

## unpause pipeline
fly unpause-pipeline -t dachs --pipeline registry-service


## 
fly -t dachs expose-pipeline --pipeline registry-service

```


### watching logs on the command line

```bash
fly -t tutuorial watch --job registry-service/check --build 1
```


### Logging into dachs

```bash

fly -t dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog

fly --target dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog/auth/github?team_name=mainframe-services&fly_local_port=54828

```

### watch jobs in command line

```bash
fly -t ${fly_target} watch -j main/job-publish
```