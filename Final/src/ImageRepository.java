import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ImageRepository {

    private final Path imageDirectory;
    private final Map<String, BufferedImage> cache = new HashMap<>();

    public ImageRepository() {
        imageDirectory = locateImageDirectory();
    }

    public BufferedImage cardFace(Card card) {
        return load(card.imageName());
    }

    public BufferedImage cardBack(boolean activePile) {
        return load(activePile ? "card_red.png" : "card_blue.png");
    }

    public BufferedImage backgroundImage() {
        return load("Background.jpg");
    }

    private BufferedImage load(String fileName) {
        return cache.computeIfAbsent(fileName, this::readOrFallback);
    }

    private BufferedImage readOrFallback(String fileName) {
        Path imagePath = imageDirectory.resolve(fileName);
        try {
            return ImageIO.read(imagePath.toFile());
        } catch (IOException exception) {
            return fallbackImage(fileName);
        }
    }

    private static Path locateImageDirectory() {
        Path currentDirectory = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        List<Path> candidates = List.of(
                currentDirectory.resolve("img"),
                currentDirectory.resolve("Final").resolve("img"),
                currentDirectory.resolve("Card-Game").resolve("Final").resolve("img")
        );

        for (Path candidate : candidates) {
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
        }

        Path cursor = currentDirectory;
        while (cursor != null) {
            Path sibling = cursor.resolve("Final").resolve("img");
            if (Files.isDirectory(sibling)) {
                return sibling;
            }
            Path direct = cursor.resolve("img");
            if (Files.isDirectory(direct)) {
                return direct;
            }
            cursor = cursor.getParent();
        }

        throw new IllegalStateException("Unable to locate the img directory.");
    }

    private static BufferedImage fallbackImage(String label) {
        BufferedImage image = new BufferedImage(220, 320, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(248, 240, 231));
            graphics.fillRoundRect(0, 0, image.getWidth(), image.getHeight(), 28, 28);
            graphics.setColor(new Color(42, 48, 66));
            graphics.setStroke(new BasicStroke(4f));
            graphics.drawRoundRect(2, 2, image.getWidth() - 4, image.getHeight() - 4, 28, 28);

            graphics.setColor(new Color(42, 48, 66));
            graphics.setFont(new Font("Dialog", Font.BOLD, 24));
            drawCentered(graphics, shorten(label), image.getWidth(), image.getHeight());
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static String shorten(String label) {
        if (label.endsWith(".png")) {
            return label.substring(0, label.length() - 4);
        }
        return label;
    }

    private static void drawCentered(Graphics2D graphics, String text, int width, int height) {
        FontMetrics metrics = graphics.getFontMetrics();
        int textWidth = metrics.stringWidth(text);
        int x = (width - textWidth) / 2;
        int y = (height - metrics.getHeight()) / 2 + metrics.getAscent();
        graphics.drawString(text, x, y);
    }
}
