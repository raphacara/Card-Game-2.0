import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings("serial")
public final class ToggleChip extends JToggleButton {

    private boolean hovered;
    private boolean pressed;

    public ToggleChip() {
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFont(new Font("Dialog", Font.BOLD, 12));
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

            g2.setColor(new Color(0, 0, 0, isSelected() ? 66 : 48));
            g2.fillRoundRect(1, shadowY, getWidth() - 2, getHeight() - shadowY - 1, arc, arc);

            g2.setPaint(backgroundPaint());
            g2.fillRoundRect(0, lift, getWidth() - 1, getHeight() - shadowY, arc, arc);
            g2.setColor(borderColor());
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(0, lift, getWidth() - 2, getHeight() - shadowY - 1, arc, arc);

            g2.setColor(isSelected() ? new Color(28, 44, 32) : new Color(240, 232, 212));
            g2.fillOval(14, lift + (getHeight() - shadowY - 10) / 2, 10, 10);
        } finally {
            g2.dispose();
        }

        setForeground(isSelected() ? new Color(17, 39, 31) : Color.WHITE);
        super.paintComponent(graphics);
    }

    private Paint backgroundPaint() {
        if (isSelected()) {
            Color start = hovered ? new Color(247, 208, 109) : new Color(228, 176, 66);
            Color end = pressed ? new Color(144, 101, 35) : new Color(172, 124, 44);
            return new GradientPaint(0, 0, start, 0, getHeight(), end);
        }

        Color start = hovered ? new Color(247, 199, 88, 28) : new Color(255, 255, 255, 12);
        Color end = pressed ? new Color(255, 255, 255, 16) : new Color(255, 255, 255, 6);
        return new GradientPaint(0, 0, start, 0, getHeight(), end);
    }

    private Color borderColor() {
        if (isSelected()) {
            return hovered ? new Color(255, 224, 146, 220) : new Color(246, 202, 104, 168);
        }
        return hovered ? new Color(244, 195, 88, 140) : new Color(255, 238, 196, 38);
    }
}
