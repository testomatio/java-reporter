package io.testomat.karate2.extractor;

import static io.testomat.core.constants.CommonConstants.FAILED;
import static io.testomat.core.constants.CommonConstants.PASSED;
import static io.testomat.core.constants.CommonConstants.SKIPPED;

import io.karatelabs.core.ScenarioResult;
import io.karatelabs.core.ScenarioRuntime;
import io.karatelabs.core.StepResult;
import io.karatelabs.gherkin.Tag;
import io.testomat.core.facade.Testomatio;
import io.testomat.core.model.ExceptionDetails;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Extracts test metadata and execution details from finished Karate test cases.
 * <p>
 * Handles test identification, status normalization, and parameter extraction.
 */
public class TestDataExtractor {

    private static final Logger log = LoggerFactory.getLogger(TestDataExtractor.class);
    private static final String TEST_ID_REGEX = "T[a-z0-9]{8}";
    private static final String TEST_ID_PREFIX = "testid:";
    private static final String TITLE_PREFIX = "title:";
    private static final String ATTACHMENTS_PREFIX = "attachments:";

    /**
     * Extracts exception details from a Karate test case execution result.
     *
     * @param sr the {@link ScenarioRuntime} representing the finished Karate test case
     * @return exception details if an error exists; otherwise, empty exception details
     */
    public ExceptionDetails extractExceptionDetails(ScenarioRuntime sr) {
        ScenarioResult result = sr.getResult();
        if (result != null && result.isFailed()) {
            return createExceptionDetails(result.getError());
        }
        return ExceptionDetails.empty();
    }

    /**
     * Extracts a test identifier from scenario tags.
     * <p>
     * Searches for the first tag that starts with the configured {@code TEST_ID_REGEX}
     *
     * @param sr the {@link ScenarioRuntime} of the executed Karate scenario
     * @return the extracted test identifier, or {@code null} if none is found
     */
    public String extractTestId(ScenarioRuntime sr) {
        String fromTags = getTags(sr).stream()
                .map(Tag::getText)
                .filter(Objects::nonNull)
                .map(this::resolveTestId)
                .filter(Objects::nonNull)
                .map(id -> "@" + id)
                .findFirst()
                .orElse(null);

        return fromTags != null ? fromTags : extractTestIdFromExample(sr);
    }

    private String extractTestIdFromExample(ScenarioRuntime sr) {
        Map<String, Object> exampleData = sr.getScenario().getExampleData();
        if (exampleData == null || exampleData.isEmpty()) {
            return null;
        }
        return exampleData.entrySet().stream()
            .filter(entry -> entry.getKey() != null)
            .filter(entry -> "TestId".equalsIgnoreCase(entry.getKey()))
            .map(Map.Entry::getValue)
            .filter(Objects::nonNull)
            .map(Object::toString)
            .map(String::trim)
            .filter(id -> id.matches(TEST_ID_REGEX))
            .map(id -> "@" + id)
            .findFirst()
            .orElse(null);
    }

    private String resolveTestId(String tagText) {
        if (tagText.matches(TEST_ID_REGEX)) {
            return tagText;
        }
        if (tagText.regionMatches(true, 0, TEST_ID_PREFIX, 0, TEST_ID_PREFIX.length())) {
            String candidate = tagText.substring(TEST_ID_PREFIX.length());
            return candidate.matches(TEST_ID_REGEX) ? candidate : null;
        }
        return null;
    }

    /**
     * Extracts the test title from Karate tags or the scenario name.
     * <p>
     * Looks for {@code @title:} tags first and falls back to the scenario name
     * if no title tag is found.
     *
     * @param sr the {@link ScenarioRuntime} representing the finished Karate test case
     * @return the extracted test title or the scenario name if no title tag is present
     */
    public String extractTitle(ScenarioRuntime sr) {
        return getTags(sr).stream()
            .map(Tag::getText)
            .filter(Objects::nonNull)
            .filter(tag -> tag.regionMatches(true, 0,
                TITLE_PREFIX, 0, TITLE_PREFIX.length()))
            .map(tag -> tag.substring(TITLE_PREFIX.length()))
            .map(t -> t.replace('_', ' '))
            .findFirst()
            .orElseGet(() -> getTestName(sr));
    }

    /**
     * Extracts the feature file name from the test case resource path.
     * Handles both Unix and Windows path formats.
     *
     * @param sr the {@link ScenarioRuntime} representing the finished Karate test case
     * @return the feature file name, or {@code null} if extraction fails
     */
    public String extractFileName(ScenarioRuntime sr) {
        try {
            return sr.getScenario().getFeature().getResource().getRelativePath();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extracts attachment references from Karate test case tags
     * and registers them as test artifacts.
     * <p>
     * Attachment tags are expected to start with the configured attachments prefix
     * (for example, {@code @attachments:}). The tag value may contain one or more
     * comma-separated attachment identifiers.
     * <p>
     * Empty or blank attachment values are ignored. If at least one attachment is
     * extracted, the attachments are registered via {@link Testomatio#artifact(String...)}.
     *
     * @param sr the {@link ScenarioRuntime} representing the finished Karate test case
     */
    public void extractAttachments(ScenarioRuntime sr) {
        String[] attachments = getTags(sr).stream()
            .map(Tag::getText)
            .filter(Objects::nonNull)
            .filter(tag -> tag.regionMatches(true, 0,
                ATTACHMENTS_PREFIX, 0, ATTACHMENTS_PREFIX.length()))
            .map(tag -> tag.substring(ATTACHMENTS_PREFIX.length()).trim())
            .filter(s -> !s.isEmpty())
            .flatMap(s -> Arrays.stream(s.split(",")))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toArray(String[]::new);

        if (attachments.length > 0) {
            Testomatio.artifact(attachments);
        }
    }

    /**
     * Normalizes a Karate test case execution status to a standard format.
     *
     * @param sr the {@link ScenarioRuntime} representing the finished Karate test case
     * @return the normalized status: {@code PASSED}, {@code FAILED}, or {@code SKIPPED}
     */
    public String getNormalizedStatus(ScenarioRuntime sr) {
        return normalizeStatus(sr.getResult());
    }

    /**
     * Generates a report identifier (rId) for a Karate scenario.
     * The identifier is based on the feature path, scenario line, and example index
     * (if the scenario is a Scenario Outline).
     *
     * @param sr scenario runtime
     * @return stable UUID identifying this scenario execution
     */
    public String getRid(ScenarioRuntime sr) {
        StringBuilder raw = new StringBuilder()
                .append(sr.getScenario().getFeature().getResource().getRelativePath())
                .append(":")
                .append(sr.getScenario().getLine());

        int exampleIndex = sr.getScenario().getExampleIndex();
        if (exampleIndex >= 0) {
            raw.append(":").append(exampleIndex);
        }

        return UUID.nameUUIDFromBytes(raw.toString().getBytes(StandardCharsets.UTF_8)).toString();
    }

    private List<Tag> getTags(ScenarioRuntime sr) {
        List<Tag> tags = sr.getScenario().getTagsEffective();
        return tags != null ? tags : Collections.emptyList();
    }

    private ExceptionDetails createExceptionDetails(Throwable throwable) {
        String message = throwable.getMessage();
        String stack = getStackTrace(throwable);
        log.debug("Including error details for failed test");
        return new ExceptionDetails(message, stack);
    }

    private String getStackTrace(Throwable t) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        t.printStackTrace(pw);
        return sw.toString();
    }

    private String getTestName(ScenarioRuntime sr) {
        return sr.getScenario().getName();
    }

    private String normalizeStatus(ScenarioResult sr) {
        if (sr == null || sr.isFailed()) {
            return FAILED;
        }
        List<StepResult> stepResults = sr.getStepResults();
        return (stepResults == null || stepResults.isEmpty()) ? SKIPPED : PASSED;
    }
}
