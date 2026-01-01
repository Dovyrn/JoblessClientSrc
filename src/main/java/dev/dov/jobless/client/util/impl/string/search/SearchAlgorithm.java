package dev.dov.jobless.client.util.impl.string.search;

import java.util.*;
import java.util.stream.Collectors;

public class SearchAlgorithm {

    private static final int MAX_DISTANCE = 1;

    public record SearchResult<T>(T item, int depth, int distance) {}

    public static <T> List<T> search(Searchable root, String query, Class<T> targetType) {
        return search(root, query, targetType, false);
    }

    public static <T> List<T> search(Searchable root, String query, Class<T> targetType, boolean exact) {
        String normalized = normalize(query);
        List<SearchResult<T>> results = new ArrayList<>();

        search(root, normalized, results, targetType, 0, exact);

        return results.stream()
                .collect(Collectors.groupingBy(SearchResult::depth))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .flatMap(entry -> entry.getValue().stream()
                        .sorted(Comparator.comparingInt(SearchResult::distance)))
                .map(SearchResult::item)
                .toList();
    }

    private static <T> void search(Searchable current, String query,
                                   List<SearchResult<T>> results,
                                   Class<T> targetType, int depth, boolean exact) {
        int bestDist = Integer.MAX_VALUE;

        for (String field : current.getSearchableFields()) {
            String normal = normalize(field);

            if (exact) {
                if (normal.equals(query)) {
                    bestDist = 0;
                    break;
                }
            } else {
                int l = Math.min(normal.length(), query.length());
                String trim = normal.substring(0, l);

                int dist = distance(trim, query);

                if (dist <= MAX_DISTANCE) {
                    bestDist = Math.min(bestDist, dist);
                }
            }
        }

        if (bestDist <= MAX_DISTANCE) {
            T resolved = resolveToType(current, targetType);
            if (resolved != null && results.stream().noneMatch(r -> r.item().equals(resolved))) {
                results.add(new SearchResult<>(resolved, depth, bestDist));
            }
        }

        for (Searchable child : current.getNestedSearchableFields()) {
            search(child, query, results, targetType, depth + 1, exact);
        }
    }

    private static String normalize(String str) {
        return str.toLowerCase().replaceAll("\\s+", "");
    }

    private static int distance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }

        return dp[a.length()][b.length()];
    }

    private static <T> T resolveToType(Searchable item, Class<T> targetType) {
        Searchable current = item;
        while (current != null) {
            if (targetType.isInstance(current)) {
                return targetType.cast(current);
            }
            current = current.getParent();
        }
        return null;
    }
}