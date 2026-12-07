package com.pgconnect.api.common;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Scrubber utility to remove phone numbers, emails, names, and ids from text
 * before sending to any external LLM or embedding API.
 */
public class Scrubber {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(\\+?\\d[\\d\\s\\-().]{7,}\\d)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ID_PATTERN = Pattern.compile(
            "\\b[A-Z0-9]{6,}\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern NAME_PATTERN = Pattern.compile(
            "\\b([A-Z][a-z]+ [A-Z][a-z]+)\\b");

    public static class ScrubResult {
        public String cleanedText;
        public List<RemovedItem> removed = new ArrayList<>();

        public ScrubResult(String cleanedText) {
            this.cleanedText = cleanedText;
        }
    }

    public static class RemovedItem {
        public String type;
        public String value;

        public RemovedItem(String type, String value) {
            this.type = type;
            this.value = value;
        }
    }

    public static ScrubResult scrub(String text) {
        if (text == null || text.isBlank()) {
            return new ScrubResult("");
        }
        String result = text;
        ScrubResult scrubResult = new ScrubResult(result);

        // Remove emails
        Matcher emailMatcher = EMAIL_PATTERN.matcher(result);
        while (emailMatcher.find()) {
            scrubResult.removed.add(new RemovedItem("email", emailMatcher.group()));
            result = result.replace(emailMatcher.group(), "[EMAIL]");
        }

        // Remove phone numbers
        Matcher phoneMatcher = PHONE_PATTERN.matcher(result);
        while (phoneMatcher.find()) {
            String match = phoneMatcher.group().trim();
            if (match.replaceAll("\\D", "").length() >= 8) {
                scrubResult.removed.add(new RemovedItem("phone", match));
                result = result.replace(match, "[PHONE]");
            }
        }

        // Remove IDs (alphanumeric 6+ chars)
        Matcher idMatcher = ID_PATTERN.matcher(result);
        while (idMatcher.find()) {
            String match = idMatcher.group();
            scrubResult.removed.add(new RemovedItem("id", match));
            result = result.replace(match, "[ID]");
        }

        // Remove names (two capitalized words)
        Matcher nameMatcher = NAME_PATTERN.matcher(result);
        while (nameMatcher.find()) {
            String match = nameMatcher.group();
            scrubResult.removed.add(new RemovedItem("name", match));
            result = result.replace(match, "[NAME]");
        }

        scrubResult.cleanedText = result;
        return scrubResult;
    }
}