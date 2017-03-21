
|  Job |  Status |
|---|---|
| Unit and Acceptance Test  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/location-service/jobs/unit-and-acceptance-test/badge)](https://ci.dachs.dog/?groups=mainframe-services)|
| Integration Test  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/location-service/jobs/Integration-test/badge)](https://ci.dachs.dog/?groups=mainframe-services)  |
| Docker Push  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/location-service/jobs/build-and-push-docker-image/badge)](https://ci.dachs.dog/?groups=mainframe-services)  |
| Kubernetes Deploy  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/location-service/jobs/deploy-to-kube-test/badge)](https://ci.dachs.dog/?groups=mainframe-services)  |


###### Pull Request Status
[![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/location-service/jobs/test-prs/badge)](https://ci.dachs.dog/?groups=mainframe-services)

###### Merge Status
[![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/location-service/jobs/test-pr-merge/badge)](https://ci.dachs.dog/?groups=mainframe-services)


# location-service
Service to hold the locations.

## Setup
This service uses Java, Gradle, and MongoDB.
<br>
There is also project specific checkstyle/code style config that can be found in the config folder.  For help on how to apply this in your IDE use [this](https://confluence.devops.mnscorp.net/display/EE/Checkstyle+with+IDEA) page. 

## Build & Deploy
Run the build.sh script from a terminal. This will create a jar file in the build folder. Then use the run.sh script to run the jar using Java. 

## Run
To run via the command line navigate to the root folder and type `gradlew bootRun`. This script will use gradle if it is already on your machine, otherwise it will download it. The gradle task bootRun will compile, run unit tests, and start the server. You can then navigate to [http://localhost:8080/location/services](http://localhost:8080/location/services).
There is now a Dockerfile that will create a Docker image, you can then run using docker.

### Tests
To run the Unit Tests type `gradlew test`. These are standalone tests. The controller tests check output against the expected schema.
<br>
To run the Acceptance Tests type `gradlew acceptanceTest`. These tests start up a server, and use mocked classes.
<br>
To run the Integration Tests type `gradlew integrationTest`. These tests are for the whole system. The setup adds data to the database, then tests through the API that everything is as expected.

### To Specify VM parameters in gradle 

```
gradle integrationTest -Dspring.profiles.active=prod --debug

gradlew test integrationTest acceptanceTest -PprojVersion=1.0.0 -Dspring.profiles.active=prod dockerPushImage

```

### Endpoints
- This service uses Swagger. Once the app is running navigate to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- For git information on the current build visit [http://localhost:8080/info](http://localhost:8080/info)
- Concourse pipeline found [here](https://ci.dachs.dog/teams/mainframe-services/pipelines/location-service).
<hr>

#### Further Information
For more information visit the [Confluence](https://confluence.devops.mnscorp.net/display/SER/Enterprise+Services+Development) page.
Any questions, email the team at *grp-mainframeservicesteam@mnscorp.onmicrosoft.com*

## PR check
