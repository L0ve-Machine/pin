import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * 超高速版 - 直接キー入力（クリップボード不使用）
 * ボタンが蛍光緑(#21ba45)になったら自動停止
 */
public class SuperFastBruteForce {

    private static Robot robot;

    // チェックするボタンの画面座標（実行前に設定してください）
    private static final int CHECK_X = 397;  // ボタン中央のX座標
    private static final int CHECK_Y = 611;  // ボタン中央のY座標
    private static final int COLOR_TOLERANCE = 30;

    // 目標色: #21ba45 = rgb(33, 186, 69)
    private static final int TARGET_R = 33;
    private static final int TARGET_G = 186;
    private static final int TARGET_B = 69;

    public static void main(String[] args) throws Exception {
        System.out.println("========================================");
        System.out.println("  超高速自動入力ツール");
        System.out.println("========================================");
        System.out.println("5秒後に開始します...");
        System.out.println("ブラウザの入力フィールドをクリックしてください！");
        System.out.println("チェック座標: (" + CHECK_X + ", " + CHECK_Y + ")");
        System.out.println("Ctrl+Cで停止");
        System.out.println("----------------------------------------");

        Thread.sleep(5000);

        robot = new Robot();
        robot.setAutoDelay(1);

        String currentPattern = "AAAAAA";
        long count = 0;
        long startTime = System.currentTimeMillis();

        while (!currentPattern.equals("ZZZZZZ")) {
            // 全選択して削除
            robot.keyPress(KeyEvent.VK_CONTROL);
            robot.keyPress(KeyEvent.VK_A);
            robot.keyRelease(KeyEvent.VK_A);
            robot.keyRelease(KeyEvent.VK_CONTROL);

            // 直接キー入力
            typeString(currentPattern);

            // ボタンの色をチェック（毎回だと遅いので10回に1回）
            if (count % 10 == 0 && isTargetGreen()) {
                System.out.println("\n========================================");
                System.out.println("  蛍光緑を検出! パターン: " + currentPattern);
                System.out.println("========================================");
                return;
            }

            count++;

            // 進捗表示
            if (count % 1000 == 0) {
                long elapsed = System.currentTimeMillis() - startTime;
                double rate = (count * 1000.0) / elapsed;
                double progress = (count / 308915776.0) * 100;
                System.out.printf("\r進捗: %.4f%% | 現在: %s | 速度: %.0f/秒",
                                 progress, currentPattern, rate);
            }

            // 次のパターン
            currentPattern = getNextPattern(currentPattern);
        }

        System.out.println("\n完了（一致なし）");
    }

    private static boolean isTargetGreen() {
        Color pixel = robot.getPixelColor(CHECK_X, CHECK_Y);
        return Math.abs(pixel.getRed() - TARGET_R) <= COLOR_TOLERANCE
            && Math.abs(pixel.getGreen() - TARGET_G) <= COLOR_TOLERANCE
            && Math.abs(pixel.getBlue() - TARGET_B) <= COLOR_TOLERANCE;
    }

    private static void typeString(String str) {
        for (char c : str.toCharArray()) {
            int keyCode = KeyEvent.VK_A + (c - 'A');
            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        }
    }

    private static String getNextPattern(String pattern) {
        char[] chars = pattern.toCharArray();

        for (int i = chars.length - 1; i >= 0; i--) {
            if (chars[i] < 'Z') {
                chars[i]++;
                break;
            } else {
                chars[i] = 'A';
                if (i == 0) return "ZZZZZZ";
            }
        }

        return new String(chars);
    }
}