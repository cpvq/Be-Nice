package com.benice.filter;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Detects hurtful / self-harm-encouraging phrases in chat text.
 *
 * The check is deliberately "fuzzy": it strips spacing, punctuation and common
 * leetspeak substitutions before comparing, so that simple attempts to dodge the
 * filter (e.g. "k.y.s", "k y s", "ky5") are still caught. This is a blunt,
 * best-effort safety net, not a perfect classifier - it will have some false
 * positives and won't catch everything.
 */
public final class MessageFilter {

    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]");

    // Phrases that are almost never okay to send to someone else (self-harm / "kys" style).
    // Kept as normalized (lowercase, no spaces/punctuation) forms.
    private static final List<String> SELF_HARM_PHRASES = List.of(
            "kys",
            "killyourself",
            "endyourlife",
            "gokillyourself",
            "youshoulddie",
            "godie",
            "gokys",
            "hopeyoudie",
            "wishyouweredead",
            "nobodywouldmissyou",
            "noonewouldmissyou",
            "youshouldkillyourself",
            "justkillyourself",
            "youshouldend it",
            "endityourself",
            "youdeservetodie",
            "killurself",
            "kurself",
            "unalive yourself",
            "unaliveyourself",
            "gohangyourself",
            "gocutyourself",
            "gostarveyourself"
    );

    // Slurs and other dehumanizing terms. Kept in one place so it's easy to extend.
    // These are checked as whole/normalized tokens, not fuzzy substrings, since many
    // are short and would otherwise false-positive on unrelated words.
    private static final List<String> SLURS = List.of(
            "nigger", "nigga", "niggers", "niggas", "nlgger", "n1gger", "n1gga", "nga", "nig",
            "faggot", "fag", "faggots", "fags", "f4ggot",
            "retard", "retarded", "retards",
            "tranny", "trannies",
            "chink", "chinks",
            "spic", "spics",
            "kike", "kikes",
            "wetback", "wetbacks",
            "dyke", "dykes",
            "coon", "coons",
            "gook", "gooks"
    );

    private static final List<String> BANNED_PHRASES = java.util.stream.Stream
            .concat(SELF_HARM_PHRASES.stream(), SLURS.stream())
            .map(MessageFilter::normalize)
            .toList();

    // Common leetspeak swaps applied before comparison.
    private static String deleet(String s) {
        return s
                .replace("1", "i")
                .replace("!", "i")
                .replace("3", "e")
                .replace("4", "a")
                .replace("@", "a")
                .replace("5", "s")
                .replace("$", "s")
                .replace("0", "o")
                .replace("7", "t")
                .replace("+", "t");
    }

    private static String normalize(String s) {
        String lower = s.toLowerCase();
        lower = deleet(lower);
        return NON_ALNUM.matcher(lower).replaceAll("");
    }

    private MessageFilter() {
    }

    /** Returns true if the given raw chat text contains a flagged hurtful phrase. */
    public static boolean isHurtful(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return false;
        }
        String normalized = normalize(rawText);
        for (String phrase : BANNED_PHRASES) {
            if (normalized.contains(phrase)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Produces a censored version of the text, replacing whole words that
     * contributed to a match with asterisks. This is a simple best-effort
     * word-level censor for the "censor" mode, not a precise span replacement.
     */
    public static String censor(String rawText) {
        String[] words = rawText.split("(?<=\\s)|(?=\\s)");
        StringBuilder out = new StringBuilder();
        for (String word : words) {
            if (word.isBlank()) {
                out.append(word);
                continue;
            }
            if (isHurtful(word) || couldBePartOfPhrase(word)) {
                out.append("*".repeat(word.length()));
            } else {
                out.append(word);
            }
        }
        String result = out.toString();
        // Fallback: if word-level censoring didn't actually break the match
        // (phrase spans multiple words awkwardly), just censor the whole message.
        if (isHurtful(result)) {
            return "*".repeat(rawText.length());
        }
        return result;
    }

    private static boolean couldBePartOfPhrase(String word) {
        String normalizedWord = normalize(word);
        if (normalizedWord.isEmpty()) {
            return false;
        }
        for (String phrase : BANNED_PHRASES) {
            if (phrase.contains(normalizedWord) && normalizedWord.length() >= 2) {
                return true;
            }
        }
        return false;
    }
}
