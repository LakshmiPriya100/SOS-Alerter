package org.sosalerter.app.util;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Dataset-backed on-device safety intelligence.
 *
 * The bundled safety_ai_dataset.csv contains 2,500 synthetic demonstration
 * safety scenarios. The engine performs lightweight NLP-style token matching
 * against that corpus, combines matching evidence with severity, and returns
 * an explainable safety recommendation. It does not require an internet API.
 */
public final class SafetyAiEngine {
    private static final String DATASET_FILE = "safety_ai_dataset.csv";
    private static final List<Scenario> SCENARIOS = new ArrayList<>();
    private static boolean loaded = false;

    private SafetyAiEngine() {}

    public static synchronized void initialize(Context context) {
        if (loaded || context == null) return;
        try (InputStream input = context.getAssets().open(DATASET_FILE);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(input, StandardCharsets.UTF_8))) {
            reader.readLine(); // header
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> cols = parseCsvLine(line);
                if (cols.size() >= 11) {
                    try {
                        SCENARIOS.add(new Scenario(
                                cols.get(0), cols.get(1), cols.get(2), cols.get(3),
                                cols.get(4), cols.get(5), cols.get(6), cols.get(7),
                                cols.get(8), cols.get(9), cols.get(10)));
                    } catch (Exception ignored) {}
                }
            }
            loaded = true;
        } catch (Exception ignored) {
            loaded = true;
        }
    }

    public static int getDatasetRecordCount(Context context) {
        initialize(context.getApplicationContext());
        return SCENARIOS.size();
    }

    public static String analyzeDiary(Context context, String title, String description) {
        initialize(context.getApplicationContext());
        String input = ((title == null ? "" : title) + " " +
                (description == null ? "" : description)).trim();
        List<Match> matches = findMatches(input, 3);

        if (matches.isEmpty()) {
            return fallbackAnalysis(input);
        }

        double score = 0;
        Set<String> categories = new HashSet<>();
        Set<String> signals = new HashSet<>();
        for (Match match : matches) {
            score += match.score;
            categories.add(match.scenario.category);
            if (!match.scenario.signal.isEmpty()) signals.add(match.scenario.signal);
        }

        String level;
        if (score >= 5.0 || containsSeverity(matches, "HIGH")) level = "HIGH";
        else if (score >= 2.0 || containsSeverity(matches, "MEDIUM")) level = "MEDIUM";
        else level = "LOW";

        String recommendation = matches.get(0).scenario.recommendation;
        return "AI SAFETY ANALYSIS\n\n" +
                "Risk Level: " + level + "\n\n" +
                "Dataset evidence: " + SCENARIOS.size() + " safety scenarios analyzed\n" +
                "Matched patterns: " + join(categories, ", ") + "\n" +
                "Signals: " + (signals.isEmpty() ? "general safety context" : join(signals, ", ")) +
                "\n\nRecommendation: " + recommendation +
                "\n\nNote: This is an offline, explainable prototype classifier using the bundled demonstration dataset.";
    }

    public static String analyzeDiary(String title, String description) {
        String text = ((title == null ? "" : title) + " " + (description == null ? "" : description)).toLowerCase(Locale.ROOT);
        return fallbackAnalysis(text);
    }

    public static String answer(Context context, String question, String currentRisk) {
        initialize(context.getApplicationContext());
        String q = question == null ? "" : question.trim();
        List<Match> matches = findMatches(q, 3);
        String base;
        if (!matches.isEmpty()) {
            Scenario best = matches.get(0).scenario;
            base = best.recommendation;
            return "AI SAFETY ASSISTANT\n\n" +
                    "Based on " + SCENARIOS.size() + " safety scenarios, the closest pattern is: " +
                    best.category + " (" + best.severity + ").\n\n" +
                    "Guidance: " + base +
                    "\n\nCurrent area risk: " + currentRisk +
                    "\n\nThis answer is generated locally from the bundled safety dataset.";
        }

        return answerFallback(q, currentRisk);
    }

    public static String answer(String question, String currentRisk) {
        return answerFallback(question, currentRisk);
    }

    private static String answerFallback(String question, String currentRisk) {
        String q = question == null ? "" : question.toLowerCase(Locale.ROOT);
        if (q.contains("sos") || q.contains("emergency") || q.contains("danger")) {
            return "If you are in immediate danger, use the SOS button. Your configured trusted contacts can receive an alert with your current location. Current area risk: " + currentRisk + ".";
        }
        if (q.contains("safe") || q.contains("travel") || q.contains("route") || q.contains("night")) {
            return "Prefer well-lit public roads, avoid isolated shortcuts, keep your phone accessible, and share your location with a trusted contact. Current area risk: " + currentRisk + ".";
        }
        return "I can help with SOS response, current risk, safer travel, trusted contacts and safety-diary analysis. Try asking about travelling at night, a suspicious person, harassment, or an emergency.";
    }

    private static List<Match> findMatches(String input, int limit) {
        String normalized = input == null ? "" : input.toLowerCase(Locale.ROOT);
        Set<String> queryTokens = tokens(normalized);
        if (queryTokens.isEmpty() || SCENARIOS.isEmpty()) return Collections.emptyList();

        List<Match> matches = new ArrayList<>();
        for (Scenario s : SCENARIOS) {
            Set<String> scenarioTokens = s.tokens;
            int overlap = 0;
            for (String token : queryTokens) {
                if (scenarioTokens.contains(token)) overlap++;
            }
            if (overlap == 0) continue;
            double score = overlap * 1.0;
            if ("HIGH".equals(s.severity)) score += 1.5;
            else if ("MEDIUM".equals(s.severity)) score += 0.5;
            matches.add(new Match(s, score));
        }
        matches.sort((a, b) -> Double.compare(b.score, a.score));
        return matches.subList(0, Math.min(limit, matches.size()));
    }

    private static boolean containsSeverity(List<Match> matches, String severity) {
        for (Match m : matches) if (severity.equals(m.scenario.severity)) return true;
        return false;
    }

    private static String fallbackAnalysis(String input) {
        String text = input == null ? "" : input.toLowerCase(Locale.ROOT);
        String[] high = {"assault", "attack", "followed", "stalk", "threat", "weapon", "abduct", "grabbed", "rape", "forced"};
        String[] medium = {"harass", "unsafe", "suspicious", "dark", "alone", "stranger", "theft", "robbery", "argument"};
        int score = 0;
        List<String> signals = new ArrayList<>();
        for (String word : high) if (text.contains(word)) { score += 3; signals.add(word); }
        for (String word : medium) if (text.contains(word)) { score += 1; signals.add(word); }
        String level = score >= 6 ? "HIGH" : score >= 2 ? "MEDIUM" : "LOW";
        String advice = "HIGH".equals(level)
                ? "Move to a public or well-lit location, contact a trusted person, and use SOS if you are in immediate danger."
                : "MEDIUM".equals(level)
                ? "Stay alert, avoid isolated areas, keep your phone accessible, and consider sharing your location with a trusted contact."
                : "Continue normal safety precautions and keep emergency contacts configured.";
        return "AI SAFETY ANALYSIS\n\nRisk Level: " + level + "\n\n" +
                "Dataset match unavailable; fallback keyword analysis used.\n" +
                "Signals: " + (signals.isEmpty() ? "none" : join(signals, ", ")) +
                "\n\nRecommendation: " + advice;
    }

    private static Set<String> tokens(String text) {
        Set<String> result = new HashSet<>();
        if (text == null) return result;
        String[] stop = {"the","and","for","with","from","that","this","user","reported","while","near","area","city","safety","entry","described","situation","involved","incident","context","into","was","are","you","your","use","keep","move","toward","current","available"};
        Set<String> stopWords = new HashSet<>();
        Collections.addAll(stopWords, stop);
        for (String token : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (token.length() >= 3 && !stopWords.contains(token)) result.add(token);
        }
        return result;
    }

    private static String join(Iterable<String> values, String separator) {
        StringBuilder b = new StringBuilder();
        for (String value : values) {
            if (b.length() > 0) b.append(separator);
            b.append(value);
        }
        return b.toString();
    }

    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values;
    }

    private static class Match {
        final Scenario scenario;
        final double score;
        Match(Scenario scenario, double score) { this.scenario = scenario; this.score = score; }
    }

    private static class Scenario {
        final String id, category, severity, city, state, latitude, longitude, hour, signal, text, recommendation;
        final Set<String> tokens;
        Scenario(String id, String category, String severity, String city, String state,
                 String latitude, String longitude, String hour, String signal,
                 String text, String recommendation) {
            this.id = id; this.category = category; this.severity = severity; this.city = city;
            this.state = state; this.latitude = latitude; this.longitude = longitude; this.hour = hour;
            this.signal = signal; this.text = text; this.recommendation = recommendation;
            this.tokens = tokens(category + " " + signal + " " + text);
        }
    }
}
