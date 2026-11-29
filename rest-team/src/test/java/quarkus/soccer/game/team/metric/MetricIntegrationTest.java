package quarkus.soccer.game.team.metric;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static jakarta.ws.rs.core.Response.Status.OK;
import static org.hamcrest.CoreMatchers.containsString;

@QuarkusTest
@Tag("integration")
class MetricIntegrationTest {

    @Test
    void shouldPingMetrics() {
        // Micrometer registers the @Counted/@Timed meters on the first invocation of each method
        given().get("/v1/teams/name/Corinthians").then().statusCode(OK.getStatusCode());
        given().get("/v1/teams/country/BR").then().statusCode(OK.getStatusCode());

        given()
                .when()
                .get("/q/metrics")
                .then()
                .statusCode(OK.getStatusCode())
                .body(containsString("countFindTeamByName_total"))
                .body(containsString("timeFindTeamByName_seconds_count"))
                .body(containsString("countFindTeamByCountryCode_total"))
                .body(containsString("timeFindTeamByCountryCode_seconds_count"))
                .body(containsString("jvm_memory_used_bytes"));
    }
}
