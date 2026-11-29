package io.testomat.karate2.extractor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.karatelabs.common.Resource;
import io.karatelabs.core.ScenarioResult;
import io.karatelabs.core.ScenarioRuntime;
import io.karatelabs.core.StepResult;
import io.karatelabs.gherkin.Feature;
import io.karatelabs.gherkin.Scenario;
import io.karatelabs.gherkin.Tag;
import io.testomat.core.model.ExceptionDetails;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class TestDataExtractorTest {

    private final TestDataExtractor extractor = new TestDataExtractor();

    @Test
    void extractExceptionDetailsWhenFailed() {
        ScenarioRuntime sr = mockScenarioRuntime();

        ScenarioResult result = mock(ScenarioResult.class);
        when(result.isFailed()).thenReturn(true);
        when(result.getError()).thenReturn(new RuntimeException("exception"));
        when(sr.getResult()).thenReturn(result);

        ExceptionDetails details = extractor.extractExceptionDetails(sr);

        assertThat(details.getMessage()).isEqualTo("exception");
        assertThat(details.getStack()).contains("RuntimeException");
    }

    @Test
    void extractExceptionDetailsWhenPassed() {
        ScenarioRuntime sr = mockScenarioRuntime();

        ScenarioResult result = mock(ScenarioResult.class);
        when(result.isFailed()).thenReturn(false);
        when(sr.getResult()).thenReturn(result);

        ExceptionDetails details = extractor.extractExceptionDetails(sr);

        assertThat(details)
            .usingRecursiveComparison()
            .isEqualTo(ExceptionDetails.empty());
    }

    @Test
    void extractExceptionDetailsWhenResultIsMissing() {
        ScenarioRuntime sr = mockScenarioRuntime();

        ExceptionDetails details = extractor.extractExceptionDetails(sr);

        assertThat(details)
            .usingRecursiveComparison()
            .isEqualTo(ExceptionDetails.empty());
    }

    @Test
    void extractTestIdNotFound() {
        ScenarioRuntime sr = mockScenarioRuntimeWithTags("@smoke", "@regression");

        assertThat(extractor.extractTestId(sr)).isNull();
    }

    @Test
    void extractTestIdFromTag() {
        ScenarioRuntime sr = mockScenarioRuntimeWithTags("@Tpost0001");

        assertThat(extractor.extractTestId(sr)).isEqualTo("@Tpost0001");
    }

    @Test
    void extractTestIdFromPrefixedTag() {
        ScenarioRuntime sr = mockScenarioRuntimeWithTags("@TestId:Tpost0001");

        assertThat(extractor.extractTestId(sr)).isEqualTo("@Tpost0001");
    }

    @Test
    void extractTestIdFromPrefixedTagWithInvalidId() {
        ScenarioRuntime sr = mockScenarioRuntimeWithTags("@TestId:invalid");

        assertThat(extractor.extractTestId(sr)).isNull();
    }

    @Test
    void extractTestIdFromExampleData() {
        ScenarioRuntime sr = mockScenarioRuntime();
        when(sr.getScenario().getExampleData())
            .thenReturn(java.util.Map.of("TestId", "Tpost0041"));

        assertThat(extractor.extractTestId(sr)).isEqualTo("@Tpost0041");
    }

    @Test
    void extractTestIdFromExampleDataIgnoresInvalidValue() {
        ScenarioRuntime sr = mockScenarioRuntime();
        when(sr.getScenario().getExampleData())
            .thenReturn(java.util.Map.of("TestId", "invalid"));

        assertThat(extractor.extractTestId(sr)).isNull();
    }

    @Test
    void extractTitleFromTag() {
        ScenarioRuntime sr = mockScenarioRuntimeWithTags("@title:Karate_Test");

        String title = extractor.extractTitle(sr);

        assertThat(title).isEqualTo("Karate Test");
    }

    @Test
    void extractTitleFallbackToScenarioName() {
        ScenarioRuntime sr = mockScenarioRuntimeWithTags();

        when(sr.getScenario().getName()).thenReturn("Scenario Name");

        String title = extractor.extractTitle(sr);

        assertThat(title).isEqualTo("Scenario Name");
    }

    @Test
    void extractFileNameSuccess() {
        ScenarioRuntime sr = mockScenarioRuntime();

        String file = extractor.extractFileName(sr);

        assertThat(file).isEqualTo("features/KarateTest.feature");
    }

    @Test
    void extractFileNameFailureReturnsNull() {
        ScenarioRuntime sr = mock(ScenarioRuntime.class);

        assertThat(extractor.extractFileName(sr)).isNull();
    }

    @Test
    void getNormalizedStatusPassed() {
        ScenarioRuntime sr = mockScenarioRuntime();

        ScenarioResult result = mock(ScenarioResult.class);
        when(result.isFailed()).thenReturn(false);
        when(result.getStepResults()).thenReturn(List.of(mock(StepResult.class)));
        when(sr.getResult()).thenReturn(result);

        assertThat(extractor.getNormalizedStatus(sr)).isEqualTo("passed");
    }

    @Test
    void getNormalizedStatusSkipped() {
        ScenarioRuntime sr = mockScenarioRuntime();

        ScenarioResult result = mock(ScenarioResult.class);
        when(result.isFailed()).thenReturn(false);
        when(result.getStepResults()).thenReturn(List.of());
        when(sr.getResult()).thenReturn(result);

        assertThat(extractor.getNormalizedStatus(sr)).isEqualTo("skipped");
    }

    @Test
    void getNormalizedStatusFailed() {
        ScenarioRuntime sr = mockScenarioRuntime();

        ScenarioResult result = mock(ScenarioResult.class);
        when(result.isFailed()).thenReturn(true);
        when(sr.getResult()).thenReturn(result);

        assertThat(extractor.getNormalizedStatus(sr)).isEqualTo("failed");
    }

    @Test
    void getNormalizedStatusFailedWhenResultIsMissing() {
        ScenarioRuntime sr = mockScenarioRuntime();

        assertThat(extractor.getNormalizedStatus(sr)).isEqualTo("failed");
    }

    @Test
    void getRidGeneratesStableUuid() {
        ScenarioRuntime sr = mockScenarioRuntime();

        when(sr.getScenario().getLine()).thenReturn(4);
        when(sr.getScenario().getExampleIndex()).thenReturn(-1);

        String rid1 = extractor.getRid(sr);
        String rid2 = extractor.getRid(sr);

        assertThat(rid1)
            .isNotNull()
            .isEqualTo(rid2);
    }

    @Test
    void getRidSameWithoutExampleIndex() {
        ScenarioRuntime sr1 = mockScenarioRuntime();
        ScenarioRuntime sr2 = mockScenarioRuntime();

        when(sr1.getScenario().getLine()).thenReturn(5);
        when(sr2.getScenario().getLine()).thenReturn(5);

        when(sr1.getScenario().getExampleIndex()).thenReturn(-1);
        when(sr2.getScenario().getExampleIndex()).thenReturn(-1);

        String rid1 = extractor.getRid(sr1);
        String rid2 = extractor.getRid(sr2);

        assertThat(rid1).isEqualTo(rid2);
    }

    @Test
    void getRidDifferentLinesProduceDifferentRid() {
        ScenarioRuntime sr1 = mockScenarioRuntime();
        ScenarioRuntime sr2 = mockScenarioRuntime();

        when(sr1.getScenario().getLine()).thenReturn(1);
        when(sr2.getScenario().getLine()).thenReturn(2);

        when(sr1.getScenario().getExampleIndex()).thenReturn(-1);
        when(sr2.getScenario().getExampleIndex()).thenReturn(-1);

        String rid1 = extractor.getRid(sr1);
        String rid2 = extractor.getRid(sr2);

        assertThat(rid1).isNotEqualTo(rid2);
    }

    @Test
    void getRidIncludesExampleIndex() {
        ScenarioRuntime sr1 = mockScenarioRuntime();
        ScenarioRuntime sr2 = mockScenarioRuntime();

        when(sr1.getScenario().getLine()).thenReturn(10);
        when(sr2.getScenario().getLine()).thenReturn(10);

        when(sr1.getScenario().getExampleIndex()).thenReturn(0);
        when(sr2.getScenario().getExampleIndex()).thenReturn(1);

        String rid1 = extractor.getRid(sr1);
        String rid2 = extractor.getRid(sr2);

        assertThat(rid1).isNotEqualTo(rid2);
    }

    @Test
    void getRidDifferentFeatureFilesProduceDifferentRid() {
        ScenarioRuntime sr1 = mockScenarioRuntime();
        ScenarioRuntime sr2 = mockScenarioRuntime();

        when(sr1.getScenario().getLine()).thenReturn(1);
        when(sr2.getScenario().getLine()).thenReturn(1);

        when(sr1.getScenario().getExampleIndex()).thenReturn(-1);
        when(sr2.getScenario().getExampleIndex()).thenReturn(-1);

        when(sr2.getScenario()
            .getFeature()
            .getResource()
            .getRelativePath())
            .thenReturn("features/Other.feature");

        String rid1 = extractor.getRid(sr1);
        String rid2 = extractor.getRid(sr2);

        assertThat(rid1).isNotEqualTo(rid2);
    }

    @Test
    void getRidMatchesExpectedUuid() {
        ScenarioRuntime sr = mockScenarioRuntime();

        when(sr.getScenario().getLine()).thenReturn(4);
        when(sr.getScenario().getExampleIndex()).thenReturn(-1);

        String expected =
            UUID.nameUUIDFromBytes(
                "features/KarateTest.feature:4"
                    .getBytes(StandardCharsets.UTF_8)
            ).toString();

        String rid = extractor.getRid(sr);

        assertThat(rid).isEqualTo(expected);
    }

    private ScenarioRuntime mockScenarioRuntime() {
        ScenarioRuntime sr = mock(ScenarioRuntime.class);

        Scenario scenario = mock(Scenario.class);
        Feature feature = mock(Feature.class);
        Resource resource = mock(Resource.class);

        when(resource.getRelativePath())
            .thenReturn("features/KarateTest.feature");
        when(feature.getResource()).thenReturn(resource);
        when(scenario.getFeature()).thenReturn(feature);
        when(sr.getScenario()).thenReturn(scenario);

        return sr;
    }

    private ScenarioRuntime mockScenarioRuntimeWithTags(String... tags) {
        ScenarioRuntime sr = mockScenarioRuntime();

        List<Tag> tagList = Arrays.stream(tags)
            .map(t -> new Tag(1, t))
            .collect(Collectors.toList());

        when(sr.getScenario().getTagsEffective()).thenReturn(tagList);

        return sr;
    }
}
