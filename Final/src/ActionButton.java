import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings("serial")
public final class ActionButton extends JButton {

    public enum Style {
        PRIMARY,
        GHOST
    }

    private final Style style;
    private boolean hovered;
    private boolean pressed;

    public ActionButton(String text, Style style) {
        super(text);
        this.style = style;

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("Dialog", Font.BOLD, 13));
        setForeground(Color.WHITE);
        setBorder(new EmptyBorder(6, 11, 6, 11));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent event) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent event) {
                pressed = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int lift = hovered && !pressed ? 1 : 0;
            int shadowY = pressed ? 2 : 3;
            int arc = 14;

            g2.setColor(style == Style.PRIMARY ? new Color(0, 0, 0, 88) : new Color(0, 0, 0, 64));
            g2.fillRoundRect(1, shadowY, getWidth() - 2, getHeight() - shadowY - 1, arc, arc);

            g2.setPaint(backgroundPaint());
            g2.fillRoundRect(0, lift, getWidth() - 1, getHeight() - shadowY, arc, arc);
            g2.setColor(borderColor());
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(0, lift, getWidth() - 2, getHeight() - shadowY - 1, arc, arc);
        } finally {
            g2.dispose();
        }

        setForeground(textColor());
        super.paintComponent(graphics);
    }

    private Paint backgroundPaint() {
        if (style == Style.GHOST) {
            Color base = hovered ? new Color(247, 199, 88, 34) : new Color(255, 255, 255, 14);
            Color end = pressed ? new Color(255, 255, 255, 18) : new Color(255, 255, 255, 8);
            return new GradientPaint(0, 0, base, 0, getHeight(), end);
        }

        Color start = hovered ? new Color(244, 188, 86) : new Color(216, 144, 58);
        Color end = pressed ? new Color(144, 81, 32) : new Color(176, 104, 38);
        return new GradientPaint(0, 0, start, 0, getHeight(), end);
    }

    private Color borderColor() {
        if (style == Style.GHOST) {
            return hovered ? new Color(244, 195, 88, 150) : new Color(255, 238, 196, 42);
        }
        return hovered ? new Color(255, 226, 154, 210) : new Color(255, 214, 132, 146);
    }

    private Color textColor() {
        if (style == Style.GHOST) {
            return hovered ? new Color(255, 255, 255) : new Color(235, 240, 244);
        }
        return Color.WHITE;
    }
}
