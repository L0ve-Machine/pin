package com.bruteforce;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Queue;

/**
 * 高速パターン生成クラス
 * インクリメンタル方式で効率的にパターンを生成
 */
public class PatternGenerator {

    private static final char[] ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final int PATTERN_LENGTH = 6;
    private static final long TOTAL_COMBINATIONS = (long) Math.pow(26, PATTERN_LENGTH);

    private static final long START_INDEX = patternToIndex("PUSAAA");

    private final AtomicInteger currentIndex = new AtomicInteger((int) START_INDEX);
    private final Queue<String> precomputedPatterns = new ConcurrentLinkedQueue<>();
    private final int PRECOMPUTE_BATCH = 10000;

    public PatternGenerator() {
        // 最初のバッチを事前計算
        precomputeNextBatch();
    }

    /**
     * 次のパターンバッチを取得（スレッドセーフ）
     */
    public synchronized String[] getNextBatch(int batchSize) {
        String[] batch = new String[batchSize];

        for (int i = 0; i < batchSize; i++) {
            String pattern = getNextPattern();
            if (pattern == null) {
                // 全パターン終了
                String[] trimmed = new String[i];
                System.arraycopy(batch, 0, trimmed, 0, i);
                return trimmed;
            }
            batch[i] = pattern;
        }

        return batch;
    }

    /**
     * 単一パターンを取得
     */
    public String getNextPattern() {
        // キューから取得
        String pattern = precomputedPatterns.poll();

        if (pattern == null) {
            // キューが空なら新しいバッチを生成
            precomputeNextBatch();
            pattern = precomputedPatterns.poll();
        }

        return pattern;
    }

    /**
     * インデックスからパターンを生成（基数変換）
     */
    private String indexToPattern(long index) {
        if (index >= TOTAL_COMBINATIONS) {
            return null;
        }

        char[] pattern = new char[PATTERN_LENGTH];

        for (int i = PATTERN_LENGTH - 1; i >= 0; i--) {
            pattern[i] = ALPHABET[(int)(index % 26)];
            index /= 26;
        }

        return new String(pattern);
    }

    /**
     * パターン文字列からインデックスに変換
     */
    private static long patternToIndex(String pattern) {
        long index = 0;
        for (int i = 0; i < pattern.length(); i++) {
            index = index * 26 + (pattern.charAt(i) - 'A');
        }
        return index;
    }



    /**
     * パターン間の差分を計算（インクリメンタル入力用）
     */
    public static int[] calculateDifference(String oldPattern, String newPattern) {
        if (oldPattern == null || oldPattern.isEmpty()) {
            return new int[]{0, PATTERN_LENGTH}; // 全入力
        }

        int firstDiff = -1;
        int lastDiff = -1;

        for (int i = 0; i < PATTERN_LENGTH; i++) {
            if (i >= oldPattern.length() || i >= newPattern.length() ||
                oldPattern.charAt(i) != newPattern.charAt(i)) {
                if (firstDiff == -1) firstDiff = i;
                lastDiff = i;
            }
        }

        return new int[]{firstDiff, lastDiff + 1};
    }

    /**
     * 次のバッチを事前計算
     */
    private void precomputeNextBatch() {
        int start = currentIndex.getAndAdd(PRECOMPUTE_BATCH);

        for (int i = 0; i < PRECOMPUTE_BATCH; i++) {
            String pattern = indexToPattern(start + i);
            if (pattern == null) break;
            precomputedPatterns.offer(pattern);
        }
    }

    /**
     * 進捗率を取得
     */
    public double getProgress() {
        return (currentIndex.get() * 100.0) / TOTAL_COMBINATIONS;
    }

    /**
     * 残りのパターン数を取得
     */
    public long getRemainingPatterns() {
        return TOTAL_COMBINATIONS - currentIndex.get();
    }

    /**
     * 特定範囲のパターンを生成（並列処理用）
     */
    public String[] generateRange(long startIndex, long endIndex) {
        int size = (int)(endIndex - startIndex);
        String[] patterns = new String[size];

        for (int i = 0; i < size; i++) {
            patterns[i] = indexToPattern(startIndex + i);
        }

        return patterns;
    }

    /**
     * スレッド用の範囲を計算
     */
    public static long[] calculateThreadRanges(int threadCount) {
        long[] ranges = new long[threadCount + 1];
        long patternsPerThread = TOTAL_COMBINATIONS / threadCount;

        for (int i = 0; i <= threadCount; i++) {
            ranges[i] = Math.min(i * patternsPerThread, TOTAL_COMBINATIONS);
        }

        ranges[threadCount] = TOTAL_COMBINATIONS;
        return ranges;
    }
}