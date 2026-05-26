import java.awt.*;

/**
 * マウス座標と色をリアルタイム表示するツール
 * ボタンの上にマウスを置いて座標を確認してください
 * Ctrl+C で終了
 */
public class MousePositionTracker {
    public static void main(String[] args) throws Exception {
        Robot robot = new Robot();

        System.out.println("========================================");
        System.out.println("  マウス座標トラッカー");
        System.out.println("  マウスをボタンの上に置いてください");
        System.out.println("  Ctrl+C で終了");
        System.out.println("========================================");

        while (true) {
            Point pos = MouseInfo.getPointerInfo().getLocation();
            Color color = robot.getPixelColor(pos.x, pos.y);

            System.out.printf("\r座標: (%4d, %4d) | 色: rgb(%3d, %3d, %3d) | hex: #%02x%02x%02x",
                pos.x, pos.y,
                color.getRed(), color.getGreen(), color.getBlue(),
                color.getRed(), color.getGreen(), color.getBlue());

            Thread.sleep(100);
        }
    }
}
