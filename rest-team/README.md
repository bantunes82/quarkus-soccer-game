# rest-team project

This project uses Quarkus, the Supersonic Subatomic Java Framework.

This API allows CRUD operations on a soccer team.

## Prerequisites

- JDK 25 and Maven 3.9 (the repository pins them in `.sdkmanrc`; run `sdk env` from the repository root).
- Docker and docker-compose. The same compose file works on Linux and macOS (Docker Desktop or Colima, Intel or Apple Silicon).
- Mandrel/GraalVM 25 (the version of the default builder image) only if you want to build the native executable without a container (Approach 3).

The commands below assume you are in the `rest-team` directory, unless a `-pl rest-team` is shown.

## Running the application

| Approach | Application runs as | Dependencies (Postgres, Keycloak) | Needs |
|---|---|---|---|
| 1 | Quarkus dev mode on the host | `docker-compose` (manual) | JDK 25, Docker |
| 2 | JVM jar on the host | `docker-compose` (manual) | JDK 25, Docker |
| 3 | Native executable on the host | `docker-compose` (manual) | Mandrel/GraalVM 25 (or Docker), Docker |
| 4 | JVM container (`Dockerfile.jvm`) | `docker-compose` profile | JDK 25, Docker |
| 4.1 | Fast-jar container (`Dockerfile.fast-jar`) | `docker-compose` profile | JDK 25, Docker |
| 5 | Native container (`Dockerfile.native`) | `docker-compose` profile | Docker (build runs in a container) |
| 6 | Integration tests (Testcontainers) | started by the tests | JDK 25, Docker |

### Starting the dependencies (Approaches 1, 2 and 3)

When the application runs on the host, start the containers it depends on:

```shell script
docker-compose -f ../infrastructure/docker-compose.yaml up
```

This command will start the containers below:
-  Postgres
-  Keycloak (only published for amd64, so on Apple Silicon it runs emulated and takes a bit longer to become healthy)
-  Prometheus (scrapes the application through `host.docker.internal:8081`)
-  Grafana

### Approach 1 - Dev mode

Start the dependencies as described above and run:

```shell script
mvn clean compile quarkus:dev -Djacoco.skip=true
```

`-Djacoco.skip=true` is needed because dev mode runs `process-classes`, which would otherwise apply the JaCoCo
offline instrumentation to the classes. Dev mode enables live coding. Be aware that the `dev` profile has `quarkus.flyway.clean-at-start=true`, so
every start destroys and reseeds the configured database.

### Approach 2 - JVM jar

Start the dependencies as described above and run:

```shell script
mvn package
java -jar target/quarkus-app/quarkus-run.jar
```

The default package type is `fast-jar`: the `target/quarkus-app` directory holds the
application and its dependencies. If you want the legacy layout (`target/rest-team-1.0-runner.jar` plus the
`target/lib` directory), or an _uber-jar_, set the Quarkus package type:

```shell script
mvn package -Dquarkus.package.jar.type=legacy-jar
java -jar target/rest-team-1.0-runner.jar

mvn package -Dquarkus.package.jar.type=uber-jar
java -jar target/rest-team-1.0-runner.jar
```

### Approach 3 - Native executable

Start the dependencies as described above. You can create a native executable using (requires Mandrel/GraalVM 25):

```shell script
mvn package -Pnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container:

```shell script
mvn package -Pnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with `./target/rest-team-1.0-runner`.

The container build always produces a Linux executable for the architecture of the Docker host (aarch64 on
Apple Silicon, x86-64 otherwise), so on macOS it must be executed inside a container, for example:

```shell script
docker create --name rest-team-native --network host registry.access.redhat.com/ubi10/ubi-minimal /tmp/app
docker cp target/rest-team-1.0-runner rest-team-native:/tmp/app
docker start -a rest-team-native
```

### Running the application as a container with Docker Compose (Approaches 4, 4.1 and 5)

With these approaches the application itself runs inside the compose network, so there is nothing to start
by hand. The compose file has one profile per Dockerfile in `src/main/docker`. Build the artifact first, then
start the profile (`--build` builds the image from the matching Dockerfile).

All the profiles publish the application on port `8081`, so **run only one profile at a time**. Stop it with
`down` (use the same `--profile`) before starting another one.

Inside the containers the application is configured through environment variables set in the compose file
(datasource URL pointing to `database`, OIDC server pointing to `keycloak`, and the token issuer set to
`http://localhost:8080/auth/realms/team-realm`, which is the issuer of tokens requested from the host). Tokens
must therefore be requested from `http://localhost:8080`, as described in the Swagger section below.

#### Approach 4 - JVM container

`Dockerfile.jvm` expects the legacy jar layout, so ask for it explicitly (the default is the fast-jar):

```shell script
mvn package -Dquarkus.package.jar.type=legacy-jar
docker-compose -f ../infrastructure/docker-compose.yaml --profile rest-team-jvm up --build
```

This command will start the containers below:
-  rest-team (built from `Dockerfile.jvm`)
-  Postgres
-  Keycloak
-  Prometheus
-  Grafana

#### Approach 4.1 - Fast-jar container

The default package type is the fast-jar:

```shell script
mvn package
docker-compose -f ../infrastructure/docker-compose.yaml --profile rest-team-fast-jar up --build
```

It starts the same containers as Approach 4, with the application built from `Dockerfile.fast-jar`.

#### Approach 5 - Native container

```shell script
mvn package -Pnative -Dquarkus.native.container-build=true
docker-compose -f ../infrastructure/docker-compose.yaml --profile rest-team-native up --build
```

It starts the same containers as Approach 4, with the application built from `Dockerfile.native`. The native
build needs a lot of memory for the Docker daemon (at least 6 GB is recommended) and takes several minutes.
The executable is built for the architecture of the Docker host, so the image is not pinned to a platform and
runs natively on Apple Silicon as well.

To stop any of the profiles above and remove its containers:

```shell script
docker-compose -f ../infrastructure/docker-compose.yaml --profile <profile> down
```

### Approach 6 - Testcontainers

With this approach you need only Docker. The integration tests start their own Postgres and Keycloak
containers (see the Testing section).

```shell script
mvn -pl rest-team clean verify
```

If you want to learn more about building native executables, please
consult https://quarkus.io/guides/maven-tooling.html.

---

## Overall Comments

**Final Solution**

Once executing the final solution and accessing the swagger
[page](http://localhost:8081/rest-team/q/swagger-ui/), you can see the
concern in respecting Restful endpoints (as well as the Http Status
codes).

**Swagger - How to call the endpoints via swagger-ui**
- For the Soccer team application endpoints
    - You have to set the Authorization header for the applications endpoints that have the **LOCKER** signal, to set the Authorization header you have put the access token value inside the **"Authorize"** field in the right side of the page.

      To retrieve the access token for user **teamuser** that belong to the **"team"** role from Keycloak server, you have to run the command below:
        ```shell script
          curl -X POST http://localhost:8080/auth/realms/team-realm/protocol/openid-connect/token  --user team-client:6fe5572d-d0f7-4121-8fc4-d2768bf82836 -H 'content-type: application/x-www-form-urlencoded' -d 'username=teamuser&password=teamuser&grant_type=password'
        ```
      To retrieve the access token for user **test** that does not belong to the **"team"** role from Keycloak server, you have to run the command below:
        ```shell script
          curl -X POST http://localhost:8080/auth/realms/team-realm/protocol/openid-connect/token  --user team-client:6fe5572d-d0f7-4121-8fc4-d2768bf82836 -H 'content-type: application/x-www-form-urlencoded' -d 'username=test&password=test&grant_type=password'
        ```

 ![Swagger](https://i.ibb.co/PtVrRNB/swagger.png "Swagger Endpoints")

**Health UI**

This is the url to see the health of the components that this application depends on [healthUI](http://localhost:8081/rest-team/q/health-ui/).

The Health UI page should looks like this:

![Health UI](https://i.ibb.co/8Xywcnq/healthUI.png "health UI")

**Prometheus**

This is the url to access the metrics from [prometheus](http://localhost:9090/graph). The application exposes
Micrometer metrics in the Prometheus format at `http://localhost:8081/rest-team/q/metrics`.

**Grafana**

This is the url to access the [Grafana DashBoard](http://localhost:3000) from Soccer Team application.

The Grafana DashBoard should looks like this:

![Application Metrics](https://i.ibb.co/LhFr5Wx/application-metrics.png
"Application Metrics")

![Vendor Metrics](https://i.ibb.co/TY9BNdL/vendor-metrics.png
"Vendor Metrics")

![Base Metrics](https://i.ibb.co/TgRKHkC/base-metrics.png
"Base Metrics")

**Keycloak**

This is the url to access the [Keycloak console](http://localhost:8080/auth/) configuration.
The username and password is "admin"

---

## Testing

The test strategy adopted was based on the test pyramid where in the base
we have more Unit and towards the top, we have the integrations and
UI/functional.

A caveat to be mentioned specially when it comes to the Integration
Tests: as they were pretty complex and to speed up the integration tests execution,
the test containers are created before the execution of the test methods in the Integration Test Class and they are
destroyed after the execution of them and the test methods are executed in specified order.

Run the unit tests only (no Docker needed):

```shell script
mvn -pl rest-team clean test
```

Run the unit and the integration tests (needs a running Docker daemon for the Postgres and Keycloak Testcontainers):

```shell script
mvn -pl rest-team clean verify
```

The coverage is pretty good and you can take a look at the Jacoco plugin
reports available in the IDE/command line.

![Jacoco](https://i.ibb.co/tKLpft3/jacoco.png
"Jacoco Execution")

---

## Static Analyzing (SonarQube)

Running Sonar as Docker container (the image is multi-arch, so it also runs natively on Apple Silicon)
```shell script
docker-compose -f ../infrastructure/sonarqube-docker-compose.yaml up
```
This is the url to access the [SonarQube](http://localhost:9000/projects?sort=-analysis_date).

In the first access, log in with `admin`/`admin` and change the password
to `sonar` (the credentials configured in the `pom.xml`), or pass your own
with `-Dsonar.login=<user> -Dsonar.password=<password>`.

In case you have a Sonar instance running locally (or a Docker
Container), you can execute the command `mvn clean install
sonar:sonar` from the `rest-team` directory in order to observe the potential Bugs, Code smells,
Technical Debt, etc. The results will be similar to this one:

![SonarQube](https://i.ibb.co/mzz8SrJ/sonar.png
"Sonar Execution")
