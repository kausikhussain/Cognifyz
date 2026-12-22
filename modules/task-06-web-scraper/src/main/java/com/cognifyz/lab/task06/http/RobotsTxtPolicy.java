package com.cognifyz.lab.task06.http;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Evaluates standard {@code robots.txt} directives with longest-prefix precedence.
 */
public class RobotsTxtPolicy {
    private record Rule(boolean allow, String pathPrefix) {
    }

    private final List<Rule> applicableRules;

    private RobotsTxtPolicy(List<Rule> applicableRules) {
        this.applicableRules = List.copyOf(applicableRules);
    }

    public static RobotsTxtPolicy allowAll() {
        return new RobotsTxtPolicy(List.of());
    }

    public static RobotsTxtPolicy parse(String robotsContent, String userAgentToken) {
        if (robotsContent == null || robotsContent.isBlank()) {
            return allowAll();
        }
        String token = (userAgentToken == null ? "" : userAgentToken.toLowerCase(Locale.ROOT));

        List<String> currentAgents = new ArrayList<>();
        List<Rule> currentRules = new ArrayList<>();
        List<Rule> specificMatches = new ArrayList<>();
        List<Rule> wildcardMatches = new ArrayList<>();
        boolean sawDirectiveInGroup = false;

        String[] lines = robotsContent.split("\\R");
        for (String rawLine : lines) {
            int hashIdx = rawLine.indexOf('#');
            String line = (hashIdx >= 0 ? rawLine.substring(0, hashIdx) : rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            int colon = line.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            String key = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
            String value = line.substring(colon + 1).trim();

            if ("user-agent".equals(key)) {
                if (sawDirectiveInGroup) {
                    flushGroup(currentAgents, currentRules, token, specificMatches, wildcardMatches);
                    currentAgents.clear();
                    currentRules.clear();
                    sawDirectiveInGroup = false;
                }
                currentAgents.add(value.toLowerCase(Locale.ROOT));
            } else if ("disallow".equals(key)) {
                sawDirectiveInGroup = true;
                if (!value.isEmpty()) {
                    currentRules.add(new Rule(false, value));
                }
            } else if ("allow".equals(key)) {
                sawDirectiveInGroup = true;
                if (!value.isEmpty()) {
                    currentRules.add(new Rule(true, value));
                }
            }
        }
        flushGroup(currentAgents, currentRules, token, specificMatches, wildcardMatches);

        if (!specificMatches.isEmpty()) {
            return new RobotsTxtPolicy(specificMatches);
        }
        return new RobotsTxtPolicy(wildcardMatches);
    }

    public boolean isAllowed(String path) {
        String target = (path == null || path.isEmpty()) ? "/" : path;
        Rule bestMatch = null;
        for (Rule rule : applicableRules) {
            if (target.startsWith(rule.pathPrefix())) {
                if (bestMatch == null
                        || rule.pathPrefix().length() > bestMatch.pathPrefix().length()
                        || (rule.pathPrefix().length() == bestMatch.pathPrefix().length() && rule.allow())) {
                    bestMatch = rule;
                }
            }
        }
        return bestMatch == null || bestMatch.allow();
    }

    private static void flushGroup(List<String> agents, List<Rule> rules, String token,
                                   List<Rule> specificMatches, List<Rule> wildcardMatches) {
        if (agents.isEmpty() || rules.isEmpty()) {
            return;
        }
        boolean matchesSpecific = false;
        boolean matchesWildcard = false;
        for (String agent : agents) {
            if ("*".equals(agent)) {
                matchesWildcard = true;
            } else if (!token.isEmpty() && token.contains(agent)) {
                matchesSpecific = true;
            }
        }
        if (matchesSpecific) {
            specificMatches.addAll(rules);
        } else if (matchesWildcard) {
            wildcardMatches.addAll(rules);
        }
    }
}
