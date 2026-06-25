package com.healthnet.m6;

import java.util.*;

public class ResourceAllocator {

    // --- Data Classes ---

    public static class Activity {
        public String name;
        public int start;
        public int end;

        public Activity(String name, int start, int end) {
            this.name = name;
            this.start = start;
            this.end = end;
        }
    }

    public static class KnapsackItem {
        public String name;
        public double weight; // Or cost
        public double value;  // Or utility/benefit

        public KnapsackItem(String name, double weight, double value) {
            this.name = name;
            this.weight = weight;
            this.value = value;
        }
    }

    // --- Activity Selection (Greedy) ---
    // Schedules doctor appointments efficiently (maximizes non-overlapping slots)
    public static List<Activity> activitySelection(List<Activity> activities) {
        if (activities == null || activities.isEmpty()) return Collections.emptyList();

        List<Activity> sorted = new ArrayList<>(activities);
        // Sort by end times
        sorted.sort(Comparator.comparingInt(a -> a.end));

        List<Activity> selected = new ArrayList<>();
        // Select first activity
        Activity lastSelected = sorted.get(0);
        selected.add(lastSelected);

        for (int i = 1; i < sorted.size(); i++) {
            Activity current = sorted.get(i);
            if (current.start >= lastSelected.end) {
                selected.add(current);
                lastSelected = current;
            }
        }
        return selected;
    }

    // --- Fractional Knapsack (Greedy) ---
    // Allocates limited medical resources (blood plasma, medicines) to maximize utility
    public static class FractionalResult {
        public double totalValue;
        public List<AllocatedItem> items = new ArrayList<>();

        public static class AllocatedItem {
            public String name;
            public double fraction;
            public double weightAllocated;
            public double valueAllocated;

            public AllocatedItem(String name, double fraction, double weightAllocated, double valueAllocated) {
                this.name = name;
                this.fraction = fraction;
                this.weightAllocated = weightAllocated;
                this.valueAllocated = valueAllocated;
            }
        }
    }

    public static FractionalResult fractionalKnapsack(List<KnapsackItem> items, double capacity) {
        List<KnapsackItem> sorted = new ArrayList<>(items);
        // Sort by value/weight ratio descending
        sorted.sort((a, b) -> Double.compare(b.value / b.weight, a.value / a.weight));

        FractionalResult result = new FractionalResult();
        double remainingCapacity = capacity;

        for (KnapsackItem item : sorted) {
            if (remainingCapacity <= 0) break;

            if (item.weight <= remainingCapacity) {
                result.totalValue += item.value;
                result.items.add(new FractionalResult.AllocatedItem(item.name, 1.0, item.weight, item.value));
                remainingCapacity -= item.weight;
            } else {
                double fraction = remainingCapacity / item.weight;
                double valAlloc = item.value * fraction;
                result.totalValue += valAlloc;
                result.items.add(new FractionalResult.AllocatedItem(item.name, fraction, remainingCapacity, valAlloc));
                remainingCapacity = 0;
            }
        }
        return result;
    }

    // --- 0/1 Knapsack (Dynamic Programming) ---
    // Hospital budgeting and equipment allocation (buy or not buy)
    public static class ZeroOneResult {
        public double totalValue;
        public List<KnapsackItem> selectedItems = new ArrayList<>();
    }

    public static ZeroOneResult zeroOneKnapsack(List<KnapsackItem> items, int capacity) {
        int n = items.size();
        double[][] dp = new double[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            KnapsackItem item = items.get(i - 1);
            int itemWeight = (int) Math.round(item.weight);
            for (int w = 0; w <= capacity; w++) {
                if (itemWeight <= w) {
                    dp[i][w] = Math.max(item.value + dp[i - 1][w - itemWeight], dp[i - 1][w]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        ZeroOneResult result = new ZeroOneResult();
        result.totalValue = dp[n][capacity];

        // Backtrack to find selected items
        int w = capacity;
        for (int i = n; i > 0; i--) {
            KnapsackItem item = items.get(i - 1);
            int itemWeight = (int) Math.round(item.weight);
            if (dp[i][w] != dp[i - 1][w]) {
                result.selectedItems.add(item);
                w -= itemWeight;
            }
        }
        return result;
    }

    // --- Edit Distance (DP) ---
    // Corrects patient record spelling errors
    public static int editDistance(String word1, String word2) {
        if (word1 == null) word1 = "";
        if (word2 == null) word2 = "";

        int m = word1.length();
        int n = word2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], // Replace
                               Math.min(dp[i - 1][j],       // Delete
                                        dp[i][j - 1]));     // Insert
                }
            }
        }
        return dp[m][n];
    }

    // --- Longest Common Subsequence (DP) ---
    // Compares DNA, symptoms or treatment log matching
    public static class LcsResult {
        public int length;
        public String sequence;

        public LcsResult(int length, String sequence) {
            this.length = length;
            this.sequence = sequence;
        }
    }

    public static LcsResult longestCommonSubsequence(String s1, String s2) {
        if (s1 == null) s1 = "";
        if (s2 == null) s2 = "";

        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        // Backtrack to build the sequence
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                sb.append(s1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        return new LcsResult(dp[m][n], sb.reverse().toString());
    }
}
