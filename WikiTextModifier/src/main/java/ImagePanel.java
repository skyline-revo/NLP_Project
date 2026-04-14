import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import java.net.URL;

public class ImagePanel extends JPanel {

    private Image backgroundImage;

    public ImagePanel(String resourcePath) {

        URL imageUrl = getClass().getResource(resourcePath);
        if (imageUrl != null) {
            this.backgroundImage = new ImageIcon(imageUrl).getImage();
        } else {
            System.err.println("Resource not found: " + resourcePath);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {

            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}