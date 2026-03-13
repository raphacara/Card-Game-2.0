import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

@SuppressWarnings("serial")
public final class CardView extends JComponent {

    private static final Color BASE_SURFACE = new Color(240, 232, 214);
    private static final Color TEXT_COLOR = new Color(28, 30, 28);
    private static final Color DIM_TEXT_COLOR = new Color(123, 127, 118);
    private static final Color HIGHLIGHT = new Color(239, 187, 73);
    private static final Color SUCCESS = new Color(71, 156, 96);
    private static final Color ERROR = new Color(194, 72, 70);

    private BufferedImage image;
    private String topText = "";
    private String centerText = "";
    private String bottomText = "";
    private boolean highlighted;
    private boolean interactive;
    private boolean dimmed;
    private Boolean correctness;
    private boolean hovered;

    public CardView(Dimension preferredSize) {
        setCardSize(preferredSize);
        setOpaque(false);

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                hovered = interactive;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setCardSize(Dimension size) {
        setPreferredSize(size);
        setMinimumSize(new Dimension(Math.max(1, size.width), Math.max(1, size.height)));
        setMaximumSize(size);
        revalidate();
        repaint();
    }

    public void configure(BufferedImage image, String topText, String centerText, String bottomText,
                          boolean highlighted, boolean interactive, boolean dimmed, Boolean correctness) {
        this.image = image;
        this.topText = topText == null ? "" : topText;
        this.centerText = centerText == null ? "" : centerText;
        this.bottomText = bottomText == null ? "" : bottomText;
        this.highlighted = highlighted;
        this.interactive = interactive;
        this.dimmed = dimmed;
        this.correctness = correctness;
        if (!interactive) {
            hovered = false;
        }
        setCursor(interactive ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            int shadowOffset = Math.max(4, Math.min(width, height) / (hovered ? 9 : 12));
            int topLift = hovered ? Math.max(4, height / 24) : 0;
            int radius = Math.max(10, Math.min(width, height) / 8);
            Shape cardBounds = new RoundRectangle2D.Double(0, topLift, width - shadowOffset, height - shadowOffset, radius, radius);

            if (highlighted) {
                g2.setColor(new Color(HIGHLIGHT.getRed(), HIGHLIGHT.getGreen(), HIGHLIGHT.getBlue(), hovered ? 110 : 72));
                g2.fillRoundRect(-3, topLift - 3, width - shadowOffset + 6, height - shadowOffset + 6, radius + 3, radius + 3);
            }

            g2.setColor(new Color(0, 0, 0, hovered ? 104 : 72));
            g2.fillRoundRect(2, shadowOffset, width - shadowOffset, height - shadowOffset, radius, radius);

            g2.setColor(backgroundColor());
            g2.fill(cardBounds);

            g2.setPaint(new GradientPaint(
                    0, topLift, new Color(255, 249, 235, dimmed ? 12 : 42),
                    0, topLift + Math.max(20, height / 5), new Color(255, 255, 255, 0)
            ));
            g2.fillRoundRect(0, topLift, width - shadowOffset, Math.max(20, height / 5), radius, radius);

            g2.setStroke(new BasicStroke(Math.max(1.3f, Math.min(width, height) / 60f)));
            g2.setColor(borderColor());
            g2.draw(cardBounds);

            if (image != null) {
                drawImage(g2, image, width - shadowOffset, height - shadowOffset, topLift);
            }

            if (!topText.isBlank()) {
                drawTopLabel(g2, topText, width - shadowOffset, topLift);
            }

            if (!centerText.isBlank()) {
                drawCenteredText(g2, centerText, width - shadowOffset, height - shadowOffset, topLift);
            }

            if (!bottomText.isBlank()) {
                drawBottomText(g2, bottomText, width - shadowOffset, height - shadowOffset, topLift);
            }
        } finally {
            g2.dispose();
        }
    }

    private Color backgroundColor() {
        if (Boolean.TRUE.equals(correctness)) {
            return new Color(217, 240, 220);
        }
        if (Boolean.FALSE.equals(correctness)) {
            return new Color(245, 220, 217);
        }
        if (dimmed) {
            return new Color(198, 202, 202);
        }
        return BASE_SURFACE;
    }

    private Color borderColor() {
        if (Boolean.TRUE.equals(correctness)) {
            return SUCCESS;
        }
        if (Boolean.FALSE.equals(correctness)) {
            return ERROR;
        }
        if (hovered) {
            return new Color(250, 205, 106);
        }
        if (highlighted) {
            return HIGHLIGHT;
        }
        if (interactive) {
            return new Color(103, 174, 214);
        }
        if (dimmed) {
            return new Color(148, 151, 150);
        }
        return new Color(157, 146, 122);
    }

    private void drawImage(Graphics2D g2, BufferedImage source, int availableWidth, int availableHeight, int topLift) {
        int left = Math.max(5, availableWidth / 14);
        int top = topLift + Math.max(7, availableHeight / 16);
        int right = left;
        int bottom = Math.max(8, availableHeight / 15);

        int innerWidth = Math.max(availableWidth - left - right, 10);
        int innerHeight = Math.max(availableHeight - top - bottom, 10);

        double scale = Math.min(innerWidth / (double) source.getWidth(), innerHeight / (double) source.getHeight());
        int drawWidth = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int drawHeight = Math.max(1, (int) Math.round(source.getHeight() * scale));
        int x = left + (innerWidth - drawWidth) / 2;
        int y = top + (innerHeight - drawHeight) / 2;

        g2.drawImage(source, x, y, drawWidth, drawHeight, null);
    }

    private void drawTopLabel(Graphics2D g2, String text, int availableWidth, int topLift) {
        int fontSize = Math.max(9, Math.min(13, availableWidth / 8));
        g2.setFont(new Font("Dialog", Font.BOLD, fontSize));
        FontMetrics metrics = g2.getFontMetrics();
        int pillWidth = Math.min(availableWidth - 18, metrics.stringWidth(text) + 18);
        int pillHeight = metrics.getHeight() + 4;
        String safeText = fitText(text, metrics, pillWidth - 16);

        g2.setColor(new Color(33, 38, 46, 210));
        g2.fillRoundRect(7, topLift + 7, pillWidth, pillHeight, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString(safeText, 14, topLift + 7 + metrics.getAscent() + 2);
    }

    private void drawCenteredText(Graphics2D g2, String text, int availableWidth, int availableHeight, int topLift) {
        int fontSize = Math.max(12, Math.min(22, availableWidth / 5));
        g2.setFont(new Font("Dialog", Font.BOLD, fontSize));
        g2.setColor(dimmed ? DIM_TEXT_COLOR : TEXT_COLOR);

        String[] lines = text.split("\n");
        FontMetrics metrics = g2.getFontMetrics();
        int totalHeight = lines.length * metrics.getHeight();
        int y = topLift + (availableHeight - totalHeight) / 2 + metrics.getAscent();
        for (String line : lines) {
            int textWidth = metrics.stringWidth(line);
            int x = (availableWidth - textWidth) / 2;
            g2.drawString(line, x, y);
            y += metrics.getHeight();
        }
    }

    private void drawBottomText(Graphics2D g2, String text, int availableWidth, int availableHeight, int topLift) {
        int fontSize = Math.max(9, Math.min(12, availableWidth / 9));
        g2.setFont(new Font("Dialog", Font.PLAIN, fontSize));
        g2.setColor(dimmed ? DIM_TEXT_COLOR : TEXT_COLOR);
        FontMetrics metrics = g2.getFontMetrics();
        String safeText = fitText(text, metrics, availableWidth - 16);
        int textWidth = metrics.stringWidth(safeText);
        int x = (availableWidth - textWidth) / 2;
        int y = topLift + availableHeight - Math.max(8, fontSize);
        g2.drawString(safeText, x, y);
    }

    private static String fitText(String text, FontMetrics metrics, int maxWidth) {
        if (metrics.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int end = text.length();
        while (end > 1 && metrics.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, Math.max(1, end)) + ellipsis;
    }
}
