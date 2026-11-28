
package musicplayer;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import javax.sound.sampled.FloatControl;
import javax.swing.ImageIcon;

public class MusicPlayer extends JFrame {

    // Colour palette
    private final Color DARK_PURPLE = new Color(55, 25, 105);
    private final Color PURPLE = new Color(119, 72, 190);
    private final Color PINK = new Color(240, 55, 155);
    private final Color LIGHT_PINK = new Color(255, 210, 240);
    private final Color LAVENDER = new Color(239, 220, 255);
    private final Color TEXT_DARK = new Color(45, 20, 85);

    // GUI components
    private JPanel mainPanel;
    private JPanel sidebar;
    private JPanel songList;
    // Audio playback variables
    private Clip audioClip;
    private int currentSongIndex = -1;
    private JLabel currentPlayIcon;
    private JPanel contentPanel;
    private JPanel playlistsPage;
    private JPanel playlistDetailsPage;
    private String searchQuery = "";
    
    // Bottom music player controls
    private JPanel playbackPanel;

    private JLabel nowPlayingTitle;
    private JLabel nowPlayingArtist;
    private JLabel currentTimeLabel;
    private JLabel totalTimeLabel;

    private JButton bottomPlayButton;
    private JButton shuffleButton;
    private JButton repeatButton;

    private JSlider progressSlider;
    private JSlider volumeSlider;

    private javax.swing.Timer playbackTimer;

    private boolean isSeeking = false;
    private boolean shuffleEnabled = false;
    private boolean repeatEnabled = false;
    
    private int previousVolume = 75;
    private boolean isMuted = false;
    
    private boolean songEndHandled = false;
   
    // Stores imported music files
    private ArrayList<File> musicFiles = new ArrayList<>();
    
    private CardLayout cardLayout;

    private ArrayList<File> recentlyPlayed = new ArrayList<>();

    private java.util.LinkedHashMap<String, ArrayList<File>> playlists = new java.util.LinkedHashMap<>();
    
    private ArrayList<File> favoriteSongs = new ArrayList<>();
    
    private java.util.HashMap<File, JLabel> songPlayIcons = new java.util.HashMap<>();
    
    private java.util.HashMap<File, JLabel> songHeartIcons = new java.util.HashMap<>();

    // Constructor
    public MusicPlayer() {

        setTitle("MuSicVerse");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout());
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        createTopBar();
        createSidebar();
        createMusicLibrary();

        createPlaybackBar();

        setContentPane(mainPanel);
    }

    // =========================
    // TOP BAR
    // =========================

    
    private void createTopBar() {

        JPanel topBar = new JPanel(new BorderLayout());

        topBar.setPreferredSize(new Dimension(1200, 60));
        topBar.setBackground(new Color(250, 225, 250));
        topBar.setBorder(new EmptyBorder(0, 25, 0, 25));

        // Application logo
        JLabel logo = new JLabel("♫  MuSicVerse");

        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setForeground(DARK_PURPLE);
            

        
        // Menu bar
        JMenuBar menuBar = new JMenuBar();

        menuBar.setOpaque(false);
        menuBar.setBorderPainted(false);

        // =====================
        // FILE MENU
        // =====================

        JMenu fileMenu = new JMenu("File");

        JMenuItem openItem = new JMenuItem("Open Music Files");

        openItem.addActionListener(e -> openMusicFiles());

        JMenuItem exitItem = new JMenuItem("Exit");

        exitItem.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit MusicPlayer?",
                    "Exit MusicPlayer",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // =====================
        // EDIT MENU
        // =====================

        JMenu editMenu = new JMenu("Edit");

        JMenuItem clearItem = new JMenuItem("Clear Music Library");

        clearItem.addActionListener(e -> {

            if (musicFiles.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Your music library is already empty."
                );

            } else {

                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Do you want to remove all songs from your library?",
                        "Clear Music Library",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {

                    // Stop the currently playing song
                    if (audioClip != null) {
                        audioClip.stop();
                        audioClip.close();
                        audioClip = null;
                    }

                    // Reset the selected song
                    currentSongIndex = -1;

                    // Reset the play icon
                    if (currentPlayIcon != null) {
                        currentPlayIcon.setText("▶");
                        currentPlayIcon = null;
                    }

                    // Clear the music library
                    musicFiles.clear();
                    recentlyPlayed.clear();

                    // Refresh the song list
                    refreshSongList();

                    JOptionPane.showMessageDialog(
                            this,
                            "Music library cleared successfully."
                    );
                }
            }
        });

        editMenu.add(clearItem);

        // =====================
        // VIEW MENU
        // =====================

        JMenu viewMenu = new JMenu("View");

        JMenuItem refreshItem = new JMenuItem("Refresh Music Library");

        refreshItem.addActionListener(e -> refreshSongList());

        viewMenu.add(refreshItem);

        // =====================
        // HELP MENU
        // =====================

        JMenu helpMenu = new JMenu("Help");

        JMenuItem aboutItem = new JMenuItem("About MusicPlayer");

        aboutItem.addActionListener(e -> {

            JOptionPane.showMessageDialog(
                    this,
                    "MusicPlayer\n\n"
                    + "A Java Swing Desktop Music Player.\n"
                    + "Developed as a B.Tech project.\n\n"
                    + "Version 1.0",
                    "About MusicPlayer",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        helpMenu.add(aboutItem);

        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);

        // Add components to top bar
        topBar.add(logo, BorderLayout.WEST);
        topBar.add(menuBar, BorderLayout.CENTER);

        mainPanel.add(topBar, BorderLayout.NORTH);
    }


    // =========================
    // SIDEBAR
    // =========================

    private void createSidebar() {

        sidebar = new GradientPanel(
                DARK_PURPLE,
                new Color(120, 45, 165)
        );

        sidebar.setPreferredSize(new Dimension(240, 650));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(35, 15, 20, 15));

        addSidebarButton("♫    All Songs", "ALL");
        addSidebarButton("☷    Playlists", "PLAYLISTS");
        addSidebarButton("◷    Recently Played", "RECENT");

        sidebar.add(Box.createVerticalStrut(30));

        JPanel separator = new JPanel();
        separator.setMaximumSize(new Dimension(210, 1));
        separator.setBackground(new Color(190, 140, 220));

        sidebar.add(separator);
        sidebar.add(Box.createVerticalStrut(30));

        // Open Music Files button
        JButton openButton = new JButton("▱    Open Music Files");

        openButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        openButton.setForeground(Color.WHITE);
        openButton.setBackground(new Color(100, 55, 150));
        openButton.setFocusPainted(false);

        openButton.setBorder(BorderFactory.createLineBorder(
                new Color(205, 150, 255), 2
        ));

        openButton.setMaximumSize(new Dimension(210, 55));
        openButton.setPreferredSize(new Dimension(210, 55));
        openButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Connect button to file chooser
        openButton.addActionListener(e -> openMusicFiles());

        sidebar.add(openButton);

        sidebar.add(Box.createVerticalGlue());

        JLabel decoration = new JLabel("♫     ♬");
        decoration.setFont(new Font("SansSerif", Font.BOLD, 45));
        decoration.setForeground(new Color(220, 120, 255));
        decoration.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(decoration);

        mainPanel.add(sidebar, BorderLayout.WEST);
    }

    private void addSidebarButton(String text, String page) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.PLAIN, 17));
        button.setForeground(Color.WHITE);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setBackground(page.equals("ALL")
                ? new Color(225, 75, 165)
                : new Color(80, 35, 130));

        button.setMaximumSize(new Dimension(210, 55));
        button.setPreferredSize(new Dimension(210, 55));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.addActionListener(e -> {

            if (page.equals("ALL")) {
                cardLayout.show(contentPanel, "ALL");
            } else if (page.equals("PLAYLISTS")) {
                showPlaylists();
            } else if (page.equals("RECENT")) {
                showRecentlyPlayed();
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(12));
    }

    // =========================
    // MUSIC LIBRARY
    // =========================

    private void createMusicLibrary() {

        JPanel libraryPanel = new GradientPanel(
                new Color(255, 225, 250),
                new Color(230, 205, 255)
        );

        libraryPanel.setLayout(new BorderLayout(15, 20));
        libraryPanel.setBorder(new EmptyBorder(30, 25, 25, 25));

        // Heading
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("♫  My Music Library");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(DARK_PURPLE);

        JLabel subtitle = new JLabel(
                "Play • Manage • Enjoy Your Music"
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 17));
        subtitle.setForeground(TEXT_DARK);

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        // Search field
        JPanel searchPanel = new RoundedPanel(Color.WHITE, 25);

        searchPanel.setLayout(new BorderLayout(8, 0));
        searchPanel.setBorder(new EmptyBorder(8, 15, 8, 15));
        searchPanel.setPreferredSize(new Dimension(260, 48));

        JLabel searchIcon = new JLabel("⌕");
        searchIcon.setFont(new Font("SansSerif", Font.BOLD, 25));
        searchIcon.setForeground(DARK_PURPLE);

        JTextField searchField = new JTextField("Search songs...");
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        searchField.setForeground(new Color(130, 110, 150));
        searchField.setBorder(null);
        searchField.setOpaque(false);

        searchField.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                if (searchField.getText().equals("Search songs...")) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_DARK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {

                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search songs...");
                    searchField.setForeground(
                            new Color(130, 110, 150)
                    );
                }
            }
        });
        
        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

            private void updateSearch() {

                String text = searchField.getText().trim();

                if (text.equals("Search songs...")) {
                    searchQuery = "";
                } else {
                    searchQuery = text.toLowerCase();
                }

                refreshSongList();
            }

            @Override
            public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateSearch();
            }

            @Override
            public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateSearch();
            }

            @Override
            public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                updateSearch();
            }
        });

        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        header.add(heading, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);

        libraryPanel.add(header, BorderLayout.NORTH);

        // Song table container
        JPanel songContainer = new JPanel(new BorderLayout());
        songContainer.setBackground(new Color(255, 250, 255));
        songContainer.setBorder(new EmptyBorder(15, 12, 15, 12));

        JPanel tableHeader = new JPanel(new GridLayout(1, 6));
        tableHeader.setBackground(PURPLE);
        tableHeader.setPreferredSize(new Dimension(700, 48));

        addTableHeading(tableHeader, "#");
        addTableHeading(tableHeader, "");
        addTableHeading(tableHeader, "Song Name");
        addTableHeading(tableHeader, "Artist");
        addTableHeading(tableHeader, "Duration");
        addTableHeading(tableHeader, "");

        songContainer.add(tableHeader, BorderLayout.NORTH);

        // Song list
        songList = new JPanel();
        songList.setLayout(new BoxLayout(songList, BoxLayout.Y_AXIS));
        songList.setBackground(Color.WHITE);

        JLabel emptyMessage = new JLabel(
                "No songs added yet. Click Open Music Files to begin."
        );

        emptyMessage.setFont(new Font("SansSerif", Font.PLAIN, 15));
        emptyMessage.setForeground(TEXT_DARK);
        emptyMessage.setBorder(new EmptyBorder(25, 20, 25, 20));

        songList.add(emptyMessage);

        JScrollPane scrollPane = new JScrollPane(songList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);

        songContainer.add(scrollPane, BorderLayout.CENTER);

        libraryPanel.add(songContainer, BorderLayout.CENTER);

        contentPanel.add(libraryPanel, "ALL");
        mainPanel.add(contentPanel, BorderLayout.CENTER);
    }

    // =========================
    // OPEN MUSIC FILES
    // =========================

    private void openMusicFiles() {

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Select Music Files");
        fileChooser.setMultiSelectionEnabled(true);

        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(
                        "Audio Files (MP3, M4A, WAV, AIFF, AU)",
                        "mp3", "m4a", "wav", "aiff", "aif", "au"
                );

        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File[] selectedFiles = fileChooser.getSelectedFiles();

            for (File file : selectedFiles) {

                boolean alreadyExists = false;

                for (File existingFile : musicFiles) {

                    if (existingFile.getAbsolutePath()
                            .equals(file.getAbsolutePath())) {

                        alreadyExists = true;
                        break;
                    }
                }

                if (!alreadyExists) {
                    musicFiles.add(file);
                }
            }

            refreshSongList();
        }
    }

    // =========================
    // REFRESH SONG LIST
    // =========================
    

    
    private void refreshSongList() {

        songList.removeAll();
        songPlayIcons.clear();

        int number = 1;

        for (File file : musicFiles) {

            String songName = file.getName();

            // Remove file extension
            int dotIndex = songName.lastIndexOf(".");

            if (dotIndex > 0) {
                songName = songName.substring(0, dotIndex);
            }

            // Filter songs according to search text
            if (!songName.toLowerCase().contains(searchQuery)) {
                continue;
            }

            String duration = getSongDuration(file);

            String[] song = {
                songName,
                "Unknown Artist",
                duration
            };

            addSongRow(songList, song, number);

            number++;
        }

        // Display message if no matching songs are found
        if (number == 1) {

            JLabel message = new JLabel(
                    musicFiles.isEmpty()
                            ? "No songs added yet. Click Open Music Files to begin."
                            : "No songs found."
            );

            message.setFont(new Font("SansSerif", Font.PLAIN, 15));
            message.setForeground(TEXT_DARK);
            message.setBorder(new EmptyBorder(25, 20, 25, 20));

            songList.add(message);
        }

        songList.revalidate();
        songList.repaint();
    }

    
    // =========================
    // PLAY MUSIC
    // =========================

    
    private void playSong(int songIndex, JLabel clickedIcon) {

        if (songIndex < 0 || songIndex >= musicFiles.size()) {
            return;
        }

        File selectedFile = musicFiles.get(songIndex);

        try {

            // Reset the previous song's icon
            if (currentPlayIcon != null) {
                currentPlayIcon.setText("▶");
            }

            // Stop previous audio
            if (audioClip != null) {
                audioClip.stop();
                
                audioClip.close();
            }

            // Load selected WAV file
            AudioInputStream audioStream =
                    AudioSystem.getAudioInputStream(selectedFile);

            audioClip = AudioSystem.getClip();
            audioClip.open(audioStream);

            audioStream.close();
            
            

            songEndHandled = false;
            updateVolume();

            // Start playing
            audioClip.start();

            currentSongIndex = songIndex;
            File playedFile = musicFiles.get(songIndex);

            recentlyPlayed.remove(playedFile);
            recentlyPlayed.add(0, playedFile);

            // Change icon to Pause
            // Get the actual play button from the library
            currentPlayIcon = clickedIcon;
            currentPlayIcon.setText("Ⅱ");

            updatePlaybackButtons(true);

            // Update bottom player information
            String title = selectedFile.getName();

            int dotIndex = title.lastIndexOf(".");
            if (dotIndex > 0) {
                title = title.substring(0, dotIndex);
            }

            nowPlayingTitle.setText("♫  " + title);
            nowPlayingArtist.setText("Unknown Artist");

            bottomPlayButton.setText("Ⅱ");

            progressSlider.setValue(0);
            currentTimeLabel.setText("00:00");

            totalTimeLabel.setText(
                    formatTime(audioClip.getMicrosecondLength() / 1000000)
            );
            
            System.out.println(
                    "Now playing: " + selectedFile.getName()
            );

        } catch (UnsupportedAudioFileException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unsupported audio format. Please select a compatible WAV file."
            );

        } catch (IOException | LineUnavailableException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to play this song: " + e.getMessage()
            );
        }
    }
    // =========================
    // TABLE HEADINGS
    // =========================

    private void addTableHeading(JPanel panel, String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(Color.WHITE);

        panel.add(label);
    }

    // =========================
    // SONG ROWS
    // =========================

    private void addSongRow(
            JPanel songList,
            String[] song,
            int number
    ) {

        JPanel row = new JPanel(new GridLayout(1, 6));

        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        row.setPreferredSize(new Dimension(700, 58));

        row.setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, LIGHT_PINK
        ));

        JLabel songNumber = new JLabel(
                String.valueOf(number),
                SwingConstants.CENTER
        );

        JLabel playIcon = new JLabel("▶", SwingConstants.CENTER);
        
        songPlayIcons.put(musicFiles.get(number - 1), playIcon);

        playIcon.setForeground(PINK);
        playIcon.setFont(new Font("SansSerif", Font.BOLD, 17));

        playIcon.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        
        playIcon.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int selectedIndex = number - 1;

                // Check if this is the currently selected song
                if (currentSongIndex == selectedIndex
                        && audioClip != null) {

                    // If song is playing, pause it
                    if (audioClip.isRunning()) {

                        audioClip.stop();
                        updatePlaybackButtons(false);

                    } else {

                        // If song has finished, start from beginning
                        if (audioClip.getFramePosition()
                                >= audioClip.getFrameLength()) {

                            audioClip.setFramePosition(0);
                        }

                        // Resume playback
                        audioClip.start();
                        updatePlaybackButtons(true);
                    }

                } else {

                    // Play a different song
                    playSong(selectedIndex, playIcon);
                }
                
                currentPlayIcon = playIcon;
            }
        });


        JLabel songName = new JLabel(song[0], SwingConstants.CENTER);
        songName.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel artist = new JLabel(song[1], SwingConstants.CENTER);
        JLabel duration = new JLabel(song[2], SwingConstants.CENTER);

        // Get the actual song file
        File currentFile = musicFiles.get(number - 1);

        // Favourite icon
        JLabel heart = new JLabel(
                favoriteSongs.contains(currentFile) ? "♥" : "♡",
                SwingConstants.CENTER
        );
        
        songHeartIcons.put(currentFile, heart);

        heart.setFont(new Font("SansSerif", Font.PLAIN, 24));

        heart.setForeground(
                favoriteSongs.contains(currentFile) ? PINK : PURPLE
        );

        heart.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        // Favourite click action
        heart.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (favoriteSongs.contains(currentFile)) {

                    favoriteSongs.remove(currentFile);

                    heart.setText("♡");
                    heart.setForeground(PURPLE);

                } else {

                    favoriteSongs.add(currentFile);

                    heart.setText("♥");
                    heart.setForeground(PINK);
                }
            }
        });

        songNumber.setForeground(TEXT_DARK);
        songName.setForeground(TEXT_DARK);
        artist.setForeground(TEXT_DARK);
        duration.setForeground(TEXT_DARK);

        row.add(songNumber);
        row.add(playIcon);
        row.add(songName);
        row.add(artist);
        row.add(duration);
        row.add(heart);

        songList.add(row);
    }

    // =========================
    // ROUNDED PANEL
    // =========================

    class RoundedPanel extends JPanel {

        private Color backgroundColor;
        private int radius;

        public RoundedPanel(Color color, int radius) {

            this.backgroundColor = color;
            this.radius = radius;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(backgroundColor);

            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(),
                    radius, radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // =========================
    // GRADIENT PANEL
    // =========================

    class GradientPanel extends JPanel {

        private Color color1;
        private Color color2;

        public GradientPanel(Color color1, Color color2) {

            this.color1 = color1;
            this.color2 = color2;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            GradientPaint gradient = new GradientPaint(
                    0, 0, color1,
                    getWidth(), getHeight(), color2
            );

            g2.setPaint(gradient);

            g2.fillRect(
                    0, 0, getWidth(), getHeight()
            );

            g2.dispose();
        }
    }
    
    private void showRecentlyPlayed() {

        JPanel panel = new GradientPanel(
                new Color(255, 225, 250),
                new Color(230, 205, 255)
        );

        panel.setLayout(new BorderLayout(15, 20));
        panel.setBorder(new EmptyBorder(30, 25, 25, 25));

        JLabel heading = new JLabel("◷  Recently Played");
        heading.setFont(new Font("SansSerif", Font.BOLD, 30));
        heading.setForeground(DARK_PURPLE);

        panel.add(heading, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);

        for (File file : recentlyPlayed) {

            JLabel song = new JLabel(file.getName());
            song.setFont(new Font("SansSerif", Font.PLAIN, 16));
            song.setBorder(new EmptyBorder(12, 15, 12, 15));

            list.add(song);
        }

        if (recentlyPlayed.isEmpty()) {
            list.add(new JLabel("No recently played songs yet."));
        }

        panel.add(new JScrollPane(list), BorderLayout.CENTER);

        contentPanel.add(panel, "RECENT");
        cardLayout.show(contentPanel, "RECENT");
    }
    
    private void showPlaylists() {

        JPanel panel = new GradientPanel(
                new Color(255, 225, 250),
                new Color(230, 205, 255)
        );

        panel.setLayout(new BorderLayout(15, 20));
        panel.setBorder(new EmptyBorder(30, 25, 25, 25));

        JLabel heading = new JLabel("☷  My Playlists");
        heading.setFont(new Font("SansSerif", Font.BOLD, 30));
        heading.setForeground(DARK_PURPLE);

        JButton createButton = new JButton("＋ Create Playlist");

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(createButton, BorderLayout.EAST);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);
        list.setBorder(new EmptyBorder(10, 10, 10, 10));

        if (playlists.isEmpty()) {
            JLabel emptyLabel = new JLabel("No playlists created yet.");
            emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
            list.add(emptyLabel);
        }
        
        // Keep Liked Songs connected to the favourite collection
        playlists.put("♥ Liked Songs", favoriteSongs);

//        for (String name : playlists.keySet()) {
//
//            JButton playlistButton = new JButton(
//                    name + "  (" + playlists.get(name).size() + " songs)"
//            );
//
//            playlistButton.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//            playlistButton.addActionListener(e -> {
//                showPlaylistDetails(name);
//            });
//
//            list.add(playlistButton);
//            list.add(Box.createVerticalStrut(10));
//        }

        
        for (String name : new ArrayList<>(playlists.keySet())) {

            JPanel playlistRow = new JPanel(new BorderLayout(10, 0));
            playlistRow.setBackground(Color.WHITE);

            JButton playlistButton = new JButton(
                    name + "  (" + playlists.get(name).size() + " songs)"
            );

            playlistButton.addActionListener(e -> {
                showPlaylistDetails(name);
            });

            playlistRow.add(playlistButton, BorderLayout.CENTER);

            // Delete option for custom playlists only
            if (!name.equals("♥ Liked Songs")) {

                JButton deleteButton = new JButton("Delete");
                deleteButton.setForeground(Color.RED);

                deleteButton.addActionListener(e -> {

                    int choice = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to delete \"" + name + "\"?",
                            "Delete Playlist",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (choice == JOptionPane.YES_OPTION) {

                        playlists.remove(name);

                        showPlaylists();
                    }
                });

                playlistRow.add(deleteButton, BorderLayout.EAST);
            }

            playlistRow.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 45)
            );

            list.add(playlistRow);
            list.add(Box.createVerticalStrut(10));
        }


        createButton.addActionListener(e -> {

            String name = JOptionPane.showInputDialog(
                    this, "Enter playlist name:"
            );

            if (name != null && !name.trim().isEmpty()) {

                name = name.trim();

                if (playlists.containsKey(name)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "A playlist with this name already exists."
                    );
                    return;
                }

                playlists.put(name, new ArrayList<>());

                addSongsToPlaylist(name);

                showPlaylists();
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);

        if (playlistsPage != null) {
            contentPanel.remove(playlistsPage);
        }

        if (playlistDetailsPage != null) {
            contentPanel.remove(playlistDetailsPage);
            playlistDetailsPage = null;
        }

        playlistsPage = panel;

        contentPanel.add(panel, "PLAYLISTS");
        cardLayout.show(contentPanel, "PLAYLISTS");

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void addSongsToPlaylist(String playlistName) {

        if (musicFiles.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please import music files first."
            );
            return;
        }

        String[] songNames = musicFiles.stream()
                .map(File::getName)
                .toArray(String[]::new);

        JList<String> songList = new JList<>(songNames);

        songList.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(songList);
        scrollPane.setPreferredSize(new Dimension(350, 250));

        int choice = JOptionPane.showConfirmDialog(
                this,
                scrollPane,
                "Select Songs for " + playlistName,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {

            ArrayList<File> selectedSongs = playlists.get(playlistName);

            for (int index : songList.getSelectedIndices()) {

                File selectedFile = musicFiles.get(index);

                if (!selectedSongs.contains(selectedFile)) {
                    selectedSongs.add(selectedFile);
                }
            }
            
            // Refresh All Songs hearts when adding to Liked Songs
            if (playlistName.equals("♥ Liked Songs")) {
                refreshSongList();
            }
        }
    }
    
    private void showPlaylistDetails(String playlistName) {

        JPanel panel = new GradientPanel(
                new Color(255, 225, 250),
                new Color(230, 205, 255)
        );

        panel.setLayout(new BorderLayout(15, 20));
        panel.setBorder(new EmptyBorder(30, 25, 25, 25));

        JLabel heading = new JLabel("♫  " + playlistName);
        heading.setFont(new Font("SansSerif", Font.BOLD, 30));
        heading.setForeground(DARK_PURPLE);

        JButton backButton = new JButton("← Playlists");
        JButton addButton = new JButton("＋ Add Songs");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        buttons.add(backButton);
        buttons.add(addButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(buttons, BorderLayout.EAST);

        JPanel songsPanel = new JPanel();
        songsPanel.setLayout(new BoxLayout(songsPanel, BoxLayout.Y_AXIS));
        songsPanel.setBackground(Color.WHITE);
        songsPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        ArrayList<File> songs = playlists.get(playlistName);

        if (songs.isEmpty()) {

            JLabel emptyLabel = new JLabel("No songs in this playlist.");
            emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
            songsPanel.add(emptyLabel);

        } else {

            
                int number = 1;

                for (File file : songs) {

                    JPanel songRow = new JPanel(new BorderLayout(15, 0));
                    songRow.setBackground(Color.WHITE);
                    songRow.setBorder(new EmptyBorder(8, 12, 8, 12));

                    // Song name
                    JLabel songName = new JLabel(
                            number + ".   " + file.getName()
                    );

                    songName.setFont(
                            new Font("SansSerif", Font.PLAIN, 15)
                    );

                    // Visible play/pause icon
                    JLabel playIcon = new JLabel("▶", SwingConstants.CENTER);
                    playIcon.setFont(new Font("SansSerif", Font.BOLD, 18));
                    playIcon.setForeground(PINK);
                    playIcon.setCursor(
                            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    );

                    playIcon.addMouseListener(new MouseAdapter() {

                        @Override
                        public void mouseClicked(MouseEvent e) {

                            int index = musicFiles.indexOf(file);

                            if (index == -1) {
                                JOptionPane.showMessageDialog( MusicPlayer.this,"This song is no longer in your music library.");
                                return;
                            }
                            
                            // Same song: pause or resume
                            if (currentSongIndex == index && audioClip != null) {

                                if (audioClip.isRunning()) {
                                    audioClip.stop();
                                    playIcon.setText("▶");
                                    updatePlaybackButtons(false);

                                } else {

                                    if (audioClip.getFramePosition() >= audioClip.getFrameLength()) {
                                        audioClip.setFramePosition(0);
                                    }

                                    audioClip.start();
                                    playIcon.setText("Ⅱ");
                                    updatePlaybackButtons(true);
                                }
                                
                                currentPlayIcon = playIcon;

                            }                     
                            else {

                                // Play a different song
                                playSong(index, playIcon);
                            }
                        }
                    });

                    // Remove button
                    JButton removeButton = new JButton("Remove");
                    removeButton.setFont(new Font("SansSerif", Font.PLAIN, 12));

//                    removeButton.addActionListener(e -> {
//                        songs.remove(file);
//                        showPlaylistDetails(playlistName);
//                    });
                    removeButton.addActionListener(e -> {

                        songs.remove(file);

                        // Update the heart icon if removing from Liked Songs
                        if (playlistName.equals("♥ Liked Songs")) {

                            JLabel heart = songHeartIcons.get(file);

                            if (heart != null) {
                                heart.setText("♡");
                                heart.setForeground(PURPLE);
                            }
                        }

                        showPlaylistDetails(playlistName);
                    });

                    JPanel actions = new JPanel(
                            new FlowLayout(FlowLayout.RIGHT, 15, 0)
                    );
                    actions.setOpaque(false);
                    actions.add(playIcon);
                    actions.add(removeButton);

                    songRow.add(songName, BorderLayout.CENTER);
                    songRow.add(actions, BorderLayout.EAST);

                    // Keep every song row compact
                    songRow.setPreferredSize(new Dimension(750, 55));
                    songRow.setMaximumSize(
                            new Dimension(Integer.MAX_VALUE, 55)
                    );

                    songsPanel.add(songRow);
                    songsPanel.add(Box.createVerticalStrut(3));

                    number++;
                }

        }

        backButton.addActionListener(e -> showPlaylists());

        addButton.addActionListener(e -> {
            addSongsToPlaylist(playlistName);
            showPlaylistDetails(playlistName);
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(songsPanel), BorderLayout.CENTER);

        if (playlistDetailsPage != null) {
            contentPanel.remove(playlistDetailsPage);
        }

        playlistDetailsPage = panel;

        contentPanel.add(panel, "PLAYLIST_DETAILS");
        cardLayout.show(contentPanel, "PLAYLIST_DETAILS");

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private String getSongDuration(File file) {

        try (AudioInputStream audioStream =
                AudioSystem.getAudioInputStream(file)) {

            long frames = audioStream.getFrameLength();
            float frameRate = audioStream.getFormat().getFrameRate();

            if (frames <= 0 || frameRate <= 0) {
                return "--:--";
            }

            long totalSeconds = (long) (frames / frameRate);

            long minutes = totalSeconds / 60;
            long seconds = totalSeconds % 60;

            return String.format("%02d:%02d", minutes, seconds);

        } catch (UnsupportedAudioFileException | IOException e) {

            return "--:--";
        }
    }
    
    
    private void createPlaybackBar() {

        playbackPanel = new JPanel(new BorderLayout(15, 8));
        playbackPanel.setBackground(new Color(250, 225, 250));
        playbackPanel.setBorder(
                new EmptyBorder(12, 20, 12, 20)
        );

        // LEFT: Song information
        JPanel songInfo = new JPanel();
        songInfo.setLayout(new BoxLayout(songInfo, BoxLayout.Y_AXIS));
        songInfo.setOpaque(false);

        nowPlayingTitle = new JLabel("♫  No song playing");
        nowPlayingTitle.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );
        nowPlayingTitle.setForeground(DARK_PURPLE);

        nowPlayingArtist = new JLabel("Unknown Artist");
        nowPlayingArtist.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        nowPlayingArtist.setForeground(TEXT_DARK);

        songInfo.add(nowPlayingTitle);
        songInfo.add(Box.createVerticalStrut(4));
        songInfo.add(nowPlayingArtist);

        // CENTRE: Playback controls
        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 0)
        );
        controls.setOpaque(false);

        shuffleButton = new JButton("⤨");
        JButton previousButton = new JButton("|◀");

        bottomPlayButton = new JButton("▶");

        JButton nextButton = new JButton("▶|");
        repeatButton = new JButton("↻");

        JButton[] buttons = {
            shuffleButton,
            previousButton,
            bottomPlayButton,
            nextButton,
            repeatButton
        };

        for (JButton button : buttons) {
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setFont(new Font("SansSerif", Font.BOLD, 19));
            button.setForeground(DARK_PURPLE);
            button.setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );
        }

        bottomPlayButton.setText("▶");
        bottomPlayButton.setFont(
                new Font("SansSerif", Font.BOLD, 21)
        );
        bottomPlayButton.setForeground(Color.WHITE);
        bottomPlayButton.setBackground(PINK);
        bottomPlayButton.setOpaque(true);
        bottomPlayButton.setBorderPainted(false);

        shuffleButton.addActionListener(e -> {
            shuffleEnabled = !shuffleEnabled;

            shuffleButton.setForeground(
                    shuffleEnabled ? PINK : DARK_PURPLE
            );
        });

        repeatButton.addActionListener(e -> {
            repeatEnabled = !repeatEnabled;

            repeatButton.setForeground(
                    repeatEnabled ? PINK : DARK_PURPLE
            );
        });

        previousButton.addActionListener(e -> {
            if (!musicFiles.isEmpty()) {
                int index = currentSongIndex <= 0
                        ? musicFiles.size() - 1
                        : currentSongIndex - 1;

                playSong(index, new JLabel("Ⅱ"));
            }
        });

        nextButton.addActionListener(e -> {
            playNextSong();
        });

        bottomPlayButton.addActionListener(e -> toggleBottomPlayback());

        controls.add(shuffleButton);
        controls.add(previousButton);
        controls.add(bottomPlayButton);
        controls.add(nextButton);
        controls.add(repeatButton);

        // RIGHT: Volume
        JPanel volumePanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 5, 0)
        );
        volumePanel.setOpaque(false);

        JLabel volumeIcon = new JLabel("♫");
        volumeIcon.setForeground(DARK_PURPLE);

        volumeSlider = new JSlider(0, 100, 75);
        volumeSlider.setPreferredSize(new Dimension(100, 25));
        volumeSlider.setOpaque(false);

        volumeSlider.addChangeListener(e -> {

            updateVolume();

            if (volumeSlider.getValue() > 0) {
                isMuted = false;
                volumeIcon.setText("♫");
                previousVolume = volumeSlider.getValue();
            } else {
                isMuted = true;
                volumeIcon.setText("🔇");
            }
        });
        
        volumeIcon.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        volumeIcon.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (isMuted) {

                    volumeSlider.setValue(previousVolume);

                } else {

                    if (volumeSlider.getValue() > 0) {
                        previousVolume = volumeSlider.getValue();
                    }

                    volumeSlider.setValue(0);
                }
            }
        });

        volumePanel.add(volumeIcon);
        volumePanel.add(volumeSlider);

        // TOP ROW
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        topRow.add(songInfo, BorderLayout.WEST);
        topRow.add(controls, BorderLayout.CENTER);
        topRow.add(volumePanel, BorderLayout.EAST);

        // BOTTOM ROW: Progress
        currentTimeLabel = new JLabel("00:00");
        totalTimeLabel = new JLabel("00:00");

        currentTimeLabel.setForeground(TEXT_DARK);
        totalTimeLabel.setForeground(TEXT_DARK);

        progressSlider = new JSlider(0, 1000, 0);
        progressSlider.setOpaque(false);

        progressSlider.addChangeListener(e -> {

            if (progressSlider.getValueIsAdjusting()) {
                isSeeking = true;
                currentTimeLabel.setText(
                        formatTime(progressSlider.getValue() *
                                (audioClip != null
                                        ? audioClip.getMicrosecondLength() / 1000
                                        : 0) / 1000)
                );
            } else if (isSeeking) {
                seekSong();
                isSeeking = false;
            }
        });

        JPanel progressPanel = new JPanel(new BorderLayout(10, 0));
        progressPanel.setOpaque(false);

        progressPanel.add(currentTimeLabel, BorderLayout.WEST);
        progressPanel.add(progressSlider, BorderLayout.CENTER);
        progressPanel.add(totalTimeLabel, BorderLayout.EAST);

        // Add both rows
        JPanel playerContent = new JPanel(new BorderLayout(5, 8));
        playerContent.setOpaque(false);

        playerContent.add(topRow, BorderLayout.CENTER);
        playerContent.add(progressPanel, BorderLayout.SOUTH);

        playbackPanel.add(playerContent, BorderLayout.CENTER);

        // Fixed bottom position
        mainPanel.add(playbackPanel, BorderLayout.SOUTH);

        // Update progress every 500 milliseconds
        playbackTimer = new javax.swing.Timer(500, e -> updateProgress());
        playbackTimer.start();
    }
    
    

    private void toggleBottomPlayback() {

        if (audioClip == null) {
            return;
        }

        if (audioClip.isRunning()) {

            audioClip.stop();
            updatePlaybackButtons(false);

        } else {

            if (audioClip.getFramePosition()
                    >= audioClip.getFrameLength()) {

                audioClip.setFramePosition(0);
            }

            audioClip.start();
            updatePlaybackButtons(true);
        }
    }

    private void updateProgress() {

        if (audioClip == null) {
            return;
        }

        long position = audioClip.getMicrosecondPosition();
        long duration = audioClip.getMicrosecondLength();

        if (!isSeeking) {

            if (duration > 0) {
                int progress = (int) (
                        (position * 1000) / duration
                );

                progressSlider.setValue(progress);
            }

            currentTimeLabel.setText(
                    formatTime(position / 1000000)
            );
        }

        totalTimeLabel.setText(
                formatTime(duration / 1000000)
        );

        if (!audioClip.isRunning() && position >= duration && duration > 0 && !songEndHandled) {

            songEndHandled = true;

            if (repeatEnabled) {
                playSong(currentSongIndex, new JLabel("Ⅱ"));
            } else {
                playNextSong();
            }
        }
    }

    private void seekSong() {

        if (audioClip == null) {
            return;
        }

        long duration = audioClip.getMicrosecondLength();

        long newPosition = duration
                * progressSlider.getValue() / 1000;

        audioClip.setMicrosecondPosition(newPosition);
    }

    private String formatTime(long seconds) {

        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;

        return String.format(
                "%02d:%02d",
                minutes,
                remainingSeconds
        );
    }

    
    
    private void updateVolume() {

        if (audioClip == null) {
            return;
        }

        try {

            javax.sound.sampled.FloatControl volumeControl =
                    (javax.sound.sampled.FloatControl)
                    audioClip.getControl(
                            javax.sound.sampled.FloatControl.Type.MASTER_GAIN
                    );

            int volume = volumeSlider.getValue();

            float minimum = volumeControl.getMinimum();
            float maximum = volumeControl.getMaximum();

            float gain;

            if (volume == 0) {
                gain = minimum;
            } else {
                // Convert percentage volume into decibels
                gain = (float) (20.0 * Math.log10(volume / 100.0));
            }

            // Keep gain within the supported audio range
            gain = Math.max(minimum, Math.min(maximum, gain));

            volumeControl.setValue(gain);

        } catch (IllegalArgumentException e) {
            System.out.println("Volume control is not supported.");
        }
    }


    private void playNextSong() {
        if (musicFiles.isEmpty()) {
            return;
        }

        int nextIndex;

        if (shuffleEnabled && musicFiles.size() > 1) {
            do {
                nextIndex = (int) (Math.random() * musicFiles.size());
            } while (nextIndex == currentSongIndex);
        } else {
            nextIndex = (currentSongIndex + 1) % musicFiles.size();
        }

        JLabel nextIcon = songPlayIcons.get(musicFiles.get(nextIndex));

        if (nextIcon == null) {
            nextIcon = new JLabel("Ⅱ");
        }

        playSong(nextIndex, nextIcon);
    }

    private void updatePlaybackButtons(boolean playing) {

        String icon = playing ? "Ⅱ" : "▶";

        // Update bottom player button
        if (bottomPlayButton != null) {
            bottomPlayButton.setText(icon);
        }

        // Update currently playing song's library button
        if (currentPlayIcon != null) {
            currentPlayIcon.setText(icon);
        }
    }
    
    // =========================
    // MAIN METHOD
    // =========================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            MusicPlayer player = new MusicPlayer();
            player.setVisible(true);

        });
    }
}
