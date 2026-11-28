
package musicplayer;

import javax.swing.*;
import java.awt.*;

public class WelcomeScreen extends JFrame {

    public WelcomeScreen() {

        setTitle("MusicVerse");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(35, 5, 75));

        // Load MusicVerse logo image
        ImageIcon originalIcon = new ImageIcon(
                getClass().getResource(
                        "/musicplayer/images/musicverse_logo.png"
                )
        );

        Image scaledImage = originalIcon.getImage()
                .getScaledInstance(1000, 333, Image.SCALE_SMOOTH);

        JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));

        mainPanel.add(logoLabel, BorderLayout.CENTER);

        // Open MusicPlayer button
        JButton openButton = new JButton("OPEN MUSICVERSE");

        openButton.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        openButton.setForeground(Color.WHITE);
        openButton.setBackground(new Color(190, 45, 190));
        openButton.setFocusPainted(false);
        openButton.setBorderPainted(false);
        openButton.setPreferredSize(new Dimension(240, 55));
        openButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        openButton.addActionListener(e -> {
            new MusicPlayer().setVisible(true);
            dispose();
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(35, 5, 75));
        buttonPanel.add(openButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new WelcomeScreen();
        });
    }
}
