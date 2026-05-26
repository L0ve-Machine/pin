import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * シンプルな自動入力ツール
 * ブラウザを開いた状態で実行すると自動的にキー入力
 * ボタンが蛍光緑(#21ba45)になったら自動停止
 */
public class SimpleBruteForce {

    private static Robot robot;
    private static final int DELAY = 1; // ミリ秒（速度調整用）
    private static boolean stopFlag = false;
    private static String currentPattern = "PUSAAA";

    // チェックするボタンの画面座標（実行前に設定してください）
    private static final int CHECK_X = 397;
    private static final int CHECK_Y = 611;
    private static final int COLOR_TOLERANCE = 30;
    private static final int TARGET_R = 33;
    private static final int TARGET_G = 186;
    private static final int TARGET_B = 69;

    public static void main(String[] args) throws Exception {
        System.out.println("========================================");
        System.out.println("  シンプル自動入力ツール");
        System.out.println("========================================");
        System.out.println("5秒後に開始します...");
        System.out.println("ブラウザの入力フィールドをクリックしてください！");
        System.out.println("Ctrl+Cで停止");
        System.out.println("----------------------------------------");

        Thread.sleep(5000); // 5秒待機

        robot = new Robot();
        robot.setAutoDelay(DELAY);

        // 最初のパターンを入力
        typeString(currentPattern);

        long count = 0;
        long startTime = System.currentTimeMillis();

        // メインループ
        while (!currentPattern.equals("ZZZZZZ")) {
            // 次のパターンを取得
            String nextPattern = getNextPattern(currentPattern);

            // インクリメンタル入力（差分だけ更新）
            updatePattern(currentPattern, nextPattern);

            currentPattern = nextPattern;
            count++;

            // 進捗表示（100回ごと）
            if (count % 100 == 0) {
                long elapsed = System.currentTimeMillis() - startTime;
                double rate = (count * 1000.0) / elapsed;
                System.out.printf("\r現在: %s | 試行: %,d | 速度: %.0f/秒",
                                 currentPattern, count, rate);
            }

            // ボタンの色を毎回チェック
            if (isTargetGreen()) {
                System.out.println("\n========================================");
                System.out.println("  蛍光緑を検出! パターン: " + currentPattern);
                System.out.println("========================================");
                return;
            }

            Thread.sleep(2);
        }

        System.out.println("\n完了（一致なし）");
    }

    private static boolean isTargetGreen() {
        Color pixel = robot.getPixelColor(CHECK_X, CHECK_Y);
        return Math.abs(pixel.getRed() - TARGET_R) <= COLOR_TOLERANCE
            && Math.abs(pixel.getGreen() - TARGET_G) <= COLOR_TOLERANCE
            && Math.abs(pixel.getBlue() - TARGET_B) <= COLOR_TOLERANCE;
    }

    /**
     * 現在のパターンから次のパターンへ更新
     */
    private static void updatePattern(String current, String next) throws Exception {
        // 最後から何文字変更が必要か計算
        int changeFrom = findChangePosition(current, next);

        // 変更が必要な文字数だけBackspace
        for (int i = current.length(); i > changeFrom; i--) {
            robot.keyPress(KeyEvent.VK_BACK_SPACE);
            robot.keyRelease(KeyEvent.VK_BACK_SPACE);
        }

        // 新しい文字を入力
        typeString(next.substring(changeFrom));
    }

    /**
     * どの位置から変更が必要か検出
     */
    private static int findChangePosition(String current, String next) {
        for (int i = 0; i < current.length(); i++) {
            if (current.charAt(i) != next.charAt(i)) {
                return i;
            }
        }
        return current.length();
    }

    /**
     * 次のパターンを生成
     */
    private static String getNextPattern(String pattern) {
        char[] chars = pattern.toCharArray();

        // 最後の文字から繰り上げ処理
        for (int i = chars.length - 1; i >= 0; i--) {
            if (chars[i] < 'Z') {
                chars[i]++;
                break;
            } else {
                chars[i] = 'A';
                // 最初の文字まで来たら終了
                if (i == 0) {
                    return "ZZZZZZ";
                }
            }
        }

        return new String(chars);
    }

    /**
     * 文字列を入力
     */
    private static void typeString(String str) throws Exception {
        for (char c : str.toCharArray()) {
            typeChar(c);
        }
    }

    /**
     * 1文字入力
     */
    private static void typeChar(char c) throws Exception {
        int keyCode = KeyEvent.VK_A + (c - 'A');
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
    }
}