package com.sinag;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * OOP PRINCIPLE: INHERITANCE
 * SinagApp extends JFrame, inheriting window creation, sizing, borders,
 * title bar, and event-loop capabilities from Java Swing's JFrame class.
 */
public class SinagApp extends JFrame {

    // --- THEME PALETTE ---
    // OOP PRINCIPLE: ENCAPSULATION (Constants are declared private so external classes cannot alter UI colors)
    private static final Color NAVY_TOP      = new Color(8, 43, 82);
    private static final Color NAVY_BOTTOM   = new Color(4, 24, 52);
    private static final Color TEAL_PRIMARY  = new Color(13, 148, 136);
    private static final Color GREEN_ACTION  = new Color(22, 138, 68);
    private static final Color GREEN_HOVER   = new Color(16, 112, 54);
    private static final Color SOLAR_GOLD    = new Color(247, 194, 50);
    private static final Color SOLAR_GOLD_DK = new Color(224, 162, 22);
    private static final Color BG_CANVAS     = new Color(241, 246, 252);
    private static final Color SIDEBAR_BG    = new Color(235, 241, 246);
    private static final Color TEXT_MAIN     = new Color(24, 39, 63);
    private static final Color TEXT_MUTED    = new Color(92, 108, 132);
    private static final Color BORDER_LIGHT  = new Color(214, 224, 236);

    // --- CORE SERVICES & STATE ---
    // OOP PRINCIPLE: ENCAPSULATION & ABSTRACTION
    // Fields are 'private' to protect internal app state. 'Database' abstracts away raw SQL/JDBC queries.
    private final Database db = new Database();
    private final JPanel mainContentArea = new JPanel(new BorderLayout());
    private final List<NavPillButton> navButtons = new ArrayList<>();
    private String activeMenuKey = "Home";

    // --- QUIZ STATE ---
    // OOP PRINCIPLE: ENCAPSULATION (Quiz progress, score, timer, and streaks are hidden inside SinagApp)
    private List<QuizQuestion> quizQuestions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int quizScore = 0;
    private boolean hasAnswered = false;
    private Timer questionTimer;
    private int secondsLeft = 20;
    private int currentStreak = 0;
    private int bestStreak = 0;
    private boolean fiftyFiftyUsed = false;

    /**
     * FUNCTION: Main Application Constructor
     * Initializes the main JFrame window, attaches the left sidebar and top header,
     * wraps the center workspace in a rounded container, and loads the Home screen.
     */
    public SinagApp() {
        setTitle("SINAG – El Niño Awareness and Preparedness System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(NAVY_TOP);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        JPanel rightShell = new JPanel(new BorderLayout());
        rightShell.setBackground(NAVY_TOP);
        rightShell.add(createHeader(), BorderLayout.NORTH);

        RoundedWorkspacePanel workspaceWrapper = new RoundedWorkspacePanel();
        workspaceWrapper.setLayout(new BorderLayout());
        mainContentArea.setOpaque(false);
        workspaceWrapper.add(mainContentArea, BorderLayout.CENTER);

        rightShell.add(workspaceWrapper, BorderLayout.CENTER);
        add(rightShell, BorderLayout.CENTER);

        showHome();
    }

    // =========================================================================
    // 1. TOP UTILITY HEADER & FULL-HEIGHT NAVY SIDEBAR
    // =========================================================================

    /**
     * FUNCTION: Resource Image Loader
     * Searches file paths and classpath resources to load and resize local UI icons (logo, banners).
     */
    private ImageIcon loadImageIcon(String relativePath, int width, int height) {
        try {
            String fileName = relativePath.substring(relativePath.lastIndexOf('/') + 1);
            BufferedImage original = null;
            String[] candidates = {
                relativePath,
                "src/main/resources/" + relativePath,
                "src/main/resources/images/" + fileName
            };
            for (String candidatePath : candidates) {
                File candidate = new File(candidatePath);
                if (candidate.isFile()) {
                    original = ImageIO.read(candidate);
                    if (original != null) break;
                }
            }
            if (original == null) {
                java.net.URL resource = getClass().getResource("/images/" + fileName);
                if (resource != null) original = ImageIO.read(resource);
            }
            if (original == null) {
                return null;
            }
            Image scaled = original.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * FUNCTION: Builds the Top Navigation Header
     * Displays the system tagline on the left and the Admin Portal button + profile icon on the right.
     */
    private JPanel createHeader() {
        // OOP PRINCIPLE: INHERITANCE & POLYMORPHISM (Anonymous subclass of JPanel overriding paintComponent)
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, NAVY_TOP, getWidth(), 0, new Color(14, 52, 96)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 10));
                Path2D wave = new Path2D.Double();
                wave.moveTo(0, getHeight() * 0.7);
                wave.curveTo(getWidth() * 0.35, getHeight() * 0.2, getWidth() * 0.65, getHeight() * 0.95, getWidth(), getHeight() * 0.35);
                wave.lineTo(getWidth(), getHeight());
                wave.lineTo(0, getHeight());
                wave.closePath();
                g2.fill(wave);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 66));
        header.setBorder(new EmptyBorder(0, 28, 0, 28));

        JLabel tagline = new JLabel("EL NIÑO AWARENESS   •   COMMUNITY READINESS");
        tagline.setFont(new Font("SansSerif", Font.BOLD, 11));
        tagline.setForeground(new Color(214, 228, 245));
        header.add(tagline, BorderLayout.WEST);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 13));
        rightControls.setOpaque(false);

        PillButton adminBtn = new PillButton("🛡  Admin Portal", SOLAR_GOLD, SOLAR_GOLD_DK, NAVY_BOTTOM);
        adminBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        adminBtn.setBorder(new EmptyBorder(9, 18, 9, 18));
        adminBtn.addActionListener(e -> openAdminLogin());

        // OOP PRINCIPLE: POLYMORPHISM (Overrides JLabel.paintComponent to draw a circular badge)
        JLabel profileBadge = new JLabel("👤", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 215));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        profileBadge.setPreferredSize(new Dimension(34, 34));
        profileBadge.setFont(new Font("SansSerif", Font.PLAIN, 15));
        profileBadge.setForeground(NAVY_TOP);
        profileBadge.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profileBadge.setToolTipText("Administrator Login");
        profileBadge.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openAdminLogin();
            }
        });

        rightControls.add(adminBtn);
        rightControls.add(profileBadge);
        header.add(rightControls, BorderLayout.EAST);

        return header;
    }

    /**
     * FUNCTION: Builds the Left Navigation Sidebar
     * Renders the SINAG logo, wave graphics, navigation menu buttons (Home, Articles, etc.), and Exit button.
     */
    private JPanel createSidebar() {
        // OOP PRINCIPLE: INHERITANCE & POLYMORPHISM (Custom JPanel painting gradient & gold wave graphics)
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, NAVY_TOP, 0, getHeight(), NAVY_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());

                int h = getHeight();
                int w = getWidth();
                Path2D goldWave = new Path2D.Double();
                goldWave.moveTo(0, h - 108);
                goldWave.curveTo(w * 0.35, h - 85, w * 0.65, h - 140, w, h - 122);
                goldWave.lineTo(w, h - 98);
                goldWave.curveTo(w * 0.65, h - 118, w * 0.35, h - 68, 0, h - 94);
                goldWave.closePath();
                g2.setPaint(new GradientPaint(0, h - 130, new Color(245, 158, 11, 180), w, h - 90, SOLAR_GOLD));
                g2.fill(goldWave);

                g2.setColor(new Color(56, 189, 248, 70));
                g2.setStroke(new BasicStroke(1.5f));
                Path2D pulse = new Path2D.Double();
                int py = h - 78;
                pulse.moveTo(0, py);
                pulse.lineTo(28, py);
                pulse.lineTo(35, py - 12);
                pulse.lineTo(42, py + 10);
                pulse.lineTo(49, py - 6);
                pulse.lineTo(55, py);
                pulse.lineTo(w, py);
                g2.draw(pulse);

                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(22, 16, 20, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageIcon customLogo = loadImageIcon("images/sinag-logo.jpg", 94, 94);
        if (customLogo != null && customLogo.getIconWidth() > 0) {
            JLabel logoImg = new JLabel(customLogo);
            logoImg.setAlignmentX(Component.CENTER_ALIGNMENT);
            brandBox.add(logoImg);
        } else {
            JLabel sunIcon = new JLabel("☀");
            sunIcon.setFont(new Font("SansSerif", Font.BOLD, 38));
            sunIcon.setForeground(SOLAR_GOLD);
            sunIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel brandName = new JLabel("SINAG");
            brandName.setFont(new Font("SansSerif", Font.BOLD, 28));
            brandName.setForeground(Color.WHITE);
            brandName.setAlignmentX(Component.CENTER_ALIGNMENT);

            brandBox.add(sunIcon);
            brandBox.add(brandName);
        }

        JLabel brandTag = new JLabel("Be Ready. Stay Safe.");
        brandTag.setFont(new Font("SansSerif", Font.BOLD, 11));
        brandTag.setForeground(SOLAR_GOLD);
        brandTag.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandBox.add(Box.createVerticalStrut(4));
        brandBox.add(brandTag);

        sidebar.add(brandBox);
        sidebar.add(Box.createVerticalStrut(24));

        String[][] menuItems = {
            {"⌂", "Home", "Home"},
            {"▤", "Articles", "Article"},
            {"⚠", "Advisories", "Advisory"},
            {"?", "FAQs", "FAQ"},
            {"☰", "Preparedness Guide", "Guide"},
            {"🎮", "Preparedness Quiz", "Quiz"},
            {"ⓘ", "About SINAG", "About"}
        };

        navButtons.clear();
        for (String[] item : menuItems) {
            String icon = item[0];
            String label = item[1];
            String pageKey = item[2];

            NavPillButton btn = new NavPillButton(icon, label, pageKey);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

            btn.addActionListener(e -> {
                setActiveNav(pageKey);
                switch (pageKey) {
                    case "Home"  -> showHome();
                    case "Quiz"  -> showQuiz();
                    case "About" -> showAbout();
                    default      -> showContentPage(pageKey);
                }
            });

            navButtons.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(6));
        }

        setActiveNav(activeMenuKey);
        sidebar.add(Box.createVerticalGlue());

        JButton exitBtn = new JButton("⚙   Exit Application") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(255, 255, 255, 25) : new Color(6, 28, 58));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.setColor(new Color(148, 178, 214, 130));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        exitBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setContentAreaFilled(false);
        exitBtn.setBorderPainted(false);
        exitBtn.setFocusPainted(false);
        exitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        exitBtn.addActionListener(e -> dispose());
        sidebar.add(exitBtn);

        return sidebar;
    }

    /**
     * FUNCTION: Highlights the Active Sidebar Menu Button
     */
    private void setActiveNav(String key) {
        activeMenuKey = key;
        for (NavPillButton btn : navButtons) {
            btn.setActive(btn.getPageKey().equals(key));
        }
    }

    // =========================================================================
    // 2. HOME DASHBOARD
    // =========================================================================

    /**
     * FUNCTION: Renders the Main Dashboard ("Home")
     * Displays the Hero Banner, fetches live Batangas City weather asynchronously,
     * and lays out the 4 quick-access module cards (Articles, Advisories, Guides, Quiz).
     */
    private void showHome() {
        setActiveNav("Home");
        JPanel homePanel = new JPanel(new BorderLayout(0, 16));
        homePanel.setOpaque(false);
        homePanel.setBorder(new EmptyBorder(20, 26, 18, 26));

        HeroBannerPanel heroBanner = new HeroBannerPanel("images/hero-drought.png");
        heroBanner.setLayout(new BorderLayout(20, 0));
        heroBanner.setBorder(new EmptyBorder(22, 28, 22, 24));

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        JLabel sinagPill = new JLabel("SINAG", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SOLAR_GOLD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sinagPill.setFont(new Font("SansSerif", Font.BOLD, 10));
        sinagPill.setForeground(NAVY_BOTTOM);
        sinagPill.setBorder(new EmptyBorder(4, 14, 4, 14));
        sinagPill.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heroHeadline = new JLabel("<html><span style='color:#FFFFFF;'>Be informed. Be prepared. </span><span style='color:#F7C232;'>Stay safe.</span></html>");
        heroHeadline.setFont(new Font("SansSerif", Font.BOLD, 27));
        heroHeadline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heroSub = new JLabel("<html><div style='width:460px; color:#E2EEFA; line-height:1.35;'>"
                + "Access reliable information, helpful guides, and real-time advisories<br>"
                + "to keep you and your community safe during El Niño conditions.</div></html>");
        heroSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        heroSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        heroLeft.add(sinagPill);
        heroLeft.add(Box.createVerticalStrut(12));
        heroLeft.add(heroHeadline);
        heroLeft.add(Box.createVerticalStrut(8));
        heroLeft.add(heroSub);
        heroBanner.add(heroLeft, BorderLayout.CENTER);

        GlassWeatherPanel weatherCard = new GlassWeatherPanel();
        weatherCard.setPreferredSize(new Dimension(235, 145));
        weatherCard.setLayout(new BorderLayout(0, 8));
        weatherCard.setBorder(new EmptyBorder(14, 18, 12, 18));

        JPanel weatherTop = new JPanel(new BorderLayout(10, 0));
        weatherTop.setOpaque(false);

        JLabel sunWeatherGraphic = new SunCloudGraphic();
        sunWeatherGraphic.setPreferredSize(new Dimension(54, 46));

        JPanel tempStack = new JPanel();
        tempStack.setOpaque(false);
        tempStack.setLayout(new BoxLayout(tempStack, BoxLayout.Y_AXIS));

        JLabel weatherTemp = new JLabel("--.-°C");
        weatherTemp.setFont(new Font("SansSerif", Font.BOLD, 28));
        weatherTemp.setForeground(Color.WHITE);

        JLabel weatherCondition = new JLabel("Partly Cloudy");
        weatherCondition.setFont(new Font("SansSerif", Font.PLAIN, 12));
        weatherCondition.setForeground(new Color(230, 240, 252));

        tempStack.add(weatherTemp);
        tempStack.add(weatherCondition);

        weatherTop.add(sunWeatherGraphic, BorderLayout.WEST);
        weatherTop.add(tempStack, BorderLayout.CENTER);

        JPanel weatherBottom = new JPanel();
        weatherBottom.setOpaque(false);
        weatherBottom.setLayout(new BoxLayout(weatherBottom, BoxLayout.Y_AXIS));
        weatherBottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 65)),
            new EmptyBorder(8, 0, 0, 0)
        ));

        JLabel locationLabel = new JLabel("📍  Batangas City, PH", SwingConstants.CENTER);
        locationLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        locationLabel.setForeground(Color.WHITE);
        locationLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String nowStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a"));
        JLabel updatedLabel = new JLabel("Last updated: " + nowStamp, SwingConstants.CENTER);
        updatedLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        updatedLabel.setForeground(new Color(218, 232, 248));
        updatedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        weatherBottom.add(locationLabel);
        weatherBottom.add(Box.createVerticalStrut(3));
        weatherBottom.add(updatedLabel);

        weatherCard.add(weatherTop, BorderLayout.CENTER);
        weatherCard.add(weatherBottom, BorderLayout.SOUTH);
        heroBanner.add(weatherCard, BorderLayout.EAST);

        /**
         * OOP PRINCIPLE: ABSTRACTION & POLYMORPHISM
         * SwingWorker abstracts background thread management and HTTP networking.
         * We override doInBackground() (network call) and done() (safe UI update)
         * so the Swing Event Dispatch Thread never freezes while fetching weather.
         */
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return WeatherService.fetchLiveWeather();
            }

            @Override
            protected void done() {
                try {
                    String fullText = get();
                    if (fullText.contains(": ") && fullText.contains("°C")) {
                        String afterCity = fullText.substring(fullText.indexOf(": ") + 2);
                        String tempPart = afterCity.substring(0, afterCity.indexOf("°C") + 2);
                        String extraPart = afterCity.substring(afterCity.indexOf("°C") + 2).replace("(", "").replace(")", "").trim();
                        weatherTemp.setText(tempPart);
                        if (!extraPart.isBlank()) {
                            weatherCondition.setText(extraPart);
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();

        JPanel centerSection = new JPanel(new BorderLayout(0, 12));
        centerSection.setOpaque(false);

        JPanel sectionHeading = new JPanel(new BorderLayout(10, 0));
        sectionHeading.setOpaque(false);

        JPanel accentBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SOLAR_GOLD);
                g2.fillRoundRect(0, 2, 4, getHeight() - 4, 4, 4);
                g2.dispose();
            }
        };
        accentBar.setOpaque(false);
        accentBar.setPreferredSize(new Dimension(6, 40));

        JPanel headingTexts = new JPanel();
        headingTexts.setOpaque(false);
        headingTexts.setLayout(new BoxLayout(headingTexts, BoxLayout.Y_AXIS));

        JLabel exploreTitle = new JLabel("Explore SINAG Modules");
        exploreTitle.setFont(new Font("SansSerif", Font.BOLD, 21));
        exploreTitle.setForeground(NAVY_BOTTOM);

        JLabel exploreSub = new JLabel("Click any module below to find useful guides and tools for your preparedness.");
        exploreSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        exploreSub.setForeground(TEXT_MUTED);

        headingTexts.add(exploreTitle);
        headingTexts.add(Box.createVerticalStrut(2));
        headingTexts.add(exploreSub);

        sectionHeading.add(accentBar, BorderLayout.WEST);
        sectionHeading.add(headingTexts, BorderLayout.CENTER);
        centerSection.add(sectionHeading, BorderLayout.NORTH);

        JPanel cardGrid = new JPanel(new GridLayout(2, 2, 18, 16));
        cardGrid.setOpaque(false);

        addDashboardModuleCard(
            cardGrid,
            ModuleCardStyle.BLUE,
            "Educational Articles",
            "Learn about El Niño risks, safety tips, and preparedness measures.",
            "Explore Articles →",
            () -> showContentPage("Article")
        );

        addDashboardModuleCard(
            cardGrid,
            ModuleCardStyle.GREEN,
            "Public Advisories",
            "Stay updated on water conservation alerts and extreme weather reminders.",
            "View Advisories →",
            () -> showContentPage("Advisory")
        );

        addDashboardModuleCard(
            cardGrid,
            ModuleCardStyle.PURPLE,
            "Preparedness Guides",
            "Practical household checklists, emergency water storage, and cooling tips.",
            "Open Guides →",
            () -> showContentPage("Guide")
        );

        addDashboardModuleCard(
            cardGrid,
            ModuleCardStyle.ORANGE,
            "Preparedness Quiz",
            "Challenge yourself with timed questions about climate preparedness.",
            "Start Quiz →",
            this::showQuiz
        );

        centerSection.add(cardGrid, BorderLayout.CENTER);

        ReminderBannerPanel reminderBar = new ReminderBannerPanel();
        reminderBar.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JLabel warnBadge = new JLabel("▲", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(146, 64, 14));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        warnBadge.setPreferredSize(new Dimension(24, 24));
        warnBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        warnBadge.setForeground(SOLAR_GOLD);

        JLabel reminderBold = new JLabel("PREPARE TODAY, BE SAFER TOMORROW.");
        reminderBold.setFont(new Font("SansSerif", Font.BOLD, 12));
        reminderBold.setForeground(new Color(69, 39, 9));

        JLabel divider = new JLabel("|");
        divider.setForeground(new Color(180, 130, 40));

        JLabel reminderDesc = new JLabel("Consult official PAGASA and local government updates for the latest information.");
        reminderDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        reminderDesc.setForeground(new Color(69, 39, 9));

        reminderBar.add(warnBadge);
        reminderBar.add(reminderBold);
        reminderBar.add(divider);
        reminderBar.add(reminderDesc);

        homePanel.add(heroBanner, BorderLayout.NORTH);
        homePanel.add(centerSection, BorderLayout.CENTER);
        homePanel.add(reminderBar, BorderLayout.SOUTH);

        switchMainPage(homePanel);
    }

    /**
     * OOP PRINCIPLE: ENCAPSULATION (Enum bundling color themes & symbols for each module card)
     */
    private enum ModuleCardStyle {
        BLUE(
            new Color(224, 241, 255), new Color(156, 206, 252), new Color(165, 208, 248),
            new Color(10, 88, 184), new Color(10, 62, 126), "📖"
        ),
        GREEN(
            new Color(225, 250, 232), new Color(164, 232, 184), new Color(168, 228, 186),
            new Color(14, 138, 66), new Color(12, 92, 46), "📢"
        ),
        PURPLE(
            new Color(236, 228, 255), new Color(196, 180, 252), new Color(198, 184, 248),
            new Color(91, 68, 204), new Color(34, 28, 108), "📋"
        ),
        ORANGE(
            new Color(255, 240, 222), new Color(253, 204, 152), new Color(248, 204, 158),
            new Color(234, 112, 16), new Color(186, 78, 8), "🎮"
        );

        final Color gradStart;
        final Color gradEnd;
        final Color borderColor;
        final Color circleColor;
        final Color buttonColor;
        final String symbol;

        ModuleCardStyle(Color gradStart, Color gradEnd, Color borderColor,
                        Color circleColor, Color buttonColor, String symbol) {
            this.gradStart = gradStart;
            this.gradEnd = gradEnd;
            this.borderColor = borderColor;
            this.circleColor = circleColor;
            this.buttonColor = buttonColor;
            this.symbol = symbol;
        }
    }

    /**
     * FUNCTION: Factory Method for Dashboard Module Cards
     * Builds an interactive card with hover highlight and click navigation via Runnable callback.
     */
    private void addDashboardModuleCard(JPanel parentGrid, ModuleCardStyle style, String title,
                                        String desc, String buttonText, Runnable onClickAction) {
        GradientModuleCard card = new GradientModuleCard(style);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 20, 16, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel badgeWrapper = new JPanel(new GridBagLayout());
        badgeWrapper.setOpaque(false);

        JLabel circleIcon = new JLabel(style.symbol, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setPaint(new GradientPaint(0, 0, style.circleColor.brighter(), getWidth(), getHeight(), style.circleColor.darker()));
                g2.fillOval(5, 5, getWidth() - 10, getHeight() - 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        circleIcon.setPreferredSize(new Dimension(74, 74));
        circleIcon.setFont(new Font("SansSerif", Font.PLAIN, 28));
        circleIcon.setForeground(Color.WHITE);
        badgeWrapper.add(circleIcon);

        JPanel textColumn = new JPanel();
        textColumn.setOpaque(false);
        textColumn.setLayout(new BoxLayout(textColumn, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        titleLabel.setForeground(NAVY_BOTTOM);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descArea = new JTextArea(desc);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setForeground(new Color(44, 62, 86));
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        textColumn.add(Box.createVerticalGlue());
        textColumn.add(titleLabel);
        textColumn.add(Box.createVerticalStrut(5));
        textColumn.add(descArea);
        textColumn.add(Box.createVerticalGlue());

        JPanel rightActionCol = new JPanel(new BorderLayout());
        rightActionCol.setOpaque(false);

        PillButton actionBtn = new PillButton(buttonText, style.buttonColor, style.buttonColor.darker(), Color.WHITE);
        actionBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        actionBtn.setBorder(new EmptyBorder(9, 16, 9, 16));
        actionBtn.addActionListener(e -> onClickAction.run());

        rightActionCol.add(actionBtn, BorderLayout.SOUTH);

        MouseAdapter clickHandler = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHovered(true);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                card.setHovered(false);
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                onClickAction.run();
            }
        };
        card.addMouseListener(clickHandler);
        descArea.addMouseListener(clickHandler);

        card.add(badgeWrapper, BorderLayout.WEST);
        card.add(textColumn, BorderLayout.CENTER);
        card.add(rightActionCol, BorderLayout.EAST);

        parentGrid.add(card);
    }

    // =========================================================================
    // 3. UNIFIED CONTENT READER + ENLARGED POP-UP READER DIALOG
    // =========================================================================

    /**
     * FUNCTION: Unified Educational Content Browser
     * OOP PRINCIPLE: ABSTRACTION & POLYMORPHISM
     * One reusable view dynamically handles Articles, Advisories, FAQs, and Guides
     * based on the 'contentType' parameter, querying Database and rendering Content objects.
     */
    private void showContentPage(String contentType) {
        setActiveNav(contentType);

        String pageTitle;
        String pageSubtitle;
        String headerSymbol;
        String searchPlaceholder;
        String listHeaderTitle;
        String actionPillLabel;

        switch (contentType) {
            case "Article" -> {
                pageTitle = "Educational Articles";
                pageSubtitle = "Search for keyword or filter by topic to explore climate preparedness resources.";
                headerSymbol = "📖";
                searchPlaceholder = "Search articles...";
                listHeaderTitle = "Articles List";
                actionPillLabel = "📖  Full Article View";
            }
            case "Advisory" -> {
                pageTitle = "Public Advisories";
                pageSubtitle = "Stay updated on water conservation alerts and extreme heat safety reminders.";
                headerSymbol = "⚠";
                searchPlaceholder = "Search advisories...";
                listHeaderTitle = "Advisories List";
                actionPillLabel = "⚠  Official Advisory";
            }
            case "FAQ" -> {
                pageTitle = "Frequently Asked Questions";
                pageSubtitle = "Quick, verified answers to common El Niño and household readiness questions.";
                headerSymbol = "?";
                searchPlaceholder = "Search FAQs...";
                listHeaderTitle = "Questions List";
                actionPillLabel = "?  Verified Answer";
            }
            default -> {
                pageTitle = "Preparedness Guides";
                pageSubtitle = "Practical household checklists, emergency water storage, and cooling tips.";
                headerSymbol = "📋";
                searchPlaceholder = "Search guides...";
                listHeaderTitle = "Guides List";
                actionPillLabel = "📋  Preparedness Guide";
            }
        }

        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 26, 18, 26));

        ContentPageBanner banner = new ContentPageBanner(headerSymbol, pageTitle, pageSubtitle, false);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        RoundedPanel searchBarBox = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        searchBarBox.setLayout(new BorderLayout(10, 0));
        searchBarBox.setBorder(new EmptyBorder(6, 16, 6, 14));

        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchIcon.setForeground(NAVY_TOP);

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setBorder(null);
        searchField.setOpaque(false);
        searchField.setForeground(TEXT_MUTED);
        searchField.setText(searchPlaceholder);

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals(searchPlaceholder)) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_MAIN);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isBlank()) {
                    searchField.setForeground(TEXT_MUTED);
                    searchField.setText(searchPlaceholder);
                }
            }
        });

        searchBarBox.add(searchIcon, BorderLayout.WEST);
        searchBarBox.add(searchField, BorderLayout.CENTER);

        JPanel rightFilterControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightFilterControls.setOpaque(false);

        JLabel topicLabel = new JLabel("Topic:");
        topicLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        topicLabel.setForeground(NAVY_BOTTOM);

        RoundedPanel comboWrapper = new RoundedPanel(20, Color.WHITE, BORDER_LIGHT);
        comboWrapper.setLayout(new BorderLayout());
        comboWrapper.setBorder(new EmptyBorder(4, 12, 4, 8));

        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "All", "Basics", "Effects", "Water Conservation", "Heat Safety", "Preparedness", "Other"
        });
        categoryBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        categoryBox.setBackground(Color.WHITE);
        categoryBox.setForeground(TEXT_MAIN);
        categoryBox.setBorder(null);
        categoryBox.setPreferredSize(new Dimension(150, 28));
        comboWrapper.add(categoryBox, BorderLayout.CENTER);

        PillButton searchBtn = new PillButton("🔍  Search", NAVY_TOP, NAVY_BOTTOM, Color.WHITE);
        searchBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchBtn.setBorder(new EmptyBorder(9, 18, 9, 18));

        PillButton resetBtn = new PillButton("↻  Reset", new Color(216, 224, 234), new Color(196, 208, 222), NAVY_BOTTOM);
        resetBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        resetBtn.setBorder(new EmptyBorder(9, 16, 9, 16));

        rightFilterControls.add(topicLabel);
        rightFilterControls.add(comboWrapper);
        rightFilterControls.add(searchBtn);
        rightFilterControls.add(resetBtn);

        toolbar.add(searchBarBox, BorderLayout.CENTER);
        toolbar.add(rightFilterControls, BorderLayout.EAST);

        JPanel topStack = new JPanel(new BorderLayout(0, 12));
        topStack.setOpaque(false);
        topStack.add(banner, BorderLayout.NORTH);
        topStack.add(toolbar, BorderLayout.SOUTH);

        JPanel splitContainer = new JPanel(new BorderLayout(16, 0));
        splitContainer.setOpaque(false);

        RoundedPanel leftCard = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        leftCard.setPreferredSize(new Dimension(285, 0));
        leftCard.setLayout(new BorderLayout(0, 8));
        leftCard.setBorder(new EmptyBorder(14, 12, 12, 12));

        JPanel leftCardHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leftCardHeader.setOpaque(false);
        leftCardHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(232, 238, 246)),
            new EmptyBorder(0, 4, 8, 4)
        ));

        JLabel stackIcon = new JLabel("❖");
        stackIcon.setFont(new Font("SansSerif", Font.BOLD, 16));
        stackIcon.setForeground(NAVY_TOP);

        JLabel leftHeading = new JLabel(listHeaderTitle);
        leftHeading.setFont(new Font("SansSerif", Font.BOLD, 15));
        leftHeading.setForeground(NAVY_BOTTOM);

        leftCardHeader.add(stackIcon);
        leftCardHeader.add(leftHeading);

        DefaultListModel<Content> listModel = new DefaultListModel<>();
        JList<Content> itemList = new JList<>(listModel);
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setOpaque(false);
        itemList.setBackground(Color.WHITE);

        // OOP PRINCIPLE: POLYMORPHISM (Custom ListCellRenderer swaps row rendering into ContentListItemCard)
        itemList.setCellRenderer((list, value, index, isSelected, cellHasFocus) ->
            new ContentListItemCard(value, index + 1, isSelected)
        );

        JScrollPane leftScroll = new JScrollPane(itemList);
        leftScroll.setBorder(null);
        leftScroll.setOpaque(false);
        leftScroll.getViewport().setOpaque(false);
        leftScroll.getVerticalScrollBar().setUnitIncrement(14);
        leftScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        leftCard.add(leftCardHeader, BorderLayout.NORTH);
        leftCard.add(leftScroll, BorderLayout.CENTER);

        RoundedPanel readerCard = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        readerCard.setLayout(new BorderLayout(0, 12));
        readerCard.setBorder(new EmptyBorder(20, 24, 18, 24));

        JPanel readerTopHeader = new JPanel(new BorderLayout(12, 0));
        readerTopHeader.setOpaque(false);

        JPanel goldVertBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SOLAR_GOLD);
                g2.fillRoundRect(0, 2, 4, getHeight() - 4, 4, 4);
                g2.dispose();
            }
        };
        goldVertBar.setOpaque(false);
        goldVertBar.setPreferredSize(new Dimension(5, 48));

        JPanel titleMetaStack = new JPanel();
        titleMetaStack.setOpaque(false);
        titleMetaStack.setLayout(new BoxLayout(titleMetaStack, BoxLayout.Y_AXIS));

        JLabel readerTitle = new JLabel("Select an item on the left to read");
        readerTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        readerTitle.setForeground(NAVY_BOTTOM);

        JLabel readerMeta = new JLabel("📅  Date   |   🏷  Category   |   🛡  Source");
        readerMeta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        readerMeta.setForeground(TEXT_MUTED);

        titleMetaStack.add(readerTitle);
        titleMetaStack.add(Box.createVerticalStrut(5));
        titleMetaStack.add(readerMeta);

        readerTopHeader.add(goldVertBar, BorderLayout.WEST);
        readerTopHeader.add(titleMetaStack, BorderLayout.CENTER);

        ScrollablePanel scrollableContent = new ScrollablePanel();
        scrollableContent.setLayout(new BoxLayout(scrollableContent, BoxLayout.Y_AXIS));
        scrollableContent.setBackground(Color.WHITE);

        RoundedImagePreview readerImagePreview = new RoundedImagePreview(620, 280);
        readerImagePreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        readerImagePreview.setVisible(false);

        JEditorPane readingPane = new JEditorPane("text/html", "");
        readingPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        readingPane.setFont(new Font("SansSerif", Font.PLAIN, 14));
        readingPane.setForeground(TEXT_MAIN);
        readingPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        readingPane.setEditable(false);
        readingPane.setOpaque(true);
        readingPane.setBackground(Color.WHITE);
        readingPane.setText(formatBodyAsHtml("Choose any item from the list on the left to view its full details here."));

        scrollableContent.add(readerImagePreview);
        scrollableContent.add(readingPane);

        JScrollPane contentScroll = new JScrollPane(scrollableContent);
        contentScroll.setBorder(null);
        contentScroll.setBackground(Color.WHITE);
        contentScroll.getViewport().setBackground(Color.WHITE);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);
        contentScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel readerFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        readerFooter.setOpaque(false);

        PillButton statusPill = new PillButton(actionPillLabel, SOLAR_GOLD, SOLAR_GOLD_DK, NAVY_BOTTOM);
        statusPill.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusPill.setBorder(new EmptyBorder(9, 18, 9, 18));
        statusPill.addActionListener(e -> {
            Content selected = itemList.getSelectedValue();
            if (selected != null) {
                openExpandedReaderDialog(selected);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item from the list first.");
            }
        });
        readerFooter.add(statusPill);

        readerCard.add(readerTopHeader, BorderLayout.NORTH);
        readerCard.add(contentScroll, BorderLayout.CENTER);
        readerCard.add(readerFooter, BorderLayout.SOUTH);

        itemList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && itemList.getSelectedValue() != null) {
                Content selected = itemList.getSelectedValue();
                statusPill.setEnabled(true);
                readerTitle.setText(selected.getTitle());
                readerMeta.setText("📅  " + selected.getPublishedDate()
                        + "    |    🏷  " + selected.getCategory()
                        + "    |    🛡  Source: " + selected.getSource());
                readingPane.setText(formatBodyAsHtml(selected.getBody()));

                BufferedImage loadedImg = decodeContentImage(selected.getImagePath());
                if (loadedImg != null) {
                    readerImagePreview.setImage(loadedImg);
                    readerImagePreview.setVisible(true);
                } else {
                    readerImagePreview.setImage(null);
                    readerImagePreview.setVisible(false);
                }

                scrollableContent.revalidate();
                scrollableContent.repaint();
                SwingUtilities.invokeLater(() -> contentScroll.getVerticalScrollBar().setValue(0));
            }
        });

        Runnable reloadItems = () -> {
            listModel.clear();
            readerImagePreview.setImage(null);
            readerImagePreview.setVisible(false);
            String queryText = searchField.getText().trim();
            if (queryText.equals(searchPlaceholder)) {
                queryText = "";
            }
            try {
                List<Content> records = db.getContent(contentType, queryText, (String) categoryBox.getSelectedItem());
                for (Content c : records) {
                    listModel.addElement(c);
                }
                if (!records.isEmpty()) {
                    itemList.setSelectedIndex(0);
                    statusPill.setEnabled(true);
                } else {
                    statusPill.setEnabled(false);
                    readerTitle.setText("No matching records found");
                    readerMeta.setText("Try clearing your search keyword or selecting 'All' topics");
                    readingPane.setText(formatBodyAsHtml("No records matched your current filter criteria."));
                }
            } catch (SQLException ex) {
                showError(ex);
            }
        };

        searchBtn.addActionListener(e -> reloadItems.run());
        searchField.addActionListener(e -> reloadItems.run());
        categoryBox.addActionListener(e -> reloadItems.run());
        resetBtn.addActionListener(e -> {
            searchField.setForeground(TEXT_MUTED);
            searchField.setText(searchPlaceholder);
            categoryBox.setSelectedIndex(0);
            reloadItems.run();
        });

        splitContainer.add(leftCard, BorderLayout.WEST);
        splitContainer.add(readerCard, BorderLayout.CENTER);

        page.add(topStack, BorderLayout.NORTH);
        page.add(splitContainer, BorderLayout.CENTER);

        reloadItems.run();
        switchMainPage(page);
    }

    /**
     * FUNCTION: Decodes Stored Content Images
     * Converts Base64 "data:image..." strings (stored in DB) or local file paths into a BufferedImage.
     */
    private BufferedImage decodeContentImage(String imgPath) {
        if (imgPath == null || imgPath.isBlank()) return null;
        try {
            if (imgPath.startsWith("data:image")) {
                String base64Data = imgPath.substring(imgPath.indexOf(",") + 1);
                byte[] imgBytes = Base64.getDecoder().decode(base64Data);
                return ImageIO.read(new java.io.ByteArrayInputStream(imgBytes));
            } else if (new File(imgPath).exists()) {
                return ImageIO.read(new File(imgPath));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * FUNCTION: Full-Screen Pop-up Reader Modal
     * Opens a larger JDialog modal with enlarged typography and full image preview for easier reading.
     */
    private void openExpandedReaderDialog(Content item) {
        JDialog readerDialog = new JDialog(this, "SINAG Reader  •  " + item.getType(), true);
        readerDialog.setSize(940, 720);
        readerDialog.setMinimumSize(new Dimension(720, 520));
        readerDialog.setLocationRelativeTo(this);
        readerDialog.getContentPane().setBackground(BG_CANVAS);
        readerDialog.setLayout(new BorderLayout());

        JPanel outerShell = new JPanel(new BorderLayout(0, 14));
        outerShell.setBackground(BG_CANVAS);
        outerShell.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel topBanner = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, NAVY_TOP, getWidth(), 0, new Color(16, 68, 126)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        topBanner.setOpaque(false);
        topBanner.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel typeTag = new JLabel(item.getType().toUpperCase(), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SOLAR_GOLD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        typeTag.setFont(new Font("SansSerif", Font.BOLD, 11));
        typeTag.setForeground(NAVY_BOTTOM);
        typeTag.setBorder(new EmptyBorder(5, 14, 5, 14));

        JLabel metaHeader = new JLabel("📅  " + item.getPublishedDate()
                + "    |    🏷  " + item.getCategory()
                + "    |    🛡  Source: " + item.getSource());
        metaHeader.setFont(new Font("SansSerif", Font.BOLD, 12));
        metaHeader.setForeground(new Color(226, 238, 252));

        topBanner.add(typeTag, BorderLayout.WEST);
        topBanner.add(metaHeader, BorderLayout.CENTER);

        RoundedPanel sheetCard = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        sheetCard.setLayout(new BorderLayout(0, 14));
        sheetCard.setBorder(new EmptyBorder(22, 28, 20, 28));

        JPanel titleRow = new JPanel(new BorderLayout(14, 0));
        titleRow.setOpaque(false);

        JPanel goldBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SOLAR_GOLD);
                g2.fillRoundRect(0, 2, 5, getHeight() - 4, 5, 5);
                g2.dispose();
            }
        };
        goldBar.setOpaque(false);
        goldBar.setPreferredSize(new Dimension(6, 36));

        JLabel fullTitle = new JLabel("<html><div style='width:760px;'>" + escapeHtml(item.getTitle()) + "</div></html>");
        fullTitle.setFont(new Font("SansSerif", Font.BOLD, 23));
        fullTitle.setForeground(NAVY_BOTTOM);

        titleRow.add(goldBar, BorderLayout.WEST);
        titleRow.add(fullTitle, BorderLayout.CENTER);

        ScrollablePanel bodyContainer = new ScrollablePanel();
        bodyContainer.setLayout(new BoxLayout(bodyContainer, BoxLayout.Y_AXIS));
        bodyContainer.setBackground(Color.WHITE);

        BufferedImage fullImg = decodeContentImage(item.getImagePath());
        if (fullImg != null) {
            RoundedImagePreview largePreview = new RoundedImagePreview(800, 440);
            largePreview.setImage(fullImg);
            largePreview.setAlignmentX(Component.CENTER_ALIGNMENT);
            bodyContainer.add(largePreview);
        }

        JEditorPane fullReadingPane = new JEditorPane("text/html", "");
        fullReadingPane.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        fullReadingPane.setFont(new Font("SansSerif", Font.PLAIN, 16));
        fullReadingPane.setForeground(TEXT_MAIN);
        fullReadingPane.setEditable(false);
        fullReadingPane.setOpaque(true);
        fullReadingPane.setBackground(Color.WHITE);
        fullReadingPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        fullReadingPane.setText(formatBodyAsHtml(item.getBody()));

        bodyContainer.add(fullReadingPane);

        JScrollPane scrollPane = new JScrollPane(bodyContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel footerBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footerBar.setOpaque(false);

        PillButton closeBtn = new PillButton("✕   Close Reader", NAVY_TOP, NAVY_BOTTOM, Color.WHITE);
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        closeBtn.setBorder(new EmptyBorder(10, 22, 10, 22));
        closeBtn.addActionListener(e -> readerDialog.dispose());
        footerBar.add(closeBtn);

        sheetCard.add(titleRow, BorderLayout.NORTH);
        sheetCard.add(scrollPane, BorderLayout.CENTER);
        sheetCard.add(footerBar, BorderLayout.SOUTH);

        outerShell.add(topBanner, BorderLayout.NORTH);
        outerShell.add(sheetCard, BorderLayout.CENTER);
        readerDialog.add(outerShell, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
        readerDialog.setVisible(true);
    }

    // =========================================================================
    // 4. INTERACTIVE GAMIFIED QUIZ (Modern Card UI + Timer + Streak + 50/50)
    // =========================================================================

    /**
     * FUNCTION: Interactive Quiz Module
     * Manages the 20-second Swing Timer, streak counter, 50/50 lifeline elimination,
     * answer verification via QuizQuestion.checkAnswer(), and final readiness rank calculation.
     */
    private void showQuiz() {
        setActiveNav("Quiz");
        JPanel page = new JPanel(new BorderLayout(0, 10));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(14, 26, 12, 26));

        JPanel topStack = new JPanel(new BorderLayout(0, 8));
        topStack.setOpaque(false);

        ContentPageBanner banner = new ContentPageBanner(
            "🎮",
            "Preparedness Quiz Challenge",
            "Beat the 20-second clock, build an answer streak, and test your El Niño readiness.",
            true
        );

        RoundedPanel controlBar = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        controlBar.setLayout(new BorderLayout(12, 0));
        controlBar.setBorder(new EmptyBorder(6, 16, 6, 16));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);

        JLabel topicLbl = new JLabel("🎯  Topic:");
        topicLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        topicLbl.setForeground(NAVY_BOTTOM);

        RoundedPanel comboWrap = new RoundedPanel(18, new Color(248, 251, 255), BORDER_LIGHT);
        comboWrap.setLayout(new BorderLayout());
        comboWrap.setBorder(new EmptyBorder(2, 12, 2, 8));

        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "All", "Basics", "Effects", "Water Conservation", "Heat Safety", "Preparedness"
        });
        categoryBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        categoryBox.setBackground(new Color(248, 251, 255));
        categoryBox.setForeground(TEXT_MAIN);
        categoryBox.setBorder(null);
        categoryBox.setPreferredSize(new Dimension(145, 24));
        comboWrap.add(categoryBox, BorderLayout.CENTER);

        PillButton startBtn = new PillButton("▶  Start Challenge", GREEN_ACTION, GREEN_HOVER, Color.WHITE);
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        startBtn.setBorder(new EmptyBorder(8, 18, 8, 18));

        PillButton lifelineBtn = new PillButton("⚡  50/50 Lifeline (1)", SOLAR_GOLD, SOLAR_GOLD_DK, NAVY_BOTTOM);
        lifelineBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        lifelineBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        lifelineBtn.setEnabled(false);

        leftControls.add(topicLbl);
        leftControls.add(comboWrap);
        leftControls.add(startBtn);
        leftControls.add(lifelineBtn);

        RoundedPanel statsPill = new RoundedPanel(18, new Color(255, 248, 232), new Color(252, 211, 77));
        statsPill.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 5));
        statsPill.setBorder(new EmptyBorder(1, 8, 1, 8));

        JLabel streakLabel = new JLabel("🔥 STREAK: 0x   |   ★ SCORE: 0");
        streakLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        streakLabel.setForeground(new Color(146, 64, 14));
        statsPill.add(streakLabel);

        controlBar.add(leftControls, BorderLayout.WEST);
        controlBar.add(statsPill, BorderLayout.EAST);

        topStack.add(banner, BorderLayout.NORTH);
        topStack.add(controlBar, BorderLayout.SOUTH);

        RoundedPanel quizCard = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        quizCard.setLayout(new BorderLayout(0, 10));
        quizCard.setBorder(new EmptyBorder(14, 22, 16, 22));

        JPanel progressHeader = new JPanel(new BorderLayout(0, 6));
        progressHeader.setOpaque(false);

        JPanel statusRow = new JPanel(new BorderLayout(12, 0));
        statusRow.setOpaque(false);

        RoundedPanel statusBanner = new RoundedPanel(16, new Color(235, 244, 255), new Color(214, 230, 248));
        statusBanner.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 5));

        JLabel progressLabel = new JLabel("☰  SELECT A TOPIC & PRESS START CHALLENGE");
        progressLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        progressLabel.setForeground(new Color(14, 92, 182));
        statusBanner.add(progressLabel);

        RoundedPanel timerPill = new RoundedPanel(16, new Color(226, 240, 255), new Color(196, 222, 248));
        timerPill.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 5));

        JLabel timerLabel = new JLabel("⏱ 20s");
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        timerLabel.setForeground(NAVY_TOP);
        timerPill.add(timerLabel);

        statusRow.add(statusBanner, BorderLayout.CENTER);
        statusRow.add(timerPill, BorderLayout.EAST);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setForeground(new Color(14, 102, 204));
        progressBar.setBackground(new Color(228, 236, 246));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(0, 6));

        progressHeader.add(statusRow, BorderLayout.NORTH);
        progressHeader.add(progressBar, BorderLayout.SOUTH);

        RoundedPanel questionStage = new RoundedPanel(18, new Color(249, 252, 255), new Color(222, 232, 244));
        questionStage.setLayout(new BorderLayout(20, 0));
        questionStage.setBorder(new EmptyBorder(14, 20, 14, 20));

        EarthWaterIllustration earthGraphic = new EarthWaterIllustration();
        earthGraphic.setPreferredSize(new Dimension(155, 155));
        earthGraphic.setVisible(false);

        JPanel qaRightColumn = new JPanel(new BorderLayout(0, 10));
        qaRightColumn.setOpaque(false);

        JPanel qTitleRow = new JPanel(new BorderLayout(12, 0));
        qTitleRow.setOpaque(false);

        JLabel qBadge = new JLabel("?", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(18, 114, 212), getWidth(), getHeight(), NAVY_TOP));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        qBadge.setPreferredSize(new Dimension(32, 32));
        qBadge.setFont(new Font("SansSerif", Font.BOLD, 15));
        qBadge.setForeground(Color.WHITE);

        JPanel qBadgeWrap = new JPanel(new GridBagLayout());
        qBadgeWrap.setOpaque(false);
        qBadgeWrap.add(qBadge);

        JTextArea questionArea = new JTextArea("Ready to test your El Niño preparedness? Choose a topic above and click Start Challenge!");
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setEditable(false);
        questionArea.setOpaque(false);
        questionArea.setForeground(NAVY_BOTTOM);
        questionArea.setFont(new Font("SansSerif", Font.BOLD, 17));

        qTitleRow.add(qBadgeWrap, BorderLayout.WEST);
        qTitleRow.add(questionArea, BorderLayout.CENTER);

        JPanel choicesPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        choicesPanel.setOpaque(false);
        ButtonGroup choiceGroup = new ButtonGroup();
        QuizOptionCard[] optionCards = new QuizOptionCard[4];

        for (int i = 0; i < 4; i++) {
            char letter = (char) ('A' + i);
            QuizOptionCard card = new QuizOptionCard(letter);
            card.setVisible(false);

            card.getRadioButton().addActionListener(e -> {
                if (hasAnswered) return;
                for (QuizOptionCard c : optionCards) {
                    if (!c.isOptionEnabled()) continue;
                    c.setVisualState(c.isSelected() ? QuizOptionCard.State.SELECTED : QuizOptionCard.State.DEFAULT);
                }
            });

            optionCards[i] = card;
            choiceGroup.add(card.getRadioButton());
            choicesPanel.add(card);
        }

        JTextArea feedbackArea = new JTextArea();
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setEditable(false);
        feedbackArea.setOpaque(true);
        feedbackArea.setBackground(new Color(249, 252, 255));
        feedbackArea.setFont(new Font("SansSerif", Font.BOLD, 12));
        feedbackArea.setBorder(new EmptyBorder(6, 12, 6, 12));
        feedbackArea.setVisible(false);

        qaRightColumn.add(qTitleRow, BorderLayout.NORTH);
        qaRightColumn.add(choicesPanel, BorderLayout.CENTER);
        qaRightColumn.add(feedbackArea, BorderLayout.SOUTH);

        questionStage.add(earthGraphic, BorderLayout.WEST);
        questionStage.add(qaRightColumn, BorderLayout.CENTER);

        PillButton submitOrNextBtn = new PillButton("✓   Lock In Answer", NAVY_TOP, NAVY_BOTTOM, Color.WHITE);
        submitOrNextBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        submitOrNextBtn.setBorder(new EmptyBorder(10, 24, 10, 24));
        submitOrNextBtn.setEnabled(false);

        quizCard.add(progressHeader, BorderLayout.NORTH);
        quizCard.add(questionStage, BorderLayout.CENTER);
        quizCard.add(submitOrNextBtn, BorderLayout.SOUTH);

        JPanel footerBar = createWaveMottoFooter();

        page.add(topStack, BorderLayout.NORTH);
        page.add(quizCard, BorderLayout.CENTER);
        page.add(footerBar, BorderLayout.SOUTH);

        Runnable evaluateAnswer = () -> {
            if (hasAnswered || quizQuestions.isEmpty()) return;
            if (questionTimer != null) questionTimer.stop();

            QuizQuestion currentQ = quizQuestions.get(currentQuestionIndex);
            String userAnswer = null;
            for (int i = 0; i < 4; i++) {
                if (optionCards[i].isSelected()) {
                    userAnswer = String.valueOf((char) ('A' + i));
                }
            }

            boolean isTimeout = (userAnswer == null);
            // OOP PRINCIPLE: ENCAPSULATION (QuizQuestion validates the answer internally via checkAnswer)
            boolean isCorrect = !isTimeout && currentQ.checkAnswer(userAnswer);

            int correctIdx = currentQ.getCorrect().charAt(0) - 'A';
            for (int i = 0; i < 4; i++) {
                optionCards[i].setOptionEnabled(false);
                if (i == correctIdx) {
                    optionCards[i].setVisualState(QuizOptionCard.State.CORRECT);
                } else if (optionCards[i].isSelected()) {
                    optionCards[i].setVisualState(QuizOptionCard.State.WRONG);
                }
            }

            feedbackArea.setVisible(true);
            if (isCorrect) {
                quizScore++;
                currentStreak++;
                bestStreak = Math.max(bestStreak, currentStreak);
                feedbackArea.setBackground(new Color(220, 252, 231));
                feedbackArea.setForeground(new Color(22, 101, 52));
                feedbackArea.setText("✓ Spot on! " + (currentStreak >= 2 ? "(" + currentStreak + "x Streak!) " : "") + currentQ.getExplanation());
            } else {
                currentStreak = 0;
                feedbackArea.setBackground(new Color(254, 226, 226));
                feedbackArea.setForeground(new Color(153, 27, 27));
                String prefix = isTimeout ? "⏰ Time's up! " : "✕ Not quite. ";
                feedbackArea.setText(prefix + "Correct answer: " + currentQ.getCorrect()
                        + ". " + currentQ.getChoice(currentQ.getCorrect()) + " — " + currentQ.getExplanation());
            }

            streakLabel.setText("🔥 STREAK: " + currentStreak + "x   |   ★ SCORE: " + quizScore);
            lifelineBtn.setEnabled(false);
            hasAnswered = true;
            submitOrNextBtn.setColors(GREEN_ACTION, GREEN_HOVER);
            submitOrNextBtn.setText(currentQuestionIndex == quizQuestions.size() - 1 ? "View Final Readiness Rank  ★" : "Next Question  →");
        };

        if (questionTimer != null) questionTimer.stop();
        questionTimer = new Timer(1000, e -> {
            if (hasAnswered) return;
            secondsLeft--;
            timerLabel.setText("⏱ " + secondsLeft + "s");
            if (secondsLeft <= 5) {
                timerLabel.setForeground(new Color(220, 38, 38));
            } else if (secondsLeft <= 10) {
                timerLabel.setForeground(new Color(180, 83, 9));
            } else {
                timerLabel.setForeground(NAVY_TOP);
            }
            if (secondsLeft <= 0) {
                evaluateAnswer.run();
            }
        });

        lifelineBtn.addActionListener(e -> {
            if (fiftyFiftyUsed || hasAnswered || quizQuestions.isEmpty()) return;
            QuizQuestion currentQ = quizQuestions.get(currentQuestionIndex);
            int correctIdx = currentQ.getCorrect().charAt(0) - 'A';

            List<Integer> wrongIndices = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                if (i != correctIdx) wrongIndices.add(i);
            }
            Collections.shuffle(wrongIndices);

            for (int k = 0; k < 2; k++) {
                int hideIdx = wrongIndices.get(k);
                optionCards[hideIdx].setOptionEnabled(false);
                optionCards[hideIdx].setOptionText("Eliminated by 50/50");
                optionCards[hideIdx].setVisualState(QuizOptionCard.State.ELIMINATED);
            }
            fiftyFiftyUsed = true;
            lifelineBtn.setEnabled(false);
            lifelineBtn.setText("⚡  50/50 Used");
        });

        startBtn.addActionListener(e -> {
            try {
                quizQuestions = db.getQuestions((String) categoryBox.getSelectedItem());
                currentQuestionIndex = 0;
                quizScore = 0;
                currentStreak = 0;
                bestStreak = 0;
                fiftyFiftyUsed = false;

                if (quizQuestions.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No questions available for this topic.");
                    return;
                }
                streakLabel.setText("🔥 STREAK: 0x   |   ★ SCORE: 0");
                lifelineBtn.setText("⚡  50/50 Lifeline (1)");
                lifelineBtn.setEnabled(true);
                qBadge.setText("Q");
                earthGraphic.setVisible(true);
                displayCurrentQuestion(progressLabel, progressBar, timerLabel, questionArea,
                        optionCards, choiceGroup, feedbackArea, submitOrNextBtn, lifelineBtn);
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        submitOrNextBtn.addActionListener(e -> {
            if (quizQuestions.isEmpty()) return;

            if (!hasAnswered) {
                boolean anySelected = false;
                for (QuizOptionCard c : optionCards) {
                    if (c.isSelected()) anySelected = true;
                }
                if (!anySelected) {
                    JOptionPane.showMessageDialog(this, "Pick an option before locking in your answer!");
                    return;
                }
                evaluateAnswer.run();
            } else {
                currentQuestionIndex++;
                if (currentQuestionIndex >= quizQuestions.size()) {
                    if (questionTimer != null) questionTimer.stop();
                    progressBar.setValue(100);
                    timerLabel.setText("DONE");
                    earthGraphic.setVisible(false);
                    qBadge.setText("★");

                    double pct = ((double) quizScore / quizQuestions.size()) * 100.0;
                    String rankTitle = pct >= 80 ? "🏆 RANK: CLIMATE CHAMPION"
                                     : pct >= 50 ? "🛡 RANK: PREPARED CITIZEN"
                                                 : "🌱 RANK: HEAT & WATER TRAINEE";

                    progressLabel.setText("CHALLENGE COMPLETE   •   " + rankTitle);
                    questionArea.setText("Final Score: " + quizScore + " / " + quizQuestions.size()
                            + " (" + Math.round(pct) + "%)   •   Best Streak: " + bestStreak + "x");
                    for (QuizOptionCard c : optionCards) {
                        c.setVisible(false);
                    }
                    feedbackArea.setVisible(true);
                    feedbackArea.setBackground(new Color(254, 243, 199));
                    feedbackArea.setForeground(new Color(146, 64, 14));
                    feedbackArea.setText("☀ Tip: Review the Educational Articles and Preparedness Guides to boost your rank, then click Start Challenge to play again!");
                    submitOrNextBtn.setEnabled(false);
                    lifelineBtn.setEnabled(false);
                } else {
                    displayCurrentQuestion(progressLabel, progressBar, timerLabel, questionArea,
                            optionCards, choiceGroup, feedbackArea, submitOrNextBtn, lifelineBtn);
                }
            }
        });

        switchMainPage(page);
    }

    /**
     * FUNCTION: Loads Next Quiz Question into UI
     * Updates the progress bar, populates the 4 QuizOptionCards, and restarts the 20s countdown.
     */
    private void displayCurrentQuestion(JLabel progressLabel, JProgressBar progressBar, JLabel timerLabel,
                                        JTextArea questionArea, QuizOptionCard[] optionCards, ButtonGroup choiceGroup,
                                        JTextArea feedbackArea, PillButton actionBtn, PillButton lifelineBtn) {
        QuizQuestion q = quizQuestions.get(currentQuestionIndex);
        int percent = (int) (((double) currentQuestionIndex / quizQuestions.size()) * 100);
        progressBar.setValue(percent);
        progressLabel.setText("QUESTION " + (currentQuestionIndex + 1) + " OF " + quizQuestions.size()
                + "   •   TOPIC: " + q.getCategory().toUpperCase());
        questionArea.setText(q.getQuestion());

        String[] choices = q.getChoices();
        for (int i = 0; i < 4; i++) {
            optionCards[i].setOptionText(choices[i]);
            optionCards[i].setOptionEnabled(true);
            optionCards[i].setVisualState(QuizOptionCard.State.DEFAULT);
            optionCards[i].setVisible(true);
        }

        choiceGroup.clearSelection();
        feedbackArea.setVisible(false);
        feedbackArea.setText("");
        hasAnswered = false;
        lifelineBtn.setEnabled(!fiftyFiftyUsed);
        actionBtn.setColors(NAVY_TOP, NAVY_BOTTOM);
        actionBtn.setText("✓   Lock In Answer");
        actionBtn.setEnabled(true);

        secondsLeft = 20;
        timerLabel.setText("⏱ 20s");
        timerLabel.setForeground(NAVY_TOP);
        if (questionTimer != null) questionTimer.restart();
    }

    // =========================================================================
    // 5. ABOUT SINAG PAGE
    // =========================================================================

    /**
     * FUNCTION: Renders the "About SINAG" Information Page
     * Shows the system emblem, objectives, core capability pills, and PAGASA/LGU disclaimer.
     */
    private void showAbout() {
        setActiveNav("About");
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(18, 26, 14, 26));

        AboutHeroBanner aboutBanner = new AboutHeroBanner();

        RoundedPanel mainCard = new RoundedPanel(22, Color.WHITE, BORDER_LIGHT);
        mainCard.setLayout(new BorderLayout(0, 14));
        mainCard.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel objHeaderRow = new JPanel(new BorderLayout(14, 0));
        objHeaderRow.setOpaque(false);

        JLabel objPill = new JLabel("★   System Objectives & Scope", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, NAVY_TOP, getWidth(), 0, new Color(16, 62, 114)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        objPill.setFont(new Font("SansSerif", Font.BOLD, 14));
        objPill.setForeground(Color.WHITE);
        objPill.setBorder(new EmptyBorder(8, 18, 8, 20));

        JPanel goldRuleLine = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, SOLAR_GOLD, getWidth(), 0, new Color(247, 194, 50, 20)));
                g2.fillRect(0, getHeight() / 2 - 1, getWidth(), 2);
                g2.dispose();
            }
        };
        goldRuleLine.setOpaque(false);

        objHeaderRow.add(objPill, BorderLayout.WEST);
        objHeaderRow.add(goldRuleLine, BorderLayout.CENTER);

        JPanel bodyStack = new JPanel();
        bodyStack.setOpaque(false);
        bodyStack.setLayout(new BoxLayout(bodyStack, BoxLayout.Y_AXIS));

        JLabel introText = new JLabel(
            "<html><span style='color:#041834;'><b>SINAG</b> is an <b>educational</b> desktop system designed to promote climate awareness, "
            + "water conservation, and household preparedness during <b>El Niño conditions</b>.</span></html>"
        );
        introText.setFont(new Font("SansSerif", Font.PLAIN, 14));
        introText.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel capHeading = new JLabel("🎯  Core Capabilities:");
        capHeading.setFont(new Font("SansSerif", Font.BOLD, 16));
        capHeading.setForeground(NAVY_BOTTOM);
        capHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        bodyStack.add(introText);
        bodyStack.add(Box.createVerticalStrut(12));
        bodyStack.add(capHeading);
        bodyStack.add(Box.createVerticalStrut(10));

        bodyStack.add(createCapabilityPill(
            new Color(14, 96, 196), "📖",
            "Educational Content Library:",
            "Structured articles, public advisories, FAQs, and preparedness guides with cloud image support."
        ));
        bodyStack.add(Box.createVerticalStrut(8));

        bodyStack.add(createCapabilityPill(
            new Color(16, 152, 74), "🔍",
            "Keyword & Topic Search:",
            "Instant filtering to locate relevant heat-safety and water-saving guidance."
        ));
        bodyStack.add(Box.createVerticalStrut(8));

        bodyStack.add(createCapabilityPill(
            new Color(102, 74, 214), "🎮",
            "Interactive Single-Player Quiz:",
            "Timed readiness challenge with streaks, lifelines, live scoring, and explanations."
        ));
        bodyStack.add(Box.createVerticalStrut(8));

        bodyStack.add(createCapabilityPill(
            new Color(234, 122, 18), "⚙",
            "Administrator Management:",
            "Secure portal for updating educational materials, images, and quiz questions."
        ));

        RoundedPanel disclaimerBox = new RoundedPanel(16, new Color(254, 245, 212), new Color(245, 196, 78));
        disclaimerBox.setLayout(new BorderLayout(14, 0));
        disclaimerBox.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel shieldIcon = new JLabel("🛡", SwingConstants.CENTER);
        shieldIcon.setFont(new Font("SansSerif", Font.BOLD, 24));
        shieldIcon.setForeground(NAVY_TOP);

        JLabel disclaimerText = new JLabel(
            "<html><b style='color:#041834; font-size:12px;'>Disclaimer:</b><br>"
            + "<span style='color:#334155; font-size:12px;'>Always verify official weather warnings and community announcements with PAGASA and your Local Government Unit (LGU).</span></html>"
        );

        disclaimerBox.add(shieldIcon, BorderLayout.WEST);
        disclaimerBox.add(disclaimerText, BorderLayout.CENTER);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(objHeaderRow, BorderLayout.NORTH);
        topSection.add(bodyStack, BorderLayout.CENTER);

        mainCard.add(topSection, BorderLayout.CENTER);
        mainCard.add(disclaimerBox, BorderLayout.SOUTH);

        JPanel footerBar = createWaveMottoFooter();

        page.add(aboutBanner, BorderLayout.NORTH);
        page.add(mainCard, BorderLayout.CENTER);
        page.add(footerBar, BorderLayout.SOUTH);

        switchMainPage(page);
    }

    /**
     * FUNCTION: Helper to Create Capability Pill Rows on the About Page
     */
    private JPanel createCapabilityPill(Color badgeBg, String iconSymbol, String boldTitle, String description) {
        RoundedPanel row = new RoundedPanel(20, new Color(241, 247, 255), new Color(216, 228, 244));
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(6, 10, 6, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel circle = new JLabel(iconSymbol, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(badgeBg);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        circle.setPreferredSize(new Dimension(30, 30));
        circle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        circle.setForeground(Color.WHITE);

        JLabel text = new JLabel(
            "<html><b style='color:#082B52;'>" + boldTitle + "</b> <span style='color:#1E293B;'>" + description + "</span></html>"
        );
        text.setFont(new Font("SansSerif", Font.PLAIN, 13));

        row.add(circle, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    /**
     * FUNCTION: Creates the Reusable Bottom Wave Motto Banner
     */
    private JPanel createWaveMottoFooter() {
        JPanel footer = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                g2.setPaint(new GradientPaint(0, 0, new Color(218, 236, 255), w, 0, new Color(164, 208, 250)));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);

                g2.setColor(new Color(28, 118, 210, 38));
                Path2D wave = new Path2D.Double();
                wave.moveTo(0, h * 0.65);
                wave.curveTo(w * 0.35, h * 0.25, w * 0.65, h * 0.9, w, h * 0.45);
                wave.lineTo(w, h);
                wave.lineTo(0, h);
                wave.closePath();
                g2.fill(wave);

                g2.setColor(new Color(190, 214, 240));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
                g2.dispose();
            }
        };
        footer.setOpaque(false);
        footer.setPreferredSize(new Dimension(0, 42));

        JLabel motto = new JLabel("──────    🛡   PREPARE TODAY, BE SAFER TOMORROW.    ──────");
        motto.setFont(new Font("SansSerif", Font.BOLD, 12));
        motto.setForeground(NAVY_BOTTOM);
        footer.add(motto);
        return footer;
    }

    // =========================================================================
    // 6. FULL-PAGE ADMIN PORTAL (CRUD Management)
    // =========================================================================

    /**
     * FUNCTION: Administrator Authentication Dialog
     * Validates admin credentials before granting access to the Admin Portal.
     */
    private void openAdminLogin() {
        JDialog loginDialog = new JDialog(this, "SINAG Administrator Login", true);
        loginDialog.setSize(360, 220);
        loginDialog.setLocationRelativeTo(this);
        loginDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel fields = new JPanel(new GridLayout(2, 2, 8, 10));
        fields.setOpaque(false);
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        fields.add(new JLabel("Username:"));
        fields.add(userField);
        fields.add(new JLabel("Password:"));
        fields.add(passField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = createStyledButton("Cancel", TEXT_MUTED);
        JButton loginBtn = createStyledButton("Login", TEAL_PRIMARY);

        Runnable attemptLogin = () -> {
            if (userField.getText().trim().equals("admin") && new String(passField.getPassword()).equals("sinag123")) {
                loginDialog.dispose();
                showAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(loginDialog, "Invalid username or password.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        };

        cancelBtn.addActionListener(e -> loginDialog.dispose());
        loginBtn.addActionListener(e -> attemptLogin.run());
        passField.addActionListener(e -> attemptLogin.run());

        buttons.add(cancelBtn);
        buttons.add(loginBtn);

        panel.add(fields, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        loginDialog.add(panel);
        loginDialog.setVisible(true);
    }

    /**
     * FUNCTION: Administrator Dashboard View
     * Houses tabbed CRUD panels for managing Educational Content and Quiz Questions.
     */
    private void showAdminDashboard() {
        setActiveNav("");
        JPanel page = createPageContainer("Administrator Portal", "Add, update, or remove educational content, images, and quiz questions.");

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);
        JButton logoutBtn = createStyledButton("←  Exit Admin Portal", NAVY_TOP);
        logoutBtn.addActionListener(e -> showHome());
        topBar.add(logoutBtn);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("▤  Educational Content", createContentAdminTab());
        tabs.addTab("★  Quiz Questions", createQuizAdminTab());

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 10));
        centerWrapper.setOpaque(false);
        centerWrapper.add(topBar, BorderLayout.NORTH);
        centerWrapper.add(tabs, BorderLayout.CENTER);

        page.add(centerWrapper, BorderLayout.CENTER);
        switchMainPage(page);
    }

    /**
     * FUNCTION: Admin Tab for Educational Content (Create, Read, Update, Delete)
     */
    private JPanel createContentAdminTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] columns = {"ID", "Type", "Category", "Title", "Published Date", "Image"};
        // OOP PRINCIPLE: INHERITANCE & POLYMORPHISM (Overrides DefaultTableModel.isCellEditable to lock table cells)
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = styleModernTable(new JTable(tableModel));
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        List<Content> cachedList = new ArrayList<>();
        Runnable refreshTable = () -> {
            tableModel.setRowCount(0);
            cachedList.clear();
            try {
                cachedList.addAll(db.getContent("All", "", "All"));
                for (Content c : cachedList) {
                    String imgStatus = (c.getImagePath() == null || c.getImagePath().isBlank()) ? "None" : "Attached";
                    tableModel.addRow(new Object[]{
                        c.getId(), c.getType(), c.getCategory(), c.getTitle(), c.getPublishedDate(), imgStatus
                    });
                }
            } catch (SQLException ex) {
                showError(ex);
            }
        };

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        JButton addBtn = createStyledButton("+ Add Content", TEAL_PRIMARY);
        JButton editBtn = createStyledButton("✎ Edit Selected", NAVY_TOP);
        JButton deleteBtn = createStyledButton("✕ Delete Selected", new Color(220, 38, 38));

        addBtn.addActionListener(e -> {
            if (openContentEditor(null)) refreshTable.run();
        });

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a content row from the table first.");
                return;
            }
            if (openContentEditor(cachedList.get(row))) refreshTable.run();
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a content row to delete.");
                return;
            }
            Content selected = cachedList.get(row);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + selected.getTitle() + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    db.deleteContent(selected.getId());
                    refreshTable.run();
                } catch (SQLException ex) {
                    showError(ex);
                }
            }
        });

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        panel.add(actions, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshTable.run();
        return panel;
    }

    /**
     * FUNCTION: Add/Edit Educational Content Modal
     * Handles form validation, proportional image resizing, Base64 encoding for database portability,
     * and bold text formatting (**text**) before saving to Database.
     */
    private boolean openContentEditor(Content existing) {
        final boolean[] isSaved = {false};
        final String[] chosenImagePath = {existing == null ? "" : existing.getImagePath()};

        JDialog dialog = new JDialog(this, existing == null ? "Add New Content" : "Edit Content", true);
        dialog.setSize(540, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel container = new JPanel(new BorderLayout(10, 12));
        container.setBorder(new EmptyBorder(18, 20, 18, 20));
        container.setBackground(Color.WHITE);

        JPanel topFields = new JPanel(new GridLayout(0, 2, 10, 8));
        topFields.setOpaque(false);

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Article", "Advisory", "FAQ", "Guide"});
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "Basics", "Effects", "Water Conservation", "Heat Safety", "Preparedness", "Other"
        });
        JTextField titleField = new JTextField(existing == null ? "" : existing.getTitle());
        JTextField sourceField = new JTextField(existing == null ? "" : existing.getSource());
        JTextField dateField = new JTextField(existing == null ? LocalDate.now().toString() : existing.getPublishedDate());

        if (existing != null) {
            typeBox.setSelectedItem(existing.getType());
            categoryBox.setSelectedItem(existing.getCategory());
        }

        JPanel imagePickerRow = new JPanel(new BorderLayout(6, 0));
        imagePickerRow.setOpaque(false);
        String initialStatus = chosenImagePath[0].isBlank()
                ? "No image"
                : (chosenImagePath[0].startsWith("data:image") ? "Cloud image attached" : new File(chosenImagePath[0]).getName());
        JLabel fileStatusLabel = new JLabel(initialStatus);
        fileStatusLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        fileStatusLabel.setForeground(TEXT_MUTED);

        JButton uploadBtn = createStyledButton("Browse...", NAVY_TOP);
        uploadBtn.addActionListener(e -> {
            FileDialog fileDialog = new FileDialog(dialog, "Select Image", FileDialog.LOAD);
            fileDialog.setFile("*.jpg;*.jpeg;*.png;*.gif");
            fileDialog.setVisible(true);

            String dir = fileDialog.getDirectory();
            String file = fileDialog.getFile();

            if (dir != null && file != null) {
                File sourceFile = new File(dir, file);
                try {
                    BufferedImage original = ImageIO.read(sourceFile);
                    if (original != null) {
                        int maxW = 960;
                        int newW = Math.min(original.getWidth(), maxW);
                        int newH = (int) Math.round(newW * ((double) original.getHeight() / original.getWidth()));

                        Image scaled = original.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
                        BufferedImage resized = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
                        Graphics2D g2 = resized.createGraphics();
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                        g2.drawImage(scaled, 0, 0, null);
                        g2.dispose();

                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(resized, "jpg", baos);
                        String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
                        chosenImagePath[0] = "data:image/jpeg;base64," + base64;
                        fileStatusLabel.setText(sourceFile.getName() + " (Cloud Ready)");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Could not process image: " + ex.getMessage());
                }
            }
        });

        imagePickerRow.add(uploadBtn, BorderLayout.WEST);
        imagePickerRow.add(fileStatusLabel, BorderLayout.CENTER);

        topFields.add(new JLabel("Content Type:")); topFields.add(typeBox);
        topFields.add(new JLabel("Category:")); topFields.add(categoryBox);
        topFields.add(new JLabel("Title:")); topFields.add(titleField);
        topFields.add(new JLabel("Source:")); topFields.add(sourceField);
        topFields.add(new JLabel("Date (YYYY-MM-DD):")); topFields.add(dateField);
        topFields.add(new JLabel("Image (Optional):")); topFields.add(imagePickerRow);

        JPanel bodyWrapper = new JPanel(new BorderLayout(0, 6));
        bodyWrapper.setOpaque(false);

        JPanel bodyHeader = new JPanel(new BorderLayout());
        bodyHeader.setOpaque(false);
        bodyHeader.add(new JLabel("Body / Full Text:"), BorderLayout.WEST);

        JButton boldBtn = new JButton("B");
        boldBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        boldBtn.setToolTipText("Highlight text and click B to bold it (**text**)");
        boldBtn.setFocusPainted(false);
        boldBtn.setBackground(SIDEBAR_BG);
        boldBtn.setForeground(NAVY_BOTTOM);
        boldBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_LIGHT),
            new EmptyBorder(3, 10, 3, 10)
        ));
        boldBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bodyHeader.add(boldBtn, BorderLayout.EAST);

        bodyWrapper.add(bodyHeader, BorderLayout.NORTH);

        JTextArea bodyArea = new JTextArea(existing == null ? "" : existing.getBody());
        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bodyArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        boldBtn.addActionListener(e -> {
            String selectedText = bodyArea.getSelectedText();
            if (selectedText != null && !selectedText.isEmpty()) {
                bodyArea.replaceSelection("**" + selectedText + "**");
            } else {
                int pos = bodyArea.getCaretPosition();
                bodyArea.insert("****", pos);
                bodyArea.setCaretPosition(pos + 2);
            }
            bodyArea.requestFocusInWindow();
        });

        JScrollPane bodyScroll = new JScrollPane(bodyArea);
        bodyScroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        bodyWrapper.add(bodyScroll, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        JButton cancelBtn = createStyledButton("Cancel", TEXT_MUTED);
        JButton saveBtn = createStyledButton("Save Content", TEAL_PRIMARY);

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            if (titleField.getText().isBlank() || bodyArea.getText().isBlank()) {
                JOptionPane.showMessageDialog(dialog, "Title and body are required.");
                return;
            }
            try {
                if (existing == null) {
                    db.addContent((String) typeBox.getSelectedItem(), titleField.getText().trim(),
                            bodyArea.getText().trim(), (String) categoryBox.getSelectedItem(),
                            sourceField.getText().trim(), dateField.getText().trim(), chosenImagePath[0]);
                } else {
                    db.updateContent(existing.getId(), (String) typeBox.getSelectedItem(), titleField.getText().trim(),
                            bodyArea.getText().trim(), (String) categoryBox.getSelectedItem(),
                            sourceField.getText().trim(), dateField.getText().trim(), chosenImagePath[0]);
                }
                isSaved[0] = true;
                dialog.dispose();
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        buttonBar.add(cancelBtn);
        buttonBar.add(saveBtn);

        container.add(topFields, BorderLayout.NORTH);
        container.add(bodyWrapper, BorderLayout.CENTER);
        container.add(buttonBar, BorderLayout.SOUTH);

        dialog.add(container);
        dialog.setVisible(true);
        return isSaved[0];
    }

    /**
     * FUNCTION: Admin Tab for Quiz Questions (Create, Read, Update, Delete)
     */
    private JPanel createQuizAdminTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] columns = {"ID", "Category", "Question", "Correct Answer"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = styleModernTable(new JTable(tableModel));
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setMaxWidth(120);

        List<QuizQuestion> cachedQuestions = new ArrayList<>();
        Runnable refreshTable = () -> {
            tableModel.setRowCount(0);
            cachedQuestions.clear();
            try {
                cachedQuestions.addAll(db.getQuestions("All"));
                for (QuizQuestion q : cachedQuestions) {
                    tableModel.addRow(new Object[]{
                        q.getId(), q.getCategory(), q.getQuestion(), q.getCorrect()
                    });
                }
            } catch (SQLException ex) {
                showError(ex);
            }
        };

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        JButton addBtn = createStyledButton("+ Add Question", TEAL_PRIMARY);
        JButton editBtn = createStyledButton("✎ Edit Selected", NAVY_TOP);
        JButton deleteBtn = createStyledButton("✕ Delete Selected", new Color(220, 38, 38));

        addBtn.addActionListener(e -> {
            if (openQuestionEditor(null)) refreshTable.run();
        });

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a question row from the table first.");
                return;
            }
            if (openQuestionEditor(cachedQuestions.get(row))) refreshTable.run();
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a question row to delete.");
                return;
            }
            QuizQuestion selected = cachedQuestions.get(row);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this question?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    db.deleteQuestion(selected.getId());
                    refreshTable.run();
                } catch (SQLException ex) {
                    showError(ex);
                }
            }
        });

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        panel.add(actions, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refreshTable.run();
        return panel;
    }

    /**
     * FUNCTION: Add/Edit Quiz Question Modal
     * Validates all 4 multiple-choice options, correct answer key, and explanation before saving.
     */
    private boolean openQuestionEditor(QuizQuestion existing) {
        final boolean[] isSaved = {false};
        String[] choices = existing == null ? new String[]{"", "", "", ""} : existing.getChoices();

        JDialog dialog = new JDialog(this, existing == null ? "Add Quiz Question" : "Edit Quiz Question", true);
        dialog.setSize(520, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel container = new JPanel(new BorderLayout(10, 12));
        container.setBorder(new EmptyBorder(18, 20, 18, 20));
        container.setBackground(Color.WHITE);

        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 8));
        fields.setOpaque(false);

        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "Basics", "Effects", "Water Conservation", "Heat Safety", "Preparedness"
        });
        if (existing != null) categoryBox.setSelectedItem(existing.getCategory());

        JTextField questionField = new JTextField(existing == null ? "" : existing.getQuestion());
        JTextField choiceA = new JTextField(choices[0]);
        JTextField choiceB = new JTextField(choices[1]);
        JTextField choiceC = new JTextField(choices[2]);
        JTextField choiceD = new JTextField(choices[3]);
        JComboBox<String> correctBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        if (existing != null) correctBox.setSelectedItem(existing.getCorrect());
        JTextField explanationField = new JTextField(existing == null ? "" : existing.getExplanation());

        fields.add(new JLabel("Category:")); fields.add(categoryBox);
        fields.add(new JLabel("Question:")); fields.add(questionField);
        fields.add(new JLabel("Choice A:")); fields.add(choiceA);
        fields.add(new JLabel("Choice B:")); fields.add(choiceB);
        fields.add(new JLabel("Choice C:")); fields.add(choiceC);
        fields.add(new JLabel("Choice D:")); fields.add(choiceD);
        fields.add(new JLabel("Correct Answer:")); fields.add(correctBox);
        fields.add(new JLabel("Explanation:")); fields.add(explanationField);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        JButton cancelBtn = createStyledButton("Cancel", TEXT_MUTED);
        JButton saveBtn = createStyledButton("Save Question", TEAL_PRIMARY);

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            if (questionField.getText().isBlank() || choiceA.getText().isBlank() || choiceB.getText().isBlank()
                    || choiceC.getText().isBlank() || choiceD.getText().isBlank() || explanationField.getText().isBlank()) {
                JOptionPane.showMessageDialog(dialog, "Please complete all fields.");
                return;
            }
            try {
                if (existing == null) {
                    db.addQuestion((String) categoryBox.getSelectedItem(), questionField.getText().trim(),
                            choiceA.getText().trim(), choiceB.getText().trim(),
                            choiceC.getText().trim(), choiceD.getText().trim(),
                            (String) correctBox.getSelectedItem(), explanationField.getText().trim());
                } else {
                    db.updateQuestion(existing.getId(), (String) categoryBox.getSelectedItem(), questionField.getText().trim(),
                            choiceA.getText().trim(), choiceB.getText().trim(),
                            choiceC.getText().trim(), choiceD.getText().trim(),
                            (String) correctBox.getSelectedItem(), explanationField.getText().trim());
                }
                isSaved[0] = true;
                dialog.dispose();
            } catch (SQLException ex) {
                showError(ex);
            }
        });

        buttonBar.add(cancelBtn);
        buttonBar.add(saveBtn);

        container.add(fields, BorderLayout.CENTER);
        container.add(buttonBar, BorderLayout.SOUTH);

        dialog.add(container);
        dialog.setVisible(true);
        return isSaved[0];
    }

    // =========================================================================
    // 7. CUSTOM GRAPHICS COMPONENTS & UI HELPERS
    // =========================================================================

    /**
     * FUNCTION: Applies Consistent Styling & Alternating Row Colors to Admin JTables
     */
    private JTable styleModernTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setGridColor(BORDER_LIGHT);
        table.setSelectionBackground(new Color(204, 244, 237));
        table.setSelectionForeground(NAVY_BOTTOM);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(SIDEBAR_BG);
        table.getTableHeader().setForeground(NAVY_BOTTOM);

        // OOP PRINCIPLE: POLYMORPHISM (Overrides DefaultTableCellRenderer to alternate row striping)
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        return table;
    }

    /**
     * FUNCTION: Helper Container for Page Headers
     */
    private JPanel createPageContainer(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(12, 16));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(22, 28, 20, 28));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(NAVY_BOTTOM);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_MUTED);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subLabel);
        page.add(header, BorderLayout.NORTH);

        return page;
    }

    /**
     * FUNCTION: Helper Factory for Solid Admin Action Buttons
     */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(9, 15, 9, 15));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * FUNCTION: Sanitizes Special Characters (<, >, &) Before HTML Rendering
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * FUNCTION: Converts Plain Text + **Bold** Markdown into Styled HTML for JEditorPane
     */
    private String formatBodyAsHtml(String rawBody) {
        String safe = escapeHtml(rawBody == null ? "" : rawBody);
        safe = safe.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        safe = safe.replace("\n", "<br>");
        return "<html><body style='margin:0; padding:0; width:100%; line-height:1.45; text-align:justify;'>" + safe + "</body></html>";
    }

    /**
     * FUNCTION: Switches the Active View in the Central Workspace
     * Stops any active quiz countdown timer before swapping panels.
     */
    private void switchMainPage(JPanel newPage) {
        if (questionTimer != null && questionTimer.isRunning()) {
            questionTimer.stop();
        }
        mainContentArea.removeAll();
        mainContentArea.add(newPage, BorderLayout.CENTER);
        mainContentArea.revalidate();
        mainContentArea.repaint();
    }

    /**
     * FUNCTION: Centralized Exception Handler Dialog
     */
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "SINAG Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }

    // --- CUSTOM PAINTED UI CLASSES ---

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel and overrides paintComponent(Graphics g) to draw a sky-blue gradient
     * header banner with a gold icon badge and decorative wave swoosh.
     */
    private static class ContentPageBanner extends JPanel {
        ContentPageBanner(String symbol, String title, String subtitle, boolean circularBadge) {
            setOpaque(false);
            setLayout(new BorderLayout(16, 0));
            setBorder(new EmptyBorder(14, 20, 14, 24));

            JLabel iconTile = new JLabel(symbol, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(0, 0, new Color(253, 224, 71), getWidth(), getHeight(), SOLAR_GOLD_DK));
                    if (circularBadge) {
                        g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                        g2.setColor(new Color(255, 255, 255, 160));
                        g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                    } else {
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            iconTile.setPreferredSize(new Dimension(56, 56));
            iconTile.setFont(new Font("SansSerif", Font.BOLD, 24));
            iconTile.setForeground(NAVY_TOP);

            JPanel textStack = new JPanel();
            textStack.setOpaque(false);
            textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

            JLabel titleLbl = new JLabel(title);
            titleLbl.setFont(new Font("SansSerif", Font.BOLD, 24));
            titleLbl.setForeground(NAVY_BOTTOM);

            JLabel subLbl = new JLabel(subtitle);
            subLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            subLbl.setForeground(new Color(62, 82, 112));

            textStack.add(titleLbl);
            textStack.add(Box.createVerticalStrut(3));
            textStack.add(subLbl);

            JLabel shieldMark = new JLabel("🛡", SwingConstants.CENTER);
            shieldMark.setFont(new Font("SansSerif", Font.PLAIN, 44));
            shieldMark.setForeground(new Color(255, 255, 255, 195));

            add(iconTile, BorderLayout.WEST);
            add(textStack, BorderLayout.CENTER);
            add(shieldMark, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, new Color(238, 246, 255), w, 0, new Color(172, 212, 250)));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);

            g2.setColor(new Color(255, 255, 255, 115));
            Path2D swoosh = new Path2D.Double();
            swoosh.moveTo(w * 0.45, h);
            swoosh.curveTo(w * 0.65, h * 0.35, w * 0.85, h * 0.25, w, 0);
            swoosh.lineTo(w, h);
            swoosh.closePath();
            g2.fill(swoosh);

            g2.setColor(new Color(196, 218, 242));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to render the circular SINAG emblem and motto pill on the About page.
     */
    private class AboutHeroBanner extends JPanel {
        private final ImageIcon logoIcon = loadImageIcon("images/sinag-logo.jpg", 98, 98);

        AboutHeroBanner() {
            setOpaque(false);
            setLayout(new BorderLayout(24, 0));
            setBorder(new EmptyBorder(16, 28, 16, 28));

            JLabel emblem = new JLabel("", SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int s = Math.min(getWidth(), getHeight()) - 2;

                    g2.setColor(SOLAR_GOLD);
                    g2.fillOval(1, 1, s, s);
                    g2.setPaint(new GradientPaint(0, 0, NAVY_TOP, s, s, NAVY_BOTTOM));
                    g2.fillOval(5, 5, s - 8, s - 8);

                    if (logoIcon != null && logoIcon.getIconWidth() > 0) {
                        Shape clip = new java.awt.geom.Ellipse2D.Double(6, 6, s - 10, s - 10);
                        g2.setClip(clip);
                        g2.drawImage(logoIcon.getImage(), 6, 6, s - 10, s - 10, this);
                        g2.setClip(null);
                    } else {
                        g2.setColor(SOLAR_GOLD);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString("☀", (s - fm.stringWidth("☀")) / 2, 46);
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                        FontMetrics fm2 = g2.getFontMetrics();
                        g2.drawString("SINAG", (s - fm2.stringWidth("SINAG")) / 2, 74);
                    }
                    g2.dispose();
                }
            };
            emblem.setPreferredSize(new Dimension(106, 106));

            JPanel centerCol = new JPanel();
            centerCol.setOpaque(false);
            centerCol.setLayout(new BoxLayout(centerCol, BoxLayout.Y_AXIS));

            JLabel titleLbl = new JLabel("About SINAG");
            titleLbl.setFont(new Font("SansSerif", Font.BOLD | Font.ITALIC, 30));
            titleLbl.setForeground(NAVY_BOTTOM);
            titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel subLbl = new JLabel("El Niño Awareness and Preparedness System");
            subLbl.setFont(new Font("SansSerif", Font.ITALIC, 16));
            subLbl.setForeground(new Color(28, 56, 94));
            subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel mottoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            mottoRow.setOpaque(false);
            mottoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel leftLine = new JLabel("────────");
            leftLine.setForeground(new Color(148, 184, 224));

            JLabel mottoPill = new JLabel("Be Ready. Stay Safe.", SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(184, 216, 250));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            mottoPill.setFont(new Font("SansSerif", Font.BOLD | Font.ITALIC, 13));
            mottoPill.setForeground(NAVY_BOTTOM);
            mottoPill.setBorder(new EmptyBorder(5, 22, 5, 22));

            JLabel rightLine = new JLabel("────────");
            rightLine.setForeground(new Color(148, 184, 224));

            mottoRow.add(leftLine);
            mottoRow.add(mottoPill);
            mottoRow.add(rightLine);

            centerCol.add(titleLbl);
            centerCol.add(Box.createVerticalStrut(2));
            centerCol.add(subLbl);
            centerCol.add(Box.createVerticalStrut(8));
            centerCol.add(mottoRow);

            add(emblem, BorderLayout.WEST);
            add(centerCol, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, new Color(242, 248, 255), w, 0, new Color(186, 220, 252)));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 22, 22);

            g2.setColor(new Color(110, 166, 224, 65));
            g2.fillOval(w - 230, 22, 68, 68);
            g2.setColor(new Color(224, 240, 255));
            g2.fillOval(w - 206, 46, 20, 20);

            int hx = w - 135;
            int hy = 46;
            g2.setColor(new Color(110, 166, 224, 75));
            g2.fillRect(hx, hy + 18, 56, 38);
            g2.fillPolygon(new int[]{hx - 8, hx + 28, hx + 64}, new int[]{hy + 18, hy, hy + 18}, 3);

            g2.setColor(new Color(196, 218, 242));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 22, 22);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: ENCAPSULATION, INHERITANCE & POLYMORPHISM
     * - Inheritance: Extends JPanel to group a JRadioButton, letter badge, and answer label.
     * - Encapsulation: Keeps 'state', 'hovered', 'radio', and 'letterBadge' private; controlled via setVisualState().
     * - Polymorphism: Overrides paintComponent() to dynamically switch colors for DEFAULT, SELECTED, CORRECT, WRONG, and ELIMINATED states.
     */
    private static class QuizOptionCard extends JPanel {
        enum State { DEFAULT, SELECTED, CORRECT, WRONG, ELIMINATED }

        private State state = State.DEFAULT;
        private boolean hovered = false;
        private final JRadioButton radio;
        private final JLabel letterBadge;
        private final JLabel optionText;

        QuizOptionCard(char letter) {
            setOpaque(false);
            setLayout(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(4, 14, 4, 14));
            setPreferredSize(new Dimension(0, 42));
            setMinimumSize(new Dimension(0, 38));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            radio = new JRadioButton();
            radio.setOpaque(false);
            radio.setFocusPainted(false);
            radio.setMargin(new Insets(0, 0, 0, 0));

            letterBadge = new JLabel(String.valueOf(letter), SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color bg = switch (state) {
                        case SELECTED   -> NAVY_TOP;
                        case CORRECT    -> GREEN_ACTION;
                        case WRONG      -> new Color(220, 38, 38);
                        case ELIMINATED -> new Color(226, 232, 240);
                        default         -> new Color(224, 238, 254);
                    };
                    g2.setColor(bg);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            letterBadge.setPreferredSize(new Dimension(26, 26));
            letterBadge.setMinimumSize(new Dimension(26, 26));
            letterBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
            letterBadge.setForeground(NAVY_TOP);

            JPanel leftCluster = new JPanel(new GridBagLayout());
            leftCluster.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(0, 0, 0, 10);
            leftCluster.add(radio, gbc);

            gbc.gridx = 1;
            gbc.insets = new Insets(0, 0, 0, 0);
            leftCluster.add(letterBadge, gbc);

            optionText = new JLabel("");
            optionText.setFont(new Font("SansSerif", Font.BOLD, 13));
            optionText.setForeground(NAVY_BOTTOM);

            add(leftCluster, BorderLayout.WEST);
            add(optionText, BorderLayout.CENTER);

            MouseAdapter clickSelect = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (radio.isEnabled()) {
                        radio.doClick();
                    }
                }
            };
            addMouseListener(clickSelect);
            optionText.addMouseListener(clickSelect);
        }

        public JRadioButton getRadioButton() {
            return radio;
        }

        public boolean isSelected() {
            return radio.isSelected();
        }

        public boolean isOptionEnabled() {
            return radio.isEnabled();
        }

        public void setOptionEnabled(boolean enabled) {
            radio.setEnabled(enabled);
        }

        public void setOptionText(String text) {
            optionText.setText(text);
        }

        public void setVisualState(State newState) {
            this.state = newState;
            switch (newState) {
                case SELECTED -> {
                    letterBadge.setForeground(Color.WHITE);
                    optionText.setForeground(NAVY_BOTTOM);
                }
                case CORRECT -> {
                    letterBadge.setForeground(Color.WHITE);
                    optionText.setForeground(new Color(22, 101, 52));
                }
                case WRONG -> {
                    letterBadge.setForeground(Color.WHITE);
                    optionText.setForeground(new Color(153, 27, 27));
                }
                case ELIMINATED -> {
                    letterBadge.setForeground(TEXT_MUTED);
                    optionText.setForeground(TEXT_MUTED);
                }
                default -> {
                    letterBadge.setForeground(NAVY_TOP);
                    optionText.setForeground(NAVY_BOTTOM);
                }
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            Color fill = switch (state) {
                case SELECTED   -> new Color(232, 244, 255);
                case CORRECT    -> new Color(220, 252, 231);
                case WRONG      -> new Color(254, 226, 226);
                case ELIMINATED -> new Color(241, 245, 249);
                default         -> (hovered && radio.isEnabled()) ? new Color(242, 248, 255) : Color.WHITE;
            };
            Color border = switch (state) {
                case SELECTED   -> new Color(14, 102, 204);
                case CORRECT    -> GREEN_ACTION;
                case WRONG      -> new Color(220, 38, 38);
                default         -> new Color(214, 226, 242);
            };

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(state == State.DEFAULT ? 1.1f : 1.8f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JComponent and overrides paintComponent() to draw the vector globe & water droplet graphic in the Quiz.
     */
    private static class EarthWaterIllustration extends JComponent {
        EarthWaterIllustration() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(214, 238, 255));
            g2.fillOval(12, 14, 118, 118);

            g2.setPaint(new GradientPaint(18, 20, new Color(56, 152, 236), 118, 120, new Color(18, 92, 178)));
            g2.fillOval(18, 20, 104, 104);

            g2.setColor(new Color(74, 184, 96));
            g2.fillOval(34, 34, 34, 28);
            g2.fillOval(42, 66, 38, 36);
            g2.fillOval(78, 36, 26, 24);

            g2.setColor(NAVY_TOP);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(18, 20, 104, 104);

            Path2D drop = new Path2D.Double();
            double dx = 114, dy = 52;
            drop.moveTo(dx, dy);
            drop.curveTo(dx + 34, dy + 42, dx + 34, dy + 84, dx, dy + 84);
            drop.curveTo(dx - 34, dy + 84, dx - 34, dy + 42, dx, dy);
            drop.closePath();

            g2.setPaint(new GradientPaint(86, 62, new Color(165, 228, 255), 138, 134, new Color(56, 168, 236)));
            g2.fill(drop);
            g2.setColor(NAVY_TOP);
            g2.draw(drop);

            g2.setColor(new Color(46, 168, 82));
            g2.fillOval(104, 94, 20, 26);
            g2.setColor(new Color(22, 101, 52));
            g2.drawLine(114, 92, 114, 124);

            g2.dispose();
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to render each Content item in the left sidebar list, highlighting selected items in gold.
     */
    private static class ContentListItemCard extends JPanel {
        private final boolean selected;

        ContentListItemCard(Content item, int number, boolean selected) {
            this.selected = selected;
            setOpaque(false);
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(8, 10, 8, 10));

            JLabel leadIcon = new JLabel("✦", SwingConstants.CENTER);
            leadIcon.setFont(new Font("SansSerif", Font.BOLD, 14));
            leadIcon.setForeground(selected ? NAVY_BOTTOM : NAVY_TOP);
            leadIcon.setPreferredSize(new Dimension(24, 24));

            JLabel textLbl = new JLabel("<html><div style='width:162px;'>"
                    + "<b style='font-size:11px; color:#041834;'>" + escape(item.getTitle()) + "</b><br>"
                    + "<span style='font-size:9px; color:#5C6C84;'>" + escape(item.getCategory()) + "</span>"
                    + "</div></html>");

            JPanel badgeWrap = new JPanel(new GridBagLayout());
            badgeWrap.setOpaque(false);

            JLabel countBadge = new JLabel(String.valueOf(number), SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(selected ? SOLAR_GOLD : new Color(224, 236, 250));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            countBadge.setPreferredSize(new Dimension(24, 24));
            countBadge.setFont(new Font("SansSerif", Font.BOLD, 10));
            countBadge.setForeground(NAVY_BOTTOM);
            badgeWrap.add(countBadge);

            add(leadIcon, BorderLayout.WEST);
            add(textLbl, BorderLayout.CENTER);
            add(badgeWrap, BorderLayout.EAST);
        }

        private static String escape(String s) {
            return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = 2;
            int padY = 3;
            int w = getWidth() - padX * 2;
            int h = getHeight() - padY * 2;

            if (selected) {
                g2.setPaint(new GradientPaint(padX, padY, new Color(254, 238, 178), padX + w, padY + h, new Color(249, 212, 92)));
                g2.fillRoundRect(padX, padY, w, h, 14, 14);
                g2.setColor(SOLAR_GOLD_DK);
            } else {
                g2.setColor(new Color(246, 250, 255));
                g2.fillRoundRect(padX, padY, w, h, 14, 14);
                g2.setColor(new Color(222, 232, 244));
            }
            g2.drawRoundRect(padX, padY, w - 1, h - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: ENCAPSULATION, INHERITANCE & POLYMORPHISM
     * - Encapsulation: 'image', 'maxDisplayWidth', and 'maxDisplayHeight' are private; updated via setImage().
     * - Inheritance & Polymorphism: Extends JPanel and overrides getPreferredSize() and paintComponent()
     *   to scale images proportionally without stretching or distortion.
     */
    private static class RoundedImagePreview extends JPanel {
        private BufferedImage image;
        private final int maxDisplayWidth;
        private final int maxDisplayHeight;

        RoundedImagePreview() {
            this(620, 280);
        }

        RoundedImagePreview(int maxDisplayWidth, int maxDisplayHeight) {
            this.maxDisplayWidth = maxDisplayWidth;
            this.maxDisplayHeight = maxDisplayHeight;
            setOpaque(false);
            setBorder(new EmptyBorder(4, 0, 14, 0));
        }

        public void setImage(BufferedImage img) {
            this.image = img;
            revalidate();
            repaint();
        }

        private Dimension computeDrawSize(int containerWidth) {
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                return new Dimension(0, 0);
            }
            int limitW = containerWidth > 0 ? Math.min(containerWidth, maxDisplayWidth) : maxDisplayWidth;
            double aspect = (double) image.getHeight() / image.getWidth();

            int drawW = Math.min(image.getWidth(), limitW);
            int drawH = (int) Math.round(drawW * aspect);

            if (drawH > maxDisplayHeight) {
                drawH = maxDisplayHeight;
                drawW = (int) Math.round(drawH / aspect);
            }
            return new Dimension(drawW, drawH);
        }

        @Override
        public Dimension getPreferredSize() {
            if (image == null) return new Dimension(0, 0);
            int parentW = getParent() != null && getParent().getWidth() > 0 ? getParent().getWidth() : maxDisplayWidth;
            Dimension d = computeDrawSize(parentW);
            return new Dimension(parentW, d.height + 16);
        }

        @Override
        public Dimension getMaximumSize() {
            if (image == null) return new Dimension(0, 0);
            Dimension pref = getPreferredSize();
            return new Dimension(Integer.MAX_VALUE, pref.height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            Dimension d = computeDrawSize(getWidth());
            if (d.width <= 0 || d.height <= 0) {
                g2.dispose();
                return;
            }

            // Center horizontally inside the panel
            int drawX = Math.max(0, (getWidth() - d.width) / 2);
            int drawY = 2;

            Shape clip = new RoundRectangle2D.Double(drawX, drawY, d.width, d.height, 18, 18);
            g2.setClip(clip);
            g2.drawImage(image, drawX, drawY, d.width, d.height, this);
            g2.setClip(null);

            g2.setColor(BORDER_LIGHT);
            g2.drawRoundRect(drawX, drawY, d.width - 1, d.height - 1, 18, 18);
            g2.dispose();
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to paint the rounded light-blue workspace container inside the navy frame.
     */
    private static class RoundedWorkspacePanel extends JPanel {
        RoundedWorkspacePanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_CANVAS);
            g2.fillRoundRect(0, 0, getWidth() + 24, getHeight() + 24, 36, 36);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: ENCAPSULATION, INHERITANCE & POLYMORPHISM
     * - Inheritance: Extends JButton to inherit click events and rollover detection.
     * - Encapsulation: 'pageKey' and 'active' are private; state changes via setActive().
     * - Polymorphism: Overrides paintComponent() to render a gold gradient pill when active.
     */
    private static class NavPillButton extends JButton {
        private final String pageKey;
        private boolean active = false;

        NavPillButton(String icon, String text, String pageKey) {
            super(icon + "   " + text);
            this.pageKey = pageKey;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 14));
            setForeground(Color.WHITE);
        }

        public String getPageKey() {
            return pageKey;
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? NAVY_BOTTOM : new Color(230, 240, 252));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setPaint(new GradientPaint(0, 0, SOLAR_GOLD, getWidth(), 0, new Color(252, 211, 77)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JButton and overrides paintComponent() to draw stadium-pill buttons with hover states.
     */
    private static class PillButton extends JButton {
        private Color baseColor;
        private Color hoverColor;

        PillButton(String text, Color baseColor, Color hoverColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void setColors(Color baseColor, Color hoverColor) {
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) {
                g2.setColor(new Color(195, 206, 220));
            } else {
                g2.setColor(getModel().isRollover() ? hoverColor : baseColor);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to draw the Home hero drought image blended with a navy gradient overlay.
     */
    private class HeroBannerPanel extends JPanel {
        private BufferedImage backgroundImage;

        HeroBannerPanel(String imagePath) {
            setOpaque(false);
            try {
                File imageFile = new File(imagePath);
                if (imageFile.isFile()) backgroundImage = ImageIO.read(imageFile);
                if (backgroundImage == null) {
                    java.net.URL resource = getClass().getResource("/images/hero-drought.png");
                    if (resource != null) backgroundImage = ImageIO.read(resource);
                }
            } catch (Exception ignored) {
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w, h, 24, 24);
            g2.setClip(clip);

            if (backgroundImage != null) {
                g2.drawImage(backgroundImage, 0, 0, w, h, this);
                g2.setPaint(new GradientPaint(
                    0, 0, new Color(10, 42, 82, 235),
                    w * 0.72f, 0, new Color(14, 72, 128, 75)
                ));
                g2.fillRect(0, 0, w, h);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(11, 52, 102), w, h, new Color(24, 118, 178)));
                g2.fillRect(0, 0, w, h);
            }

            g2.setClip(null);
            g2.setColor(new Color(180, 206, 234));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 24, 24);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to draw the semi-transparent glassmorphic weather card.
     */
    private static class GlassWeatherPanel extends JPanel {
        GlassWeatherPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(36, 78, 122, 165), 0, h, new Color(22, 54, 92, 195)));
            g2.fillRoundRect(0, 0, w, h, 20, 20);
            g2.setColor(new Color(255, 255, 255, 95));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JLabel to paint a custom vector sun-and-cloud weather icon.
     */
    private static class SunCloudGraphic extends JLabel {
        SunCloudGraphic() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(253, 224, 71, 80));
            g2.fillOval(2, 2, 32, 32);
            g2.setPaint(new GradientPaint(5, 5, new Color(254, 240, 138), 28, 28, SOLAR_GOLD));
            g2.fillOval(6, 6, 24, 24);

            g2.setColor(new Color(248, 250, 252, 240));
            g2.fillOval(18, 18, 18, 16);
            g2.fillOval(28, 20, 16, 14);
            g2.fillRoundRect(12, 24, 36, 14, 14, 14);

            g2.dispose();
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to draw pastel gradient module cards with hover border glow.
     */
    private static class GradientModuleCard extends JPanel {
        private final ModuleCardStyle style;
        private boolean hovered = false;

        GradientModuleCard(ModuleCardStyle style) {
            this.style = style;
            setOpaque(false);
        }

        public void setHovered(boolean hovered) {
            this.hovered = hovered;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(15, 41, 78, hovered ? 28 : 14));
            g2.fillRoundRect(2, 4, w - 4, h - 4, 22, 22);

            g2.setPaint(new GradientPaint(0, 0, style.gradStart, w, h, style.gradEnd));
            g2.fillRoundRect(0, 0, w - 2, h - 3, 20, 20);

            g2.setColor(new Color(255, 255, 255, 55));
            g2.fillOval(w - 115, -20, 130, 130);

            g2.setColor(hovered ? style.circleColor : style.borderColor);
            g2.setStroke(new BasicStroke(hovered ? 1.8f : 1.2f));
            g2.drawRoundRect(0, 0, w - 3, h - 4, 20, 20);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & POLYMORPHISM
     * Extends JPanel to draw the gold reminder bar with a city-skyline silhouette at the bottom of Home.
     */
    private static class ReminderBannerPanel extends JPanel {
        ReminderBannerPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 0, new Color(254, 243, 199), w, 0, new Color(252, 211, 77)));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);

            g2.setColor(new Color(217, 155, 28, 55));
            int[] bx = {w - 160, w - 138, w - 118, w - 95, w - 72, w - 50, w - 30};
            int[] bw = {18, 16, 20, 18, 18, 16, 22};
            int[] bh = {22, 32, 18, 28, 20, 30, 16};
            for (int i = 0; i < bx.length; i++) {
                g2.fillRect(bx[i], h - bh[i] - 2, bw[i], bh[i]);
            }

            g2.setColor(new Color(245, 190, 66));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * OOP PRINCIPLE: INHERITANCE & ABSTRACTION
     * Extends JPanel and implements the Scrollable interface contract so JScrollPane
     * automatically tracks viewport width (wrapping HTML text without horizontal scrollbars).
     */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }
        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }
        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * OOP PRINCIPLE: ENCAPSULATION, INHERITANCE & POLYMORPHISM
     * Reusable rounded card container encapsulating cornerRadius, fillColor, and borderColor.
     */
    private static class RoundedPanel extends JPanel {
        private final int cornerRadius;
        private Color fillColor;
        private Color borderColor;

        RoundedPanel(int cornerRadius, Color fillColor, Color borderColor) {
            this.cornerRadius = cornerRadius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * FUNCTION: Application Entry Point
     * Launches SinagApp safely on the Swing Event Dispatch Thread (EDT).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            try {
                new SinagApp().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "SINAG Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}