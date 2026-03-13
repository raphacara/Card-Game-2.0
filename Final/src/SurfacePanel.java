import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings("serial")
public final class SurfacePanel extends JPanel {

    public SurfacePanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            int shadowX = 3;
            int shadowY = 5;
            int radius = 22;

            g2.setColor(new Color(0, 0, 0, 88));
            g2.fillRoundRect(shadowX, shadowY, width - shadowX - 2, height - shadowY - 2, radius, radius);

            GradientPaint surfacePaint = new GradientPaint(
                    0, 0, new Color(13, 24, 34, 228),
                    width, height, new Color(9, 20, 28, 214)
            );
            g2.setPaint(surfacePaint);
            g2.fillRoundRect(0, 0, width - 4, height - 4, radius, radius);

            GradientPaint sheen = new GradientPaint(
                    0, 0, new Color(250, 209, 112, 14),
                    0, height / 2f, new Color(255, 255, 255, 0)
            );
            g2.setPaint(sheen);
            g2.fillRoundRect(0, 0, width - 4, Math.max(18, height / 4), radius, radius);

            g2.setColor(new Color(255, 232, 179, 34));
            g2.drawRoundRect(0, 0, width - 5, height - 5, radius, radius);

            g2.setColor(new Color(119, 166, 136, 20));
            g2.drawRoundRect(1, 1, width - 7, height - 7, radius - 2, radius - 2);
        } finally {
            g2.dispose();
        }
        super.paintComponent(graphics);
    }
}
