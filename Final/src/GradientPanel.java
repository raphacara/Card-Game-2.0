import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

@SuppressWarnings("serial")
public final class GradientPanel extends JPanel {

    private final BufferedImage backgroundImage;

    public GradientPanel(LayoutManager layout) {
        this(layout, null);
    }

    public GradientPanel(LayoutManager layout, BufferedImage backgroundImage) {
        super(layout);
        this.backgroundImage = backgroundImage;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (backgroundImage != null) {
                drawCoverImage(g2, backgroundImage, getWidth(), getHeight());
            } else {
                g2.setColor(new Color(8, 30, 26));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            GradientPaint background = new GradientPaint(
                    0, 0, new Color(8, 22, 28, 216),
                    getWidth(), getHeight(), new Color(16, 40, 32, 198)
            );
            g2.setPaint(background);
            g2.fillRect(0, 0, getWidth(), getHeight());

            GradientPaint vignette = new GradientPaint(
                    getWidth() / 2f, 0, new Color(255, 220, 152, 18),
                    getWidth() / 2f, getHeight(), new Color(0, 0, 0, 86)
            );
            g2.setPaint(vignette);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(new Color(214, 181, 104, 10));
            for (int x = -getHeight(); x < getWidth(); x += 96) {
                g2.fillRect(x, 0, 1, getHeight());
            }
            g2.setColor(new Color(255, 255, 255, 7));
            for (int y = 0; y < getHeight(); y += 56) {
                g2.fillRect(0, y, getWidth(), 1);
            }
        } finally {
            g2.dispose();
        }
    }

    private static void drawCoverImage(Graphics2D g2, BufferedImage image, int width, int height) {
        double scale = Math.max(width / (double) image.getWidth(), height / (double) image.getHeight());
        int drawWidth = (int) Math.ceil(image.getWidth() * scale);
        int drawHeight = (int) Math.ceil(image.getHeight() * scale);
        int x = (width - drawWidth) / 2;
        int y = (height - drawHeight) / 2;
        g2.drawImage(image, x, y, drawWidth, drawHeight, null);
    }
}
