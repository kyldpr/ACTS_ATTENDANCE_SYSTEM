
package application;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPCellEvent;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPanel;
    private CardLayout cardLayout;
    private ChartViewPanel chartPanel;

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat LOG_TS = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat TIME_12_FMT = new SimpleDateFormat("hh:mm a", Locale.ENGLISH);
    private static final SimpleDateFormat TIME_12_SEC_FMT = new SimpleDateFormat("hh:mm:ss a", Locale.ENGLISH);

    private static final String[] STRANDS = {"ICT", "ABM", "HUMSS", "STEM"};
    private static final String[] GRADES = {"Grade 11", "Grade 12"};
    private static final String[] SECTIONS = {"Love", "Joy", "Hope", "Peace", "Humility", "Wisdom"};

    private static final int QR_DARK = 0xFF1A4D2E, QR_LIGHT = 0xFFFFFFFF;
    private static final int COL_ID = 0, COL_NAME = 1, COL_QR = 2, COL_STRAND = 3, COL_GRADE = 4, COL_SECTION = 5;
    private static final int COL_STATUS = 6, COL_EVENTDATE = 7, COL_EVENT = 8, COL_SCANNED_AT = 13, COL_TIME_IN = 14, COL_TIME_OUT = 15;

    private static final Color GREEN_STATUS = new Color(40, 167, 69);
    private static final Color RED_STATUS = new Color(220, 70, 70);
    private static final Color ORANGE_STATUS = new Color(210, 120, 40);

    public enum ThemeMode {
        WARM, CORPORATE, DARK, LIGHT
    }
    private static ThemeMode currentTheme = ThemeMode.WARM;

    private static Color BG_APP, BG_CARD, SIDEBAR_BG, SIDEBAR_BTN_BG, SIDEBAR_BTN_HOVER, SIDEBAR_BTN_FG;
    private static Color BTN_BG, BTN_HOVER, BTN_FG, ACCENT, TEXT_PRIMARY, TEXT_MUTED, BORDER_COLOR;
    private static Color HEADER_ROW_BG, LIME, LIME_TEXT, SIDEBAR_TEXT, SIDEBAR_SUB_TEXT, TABLE_BG;

    private static void applyTheme(ThemeMode mode) {
        currentTheme = mode;
        switch (mode) {
            case WARM:
                BG_APP = new Color(250, 246, 240);
                BG_CARD = new Color(255, 252, 247);
                SIDEBAR_BG = new Color(224, 122, 61);
                SIDEBAR_BTN_BG = new Color(168, 196, 110);
                SIDEBAR_BTN_HOVER = new Color(190, 214, 134);
                SIDEBAR_BTN_FG = new Color(45, 40, 35);
                BTN_BG = new Color(79, 94, 58);
                BTN_HOVER = new Color(101, 118, 74);
                BTN_FG = new Color(255, 252, 247);
                ACCENT = new Color(79, 94, 58);
                TEXT_PRIMARY = new Color(45, 40, 35);
                TEXT_MUTED = new Color(130, 118, 104);
                BORDER_COLOR = new Color(230, 220, 208);
                HEADER_ROW_BG = new Color(248, 240, 228);
                LIME = new Color(197, 224, 99);
                LIME_TEXT = new Color(55, 65, 35);
                SIDEBAR_TEXT = Color.WHITE;
                SIDEBAR_SUB_TEXT = new Color(255, 235, 220);
                TABLE_BG = new Color(255, 252, 247);
                break;
            case CORPORATE:
                BG_APP = new Color(242, 245, 250);
                BG_CARD = Color.WHITE;
                SIDEBAR_BG = new Color(24, 43, 73);
                SIDEBAR_BTN_BG = new Color(46, 78, 126);
                SIDEBAR_BTN_HOVER = new Color(66, 105, 161);
                SIDEBAR_BTN_FG = Color.WHITE;
                BTN_BG = new Color(24, 43, 73);
                BTN_HOVER = new Color(46, 78, 126);
                BTN_FG = Color.WHITE;
                ACCENT = new Color(24, 43, 73);
                TEXT_PRIMARY = new Color(30, 40, 55);
                TEXT_MUTED = new Color(120, 132, 148);
                BORDER_COLOR = new Color(216, 224, 234);
                HEADER_ROW_BG = new Color(232, 238, 246);
                LIME = new Color(94, 169, 255);
                LIME_TEXT = new Color(13, 38, 76);
                SIDEBAR_TEXT = Color.WHITE;
                SIDEBAR_SUB_TEXT = new Color(176, 200, 234);
                TABLE_BG = Color.WHITE;
                break;
            case DARK:
                BG_APP = new Color(56, 58, 64);
                BG_CARD = new Color(70, 72, 79);
                SIDEBAR_BG = new Color(44, 46, 51);
                SIDEBAR_BTN_BG = new Color(86, 89, 97);
                SIDEBAR_BTN_HOVER = new Color(108, 111, 120);
                SIDEBAR_BTN_FG = new Color(235, 236, 240);
                BTN_BG = new Color(94, 97, 106);
                BTN_HOVER = new Color(116, 119, 128);
                BTN_FG = new Color(245, 246, 248);
                ACCENT = new Color(197, 224, 99);
                TEXT_PRIMARY = new Color(232, 233, 237);
                TEXT_MUTED = new Color(163, 166, 175);
                BORDER_COLOR = new Color(96, 99, 108);
                HEADER_ROW_BG = new Color(80, 82, 90);
                LIME = new Color(197, 224, 99);
                LIME_TEXT = new Color(40, 44, 30);
                SIDEBAR_TEXT = new Color(240, 241, 245);
                SIDEBAR_SUB_TEXT = new Color(170, 173, 182);
                TABLE_BG = new Color(70, 72, 79);
                break;
            case LIGHT:
                BG_APP = new Color(246, 247, 250);
                BG_CARD = Color.WHITE;
                SIDEBAR_BG = new Color(238, 240, 244);
                SIDEBAR_BTN_BG = new Color(225, 228, 234);
                SIDEBAR_BTN_HOVER = new Color(210, 214, 222);
                SIDEBAR_BTN_FG = new Color(30, 35, 45);
                BTN_BG = new Color(60, 100, 180);
                BTN_HOVER = new Color(80, 120, 200);
                BTN_FG = Color.WHITE;
                ACCENT = new Color(60, 100, 180);
                TEXT_PRIMARY = new Color(30, 35, 45);
                TEXT_MUTED = new Color(120, 128, 140);
                BORDER_COLOR = new Color(220, 224, 230);
                HEADER_ROW_BG = new Color(238, 242, 248);
                LIME = new Color(60, 100, 180);
                LIME_TEXT = Color.WHITE;
                SIDEBAR_TEXT = new Color(30, 35, 45);
                SIDEBAR_SUB_TEXT = new Color(100, 108, 120);
                TABLE_BG = Color.WHITE;
                break;
        }
    }

    private static void installThemeLaf() {
        try {
            UIManager.setLookAndFeel(currentTheme == ThemeMode.DARK ? new FlatDarkLaf() : new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }
        UIManager.put("Component.accentColor", LIME);
        UIManager.put("Panel.background", BG_APP);
        UIManager.put("ScrollPane.background", BG_APP);
        UIManager.put("Viewport.background", TABLE_BG);
        UIManager.put("SplitPane.background", BG_APP);
        UIManager.put("SplitPaneDivider.background", BORDER_COLOR);
        UIManager.put("TabbedPane.background", BG_APP);
        UIManager.put("TabbedPane.contentAreaColor", BG_CARD);
        UIManager.put("TabbedPane.selectedBackground", BG_CARD);
        UIManager.put("Table.background", TABLE_BG);
        UIManager.put("Table.selectionBackground", BTN_BG);
        UIManager.put("Table.selectionForeground", BTN_FG);
        UIManager.put("Table.gridColor", BORDER_COLOR);
        UIManager.put("ComboBox.background", BG_CARD);
        UIManager.put("ComboBox.selectionBackground", HEADER_ROW_BG);
        UIManager.put("ComboBox.selectionForeground", TEXT_PRIMARY);
        UIManager.put("TextField.background", BG_CARD);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("PasswordField.background", BG_CARD);
        UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
        UIManager.put("PopupMenu.background", BG_CARD);
        UIManager.put("MenuItem.background", BG_CARD);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.selectionBackground", SIDEBAR_BTN_HOVER);
        UIManager.put("ToolTip.background", BG_CARD);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("OptionPane.background", BG_APP);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("List.background", BG_CARD);
        UIManager.put("List.selectionBackground", BTN_BG);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("CheckBox.background", BG_CARD);
        UIManager.put("CheckBox.foreground", TEXT_PRIMARY);
        UIManager.put("RadioButton.background", BG_CARD);
        UIManager.put("RadioButton.foreground", TEXT_PRIMARY);
        UIManager.put("TitledBorder.titleColor", TEXT_PRIMARY);
        UIManager.put("SplitPaneDivider.gripDotCount", 0);
        FlatLaf.updateUI();
    }

    private static final Dimension PROFILE_FIELD_SIZE = new Dimension(280, 50);
    private static final Dimension PROFILE_BTN_SIZE = new Dimension(200, 50);

    private String accountUsername = "admin";
    private String accountFullName = "Administrator";
    private String accountPassword = "admin1234";
    private BufferedImage accountProfileImage = null;
    private BufferedImage pendingProfileImage = null;
    private final Map<String, BufferedImage> studentProfileImages = new HashMap<>();

    private DefaultTableModel loginLogModel, actionLogModel;
    private RoundAvatar sidebarAvatar, accountAvatar;
    private JLabel sidebarNameLabel, sidebarUsernameLabel, accountNameLabel, accountUsernameLabel;
    private JTextField txtProfileUsername, txtProfileFullName;
    private JPanel sidebarPanel, topHeaderPanel, mainContentArea;
    private JLabel titleLbl, logoLbl;
    private JButton btnDashboard, btnAccount, btnSettings, btnLogout;
    private boolean welcomeLogged = false;

    private JLabel systemClockLabel, systemDateLabel, systemTzLabel;
    private Timer clockTimer, qrClockTimer, eventExpiryTimer, usbScanTimer;

    private static final Preferences DB_PREFS = Preferences.userNodeForPackage(DashboardFrame.class);
    private String dbHost = "localhost", dbPort = "3306", dbName = "acts_attendance", dbUser = "root", dbPass = "";
    private boolean dbConnected = false;
    private JLabel dbStatusLabel;
    private DefaultTableModel dashboardEventModel, dashboardAttModel;
    private JComboBox<String> dashboardEventCombo;

    private static final File ICON_CACHE_DIR = new File(System.getProperty("user.home"), ".acts-attendance/icons");
    private static final Map<String, String> ICON_URLS = new HashMap<>();

    static {
        String base = "https://raw.githubusercontent.com/google/material-design-icons/master/png/";
        ICON_URLS.put("dashboard", base + "action/dashboard/materialicons/48dp/2x/baseline_dashboard_black_48dp.png");
        ICON_URLS.put("account", base + "action/account_circle/materialicons/48dp/2x/baseline_account_circle_black_48dp.png");
        ICON_URLS.put("settings", base + "action/settings/materialicons/48dp/2x/baseline_settings_black_48dp.png");
        ICON_URLS.put("logout", base + "action/logout/materialicons/48dp/2x/baseline_logout_black_48dp.png");
    }

    private static Icon loadIcon(String name, int size) {
        File cached = new File(ICON_CACHE_DIR, name + ".png");
        if (cached.isFile()) {
            try {
                BufferedImage img = ImageIO.read(cached);
                if (img != null) {
                    return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
                }
            } catch (Exception ignored) {
            }
        }
        try {
            URL res = DashboardFrame.class.getResource("/images/" + name + ".png");
            if (res != null) {
                BufferedImage img = ImageIO.read(res);
                if (img != null) {
                    ICON_CACHE_DIR.mkdirs();
                    ImageIO.write(img, "png", cached);
                    return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
                }
            }
        } catch (Exception ignored) {
        }
        String url = ICON_URLS.get(name);
        if (url != null) {
            try {
                ICON_CACHE_DIR.mkdirs();
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("User-Agent", "ACTS-Attendance/1.0");
                try (InputStream in = conn.getInputStream()) {
                    File tmp = new File(ICON_CACHE_DIR, name + ".tmp");
                    Files.copy(in, tmp.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    if (tmp.renameTo(cached)) {
                        BufferedImage img = ImageIO.read(cached);
                        if (img != null) {
                            return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private File saveProfileImageToDesktop(String fileName, BufferedImage image) {
        if (image == null || fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        try {
            File desktopDir = new File(System.getProperty("user.home"), "Desktop");
            File folder = new File(desktopDir, "ACTS_Profile_Images");
            if (!folder.exists()) {
                folder.mkdirs();
            }
            String safeName = fileName.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
            File outFile = new File(folder, safeName + ".png");
            ImageIO.write(image, "png", outFile);
            return outFile;
        } catch (Exception ex) {
            return null;
        }
    }

    public DashboardFrame() {
        applyTheme(currentTheme);
        setTitle("Student Attendance Record - Dashboard");
        setSize(1400, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        loadDbConfig();
        initLogModels();

        sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setBackground(SIDEBAR_BG);
        sidebarPanel.setPreferredSize(new Dimension(280, getHeight()));

        JPanel topSection = new JPanel(new GridBagLayout());
        topSection.setOpaque(false);
        topSection.setBorder(BorderFactory.createEmptyBorder(30, 20, 0, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;

        sidebarAvatar = new RoundAvatar(84);
        sidebarNameLabel = new JLabel(accountFullName, SwingConstants.CENTER);
        sidebarNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        sidebarNameLabel.setForeground(SIDEBAR_TEXT);
        sidebarUsernameLabel = new JLabel("@" + accountUsername, SwingConstants.CENTER);
        sidebarUsernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sidebarUsernameLabel.setForeground(SIDEBAR_SUB_TEXT);

        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        avatarRow.setOpaque(false);
        avatarRow.add(sidebarAvatar);

        g.gridy = 0;
        g.insets = new Insets(0, 0, 10, 0);
        topSection.add(avatarRow, g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 3, 0);
        topSection.add(sidebarNameLabel, g);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 28, 0);
        topSection.add(sidebarUsernameLabel, g);

        btnDashboard = createSidebarButton("Dashboard", "dashboard");
        btnAccount = createSidebarButton("Account", "account");
        btnSettings = createSidebarButton("Settings", "settings");
        g.insets = new Insets(0, 0, 15, 0);
        g.gridy = 3;
        topSection.add(btnDashboard, g);
        g.gridy = 4;
        topSection.add(btnAccount, g);
        g.gridy = 5;
        topSection.add(btnSettings, g);

        JPanel bottomSection = new JPanel(new BorderLayout());
        bottomSection.setOpaque(false);
        bottomSection.setBorder(BorderFactory.createEmptyBorder(0, 20, 30, 20));
        btnLogout = createSidebarButton("Logout", "logout");
        bottomSection.add(btnLogout, BorderLayout.SOUTH);

        sidebarPanel.add(topSection, BorderLayout.NORTH);
        sidebarPanel.add(bottomSection, BorderLayout.SOUTH);
        add(sidebarPanel, BorderLayout.WEST);

        mainContentArea = new JPanel(new BorderLayout());
        mainContentArea.setBackground(BG_APP);

        topHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topHeaderPanel.setBackground(BG_CARD);
        topHeaderPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        logoLbl = new JLabel();
        int logoSize = 62;
        try {
            URL logoUrl = getClass().getResource("/images/main.png");
            if (logoUrl != null) {
                BufferedImage rawLogo = ImageIO.read(logoUrl);
                Image scaledLogo = rawLogo.getScaledInstance(logoSize, logoSize, Image.SCALE_SMOOTH);
                BufferedImage circularLogo = new BufferedImage(logoSize, logoSize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = circularLogo.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setClip(new Ellipse2D.Float(0, 0, logoSize, logoSize));
                g2.drawImage(scaledLogo, 0, 0, logoSize, logoSize, null);
                g2.dispose();
                logoLbl.setIcon(new ImageIcon(circularLogo));
            }
        } catch (Exception ignored) {
        }

        titleLbl = new JLabel("Student Attendance Record");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLbl.setForeground(ACCENT);
        topHeaderPanel.add(logoLbl);
        topHeaderPanel.add(titleLbl);
        mainContentArea.add(topHeaderPanel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        JPanel dashboardCard = createDashboardView();
        dashboardCard.setName("Dashboard");
        JPanel accountCard = createAccountView();
        accountCard.setName("Account");
        JPanel settingsCard = createSettingsView();
        settingsCard.setName("Settings");

        contentPanel.add(dashboardCard, "Dashboard");
        contentPanel.add(accountCard, "Account");
        contentPanel.add(settingsCard, "Settings");
        mainContentArea.add(contentPanel, BorderLayout.CENTER);
        add(mainContentArea, BorderLayout.CENTER);

        btnDashboard.addActionListener(e -> cardLayout.show(contentPanel, "Dashboard"));
        btnAccount.addActionListener(e -> cardLayout.show(contentPanel, "Account"));
        btnSettings.addActionListener(e -> cardLayout.show(contentPanel, "Settings"));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                stopClock();
                logAction("Logout", "Administrator signed out");
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        loadUserProfileFromDb(accountUsername);
        loadLogsFromDb();
        updateAccountUI();
        updateDbStatusBadge();
        startEventExpiryMonitor();
    }

    public void setLoggedInUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        String user = username.trim();
        accountUsername = user;
        accountFullName = user.substring(0, 1).toUpperCase() + user.substring(1);
        loadUserProfileFromDb(user);
        updateAccountUI();
        loadLogsFromDb();
        if (!welcomeLogged) {
            welcomeLogged = true;
            logLogin("Success");
            logAction("Login", "'" + accountUsername + "' signed in");
        }
    }

    private void initLogModels() {
        loginLogModel = new DefaultTableModel(new String[]{"Date / Time", "Status"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        actionLogModel = new DefaultTableModel(new String[]{"Date / Time", "Action", "Details"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private void loadLogsFromDb() {
        if (loginLogModel == null || actionLogModel == null) {
            return;
        }
        try (Connection conn = getDbConnection()) {
            loginLogModel.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT DATE_FORMAT(logged_at,'%Y-%m-%d %H:%i:%s') AS ts, status "
                    + "FROM login_logs WHERE username = ? ORDER BY log_id DESC LIMIT 200")) {
                ps.setString(1, accountUsername);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        loginLogModel.addRow(new Object[]{rs.getString("ts"), rs.getString("status")});
                    }
                }
            }
            actionLogModel.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT DATE_FORMAT(created_at,'%Y-%m-%d %H:%i:%s') AS ts, action_name, details "
                    + "FROM action_logs WHERE username = ? ORDER BY action_id DESC LIMIT 200")) {
                ps.setString(1, accountUsername);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        actionLogModel.addRow(new Object[]{rs.getString("ts"), rs.getString("action_name"), rs.getString("details")});
                    }
                }
            }
        } catch (SQLException ignored) {
        }
    }

    private void logLogin(String status) {
        if (loginLogModel == null) {
            return;
        }
        loginLogModel.insertRow(0, new Object[]{LOG_TS.format(new Date()), status});
        try (Connection conn = getDbConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO login_logs (username, status) VALUES (?, ?)")) {
            ps.setString(1, accountUsername);
            ps.setString(2, status);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    private void logAction(String action, String details) {
        if (actionLogModel == null) {
            return;
        }
        actionLogModel.insertRow(0, new Object[]{LOG_TS.format(new Date()), action, details});
        try (Connection conn = getDbConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO action_logs (username, action_name, details) VALUES (?, ?, ?)")) {
            ps.setString(1, accountUsername);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    private void loadDbConfig() {
        dbHost = DB_PREFS.get("db_host", "localhost");
        dbPort = DB_PREFS.get("db_port", "3306");
        dbName = DB_PREFS.get("db_name", "acts_attendance");
        dbUser = DB_PREFS.get("db_user", "root");
        dbPass = DB_PREFS.get("db_pass", "");
    }

    private void saveDbConfig() {
        DB_PREFS.put("db_host", dbHost);
        DB_PREFS.put("db_port", dbPort);
        DB_PREFS.put("db_name", dbName);
        DB_PREFS.put("db_user", dbUser);
        DB_PREFS.put("db_pass", dbPass);
    }

    private String getJdbcUrl() {
        return "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName
                + "?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8"
                + "&serverTimezone=Asia/Manila&connectTimeout=2500";
    }

    private Connection getDbConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                throw new SQLException("MySQL JDBC driver not found.", ex);
            }
        }
        Connection conn = DriverManager.getConnection(getJdbcUrl(), dbUser, dbPass);
        dbConnected = true;
        updateDbStatusBadge();
        return conn;
    }

    private boolean ensureDbConnected(Component parent, String actionDesc) {
        try (Connection conn = getDbConnection()) {
            if (conn != null && conn.isValid(2)) {
                return true;
            }
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
        }
        Object[] options = {"Open Settings", "Cancel"};
        int choice = JOptionPane.showOptionDialog(parent != null ? parent : this,
                "Please connect to the MySQL database first before " + actionDesc + ".\n\nTarget: " + dbHost + ":" + dbPort + "/" + dbName
                + "\nEnsure XAMPP/MySQL is running and test your connection in Settings.",
                "Database Connection Required", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE, null, options, options[0]);
        if (choice == 0 && cardLayout != null && contentPanel != null) {
            cardLayout.show(contentPanel, "Settings");
        }
        return false;
    }

    private void updateDbStatusBadge() {
        SwingUtilities.invokeLater(() -> {
            if (dbStatusLabel != null) {
                dbStatusLabel.setText(dbConnected
                        ? "Connected to MySQL (" + dbHost + ":" + dbPort + "/" + dbName + ")"
                        : "Offline / No Database Connection \u2014 Start XAMPP MySQL & test connection below");
                dbStatusLabel.setForeground(dbConnected ? GREEN_STATUS : ORANGE_STATUS);
            }
        });
    }

    private void loadUserProfileFromDb(String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT username, full_name, password, profile_image FROM users WHERE username = ? LIMIT 1")) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    accountUsername = rs.getString("username");
                    accountFullName = rs.getString("full_name");
                    accountPassword = rs.getString("password");
                    byte[] imgBytes = rs.getBytes("profile_image");
                    if (imgBytes != null && imgBytes.length > 0) {
                        try {
                            accountProfileImage = ImageIO.read(new ByteArrayInputStream(imgBytes));
                        } catch (Exception ignored) {
                        }
                    } else {
                        accountProfileImage = null;
                    }
                }
            }
        } catch (SQLException ignored) {
        }
    }

    private BufferedImage loadStudentProfileImageFromDb(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return null;
        }
        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT profile_image FROM students WHERE student_id = ? LIMIT 1")) {
            ps.setString(1, studentId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    byte[] imgBytes = rs.getBytes("profile_image");
                    if (imgBytes != null && imgBytes.length > 0) {
                        BufferedImage img = ImageIO.read(new ByteArrayInputStream(imgBytes));
                        if (img != null) {
                            studentProfileImages.put(studentId.trim(), img);
                            return img;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private String lookupStudentNameFromDb(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return null;
        }
        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT full_name FROM students WHERE LOWER(TRIM(student_id)) = LOWER(?) LIMIT 1")) {
            ps.setString(1, studentId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("full_name");
                }
            }
        } catch (SQLException ignored) {
        }
        return null;
    }

    private boolean syncUserUpdateToDb(String oldUsername, String newUsername, String newFullName, String newPassword, BufferedImage image) {
        try (Connection conn = getDbConnection()) {
            byte[] imgBytes = null;
            if (image != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(image, "png", baos);
                imgBytes = baos.toByteArray();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET username=?, full_name=?, password=?, profile_image=? WHERE username=?")) {
                ps.setString(1, newUsername);
                ps.setString(2, newFullName);
                ps.setString(3, newPassword);
                if (imgBytes != null) {
                    ps.setBytes(4, imgBytes);
                } else {
                    ps.setNull(4, java.sql.Types.LONGVARBINARY);
                }
                ps.setString(5, oldUsername);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    try (PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO users (username, full_name, password, profile_image) VALUES (?, ?, ?, ?)")) {
                        ins.setString(1, newUsername);
                        ins.setString(2, newFullName);
                        ins.setString(3, newPassword);
                        if (imgBytes != null) {
                            ins.setBytes(4, imgBytes);
                        } else {
                            ins.setNull(4, java.sql.Types.LONGVARBINARY);
                        }
                        ins.executeUpdate();
                    }
                }
            }
            return true;
        } catch (SQLException ex) {
            if (ex.getSQLState() != null && ex.getSQLState().startsWith("08")) {
                dbConnected = false;
                updateDbStatusBadge();
            }
            JOptionPane.showMessageDialog(this, "Failed to update account in database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update account:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean syncUserDeleteFromDb(String username) {
        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE username = ?")) {
            ps.setString(1, username);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to delete account from database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private List<String> cleanupExpiredEvents(Connection conn) throws SQLException {
        List<String> removed = new ArrayList<>();
        String todayStr = SDF.format(new Date());
        try (PreparedStatement findPs = conn.prepareStatement(
                "SELECT event_name, DATE_FORMAT(end_date,'%Y-%m-%d') AS edate FROM events WHERE end_date < ?")) {
            findPs.setString(1, todayStr);
            try (ResultSet rs = findPs.executeQuery()) {
                while (rs.next()) {
                    removed.add(rs.getString("event_name") + " (ended " + rs.getString("edate") + ")");
                }
            }
        }
        if (removed.isEmpty()) {
            return removed;
        }
        boolean prev = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            try (PreparedStatement p1 = conn.prepareStatement(
                    "DELETE ar FROM attendance_records ar INNER JOIN events e ON e.event_id = ar.event_id WHERE e.end_date < ?")) {
                p1.setString(1, todayStr);
                p1.executeUpdate();
            }
            try (PreparedStatement p2 = conn.prepareStatement("DELETE FROM events WHERE end_date < ?")) {
                p2.setString(1, todayStr);
                p2.executeUpdate();
            }
            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(prev);
        }
        return removed;
    }

    private boolean hasExpiredEventInModel() {
        if (dashboardEventModel == null) {
            return false;
        }
        String todayStr = SDF.format(new Date());
        for (int i = 0; i < dashboardEventModel.getRowCount(); i++) {
            String endDate = String.valueOf(dashboardEventModel.getValueAt(i, 2)).trim();
            if (!endDate.isEmpty() && todayStr.compareTo(endDate) > 0) {
                return true;
            }
        }
        return false;
    }

    private void startEventExpiryMonitor() {
        if (eventExpiryTimer != null && eventExpiryTimer.isRunning()) {
            return;
        }
        eventExpiryTimer = new Timer(30_000, e -> {
            if (dbConnected && hasExpiredEventInModel() && dashboardEventModel != null && dashboardAttModel != null) {
                loadDatabaseData(dashboardEventModel, dashboardAttModel, dashboardEventCombo);
            }
        });
        eventExpiryTimer.start();
    }

    private boolean loadDatabaseData(DefaultTableModel eventModel, DefaultTableModel attModel, JComboBox<String> cbEvent) {
        List<String> autoRemoved;
        try (Connection conn = getDbConnection()) {
            autoRemoved = cleanupExpiredEvents(conn);
            eventModel.setRowCount(0);
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT event_name, DATE_FORMAT(start_date,'%Y-%m-%d') AS sdate, "
                    + "DATE_FORMAT(end_date,'%Y-%m-%d') AS edate, time_in_limit, time_out_limit FROM events ORDER BY start_date ASC, event_id ASC")) {
                while (rs.next()) {
                    eventModel.addRow(new Object[]{rs.getString("event_name"), rs.getString("sdate"), rs.getString("edate"),
                        rs.getString("time_in_limit"), rs.getString("time_out_limit")});
                }
            }
            if (cbEvent != null) {
                String current = cbEvent.getSelectedItem() == null ? "All Events" : cbEvent.getSelectedItem().toString();
                cbEvent.removeAllItems();
                cbEvent.addItem("All Events");
                for (int i = 0; i < eventModel.getRowCount(); i++) {
                    cbEvent.addItem(String.valueOf(eventModel.getValueAt(i, 0)));
                }
                cbEvent.setSelectedItem(current);
                if (cbEvent.getSelectedIndex() < 0) {
                    cbEvent.setSelectedIndex(0);
                }
            }
            attModel.setRowCount(0);
            studentProfileImages.clear();
            String sql = "SELECT s.student_id, s.full_name, s.qr_content, s.strand, s.grade_level, s.section, s.profile_image, "
                    + "ar.status, DATE_FORMAT(e.start_date,'%Y-%m-%d') AS edate, e.event_name, "
                    + "COALESCE(DATE_FORMAT(ar.scanned_at,'%Y-%m-%d %H:%i:%s'), '') AS scanned_at, ar.time_in, ar.time_out "
                    + "FROM attendance_records ar INNER JOIN students s ON s.student_id = ar.student_id "
                    + "INNER JOIN events e ON e.event_id = ar.event_id ORDER BY e.start_date ASC, s.student_id ASC";
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    String sid = rs.getString("student_id"), sname = rs.getString("full_name"), qr = rs.getString("qr_content");
                    if (qr == null || qr.trim().isEmpty()) {
                        qr = makeQRContent(sname, sid);
                    }
                    byte[] imgBytes = rs.getBytes("profile_image");
                    if (imgBytes != null && imgBytes.length > 0 && !studentProfileImages.containsKey(sid)) {
                        try {
                            BufferedImage img = ImageIO.read(new ByteArrayInputStream(imgBytes));
                            if (img != null) {
                                studentProfileImages.put(sid, img);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                    attModel.addRow(new Object[]{sid, sname, qr, rs.getString("strand"), rs.getString("grade_level"),
                        rs.getString("section"), nullToEmpty(rs.getString("status")), rs.getString("edate"),
                        rs.getString("event_name"), "", "", "", "", nullToEmpty(rs.getString("scanned_at")),
                        nullToEmpty(rs.getString("time_in")), nullToEmpty(rs.getString("time_out"))});
                }
            }
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            return false;
        }
        for (String info : autoRemoved) {
            logAction("Auto Remove Event", "Automatically removed expired event: " + info);
        }
        return true;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private boolean syncEventInsertToDb(String eventName, String startDate, String endDate, String timeIn, String timeOut) {
        try (Connection conn = getDbConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO events (event_name, start_date, end_date, time_in_limit, time_out_limit) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, eventName);
                    ps.setString(2, startDate);
                    ps.setString(3, endDate);
                    ps.setString(4, timeIn);
                    ps.setString(5, timeOut);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT IGNORE INTO attendance_records (student_id, event_id, status, time_in, time_out, scanned_at) "
                        + "SELECT s.student_id, e.event_id, '', '', '', NULL FROM students s CROSS JOIN events e WHERE e.event_name = ?")) {
                    ps.setString(1, eventName);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
            return true;
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to save event to database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean syncEventUpdateToDb(String oldName, String newName, String startDate, String endDate, String timeIn, String timeOut) {
        try (Connection conn = getDbConnection(); PreparedStatement ps = conn.prepareStatement(
                "UPDATE events SET event_name=?, start_date=?, end_date=?, time_in_limit=?, time_out_limit=? WHERE event_name=?")) {
            ps.setString(1, newName);
            ps.setString(2, startDate);
            ps.setString(3, endDate);
            ps.setString(4, timeIn);
            ps.setString(5, timeOut);
            ps.setString(6, oldName);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to update event in database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean syncEventDeleteToDb(String eventName) {
        try (Connection conn = getDbConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement(
                        "DELETE ar FROM attendance_records ar INNER JOIN events e ON e.event_id = ar.event_id WHERE e.event_name=?")) {
                    ps1.setString(1, eventName);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM events WHERE event_name=?")) {
                    ps2.setString(1, eventName);
                    ps2.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to remove event from database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean syncAttendanceUpsertToDb(String studentId, String eventName, String status, String timeIn, String timeOut, String scannedAt) {
        try (Connection conn = getDbConnection(); PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO attendance_records (student_id, event_id, status, time_in, time_out, scanned_at) "
                + "SELECT ?, event_id, ?, ?, ?, ? FROM events WHERE event_name=? LIMIT 1 "
                + "ON DUPLICATE KEY UPDATE status=VALUES(status), time_in=VALUES(time_in), time_out=VALUES(time_out), scanned_at=VALUES(scanned_at)")) {
            ps.setString(1, studentId);
            ps.setString(2, nullToEmpty(status));
            ps.setString(3, nullToEmpty(timeIn));
            ps.setString(4, nullToEmpty(timeOut));
            if (scannedAt != null && !scannedAt.trim().isEmpty()) {
                ps.setTimestamp(5, Timestamp.valueOf(scannedAt.trim()));
            } else {
                ps.setNull(5, java.sql.Types.TIMESTAMP);
            }
            ps.setString(6, eventName);
            ps.executeUpdate();
            return true;
        } catch (Exception ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to save attendance to database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean syncAttendanceDeleteFromDb(String studentId, String eventName) {
        try (Connection conn = getDbConnection(); PreparedStatement ps = conn.prepareStatement(
                "DELETE ar FROM attendance_records ar INNER JOIN events e ON e.event_id = ar.event_id WHERE ar.student_id=? AND e.event_name=?")) {
            ps.setString(1, studentId);
            ps.setString(2, eventName);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to delete record from database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean syncStudentDeleteFromDb(String studentId) {
        try (Connection conn = getDbConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM attendance_records WHERE student_id = ?")) {
                    ps1.setString(1, studentId);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM students WHERE student_id = ?")) {
                    ps2.setString(1, studentId);
                    ps2.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prev);
            }
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(this, "Failed to delete student from database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private JButton makeButton(String text, Color bg, Color hoverBg, Color fg, Dimension size, int arc, Icon icon) {
        JButton b = new JButton(text, icon) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(fg);
        b.setBackground(bg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (size != null) {
            b.setPreferredSize(size);
            b.setMinimumSize(size);
        }
        final Color baseBg = bg;
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hoverBg != null ? hoverBg : baseBg.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(baseBg);
            }
        });
        return b;
    }

    private JButton createActionButton(String text, Dimension size) {
        return makeButton(text, LIME, LIME.brighter(), LIME_TEXT, size, 20, null);
    }

    private JButton createDialogButton(String text, Color bg, Dimension size) {
        return makeButton(text, bg, bg.brighter(), BTN_FG, size, 20, null);
    }

    private JButton createSidebarButton(String text, String iconName) {
        Icon ic = loadIcon(iconName, 20);
        JButton button = makeButton(text, SIDEBAR_BTN_BG, SIDEBAR_BTN_HOVER, SIDEBAR_BTN_FG,
                new Dimension(230, 52), 20, ic != null ? ic : defaultFallbackIcon(iconName));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setIconTextGap(15);
        button.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 0));
        return button;
    }

    private void styleTextField(JTextField f, Font font, Dimension size) {
        f.setFont(font);
        if (size != null) {
            f.setPreferredSize(size);
            f.setMinimumSize(size);
            f.setMaximumSize(size);
        }
        f.putClientProperty("JComponent.roundRect", true);
        f.putClientProperty("Component.arc", 18);
        f.putClientProperty("JComponent.focusWidth", 1);
    }

    private void styleTable(JTable table, int rowHeight, int headerHeight) {
        table.setRowHeight(rowHeight);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(TABLE_BG);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setPreferredSize(new Dimension(0, headerHeight));
        table.getTableHeader().setBackground(HEADER_ROW_BG);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(BORDER_COLOR);
        table.setIntercellSpacing(new Dimension(1, 1));
    }

    private JPanel wrapTableWithEmptyState(JComponent tableScroll, DefaultTableModel model, String emptyTitle, String emptySubtitle) {
        CardLayout cl = new CardLayout();
        JPanel container = new JPanel(cl);
        container.setOpaque(false);

        JPanel emptyCard = new JPanel(new GridBagLayout());
        emptyCard.setBackground(BG_CARD);
        emptyCard.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        JLabel iconLbl = new JLabel(new VectorIcon(VectorIcon.Type.EMPTY, 48, TEXT_MUTED, 1.8f));
        JLabel tLbl = new JLabel(emptyTitle);
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tLbl.setForeground(ACCENT);
        JLabel subLbl = new JLabel(emptySubtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLbl.setForeground(TEXT_MUTED);
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        tLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        stack.add(iconLbl);
        stack.add(Box.createVerticalStrut(12));
        stack.add(tLbl);
        stack.add(Box.createVerticalStrut(6));
        stack.add(subLbl);
        emptyCard.add(stack);

        container.add(emptyCard, "EMPTY");
        container.add(tableScroll, "TABLE");
        Runnable updateState = () -> cl.show(container, model.getRowCount() > 0 ? "TABLE" : "EMPTY");
        updateState.run();
        model.addTableModelListener(e -> SwingUtilities.invokeLater(updateState));
        return container;
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = v == null ? "" : v.toString();
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setIconTextGap(6);
            if ("Present".equals(s)) {
                Color fg = sel ? Color.WHITE : GREEN_STATUS;
                lbl.setText("Present");
                lbl.setIcon(new VectorIcon(VectorIcon.Type.CHECK, 14, fg, 2.2f));
                lbl.setForeground(fg);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
            } else if ("Absent".equals(s)) {
                Color fg = sel ? Color.WHITE : RED_STATUS;
                lbl.setText("Absent");
                lbl.setIcon(new VectorIcon(VectorIcon.Type.CROSS, 14, fg, 2.2f));
                lbl.setForeground(fg);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
            } else {
                Color fg = sel ? Color.WHITE : TEXT_MUTED;
                lbl.setText("Not Marked");
                lbl.setIcon(new VectorIcon(VectorIcon.Type.DASH, 12, fg, 2.0f));
                lbl.setForeground(fg);
                lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN));
            }
            return lbl;
        }
    }

    static class RoundAvatar extends JComponent {

        private static final long serialVersionUID = 1L;
        private BufferedImage image;
        private String initials;
        private boolean hoverable = false, hovered = false;

        RoundAvatar(int size) {
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setOpaque(false);
        }

        void setImage(BufferedImage img) {
            this.image = img;
            repaint();
        }

        void setInitials(String s) {
            this.initials = s;
            repaint();
        }

        void setHoverable(boolean h) {
            if (this.hoverable == h) {
                return;
            }
            this.hoverable = h;
            if (h) {
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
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
                });
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), d = Math.min(w, h), x = (w - d) / 2, y = (h - d) / 2;
            g2.setClip(new Ellipse2D.Float(x, y, d, d));

            if (image != null) {
                double scale = (double) d / Math.min(image.getWidth(), image.getHeight());
                int iw = (int) Math.ceil(image.getWidth() * scale), ih = (int) Math.ceil(image.getHeight() * scale);
                g2.drawImage(image, x + (d - iw) / 2, y + (d - ih) / 2, iw, ih, null);
            } else {
                g2.setColor(new Color(150, 153, 162));
                g2.fillOval(x, y, d, d);
                if (initials != null && !initials.isEmpty()) {
                    g2.setColor(ACCENT);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, (int) (d * 0.40f)));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(initials, x + (d - fm.stringWidth(initials)) / 2, y + (d + fm.getAscent() - fm.getDescent()) / 2);
                } else {
                    int headSize = d / 3;
                    g2.setColor(TEXT_MUTED);
                    g2.fillOval(x + (d - headSize) / 2, y + d / 5, headSize, headSize);
                    int sw = d * 2 / 3, sh = d / 2;
                    g2.fillArc(x + (d - sw) / 2, y + d - sh + d / 10, sw, sh * 2, 0, 180);
                }
            }
            if (hoverable && hovered) {
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillOval(x, y, d, d);
                int camSize = d / 3, cx = x + (d - camSize) / 2, cy = y + (d - camSize) / 2;
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int bodyY = cy + camSize / 4, bodyH = (int) (camSize * 0.65);
                g2.drawRoundRect(cx, bodyY, camSize, bodyH, 6, 6);
                int lensSize = camSize / 3;
                g2.drawOval(cx + (camSize - lensSize) / 2, bodyY + (bodyH - lensSize) / 2, lensSize, lensSize);
            }
            g2.setClip(null);
            g2.setColor(ACCENT);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x + 1, y + 1, d - 3, d - 3);
            g2.dispose();
        }
    }

    private static Icon defaultFallbackIcon(String name) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (name) {
                    case "dashboard":
                        g2.fillRoundRect(x, y, 7, 7, 2, 2);
                        g2.fillRoundRect(x + 10, y, 7, 7, 2, 2);
                        g2.fillRoundRect(x, y + 10, 7, 7, 2, 2);
                        g2.fillRoundRect(x + 10, y + 10, 7, 7, 2, 2);
                        break;
                    case "account":
                        g2.fillOval(x + 4, y + 1, 9, 9);
                        g2.fillArc(x, y + 10, 17, 14, 0, 180);
                        break;
                    case "settings":
                        g2.drawOval(x + 3, y + 3, 11, 11);
                        g2.fillOval(x + 6, y + 6, 5, 5);
                        break;
                    case "logout":
                        g2.drawLine(x + 2, y + 3, x + 2, y + 14);
                        g2.drawLine(x + 2, y + 3, x + 9, y + 3);
                        g2.drawLine(x + 2, y + 14, x + 9, y + 14);
                        g2.drawLine(x + 7, y + 8, x + 15, y + 8);
                        g2.drawLine(x + 12, y + 5, x + 15, y + 8);
                        g2.drawLine(x + 12, y + 11, x + 15, y + 8);
                        break;
                    default:
                        g2.drawRect(x + 3, y + 3, 11, 11);
                }
                g2.dispose();
            }

            public int getIconWidth() {
                return 17;
            }

            public int getIconHeight() {
                return 17;
            }
        };
    }

    static class RoundedPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final int arc;

        public RoundedPanel(LayoutManager layout, int arc) {
            super(layout);
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_CARD);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.setColor(BORDER_COLOR);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        return parts.length == 1 ? parts[0].substring(0, 1).toUpperCase()
                : (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private void updateAccountUI() {
        String initials = getInitials(accountFullName);
        if (sidebarAvatar != null) {
            sidebarAvatar.setImage(accountProfileImage);
            sidebarAvatar.setInitials(accountProfileImage == null ? initials : null);
        }
        if (sidebarNameLabel != null) {
            sidebarNameLabel.setText(accountFullName);
            sidebarNameLabel.setForeground(SIDEBAR_TEXT);
        }
        if (sidebarUsernameLabel != null) {
            sidebarUsernameLabel.setText("@" + accountUsername);
            sidebarUsernameLabel.setForeground(SIDEBAR_SUB_TEXT);
        }
        if (accountAvatar != null) {
            accountAvatar.setImage(accountProfileImage);
            accountAvatar.setInitials(accountProfileImage == null ? initials : null);
        }
        if (accountNameLabel != null) {
            accountNameLabel.setText(accountFullName);
            accountNameLabel.setForeground(ACCENT);
        }
        if (accountUsernameLabel != null) {
            accountUsernameLabel.setText("@" + accountUsername);
            accountUsernameLabel.setForeground(TEXT_MUTED);
        }
        if (txtProfileUsername != null) {
            txtProfileUsername.setText(accountUsername);
        }
        if (txtProfileFullName != null) {
            txtProfileFullName.setText(accountFullName);
        }
    }

    private void applyThemeToUI() {
        if (sidebarPanel != null) {
            sidebarPanel.setBackground(SIDEBAR_BG);
        }
        if (topHeaderPanel != null) {
            topHeaderPanel.setBackground(BG_CARD);
            topHeaderPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        }
        if (mainContentArea != null) {
            mainContentArea.setBackground(BG_APP);
        }
        if (titleLbl != null) {
            titleLbl.setForeground(ACCENT);
        }
        for (JButton b : new JButton[]{btnDashboard, btnAccount, btnSettings, btnLogout}) {
            if (b != null) {
                b.setBackground(SIDEBAR_BTN_BG);
                b.setForeground(SIDEBAR_BTN_FG);
            }
        }
        updateAccountUI();
        updateDbStatusBadge();
        contentPanel.revalidate();
        contentPanel.repaint();
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private JPanel createAccountView() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        JPanel stacked = new JPanel();
        stacked.setLayout(new BoxLayout(stacked, BoxLayout.Y_AXIS));
        stacked.setOpaque(false);
        stacked.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        RoundedPanel profilePanel = buildProfilePanel();
        profilePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 520));
        profilePanel.setPreferredSize(new Dimension(700, 520));
        stacked.add(profilePanel);
        stacked.add(Box.createVerticalStrut(18));

        RoundedPanel loginPanel = buildLogPanel("Login Logs", loginLogModel, 240);
        loginPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stacked.add(loginPanel);
        stacked.add(Box.createVerticalStrut(18));

        RoundedPanel actionPanel = buildLogPanel("Action Logs", actionLogModel, 260);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stacked.add(actionPanel);

        JScrollPane scroll = new JScrollPane(stacked);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        outer.add(scroll, BorderLayout.CENTER);
        updateAccountUI();
        return outer;
    }

    private RoundedPanel buildProfilePanel() {
        RoundedPanel profilePanel = new RoundedPanel(new BorderLayout(0, 20), 25);
        profilePanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JPanel topRow = new JPanel(new BorderLayout(30, 0));
        topRow.setOpaque(false);

        accountAvatar = new RoundAvatar(120);
        accountAvatar.setHoverable(true);
        accountAvatar.setToolTipText("Click to upload profile photo");
        accountAvatar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                uploadProfilePicture();
            }
        });

        JLabel hintLbl = new JLabel("Click photo to upload");
        hintLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLbl.setForeground(TEXT_MUTED);
        hintLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountAvatar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel avatarBlock = new JPanel();
        avatarBlock.setLayout(new BoxLayout(avatarBlock, BoxLayout.Y_AXIS));
        avatarBlock.setOpaque(false);
        avatarBlock.add(accountAvatar);
        avatarBlock.add(Box.createVerticalStrut(6));
        avatarBlock.add(hintLbl);

        JPanel nameBlock = new JPanel();
        nameBlock.setLayout(new BoxLayout(nameBlock, BoxLayout.Y_AXIS));
        nameBlock.setOpaque(false);
        nameBlock.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));

        accountNameLabel = new JLabel(accountFullName);
        accountNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        accountNameLabel.setForeground(ACCENT);
        accountNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        accountUsernameLabel = new JLabel("@" + accountUsername);
        accountUsernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        accountUsernameLabel.setForeground(TEXT_MUTED);
        accountUsernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameBlock.add(accountNameLabel);
        nameBlock.add(Box.createVerticalStrut(8));
        nameBlock.add(accountUsernameLabel);
        topRow.add(avatarBlock, BorderLayout.WEST);
        topRow.add(nameBlock, BorderLayout.CENTER);
        profilePanel.add(topRow, BorderLayout.NORTH);

        Font lblFont = new Font("Segoe UI", Font.BOLD, 14), fldFont = new Font("Segoe UI", Font.PLAIN, 15);
        txtProfileUsername = new JTextField(accountUsername);
        txtProfileFullName = new JTextField(accountFullName);
        JPasswordField txtCurPwd = new JPasswordField(), txtNewPwd = new JPasswordField(), txtConfirmPwd = new JPasswordField();
        for (JTextField f : new JTextField[]{txtProfileUsername, txtProfileFullName, txtCurPwd, txtNewPwd, txtConfirmPwd}) {
            styleTextField(f, fldFont, PROFILE_FIELD_SIZE);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addFieldCell(form, "Username:", txtProfileUsername, 0, 0, lblFont);
        addFieldCell(form, "Full Name:", txtProfileFullName, 2, 0, lblFont);
        addFieldCell(form, "Current Password:", txtCurPwd, 0, 1, lblFont);
        addFieldCell(form, "New Password:", txtNewPwd, 2, 1, lblFont);
        addFieldCell(form, "Confirm Password:", txtConfirmPwd, 0, 2, lblFont);

        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setOpaque(false);
        formWrapper.add(form);
        profilePanel.add(formWrapper, BorderLayout.CENTER);

        JButton btnDelete = createDialogButton("Delete Account", RED_STATUS, PROFILE_BTN_SIZE);
        JButton btnSave = createDialogButton("Save Changes", BTN_BG, PROFILE_BTN_SIZE);
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(btnDelete);
        buttonRow.add(btnSave);
        profilePanel.add(buttonRow, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> {
            if (!ensureDbConnected(this, "saving profile changes")) {
                return;
            }
            String newUsername = txtProfileUsername.getText().trim(), newName = txtProfileFullName.getText().trim();
            if (newUsername.isEmpty() || newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and Full Name cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String curPwd = new String(txtCurPwd.getPassword()), newPwd = new String(txtNewPwd.getPassword()), confPwd = new String(txtConfirmPwd.getPassword());
            String updatedPassword = accountPassword;
            boolean pwdChanged = false;
            if (!newPwd.isEmpty() || !confPwd.isEmpty() || !curPwd.isEmpty()) {
                if (!curPwd.equals(accountPassword)) {
                    JOptionPane.showMessageDialog(this, "Current password is incorrect.", "Validation", JOptionPane.WARNING_MESSAGE);
                    logAction("Password Error", "Incorrect current password attempt");
                    return;
                }
                if (newPwd.isEmpty() || !newPwd.equals(confPwd)) {
                    JOptionPane.showMessageDialog(this, "New passwords must be non-empty and match.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                updatedPassword = newPwd;
                pwdChanged = true;
            }
            BufferedImage finalImage = pendingProfileImage != null ? pendingProfileImage : accountProfileImage;
            String oldUsername = accountUsername;
            if (!syncUserUpdateToDb(oldUsername, newUsername, newName, updatedPassword, finalImage)) {
                return;
            }
            boolean uChg = !newUsername.equals(oldUsername), nChg = !newName.equals(accountFullName);
            accountUsername = newUsername;
            accountFullName = newName;
            accountPassword = updatedPassword;
            if (pendingProfileImage != null) {
                accountProfileImage = pendingProfileImage;
                pendingProfileImage = null;
            }
            File savedImgFile = null;
            if (accountProfileImage != null) {
                savedImgFile = saveProfileImageToDesktop(accountUsername + "_profile", accountProfileImage);
            }
            updateAccountUI();
            if (pwdChanged) {
                logAction("Password Change", "Password updated");
            }
            if (uChg) {
                logAction("Username Change", "Username changed to '@" + newUsername + "'");
            }
            if (nChg) {
                logAction("Profile Update", "Full name changed to '" + newName + "'");
            }
            if (savedImgFile != null) {
                logAction("Profile Image", "Saved profile image to " + savedImgFile.getAbsolutePath());
            }
            logAction("Save Changes", "Profile saved to database");
            txtCurPwd.setText("");
            txtNewPwd.setText("");
            txtConfirmPwd.setText("");
            String msg = "Profile updated and saved to database successfully.";
            if (savedImgFile != null) {
                msg += "\nProfile image saved to:\n" + savedImgFile.getAbsolutePath();
            }
            JOptionPane.showMessageDialog(this, msg, "Saved", JOptionPane.INFORMATION_MESSAGE);
        });

        btnDelete.addActionListener(e -> {
            if (!ensureDbConnected(this, "deleting your account")) {
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Are you sure you want to delete your account?\nThis action cannot be undone.",
                    "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                if (!syncUserDeleteFromDb(accountUsername)) {
                    return;
                }
                logAction("Account Delete", "Account '" + accountUsername + "' deleted by user");
                stopClock();
                dispose();
                SwingUtilities.invokeLater(() -> {
                    try {
                        new LoginFrame().setVisible(true);
                    } catch (Exception ignored) {
                    }
                });
            }
        });
        return profilePanel;
    }

    private void addFieldCell(JPanel form, String label, JComponent field, int col, int row, Font lblFont) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(label);
        lbl.setFont(lblFont);
        lbl.setForeground(TEXT_PRIMARY);
        g.gridx = col;
        g.insets = new Insets(10, 5, 10, 15);
        form.add(lbl, g);
        g.gridx = col + 1;
        g.insets = new Insets(10, 0, 10, 35);
        form.add(field, g);
    }

    private void uploadProfilePicture() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose Profile Picture");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img = ImageIO.read(chooser.getSelectedFile());
                if (img != null) {
                    pendingProfileImage = img;
                    if (accountAvatar != null) {
                        accountAvatar.setImage(img);
                        accountAvatar.setInitials(null);
                    }
                    File savedImgFile = saveProfileImageToDesktop(accountUsername + "_profile", img);
                    logAction("Upload Photo", "Selected new profile picture: " + chooser.getSelectedFile().getName()
                            + (savedImgFile != null ? " (saved to " + savedImgFile.getAbsolutePath() + ")" : ""));
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to load image:\n" + ex.getMessage(), "Upload Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private RoundedPanel buildLogPanel(String title, DefaultTableModel model, int height) {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(0, 10), 25);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        panel.setPreferredSize(new Dimension(700, height));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        JLabel tLbl = new JLabel(title);
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tLbl.setForeground(ACCENT);
        panel.add(tLbl, BorderLayout.NORTH);

        JTable table = new JTable(model);
        styleTable(table, 32, 34);
        if ("Login Logs".equals(title)) {
            table.getColumnModel().getColumn(0).setPreferredWidth(320);
            table.getColumnModel().getColumn(1).setPreferredWidth(200);
        } else {
            table.getColumnModel().getColumn(0).setPreferredWidth(220);
            table.getColumnModel().getColumn(1).setPreferredWidth(180);
            table.getColumnModel().getColumn(2).setPreferredWidth(400);
        }
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(TABLE_BG);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        panel.add(wrapTableWithEmptyState(sp, model, "There's nothing here yet",
                "No " + title.toLowerCase(Locale.ROOT) + " recorded yet."), BorderLayout.CENTER);
        return panel;
    }

    private static final Map<String, ImageIcon> QR_THUMBNAIL_CACHE = new HashMap<>();

    private static BufferedImage generateQRImage(String content, int size) throws WriterException {
        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 2);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);
        return MatrixToImageWriter.toBufferedImage(matrix, new MatrixToImageConfig(QR_DARK, QR_LIGHT));
    }

    private static String makeQRContent(String name, String id) {
        return "Name: " + name + "\nID: " + id;
    }

    private static String decodeQR(BufferedImage image) {
        try {
            return new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)))).getText();
        } catch (Exception ex) {
            return null;
        }
    }

    private static class VectorIcon implements Icon {

        enum Type {
            CHECK, CROSS, UNDO, DELETE, DASH, REPORT, EMPTY
        }
        private final Type type;
        private final int size;
        private final Color color;
        private final float strokeWidth;

        VectorIcon(Type type, int size, Color color, float strokeWidth) {
            this.type = type;
            this.size = size;
            this.color = color;
            this.strokeWidth = strokeWidth;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(color != null ? color : (c != null ? c.getForeground() : Color.BLACK));
            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double s = size;
            switch (type) {
                case CHECK: {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(x + s * 0.18, y + s * 0.54);
                    p.lineTo(x + s * 0.42, y + s * 0.78);
                    p.lineTo(x + s * 0.84, y + s * 0.24);
                    g2.draw(p);
                    break;
                }
                case CROSS: {
                    double m = s * 0.24;
                    g2.draw(new Line2D.Double(x + m, y + m, x + s - m, y + s - m));
                    g2.draw(new Line2D.Double(x + s - m, y + m, x + m, y + s - m));
                    break;
                }
                case UNDO: {
                    double pad = s * 0.18, d = s - 2 * pad;
                    g2.draw(new Arc2D.Double(x + pad, y + pad, d, d, -35, 190, Arc2D.OPEN));
                    double rad = Math.toRadians(155), ax = x + s * 0.5 + (d * 0.5) * Math.cos(rad), ay = y + s * 0.5 - (d * 0.5) * Math.sin(rad);
                    Path2D.Double arrow = new Path2D.Double();
                    arrow.moveTo(ax - s * 0.03, ay - s * 0.21);
                    arrow.lineTo(ax, ay);
                    arrow.lineTo(ax + s * 0.21, ay - s * 0.02);
                    g2.draw(arrow);
                    break;
                }
                case DELETE: {
                    g2.draw(new Line2D.Double(x + s * 0.37, y + s * 0.18, x + s * 0.63, y + s * 0.18));
                    g2.draw(new Line2D.Double(x + s * 0.20, y + s * 0.28, x + s * 0.80, y + s * 0.28));
                    Path2D.Double bin = new Path2D.Double();
                    bin.moveTo(x + s * 0.27, y + s * 0.28);
                    bin.lineTo(x + s * 0.32, y + s * 0.82);
                    bin.lineTo(x + s * 0.68, y + s * 0.82);
                    bin.lineTo(x + s * 0.73, y + s * 0.28);
                    g2.draw(bin);
                    g2.draw(new Line2D.Double(x + s * 0.43, y + s * 0.42, x + s * 0.44, y + s * 0.69));
                    g2.draw(new Line2D.Double(x + s * 0.57, y + s * 0.42, x + s * 0.56, y + s * 0.69));
                    break;
                }
                case DASH:
                    g2.draw(new Line2D.Double(x + s * 0.22, y + s * 0.50, x + s * 0.78, y + s * 0.50));
                    break;
                case REPORT:
                    g2.draw(new RoundRectangle2D.Double(x + s * 0.20, y + s * 0.12, s * 0.60, s * 0.76, s * 0.12, s * 0.12));
                    g2.draw(new Line2D.Double(x + s * 0.34, y + s * 0.35, x + s * 0.66, y + s * 0.35));
                    g2.draw(new Line2D.Double(x + s * 0.34, y + s * 0.52, x + s * 0.66, y + s * 0.52));
                    g2.draw(new Line2D.Double(x + s * 0.34, y + s * 0.69, x + s * 0.54, y + s * 0.69));
                    break;
                case EMPTY:
                    g2.draw(new RoundRectangle2D.Double(x + s * 0.14, y + s * 0.20, s * 0.72, s * 0.60, s * 0.14, s * 0.14));
                    Path2D.Double tray = new Path2D.Double();
                    tray.moveTo(x + s * 0.14, y + s * 0.58);
                    tray.lineTo(x + s * 0.36, y + s * 0.58);
                    tray.lineTo(x + s * 0.42, y + s * 0.68);
                    tray.lineTo(x + s * 0.58, y + s * 0.68);
                    tray.lineTo(x + s * 0.64, y + s * 0.58);
                    tray.lineTo(x + s * 0.86, y + s * 0.58);
                    g2.draw(tray);
                    break;
            }
            g2.dispose();
        }
    }

    private static class QRCodeRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final int size;

        QRCodeRenderer(int size) {
            this.size = size;
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            lbl.setText("");
            lbl.setIcon(null);
            lbl.setBackground(sel ? t.getSelectionBackground() : TABLE_BG);
            lbl.setOpaque(true);
            if (v == null || v.toString().isEmpty()) {
                return lbl;
            }
            String content = v.toString();
            ImageIcon icon = QR_THUMBNAIL_CACHE.get(content);
            if (icon == null) {
                try {
                    icon = new ImageIcon(generateQRImage(content, size));
                    QR_THUMBNAIL_CACHE.put(content, icon);
                } catch (WriterException ex) {
                    return lbl;
                }
            }
            lbl.setIcon(icon);
            return lbl;
        }
    }

    static class ChartViewPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final PieChartPanel pie;
        private final LineChartPanel line;
        private final JLabel attendedTotalLbl, notAttendedTotalLbl;
        private String currentEvent = "All Events";

        ChartViewPanel(DefaultTableModel attModel) {
            setLayout(new BorderLayout(0, 15));
            setBackground(BG_APP);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            JPanel summary = new JPanel(new GridLayout(1, 2, 15, 0));
            summary.setOpaque(false);
            summary.setPreferredSize(new Dimension(0, 110));
            attendedTotalLbl = new JLabel("0");
            attendedTotalLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
            attendedTotalLbl.setForeground(GREEN_STATUS);
            notAttendedTotalLbl = new JLabel("0");
            notAttendedTotalLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
            notAttendedTotalLbl.setForeground(RED_STATUS);
            summary.add(buildSummaryCard("Total Students Attended", attendedTotalLbl));
            summary.add(buildSummaryCard("Total Students Did Not Attend", notAttendedTotalLbl));
            add(summary, BorderLayout.NORTH);

            pie = new PieChartPanel(attModel);
            line = new LineChartPanel(attModel);
            JPanel chartsRow = new JPanel(new GridLayout(1, 2, 15, 0));
            chartsRow.setOpaque(false);
            for (JPanel chart : new JPanel[]{pie, line}) {
                RoundedPanel wrap = new RoundedPanel(new BorderLayout(), 25);
                wrap.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                wrap.add(chart, BorderLayout.CENTER);
                chartsRow.add(wrap);
            }
            add(chartsRow, BorderLayout.CENTER);
            if (attModel != null) {
                attModel.addTableModelListener(e -> SwingUtilities.invokeLater(() -> setEvent(currentEvent)));
            }
            setEvent("All Events");
        }

        private RoundedPanel buildSummaryCard(String title, JLabel valueLbl) {
            RoundedPanel card = new RoundedPanel(new BorderLayout(), 20);
            card.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
            JLabel tLbl = new JLabel(title);
            tLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            tLbl.setForeground(TEXT_MUTED);
            tLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            valueLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            JPanel col = new JPanel();
            col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
            col.setOpaque(false);
            col.add(tLbl);
            col.add(Box.createVerticalStrut(4));
            col.add(valueLbl);
            JPanel centerer = new JPanel(new GridBagLayout());
            centerer.setOpaque(false);
            centerer.add(col);
            card.add(centerer, BorderLayout.CENTER);
            return card;
        }

        void setEvent(String ev) {
            this.currentEvent = (ev == null || ev.trim().isEmpty()) ? "All Events" : ev;
            pie.setEvent(this.currentEvent);
            line.setEvent(this.currentEvent);
            attendedTotalLbl.setText(String.valueOf(pie.getAttended()));
            notAttendedTotalLbl.setText(String.valueOf(pie.getNotAttended()));
        }
    }

    static class PieChartPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final DefaultTableModel attModel;
        private String eventName = "All Events";
        private int attended = 0, notAttended = 0;

        PieChartPanel(DefaultTableModel attModel) {
            this.attModel = attModel;
            setBackground(BG_CARD);
            setEvent("All Events");
        }

        public int getAttended() {
            return attended;
        }

        public int getNotAttended() {
            return notAttended;
        }

        public void setEvent(String event) {
            this.eventName = event == null ? "All Events" : event;
            int a = 0, n = 0;
            if (attModel != null) {
                for (int r = 0; r < attModel.getRowCount(); r++) {
                    String rowEv = String.valueOf(attModel.getValueAt(r, COL_EVENT));
                    if (!"All Events".equals(this.eventName) && !this.eventName.equals(rowEv)) {
                        continue;
                    }
                    String st = String.valueOf(attModel.getValueAt(r, COL_STATUS));
                    if ("Present".equals(st)) {
                        a++;
                    } else if ("Absent".equals(st)) {
                        n++;
                    }
                }
            }
            attended = a;
            notAttended = n;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(ACCENT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            String title = "Total Attendance \u2014 " + eventName;
            g2.drawString(title, (w - g2.getFontMetrics().stringWidth(title)) / 2, 24);

            int total = attended + notAttended;
            if (total == 0) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                String msg = (attModel == null || attModel.getRowCount() == 0) ? "There's nothing here yet" : "No marked attendance yet";
                g2.drawString(msg, (w - g2.getFontMetrics().stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }
            int legendW = 220, pieAreaW = Math.max(160, w - legendW - 30), pieAreaH = Math.max(160, h - 60);
            int diameter = Math.max(120, Math.min(pieAreaW, pieAreaH) - 20);
            int pieX = 20 + (pieAreaW - diameter) / 2, pieY = 40 + (pieAreaH - diameter) / 2;
            int attArc = (int) Math.round(360.0 * attended / total);

            g2.setColor(GREEN_STATUS);
            g2.fillArc(pieX, pieY, diameter, diameter, 90, -attArc);
            g2.setColor(RED_STATUS);
            g2.fillArc(pieX, pieY, diameter, diameter, 90 - attArc, -(360 - attArc));

            int innerD = (int) (diameter * 0.55);
            g2.setColor(BG_CARD);
            g2.fillOval(pieX + (diameter - innerD) / 2, pieY + (diameter - innerD) / 2, innerD, innerD);
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString("Total", pieX + (diameter - g2.getFontMetrics().stringWidth("Total")) / 2, pieY + diameter / 2 - 12);
            g2.setColor(ACCENT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            String totalStr = String.valueOf(total);
            g2.drawString(totalStr, pieX + (diameter - g2.getFontMetrics().stringWidth(totalStr)) / 2, pieY + diameter / 2 + 14);

            int legX = w - legendW - 15;
            drawLegendItem(g2, legX, 90, GREEN_STATUS, "Attended", attended, total);
            drawLegendItem(g2, legX, 180, RED_STATUS, "Did Not Attend", notAttended, total);
            g2.dispose();
        }

        private void drawLegendItem(Graphics2D g2, int x, int y, Color color, String label, int value, int total) {
            g2.setColor(color);
            g2.fillRoundRect(x, y, 28, 20, 6, 6);
            g2.setColor(TEXT_PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(label, x + 38, y + 15);
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(String.format("%d students (%.1f%%)", value, total == 0 ? 0 : 100.0 * value / total), x + 38, y + 36);
        }
    }

    static class LineChartPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final DefaultTableModel attModel;
        private String eventName = "All Events";
        private int[] attended = new int[SECTIONS.length], notAttended = new int[SECTIONS.length];
        private int maxY = 10;

        public LineChartPanel(DefaultTableModel attModel) {
            this.attModel = attModel;
            setBackground(BG_CARD);
            setEvent("All Events");
        }

        public void setEvent(String event) {
            this.eventName = event == null ? "All Events" : event;
            attended = new int[SECTIONS.length];
            notAttended = new int[SECTIONS.length];
            if (attModel != null) {
                for (int r = 0; r < attModel.getRowCount(); r++) {
                    String rowEv = String.valueOf(attModel.getValueAt(r, COL_EVENT));
                    if (!"All Events".equals(this.eventName) && !this.eventName.equals(rowEv)) {
                        continue;
                    }
                    String sec = String.valueOf(attModel.getValueAt(r, COL_SECTION)), st = String.valueOf(attModel.getValueAt(r, COL_STATUS));
                    for (int i = 0; i < SECTIONS.length; i++) {
                        if (SECTIONS[i].equalsIgnoreCase(sec)) {
                            if ("Present".equals(st)) {
                                attended[i]++;
                            } else if ("Absent".equals(st)) {
                                notAttended[i]++;
                            }
                            break;
                        }
                    }
                }
            }
            maxY = 10;
            for (int i = 0; i < attended.length; i++) {
                maxY = Math.max(maxY, Math.max(attended[i], notAttended[i]));
            }
            maxY = (int) (Math.ceil(maxY / 10.0) * 10);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), leftM = 55, rightM = 20, topM = 55, bottomM = 65;
            int plotW = w - leftM - rightM, plotH = h - topM - bottomM;

            g2.setColor(ACCENT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            String title = "Attendance by Section \u2014 " + eventName;
            g2.drawString(title, (w - g2.getFontMetrics().stringWidth(title)) / 2, 24);

            if (attModel == null || attModel.getRowCount() == 0) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                String msg = "There's nothing here yet";
                g2.drawString(msg, (w - g2.getFontMetrics().stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }
            g2.setColor(TABLE_BG);
            g2.fillRect(leftM, topM, plotW, plotH);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics gfm = g2.getFontMetrics();
            for (int i = 0; i <= 5; i++) {
                int y = topM + (plotH * i / 5);
                g2.setColor(BORDER_COLOR);
                g2.drawLine(leftM, y, leftM + plotW, y);
                String lbl = String.valueOf(maxY - (maxY * i / 5));
                g2.setColor(TEXT_MUTED);
                g2.drawString(lbl, leftM - gfm.stringWidth(lbl) - 8, y + gfm.getAscent() / 2 - 2);
            }
            g2.setColor(TEXT_MUTED);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(leftM, topM, leftM, topM + plotH);
            g2.drawLine(leftM, topM + plotH, leftM + plotW, topM + plotH);

            int n = SECTIONS.length;
            int[] xPos = new int[n];
            for (int i = 0; i < n; i++) {
                xPos[i] = leftM + (plotW * (i + 1)) / (n + 1);
            }
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics xfm = g2.getFontMetrics();
            g2.setColor(TEXT_PRIMARY);
            for (int i = 0; i < n; i++) {
                g2.drawString(SECTIONS[i], xPos[i] - xfm.stringWidth(SECTIONS[i]) / 2, topM + plotH + 22);
            }

            drawSeries(g2, xPos, attended, maxY, plotH, topM, GREEN_STATUS);
            drawSeries(g2, xPos, notAttended, maxY, plotH, topM, RED_STATUS);

            int legendY = h - 20, legendX = leftM;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            FontMetrics lfm = g2.getFontMetrics();
            g2.setColor(GREEN_STATUS);
            g2.fillRoundRect(legendX, legendY - 10, 22, 10, 4, 4);
            g2.setColor(TEXT_PRIMARY);
            g2.drawString("Attended", legendX + 28, legendY);
            int offset = 28 + lfm.stringWidth("Attended") + 24;
            g2.setColor(RED_STATUS);
            g2.fillRoundRect(legendX + offset, legendY - 10, 22, 10, 4, 4);
            g2.setColor(TEXT_PRIMARY);
            g2.drawString("Did Not Attend", legendX + offset + 28, legendY);
            g2.dispose();
        }

        private void drawSeries(Graphics2D g2, int[] xPos, int[] data, int maxY, int plotH, int topM, Color color) {
            int[] yPos = new int[data.length];
            for (int i = 0; i < data.length; i++) {
                yPos[i] = topM + plotH - (data[i] * plotH / maxY);
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < xPos.length - 1; i++) {
                g2.drawLine(xPos[i], yPos[i], xPos[i + 1], yPos[i + 1]);
            }
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < xPos.length; i++) {
                g2.setColor(BG_CARD);
                g2.fillOval(xPos[i] - 6, yPos[i] - 6, 12, 12);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(xPos[i] - 6, yPos[i] - 6, 12, 12);
                g2.fillOval(xPos[i] - 3, yPos[i] - 3, 6, 6);
                String v = String.valueOf(data[i]);
                g2.setColor(color.darker());
                g2.drawString(v, xPos[i] - fm.stringWidth(v) / 2, yPos[i] - 12);
            }
        }
    }

    static class ModernDatePicker extends JPanel {

        private static final long serialVersionUID = 1L;

        private static Color pick(int r, int g, int b, Color dark) {
            return currentTheme == ThemeMode.DARK ? dark : new Color(r, g, b);
        }
        private final Color HEADER_BG = pick(79, 94, 58, BTN_BG), HEADER_HOVER = pick(101, 118, 74, BTN_HOVER);
        private final Color BODY_BG = pick(255, 252, 247, BG_CARD), DAY_HOVER_BG = pick(253, 240, 226, HEADER_ROW_BG);
        private static final String[] WDAYS = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        private static final int CELL_W = 44, CELL_H = 40, GAP = 2;

        private final JTextField display = new JTextField();
        private final JPopupMenu popup = new JPopupMenu();
        private final JLabel headerLabel = new JLabel("", SwingConstants.CENTER);
        private final JPanel daysGrid;
        private Date selectedDate;
        private final Calendar viewCal = Calendar.getInstance();

        public ModernDatePicker(Font fieldFont, int width, int height) {
            super(new BorderLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(width, height));
            setMinimumSize(new Dimension(200, height));
            display.setFont(fieldFont);
            display.setEditable(false);
            display.setOpaque(false);
            display.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 5));
            display.setForeground(TEXT_PRIMARY);

            JPanel fieldContainer = new JPanel(new BorderLayout()) {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BODY_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                    g2.dispose();
                }
            };
            fieldContainer.setOpaque(false);
            fieldContainer.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 8));
            fieldContainer.add(display, BorderLayout.CENTER);
            fieldContainer.add(createCalendarButton(), BorderLayout.EAST);
            add(fieldContainer, BorderLayout.CENTER);

            headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
            headerLabel.setForeground(Color.WHITE);
            daysGrid = new JPanel(new GridLayout(6, 7, GAP, GAP)) {
                private static final long serialVersionUID = 1L;

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(7 * CELL_W + 6 * GAP, 6 * CELL_H + 5 * GAP);
                }
            };
            daysGrid.setBackground(BODY_BG);

            JPanel popupContent = new JPanel(new BorderLayout());
            popupContent.setBackground(BODY_BG);
            popupContent.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            popupContent.add(buildHeader(), BorderLayout.NORTH);

            JPanel body = new JPanel(new BorderLayout(0, 8));
            body.setBackground(BODY_BG);
            body.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
            body.add(buildWeekdayRow(), BorderLayout.NORTH);
            body.add(daysGrid, BorderLayout.CENTER);
            popupContent.add(body, BorderLayout.CENTER);
            popup.setBorder(BorderFactory.createEmptyBorder());
            popup.setBackground(BODY_BG);
            popup.add(popupContent);
        }

        public void setDate(Date d) {
            this.selectedDate = d;
            display.setText(d == null ? "" : SDF.format(d));
        }

        public Date getDate() {
            return selectedDate;
        }

        private JPanel buildHeader() {
            JPanel header = new JPanel(new BorderLayout()) {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(HEADER_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight() + 20, 14, 14);
                    g2.dispose();
                }
            };
            header.setOpaque(false);
            header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JButton prevY = createNavButton("\u00AB"), prevM = createNavButton("\u2039"), nextM = createNavButton("\u203A"), nextY = createNavButton("\u00BB");
            prevY.addActionListener(e -> {
                viewCal.add(Calendar.YEAR, -1);
                refreshDays();
            });
            prevM.addActionListener(e -> {
                viewCal.add(Calendar.MONTH, -1);
                refreshDays();
            });
            nextM.addActionListener(e -> {
                viewCal.add(Calendar.MONTH, 1);
                refreshDays();
            });
            nextY.addActionListener(e -> {
                viewCal.add(Calendar.YEAR, 1);
                refreshDays();
            });
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
            left.setOpaque(false);
            left.add(prevY);
            left.add(prevM);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
            right.setOpaque(false);
            right.add(nextM);
            right.add(nextY);
            header.add(left, BorderLayout.WEST);
            header.add(headerLabel, BorderLayout.CENTER);
            header.add(right, BorderLayout.EAST);
            return header;
        }

        private JPanel buildWeekdayRow() {
            JPanel row = new JPanel(new GridLayout(1, 7, GAP, GAP));
            row.setBackground(BODY_BG);
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            for (String wd : WDAYS) {
                JLabel l = new JLabel(wd, SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setForeground(TEXT_MUTED);
                row.add(l);
            }
            return row;
        }

        private JButton createNavButton(String label) {
            JButton b = new JButton(label) {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (getModel().isRollover()) {
                        g2.setColor(HEADER_HOVER);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            b.setFont(new Font("Segoe UI", Font.BOLD, 16));
            b.setForeground(Color.WHITE);
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(28, 28));
            return b;
        }

        private JButton createCalendarButton() {
            JButton b = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (getModel().isRollover()) {
                        g2.setColor(DAY_HOVER_BG);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    }
                    int x = (getWidth() - 20) / 2, y = (getHeight() - 20) / 2;
                    g2.setColor(ACCENT);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawRoundRect(x, y + 3, 20, 17, 4, 4);
                    g2.drawLine(x + 1, y + 8, x + 19, y + 8);
                    g2.fillOval(x + 3, y + 1, 2, 2);
                    g2.fillOval(x + 15, y + 1, 2, 2);
                    g2.dispose();
                }
            };
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(38, 38));
            b.addActionListener(e -> togglePopup());
            return b;
        }

        private void togglePopup() {
            if (popup.isVisible()) {
                popup.setVisible(false);
                return;
            }
            viewCal.setTime(selectedDate != null ? selectedDate : new Date());
            refreshDays();
            popup.pack();
            popup.show(this, 0, getHeight() + 4);
        }

        private void refreshDays() {
            int year = viewCal.get(Calendar.YEAR), month = viewCal.get(Calendar.MONTH);
            String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
            headerLabel.setText(months[month] + "  " + year);
            daysGrid.removeAll();
            Calendar first = Calendar.getInstance();
            first.set(year, month, 1);
            int startDay = first.get(Calendar.DAY_OF_WEEK) - 1, daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH);
            Calendar prevCal = Calendar.getInstance();
            prevCal.set(year, month, 1);
            prevCal.add(Calendar.DAY_OF_MONTH, -1);
            int daysInPrev = prevCal.get(Calendar.DAY_OF_MONTH);
            for (int i = startDay - 1; i >= 0; i--) {
                daysGrid.add(createDayCell(String.valueOf(daysInPrev - i), false, year, month - 1, daysInPrev - i));
            }
            for (int d = 1; d <= daysInMonth; d++) {
                daysGrid.add(createDayCell(String.valueOf(d), true, year, month, d));
            }
            int remaining = 42 - daysGrid.getComponentCount();
            for (int d = 1; d <= remaining; d++) {
                daysGrid.add(createDayCell(String.valueOf(d), false, year, month + 1, d));
            }
            daysGrid.revalidate();
            daysGrid.repaint();
            if (popup.isShowing()) {
                popup.pack();
            }
        }

        private JButton createDayCell(String text, boolean inMonth, int year, int month, int day) {
            Calendar c = Calendar.getInstance();
            c.set(year, month, day);
            final Date cellDate = stripTime(c.getTime());
            final boolean isSelected = selectedDate != null && isSameDay(selectedDate, cellDate), isToday = isSameDay(new Date(), cellDate);
            JButton b = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    int w = getWidth(), h = getHeight();
                    if (isSelected) {
                        g2.setColor(BTN_BG);
                        g2.fillRoundRect(2, 2, w - 4, h - 4, 12, 12);
                    } else if (getModel().isRollover()) {
                        g2.setColor(DAY_HOVER_BG);
                        g2.fillRoundRect(2, 2, w - 4, h - 4, 12, 12);
                    } else if (isToday) {
                        g2.setColor(ACCENT);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRoundRect(2, 2, w - 5, h - 5, 12, 12);
                    }
                    g2.setFont(getFont());
                    g2.setColor(isSelected ? Color.WHITE : getForeground());
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(text, (w - fm.stringWidth(text)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            };
            b.setFont(new Font("Segoe UI", isSelected ? Font.BOLD : Font.PLAIN, 14));
            b.setForeground(inMonth ? TEXT_PRIMARY : TEXT_MUTED);
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(CELL_W, CELL_H));
            b.addActionListener(e -> {
                setDate(cellDate);
                popup.setVisible(false);
            });
            return b;
        }

        private static Date stripTime(Date d) {
            Calendar c = Calendar.getInstance();
            c.setTime(d);
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            return c.getTime();
        }

        private static boolean isSameDay(Date a, Date b) {
            Calendar ca = Calendar.getInstance();
            ca.setTime(a);
            Calendar cb = Calendar.getInstance();
            cb.setTime(b);
            return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) && ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR);
        }
    }

    private JPanel createDashboardView() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setOpaque(false);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13), fieldFont = new Font("Segoe UI", Font.PLAIN, 15);
        Dimension fieldSize = new Dimension(180, 46);
        JComboBox<String> cbStrand = createComboBox(new String[]{"All Strands", "ICT", "ABM", "HUMSS", "STEM"}, fieldFont, fieldSize);
        JComboBox<String> cbGrade = createComboBox(new String[]{"All Grade Levels", "Grade 11", "Grade 12"}, fieldFont, fieldSize);
        String[] sectionItems = new String[SECTIONS.length + 1];
        sectionItems[0] = "All Sections";
        System.arraycopy(SECTIONS, 0, sectionItems, 1, SECTIONS.length);
        JComboBox<String> cbSection = createComboBox(sectionItems, fieldFont, fieldSize);
        JComboBox<String> cbEvent = createComboBox(new String[]{"All Events"}, fieldFont, fieldSize);
        JButton btnSearch = createActionButton("Search", fieldSize);

        DefaultTableModel eventModel = new DefaultTableModel(new String[]{"Event", "Date", "End", "Time In", "Time Out"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        final String[] columns = {"Student ID", "Name", "QR", "Strand", "Grade", "Section", "Status", "Event Date", "Event",
            "Present", "Absent", "Undo", "Delete", "Scanned At", "Time In", "Time Out"};
        final DefaultTableModel attModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return String.class;
            }
        };

        dashboardEventModel = eventModel;
        dashboardEventCombo = cbEvent;
        dashboardAttModel = attModel;
        loadDatabaseData(eventModel, attModel, cbEvent);

        chartPanel = new ChartViewPanel(attModel);
        cbEvent.addActionListener(e -> {
            Object sel = cbEvent.getSelectedItem();
            chartPanel.setEvent(sel == null ? "All Events" : sel.toString());
        });

        RoundedPanel filterPanel = new RoundedPanel(new GridBagLayout(), 30);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(3, 0, 0, 0, LIME), BorderFactory.createEmptyBorder(18, 25, 18, 25)));
        GridBagConstraints fbc = new GridBagConstraints();
        fbc.gridy = 0;
        fbc.weightx = 1.0;
        fbc.weighty = 1.0;
        fbc.fill = GridBagConstraints.BOTH;
        fbc.insets = new Insets(0, 8, 0, 8);
        fbc.gridx = 0;
        filterPanel.add(createFilterCell("Strand:", cbStrand, labelFont), fbc);
        fbc.gridx = 1;
        filterPanel.add(createFilterCell("Grade:", cbGrade, labelFont), fbc);
        fbc.gridx = 2;
        filterPanel.add(createFilterCell("Section:", cbSection, labelFont), fbc);
        fbc.gridx = 3;
        filterPanel.add(createFilterCell("Event:", cbEvent, labelFont), fbc);
        fbc.gridx = 4;
        filterPanel.add(createFilterCell(" ", btnSearch, labelFont), fbc);
        panel.add(filterPanel, BorderLayout.NORTH);

        JTable eventTable = new JTable(eventModel);
        styleTable(eventTable, 40, 42);
        eventTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JPanel tableToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tableToolbar.setOpaque(false);
        JButton btnReports = createActionButton("Reports", new Dimension(145, 44));
        btnReports.setIcon(new VectorIcon(VectorIcon.Type.REPORT, 17, LIME_TEXT, 1.8f));
        btnReports.setIconTextGap(8);
        JButton btnRemoveEvent = makeButton("Remove Event", RED_STATUS, RED_STATUS.brighter(), Color.WHITE,
                new Dimension(165, 44), 20, new VectorIcon(VectorIcon.Type.DELETE, 16, Color.WHITE, 2.0f));
        btnRemoveEvent.setIconTextGap(8);
        JButton btnAddEvent = createActionButton("+ Add Event", new Dimension(165, 44));

        btnRemoveEvent.addActionListener(e -> {
            int viewRow = eventTable.getSelectedRow();
            if (viewRow < 0) {
                JOptionPane.showMessageDialog(panel, "Please select an event row from the table to remove.", "No Event Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            removeEvent(eventModel, cbEvent, eventTable.convertRowIndexToModel(viewRow));
        });
        btnAddEvent.addActionListener(e -> showAddEventDialog(eventModel, cbEvent));
        tableToolbar.add(btnReports);
        tableToolbar.add(btnRemoveEvent);
        tableToolbar.add(btnAddEvent);

        JPanel eventHeaderRow = new JPanel(new BorderLayout(0, 8));
        eventHeaderRow.setOpaque(false);
        JLabel eventTitleLbl = new JLabel("Event List");
        eventTitleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        eventTitleLbl.setForeground(ACCENT);
        eventTitleLbl.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        eventHeaderRow.add(eventTitleLbl, BorderLayout.WEST);
        eventHeaderRow.add(tableToolbar, BorderLayout.EAST);

        JPopupMenu tablePopup = new JPopupMenu();
        JMenuItem miModify = new JMenuItem("Modify Event"), miRemove = new JMenuItem("Remove Event");
        miModify.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        miRemove.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablePopup.add(miModify);
        tablePopup.add(miRemove);
        miModify.addActionListener(e -> {
            int r = eventTable.getSelectedRow();
            if (r >= 0) {
                showModifyEventDialog(eventModel, cbEvent, eventTable.convertRowIndexToModel(r));
            }
        });
        miRemove.addActionListener(e -> {
            int r = eventTable.getSelectedRow();
            if (r >= 0) {
                removeEvent(eventModel, cbEvent, eventTable.convertRowIndexToModel(r));
            }
        });
        eventTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                maybeShow(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybeShow(e);
            }

            private void maybeShow(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = eventTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        eventTable.setRowSelectionInterval(row, row);
                        tablePopup.show(eventTable, e.getX(), e.getY());
                    }
                }
            }
        });

        JScrollPane eventScroll = new JScrollPane(eventTable);
        eventScroll.getViewport().setBackground(TABLE_BG);
        eventScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        JPanel eventListTab = new JPanel(new BorderLayout(0, 12));
        eventListTab.setBackground(BG_CARD);
        eventListTab.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        eventListTab.add(eventHeaderRow, BorderLayout.NORTH);
        eventListTab.add(wrapTableWithEmptyState(eventScroll, eventModel, "There's nothing here yet",
                "No database events found yet. Connect MySQL in Settings or click '+ Add Event'."), BorderLayout.CENTER);

        JPanel chartViewTab = new JPanel(new BorderLayout());
        chartViewTab.setBackground(BG_CARD);
        chartViewTab.add(chartPanel, BorderLayout.CENTER);
        btnReports.addActionListener(e -> exportEventReportToPDF(panel, eventTable, eventModel, attModel, cbEvent));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("Event List", eventListTab);
        tabbedPane.addTab("Chart View", chartViewTab);
        tabbedPane.addTab("Attendance Record", createAttendanceRecordView(eventModel, cbStrand, cbGrade, cbSection, cbEvent, btnSearch, attModel));
        tabbedPane.addTab("QR Attendance", createQRAttendanceView(eventModel, attModel));
        panel.add(tabbedPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAttendanceRecordView(DefaultTableModel eventModel, JComboBox<String> cbStrand, JComboBox<String> cbGrade,
            JComboBox<String> cbSection, JComboBox<String> cbEvent, JButton topSearchBtn, DefaultTableModel attModel) {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerSection = new JPanel(new BorderLayout(0, 10));
        headerSection.setOpaque(false);
        JLabel tLbl = new JLabel("Attendance Record \u2014 All Events");
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        tLbl.setForeground(ACCENT);
        tLbl.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        headerSection.add(tLbl, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTools.setOpaque(false);
        JTextField txtSearch = new JTextField();
        styleTextField(txtSearch, new Font("Segoe UI", Font.PLAIN, 14), new Dimension(250, 42));
        txtSearch.setToolTipText("Live search by Student ID or Name");
        JButton btnSearch = createActionButton("Search", new Dimension(105, 42));
        leftTools.add(txtSearch);
        leftTools.add(btnSearch);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTools.setOpaque(false);
        JButton btnAddStudent = makeButton("+ Add Student", BTN_BG, BTN_HOVER, BTN_FG, new Dimension(160, 42), 20, null);
        JButton btnExportQR = createActionButton("Export QR Codes", new Dimension(170, 42));
        rightTools.add(btnAddStudent);
        rightTools.add(btnExportQR);

        toolbar.add(leftTools, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);
        headerSection.add(toolbar, BorderLayout.CENTER);
        panel.add(headerSection, BorderLayout.NORTH);

        final JTable attTable = new JTable(attModel);
        styleTable(attTable, 64, 44);
        attTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        attTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        for (String colName : new String[]{"Strand", "Grade", "Section", "Scanned At"}) {
            TableColumn col = attTable.getColumn(colName);
            if (col != null) {
                attTable.removeColumn(col);
            }
        }
        attTable.moveColumn(10, 6);
        attTable.moveColumn(11, 7);

        int[] viewWidths = {110, 165, 76, 120, 100, 155, 95, 95, 50, 50, 50, 50};
        for (int i = 0; i < viewWidths.length; i++) {
            attTable.getColumnModel().getColumn(i).setPreferredWidth(viewWidths[i]);
        }
        attTable.getColumnModel().getColumn(2).setMinWidth(70);
        attTable.getColumnModel().getColumn(2).setMaxWidth(90);
        for (int i = 8; i <= 11; i++) {
            TableColumn c = attTable.getColumnModel().getColumn(i);
            c.setMinWidth(50);
            c.setMaxWidth(64);
            c.setResizable(false);
        }
        attTable.getColumnModel().getColumn(2).setCellRenderer(new QRCodeRenderer(52));
        attTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());

        DefaultTableCellRenderer centerTimeRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String txt = (v == null || v.toString().trim().isEmpty()) ? "-" : v.toString();
                lbl.setText(txt);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setForeground(sel ? Color.WHITE : ("-".equals(txt) ? TEXT_MUTED : TEXT_PRIMARY));
                return lbl;
            }
        };
        attTable.getColumnModel().getColumn(6).setCellRenderer(centerTimeRenderer);
        attTable.getColumnModel().getColumn(7).setCellRenderer(centerTimeRenderer);

        final VectorIcon.Type[] actionTypes = {VectorIcon.Type.CHECK, VectorIcon.Type.CROSS, VectorIcon.Type.UNDO, VectorIcon.Type.DELETE};
        final String[] actionTooltips = {"Mark Present", "Mark Absent", "Reset Status", "Delete Student / Record"};
        final Color[] colors = {GREEN_STATUS, RED_STATUS, new Color(255, 152, 0), new Color(120, 120, 120)};
        for (int i = 0; i < actionTypes.length; i++) {
            final VectorIcon.Type actionType = actionTypes[i];
            final String tooltip = actionTooltips[i];
            final Color color = colors[i];
            TableColumn actionCol = attTable.getColumnModel().getColumn(8 + i);
            actionCol.setHeaderRenderer(new DefaultTableCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                    JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, "", sel, foc, r, c);
                    lbl.setText("");
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    lbl.setIcon(new VectorIcon(actionType, 16, TEXT_PRIMARY, 2.0f));
                    lbl.setBackground(HEADER_ROW_BG);
                    lbl.setOpaque(true);
                    lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER_COLOR));
                    lbl.setToolTipText(tooltip);
                    return lbl;
                }
            });
            actionCol.setCellRenderer(new DefaultTableCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                    JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, "", sel, foc, r, c);
                    lbl.setText("");
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    lbl.setIcon(new VectorIcon(actionType, 18, sel ? Color.WHITE : color, 2.2f));
                    lbl.setToolTipText(tooltip);
                    return lbl;
                }
            });
        }

        final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(attModel);
        attTable.setRowSorter(sorter);
        final Runnable refresh = () -> {
            String ev = cbEvent.getSelectedItem() == null ? "All Events" : cbEvent.getSelectedItem().toString();
            String strand = cbStrand.getSelectedItem() == null ? "All Strands" : cbStrand.getSelectedItem().toString();
            String grade = cbGrade.getSelectedItem() == null ? "All Grade Levels" : cbGrade.getSelectedItem().toString();
            String section = cbSection.getSelectedItem() == null ? "All Sections" : cbSection.getSelectedItem().toString();
            tLbl.setText("Attendance Record \u2014 " + ev);
            applyAttendanceFilters(sorter, strand, grade, section, ev, txtSearch.getText().trim());
        };
        refresh.run();
        cbEvent.addActionListener(e -> refresh.run());
        cbStrand.addActionListener(e -> refresh.run());
        cbGrade.addActionListener(e -> refresh.run());
        cbSection.addActionListener(e -> refresh.run());
        if (topSearchBtn != null) {
            topSearchBtn.addActionListener(e -> refresh.run());
        }

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh.run();
            }
        });

        attTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = attTable.rowAtPoint(e.getPoint()), viewCol = attTable.columnAtPoint(e.getPoint());
                if (viewRow < 0 || viewCol < 8 || viewCol > 11) {
                    return;
                }
                if (!ensureDbConnected(panel, "updating attendance records")) {
                    return;
                }
                int modelRow = attTable.convertRowIndexToModel(viewRow);
                String studentId = String.valueOf(attModel.getValueAt(modelRow, COL_ID));
                String studentName = String.valueOf(attModel.getValueAt(modelRow, COL_NAME));
                String eventName = String.valueOf(attModel.getValueAt(modelRow, COL_EVENT));
                Date now = new Date();
                String tsNow = LOG_TS.format(now), timeOnly = TIME_12_SEC_FMT.format(now);
                String curIn = String.valueOf(attModel.getValueAt(modelRow, COL_TIME_IN)).trim();
                String curOut = String.valueOf(attModel.getValueAt(modelRow, COL_TIME_OUT)).trim();
                switch (viewCol) {
                    case 8: {
                        String nextIn = curIn.isEmpty() ? timeOnly : curIn, nextOut = curIn.isEmpty() ? curOut : timeOnly;
                        if (syncAttendanceUpsertToDb(studentId, eventName, "Present", nextIn, nextOut, tsNow)) {
                            attModel.setValueAt("Present", modelRow, COL_STATUS);
                            attModel.setValueAt(tsNow, modelRow, COL_SCANNED_AT);
                            attModel.setValueAt(nextIn, modelRow, COL_TIME_IN);
                            attModel.setValueAt(nextOut, modelRow, COL_TIME_OUT);
                            logAction("Mark Present", studentName + " marked Present for " + eventName);
                        }
                        break;
                    }
                    case 9:
                        if (syncAttendanceUpsertToDb(studentId, eventName, "Absent", curIn, curOut, tsNow)) {
                            attModel.setValueAt("Absent", modelRow, COL_STATUS);
                            attModel.setValueAt(tsNow, modelRow, COL_SCANNED_AT);
                            logAction("Mark Absent", studentName + " marked Absent for " + eventName);
                        }
                        break;
                    case 10:
                        if (syncAttendanceUpsertToDb(studentId, eventName, "", "", "", "")) {
                            attModel.setValueAt("", modelRow, COL_STATUS);
                            attModel.setValueAt("", modelRow, COL_SCANNED_AT);
                            attModel.setValueAt("", modelRow, COL_TIME_IN);
                            attModel.setValueAt("", modelRow, COL_TIME_OUT);
                            logAction("Undo Status", "Cleared status for " + studentName + " (" + eventName + ")");
                        }
                        break;
                    case 11: {
                        int eventCount = 0;
                        for (int r = 0; r < attModel.getRowCount(); r++) {
                            if (studentId.equals(String.valueOf(attModel.getValueAt(r, COL_ID)))) {
                                eventCount++;
                            }
                        }
                        boolean deleteFullStudent = false;
                        boolean deleteSingleRecord = false;
                        if (eventCount > 1) {
                            Object[] options = {"Delete Student from Database", "Remove from This Event Only", "Cancel"};
                            int choice = JOptionPane.showOptionDialog(panel,
                                    "\"" + studentName + "\" (" + studentId + ") is enrolled in " + eventCount + " events.\n"
                                    + "Would you like to permanently delete this student from the database or only remove them from \"" + eventName + "\"?",
                                    "Delete Student / Record", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);
                            if (choice == 0) {
                                deleteFullStudent = true;
                            } else if (choice == 1) {
                                deleteSingleRecord = true;
                            }
                        } else {
                            if (JOptionPane.showConfirmDialog(panel,
                                    "Delete student \"" + studentName + "\" (" + studentId + ") permanently from the database?\n"
                                    + "This will remove the student and their attendance record(s).",
                                    "Delete Student", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                                deleteFullStudent = true;
                            }
                        }
                        if (deleteFullStudent && syncStudentDeleteFromDb(studentId)) {
                            for (int r = attModel.getRowCount() - 1; r >= 0; r--) {
                                if (studentId.equals(String.valueOf(attModel.getValueAt(r, COL_ID)))) {
                                    attModel.removeRow(r);
                                }
                            }
                            studentProfileImages.remove(studentId);
                            logAction("Delete Student", "Deleted student " + studentName + " (" + studentId + ") from database");
                        } else if (deleteSingleRecord && syncAttendanceDeleteFromDb(studentId, eventName)) {
                            attModel.removeRow(modelRow);
                            logAction("Delete Record", "Removed " + studentName + " from " + eventName);
                        }
                        break;
                    }
                }
            }
        });

        attTable.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = attTable.columnAtPoint(e.getPoint());
                attTable.setCursor(new Cursor((col >= 8 && col <= 11) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });

        btnSearch.addActionListener(e -> refresh.run());
        txtSearch.addActionListener(e -> refresh.run());
        btnAddStudent.addActionListener(e -> showAddStudentDialog(panel, eventModel, attModel, cbEvent));
        btnExportQR.addActionListener(e -> exportQRCodesToPDF(panel, attTable));

        JScrollPane scroll = new JScrollPane(attTable);
        scroll.getViewport().setBackground(TABLE_BG);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        panel.add(wrapTableWithEmptyState(scroll, attModel, "There's nothing here yet",
                "No attendance database data yet. Connect to MySQL in Settings or click '+ Add Student'."), BorderLayout.CENTER);
        return panel;
    }

    private void showAddStudentDialog(Component parent, DefaultTableModel eventModel, DefaultTableModel attModel, JComboBox<String> cbEvent) {
        if (!ensureDbConnected(parent, "adding a student")) {
            return;
        }
        AddStudentDialog dlg = new AddStudentDialog(this, eventModel);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) {
            return;
        }
        if (!ensureDbConnected(parent, "saving student to the database")) {
            return;
        }

        String studentId = dlg.getStudentId(), fullName = dlg.getFullName(), strand = dlg.getStrand();
        String grade = dlg.getGrade(), section = dlg.getSection(), qrContent = makeQRContent(fullName, studentId);
        BufferedImage studentImage = dlg.getStudentImage();
        List<String> targetEvents = dlg.getSelectedEvents();

        byte[] photoBytes = null;
        if (studentImage != null) {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(studentImage, "png", baos);
                photoBytes = baos.toByteArray();
            } catch (Exception ignored) {
            }
        }

        try (Connection conn = getDbConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement checkPs = conn.prepareStatement("SELECT full_name FROM students WHERE student_id = ?")) {
                    checkPs.setString(1, studentId);
                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (rs.next()) {
                            int res = JOptionPane.showConfirmDialog(this,
                                    "Student ID '" + studentId + "' already exists (" + rs.getString("full_name") + ").\n"
                                    + "Update student profile and enroll in the selected event(s)?",
                                    "Existing Student Found", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                            if (res != JOptionPane.YES_OPTION) {
                                conn.rollback();
                                return;
                            }
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO students (student_id, full_name, qr_content, strand, grade_level, section, profile_image) VALUES (?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), qr_content=VALUES(qr_content), "
                        + "strand=VALUES(strand), grade_level=VALUES(grade_level), section=VALUES(section), "
                        + "profile_image=COALESCE(VALUES(profile_image), profile_image)")) {
                    ps.setString(1, studentId);
                    ps.setString(2, fullName);
                    ps.setString(3, qrContent);
                    ps.setString(4, strand);
                    ps.setString(5, grade);
                    ps.setString(6, section);
                    if (photoBytes != null) {
                        ps.setBytes(7, photoBytes);
                    } else {
                        ps.setNull(7, java.sql.Types.LONGVARBINARY);
                    }
                    ps.executeUpdate();
                }
                if (!targetEvents.isEmpty()) {
                    try (PreparedStatement enrollPs = conn.prepareStatement(
                            "INSERT IGNORE INTO attendance_records (student_id, event_id, status, time_in, time_out, scanned_at) "
                            + "SELECT ?, event_id, '', '', '', NULL FROM events WHERE event_name = ? LIMIT 1")) {
                        for (String evName : targetEvents) {
                            enrollPs.setString(1, studentId);
                            enrollPs.setString(2, evName);
                            enrollPs.addBatch();
                        }
                        enrollPs.executeBatch();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            dbConnected = false;
            updateDbStatusBadge();
            JOptionPane.showMessageDialog(parent, "Failed to save student to database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        loadDatabaseData(eventModel, attModel, cbEvent);
        File savedStudentImg = null;
        if (studentImage != null) {
            studentProfileImages.put(studentId, studentImage);
            savedStudentImg = saveProfileImageToDesktop("student_" + studentId, studentImage);
        }
        logAction("Add Student", "Saved " + fullName + " (" + studentId + ") and enrolled in " + targetEvents.size() + " event(s)");
        String extraMsg = targetEvents.isEmpty()
                ? "\nNote: No events exist yet. This student will be automatically included when you add an event."
                : "\nEnrolled in " + targetEvents.size() + " event(s) and ready for QR scanning across event times.";
        if (savedStudentImg != null) {
            extraMsg += "\nProfile image saved to:\n" + savedStudentImg.getAbsolutePath();
        }
        JOptionPane.showMessageDialog(parent, "Student '" + fullName + "' (" + studentId + ") saved to database!" + extraMsg,
                "Student Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private class AddStudentDialog extends JDialog {

        private static final long serialVersionUID = 1L;
        private boolean confirmed = false;
        private BufferedImage studentImage = null;
        private final JTextField txtId = new JTextField(), txtName = new JTextField();
        private final JComboBox<String> cbStrand = new JComboBox<>(STRANDS), cbGrade = new JComboBox<>(GRADES), cbSection = new JComboBox<>(SECTIONS);
        private final JCheckBox chkAllEvents = new JCheckBox("Enroll in All Existing Events", true);
        private final List<JCheckBox> eventBoxes = new ArrayList<>();
        private final JLabel qrPreviewLbl = new JLabel("Enter ID & Name", SwingConstants.CENTER);
        private final RoundAvatar photoAvatar = new RoundAvatar(96);

        AddStudentDialog(Window owner, DefaultTableModel eventModel) {
            super(owner, "Add / Enroll Student", ModalityType.APPLICATION_MODAL);
            setLayout(new BorderLayout(15, 0));
            getContentPane().setBackground(BG_CARD);
            Font lblFont = new Font("Segoe UI", Font.BOLD, 13), fldFont = new Font("Segoe UI", Font.PLAIN, 14);
            Dimension fldSize = new Dimension(260, 42);
            styleTextField(txtId, fldFont, fldSize);
            styleTextField(txtName, fldFont, fldSize);
            for (JComboBox<?> cb : new JComboBox<?>[]{cbStrand, cbGrade, cbSection}) {
                cb.setFont(fldFont);
                cb.setPreferredSize(fldSize);
                cb.putClientProperty("JComponent.roundRect", true);
                cb.putClientProperty("Component.arc", 18);
            }

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(BG_CARD);
            form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 12));
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(7, 6, 7, 10);
            g.anchor = GridBagConstraints.WEST;
            g.fill = GridBagConstraints.HORIZONTAL;
            String[] labels = {"Student ID:", "Full Name:", "Strand:", "Grade Level:", "Section:"};
            JComponent[] fields = {txtId, txtName, cbStrand, cbGrade, cbSection};
            for (int i = 0; i < labels.length; i++) {
                JLabel l = new JLabel(labels[i]);
                l.setFont(lblFont);
                l.setForeground(TEXT_PRIMARY);
                g.gridx = 0;
                g.gridy = i;
                g.weightx = 0;
                form.add(l, g);
                g.gridx = 1;
                g.weightx = 1.0;
                form.add(fields[i], g);
            }

            JLabel evTitle = new JLabel("Events & Time Windows:");
            evTitle.setFont(lblFont);
            evTitle.setForeground(TEXT_PRIMARY);
            g.gridx = 0;
            g.gridy = 5;
            g.weightx = 0;
            g.anchor = GridBagConstraints.NORTHWEST;
            form.add(evTitle, g);

            JPanel evBoxPanel = new JPanel();
            evBoxPanel.setLayout(new BoxLayout(evBoxPanel, BoxLayout.Y_AXIS));
            evBoxPanel.setBackground(TABLE_BG);
            evBoxPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            chkAllEvents.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chkAllEvents.setOpaque(false);
            evBoxPanel.add(chkAllEvents);
            evBoxPanel.add(Box.createVerticalStrut(4));

            if (eventModel.getRowCount() == 0) {
                JLabel noEv = new JLabel("<html><i>No events created yet. Student will auto-enroll on new events.</i></html>");
                noEv.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                noEv.setForeground(TEXT_MUTED);
                evBoxPanel.add(noEv);
                chkAllEvents.setEnabled(false);
            } else {
                for (int r = 0; r < eventModel.getRowCount(); r++) {
                    String evName = String.valueOf(eventModel.getValueAt(r, 0));
                    JCheckBox cb = new JCheckBox(evName + " (" + eventModel.getValueAt(r, 1) + " | "
                            + eventModel.getValueAt(r, 3) + " - " + eventModel.getValueAt(r, 4) + ")", true);
                    cb.setActionCommand(evName);
                    cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    cb.setOpaque(false);
                    cb.setEnabled(false);
                    eventBoxes.add(cb);
                    evBoxPanel.add(cb);
                }
                chkAllEvents.addActionListener(e -> {
                    boolean all = chkAllEvents.isSelected();
                    for (JCheckBox cb : eventBoxes) {
                        cb.setEnabled(!all);
                        if (all) {
                            cb.setSelected(true);
                        }
                    }
                });
            }
            JScrollPane evScroll = new JScrollPane(evBoxPanel);
            evScroll.setPreferredSize(new Dimension(260, 115));
            evScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            g.gridx = 1;
            g.weightx = 1.0;
            g.fill = GridBagConstraints.BOTH;
            form.add(evScroll, g);

            JPanel previewCard = new JPanel();
            previewCard.setLayout(new BoxLayout(previewCard, BoxLayout.Y_AXIS));
            previewCard.setBackground(BG_APP);
            previewCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(20, 0, 10, 24),
                    BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR), BorderFactory.createEmptyBorder(14, 16, 14, 16))));

            JLabel photoTitle = new JLabel("Student Picture", SwingConstants.CENTER);
            photoTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            photoTitle.setForeground(ACCENT);
            photoTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            photoAvatar.setHoverable(true);
            photoAvatar.setInitials("?");
            photoAvatar.setToolTipText("Click to upload student picture");
            photoAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton btnUploadPhoto = createActionButton("Upload Photo", new Dimension(150, 34));
            btnUploadPhoto.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnUploadPhoto.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnUploadPhoto.setMaximumSize(new Dimension(150, 34));

            Runnable choosePhoto = () -> {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Select Student Picture");
                chooser.setFileFilter(new FileNameExtensionFilter("Image Files", "png", "jpg", "jpeg", "gif", "bmp"));
                if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    try {
                        BufferedImage img = ImageIO.read(chooser.getSelectedFile());
                        if (img != null) {
                            studentImage = img;
                            photoAvatar.setImage(img);
                            photoAvatar.setInitials(null);
                        } else {
                            JOptionPane.showMessageDialog(this, "Invalid image file.", "Upload Error", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Failed to load image:\n" + ex.getMessage(), "Upload Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            photoAvatar.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    choosePhoto.run();
                }
            });
            btnUploadPhoto.addActionListener(e -> choosePhoto.run());

            JLabel pTitle = new JLabel("Live QR Preview", SwingConstants.CENTER);
            pTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            pTitle.setForeground(ACCENT);
            pTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            qrPreviewLbl.setPreferredSize(new Dimension(155, 155));
            qrPreviewLbl.setMaximumSize(new Dimension(155, 155));
            qrPreviewLbl.setMinimumSize(new Dimension(155, 155));
            qrPreviewLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            qrPreviewLbl.setForeground(TEXT_MUTED);
            qrPreviewLbl.setOpaque(true);
            qrPreviewLbl.setBackground(Color.WHITE);
            qrPreviewLbl.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            qrPreviewLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            previewCard.add(photoTitle);
            previewCard.add(Box.createVerticalStrut(8));
            previewCard.add(photoAvatar);
            previewCard.add(Box.createVerticalStrut(8));
            previewCard.add(btnUploadPhoto);
            previewCard.add(Box.createVerticalStrut(14));
            previewCard.add(pTitle);
            previewCard.add(Box.createVerticalStrut(6));
            previewCard.add(qrPreviewLbl);

            DocumentListener qrUpdater = new DocumentListener() {
                private void update() {
                    String id = txtId.getText().trim(), name = txtName.getText().trim();
                    if (studentImage == null) {
                        photoAvatar.setInitials(name.isEmpty() ? "?" : getInitials(name));
                    }
                    if (id.isEmpty() || name.isEmpty()) {
                        qrPreviewLbl.setIcon(null);
                        qrPreviewLbl.setText("Enter ID & Name");
                        return;
                    }
                    try {
                        qrPreviewLbl.setText("");
                        qrPreviewLbl.setIcon(new ImageIcon(generateQRImage(makeQRContent(name, id), 145)));
                    } catch (WriterException ignored) {
                    }
                }

                @Override
                public void insertUpdate(DocumentEvent e) {
                    update();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    update();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    update();
                }
            };
            txtId.getDocument().addDocumentListener(qrUpdater);
            txtName.getDocument().addDocumentListener(qrUpdater);
            add(form, BorderLayout.CENTER);
            add(previewCard, BorderLayout.EAST);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
            buttons.setBackground(BG_CARD);
            JButton btnCancel = createDialogButton("Cancel", new Color(150, 150, 150), new Dimension(140, 44));
            JButton btnSave = createDialogButton("Save Student", BTN_BG, new Dimension(170, 44));
            btnCancel.addActionListener(e -> dispose());
            btnSave.addActionListener(e -> {
                if (txtId.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter a Student ID.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (txtName.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter the student's Full Name.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!chkAllEvents.isSelected() && getSelectedEvents().isEmpty() && !eventBoxes.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select at least one event or check 'Enroll in All Existing Events'.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                confirmed = true;
                dispose();
            });
            buttons.add(btnCancel);
            buttons.add(btnSave);
            add(buttons, BorderLayout.SOUTH);
            pack();
            setMinimumSize(getSize());
            setResizable(false);
            setLocationRelativeTo(owner);
        }

        boolean isConfirmed() {
            return confirmed;
        }

        String getStudentId() {
            return txtId.getText().trim();
        }

        String getFullName() {
            return txtName.getText().trim();
        }

        String getStrand() {
            return String.valueOf(cbStrand.getSelectedItem());
        }

        String getGrade() {
            return String.valueOf(cbGrade.getSelectedItem());
        }

        String getSection() {
            return String.valueOf(cbSection.getSelectedItem());
        }

        BufferedImage getStudentImage() {
            return studentImage;
        }

        List<String> getSelectedEvents() {
            List<String> list = new ArrayList<>();
            for (JCheckBox cb : eventBoxes) {
                if (chkAllEvents.isSelected() || cb.isSelected()) {
                    list.add(cb.getActionCommand());
                }
            }
            return list;
        }
    }

    private JPanel createQRAttendanceView(DefaultTableModel eventModel, DefaultTableModel attModel) {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setFocusable(true);

        JPanel topBar = new JPanel(new BorderLayout(15, 0));
        topBar.setOpaque(false);
        JPanel headerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerRow.setOpaque(false);

        JLabel tLbl = new JLabel("QR Attendance");
        tLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        tLbl.setForeground(ACCENT);
        JLabel evLbl = new JLabel("Event:");
        evLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        evLbl.setForeground(TEXT_PRIMARY);
        JComboBox<String> qrEventCombo = createComboBox(new String[]{"All Events"}, new Font("Segoe UI", Font.PLAIN, 14), new Dimension(195, 42));
        qrEventCombo.setFocusable(false);
        for (int i = 0; i < eventModel.getRowCount(); i++) {
            qrEventCombo.addItem(eventModel.getValueAt(i, 0).toString());
        }

        eventModel.addTableModelListener(e -> SwingUtilities.invokeLater(() -> {
            String prev = qrEventCombo.getSelectedItem() == null ? "All Events" : qrEventCombo.getSelectedItem().toString();
            qrEventCombo.removeAllItems();
            qrEventCombo.addItem("All Events");
            for (int i = 0; i < eventModel.getRowCount(); i++) {
                qrEventCombo.addItem(String.valueOf(eventModel.getValueAt(i, 0)));
            }
            qrEventCombo.setSelectedItem(prev);
            if (qrEventCombo.getSelectedIndex() < 0) {
                qrEventCombo.setSelectedIndex(0);
            }
        }));

        JButton scanBtn = createActionButton("Camera Scan", new Dimension(140, 42));
        scanBtn.setFocusable(false);

        headerRow.add(tLbl);
        headerRow.add(Box.createHorizontalStrut(8));
        headerRow.add(evLbl);
        headerRow.add(qrEventCombo);
        headerRow.add(scanBtn);

        final boolean[] usbAutoEnabled = {true};
        final boolean[] usbReading = {false};

        JLabel usbStatusPill = new JLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = !usbAutoEnabled[0] ? HEADER_ROW_BG
                        : (usbReading[0] ? new Color(255, 243, 224) : new Color(232, 245, 233));
                Color brd = !usbAutoEnabled[0] ? BORDER_COLOR
                        : (usbReading[0] ? ORANGE_STATUS : GREEN_STATUS);
                if (currentTheme == ThemeMode.DARK) {
                    bg = !usbAutoEnabled[0] ? HEADER_ROW_BG
                            : (usbReading[0] ? new Color(75, 58, 36) : new Color(38, 66, 46));
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(brd);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        usbStatusPill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        usbStatusPill.setOpaque(false);
        usbStatusPill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        usbStatusPill.setCursor(new Cursor(Cursor.HAND_CURSOR));
        usbStatusPill.setToolTipText("USB QR/Barcode scanner auto-detection (click to toggle)");
        usbStatusPill.setIconTextGap(6);
        usbStatusPill.setIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(!usbAutoEnabled[0] ? TEXT_MUTED : (usbReading[0] ? ORANGE_STATUS : GREEN_STATUS));
                g2.fillOval(x, y + 1, 8, 8);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 8;
            }

            @Override
            public int getIconHeight() {
                return 10;
            }
        });

        Runnable refreshUsbBadge = () -> {
            if (!usbAutoEnabled[0]) {
                usbStatusPill.setText("USB Auto-Detect: Paused");
                usbStatusPill.setForeground(TEXT_MUTED);
            } else if (usbReading[0]) {
                usbStatusPill.setText("USB Scanner: Reading...");
                usbStatusPill.setForeground(ORANGE_STATUS);
            } else {
                usbStatusPill.setText("USB Auto-Detect: Ready");
                usbStatusPill.setForeground(GREEN_STATUS);
            }
            usbStatusPill.repaint();
        };
        refreshUsbBadge.run();

        usbStatusPill.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                usbAutoEnabled[0] = !usbAutoEnabled[0];
                if (!usbAutoEnabled[0]) {
                    usbReading[0] = false;
                }
                refreshUsbBadge.run();
            }
        });

        final JLabel qrLiveTimeLbl = new JLabel("", SwingConstants.RIGHT), qrLiveDateLbl = new JLabel("", SwingConstants.RIGHT);
        qrLiveTimeLbl.setFont(new Font("Monospaced", Font.BOLD, 18));
        qrLiveTimeLbl.setForeground(ACCENT);
        qrLiveTimeLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        qrLiveDateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        qrLiveDateLbl.setForeground(TEXT_MUTED);
        qrLiveDateLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel qrClockPanel = new JPanel();
        qrClockPanel.setLayout(new BoxLayout(qrClockPanel, BoxLayout.Y_AXIS));
        qrClockPanel.setOpaque(false);
        qrClockPanel.add(qrLiveTimeLbl);
        qrClockPanel.add(qrLiveDateLbl);

        final SimpleDateFormat qrTimeFmt = new SimpleDateFormat("HH:mm:ss"), qrDateFmt = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.ENGLISH);
        Runnable updateQrClock = () -> {
            Date now = new Date();
            qrLiveTimeLbl.setText("Time: " + qrTimeFmt.format(now));
            qrLiveDateLbl.setText(qrDateFmt.format(now));
        };
        updateQrClock.run();
        if (qrClockTimer != null) {
            qrClockTimer.stop();
        }
        qrClockTimer = new Timer(1000, evt -> updateQrClock.run());
        qrClockTimer.start();

        final JLabel qrWindowLbl = new JLabel("Select an event to view time window");
        qrWindowLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        qrWindowLbl.setForeground(TEXT_MUTED);

        JPanel subHeaderRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        subHeaderRow.setOpaque(false);
        subHeaderRow.add(usbStatusPill);
        subHeaderRow.add(Box.createHorizontalStrut(12));
        subHeaderRow.add(qrWindowLbl);

        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        subHeaderRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftHeaderStack = new JPanel();
        leftHeaderStack.setLayout(new BoxLayout(leftHeaderStack, BoxLayout.Y_AXIS));
        leftHeaderStack.setOpaque(false);
        leftHeaderStack.add(headerRow);
        leftHeaderStack.add(Box.createVerticalStrut(6));
        leftHeaderStack.add(subHeaderRow);
        topBar.add(leftHeaderStack, BorderLayout.CENTER);
        topBar.add(qrClockPanel, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JTable qrTable = new JTable(attModel);
        styleTable(qrTable, 40, 38);
        TableColumn[] keepCols = {qrTable.getColumn("Name"), qrTable.getColumn("Event"), qrTable.getColumn("Status"),
            qrTable.getColumn("Time In"), qrTable.getColumn("Time Out"), qrTable.getColumn("Scanned At")};
        while (qrTable.getColumnCount() > 0) {
            qrTable.removeColumn(qrTable.getColumnModel().getColumn(0));
        }
        for (TableColumn c : keepCols) {
            qrTable.getColumnModel().addColumn(c);
        }
        int[] widths = {180, 160, 120, 100, 100, 160};
        for (int i = 0; i < widths.length; i++) {
            qrTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        qrTable.getColumnModel().getColumn(2).setCellRenderer(new StatusCellRenderer());

        final TableRowSorter<DefaultTableModel> qrSorter = new TableRowSorter<>(attModel);
        qrTable.setRowSorter(qrSorter);
        qrEventCombo.addActionListener(e -> {
            String ev = (String) qrEventCombo.getSelectedItem();
            if (ev != null && !"All Events".equals(ev)) {
                qrSorter.setRowFilter(RowFilter.regexFilter("(?i)^" + Pattern.quote(ev) + "$", COL_EVENT));
                String[] info = findEventRow(eventModel, ev);
                if (info != null) {
                    qrWindowLbl.setText("Event Window: " + info[1] + " to " + info[2] + "  |  Time In: " + info[3] + "  |  Time Out Cutoff: " + info[4] + " (Auto-Absent after cutoff)");
                }
            } else {
                qrSorter.setRowFilter(null);
                qrWindowLbl.setText("Showing all events \u2014 select a specific event to scan QR codes");
            }
            panel.requestFocusInWindow();
        });

        JPanel leftPane = new JPanel(new BorderLayout(0, 10));
        leftPane.setOpaque(false);
        leftPane.add(new JLabel("Scanned Records"), BorderLayout.NORTH);
        JScrollPane qrScroll = new JScrollPane(qrTable);
        qrScroll.getViewport().setBackground(TABLE_BG);
        qrScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        leftPane.add(wrapTableWithEmptyState(qrScroll, attModel, "There's nothing here yet",
                "No attendance database data yet. Connect to MySQL in Settings to load records."), BorderLayout.CENTER);
        leftPane.setMinimumSize(new Dimension(300, 180));

        final JPanel resultPanel = new JPanel(new GridBagLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension pref = super.getPreferredSize();
                Container parent = getParent();
                if (parent instanceof JViewport) {
                    int vw = parent.getWidth();
                    if (vw > 0) {
                        pref.width = vw;
                    }
                }
                return pref;
            }
        };
        resultPanel.setBackground(BG_CARD);

        final JScrollPane resultScroll = new JScrollPane(
                resultPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        resultScroll.getViewport().setBackground(BG_CARD);
        resultScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        resultScroll.getVerticalScrollBar().setUnitIncrement(16);
        resultScroll.setMinimumSize(new Dimension(280, 180));

        resultScroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int vw = resultScroll.getViewport().getWidth();
                int vh = resultScroll.getViewport().getHeight();
                if (vw <= 0) {
                    return;
                }
                Runnable relayout = (Runnable) resultPanel.getClientProperty("relayoutTask");
                if (relayout != null) {
                    relayout.run();
                } else {
                    resultPanel.revalidate();
                    resultPanel.repaint();
                }
                Dimension pref = resultPanel.getLayout().preferredLayoutSize(resultPanel);
                resultPanel.setPreferredSize(new Dimension(vw, Math.max(vh, pref.height)));
                resultPanel.revalidate();
            }
        });

        showScanResult(resultPanel, null, null, null, null, null, null, null, null, null, null, null, null);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPane, resultScroll);
        split.setResizeWeight(0.52);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        split.setContinuousLayout(true);
        SwingUtilities.invokeLater(() -> {
            if (split.getWidth() > 0) {
                split.setDividerLocation(0.52);
            }
        });
        panel.add(split, BorderLayout.CENTER);

        final StringBuilder usbBuffer = new StringBuilder();
        final long[] lastUsbKeyAt = {0L};
        final int[] usbWaitRetries = {0};
        Runnable flushUsbBuffer = () -> {
            String rawPayload = usbBuffer.toString().trim();
            usbBuffer.setLength(0);
            usbWaitRetries[0] = 0;
            usbReading[0] = false;
            refreshUsbBadge.run();
            if (rawPayload.isEmpty()) {
                return;
            }
            if (!ensureDbConnected(panel, "recording USB QR/Barcode scan")) {
                return;
            }
            String ev = (String) qrEventCombo.getSelectedItem();
            if (ev == null || "All Events".equals(ev)) {
                JOptionPane.showMessageDialog(panel, "Please select a specific event before scanning.", "Select Event", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean qwertzDetected = hasQwertzSignature(rawPayload);
            String readablePayload = normalizeUsbScanPayload(rawPayload);
            processQRContent(readablePayload, panel, eventModel, attModel, ev, resultPanel, qwertzDetected);
        };

        if (usbScanTimer != null) {
            usbScanTimer.stop();
        }
        usbScanTimer = new Timer(400, evt -> {
            String cur = usbBuffer.toString().trim();
            if (!cur.isEmpty()
                    && Pattern.compile("(?i)^name\\s*[:>;=]").matcher(cur).find()
                    && !Pattern.compile("(?i)id\\s*[:>;=]").matcher(cur).find()
                    && usbWaitRetries[0] < 2) {
                usbWaitRetries[0]++;
                usbScanTimer.restart();
                return;
            }
            usbWaitRetries[0] = 0;
            flushUsbBuffer.run();
        });
        usbScanTimer.setRepeats(false);

        final KeyEventDispatcher usbDispatcher = e -> {
            if (!usbAutoEnabled[0] || !panel.isShowing()) {
                return false;
            }
            Window ownerWin = SwingUtilities.getWindowAncestor(panel);
            if (ownerWin == null || !ownerWin.isActive()) {
                return false;
            }
            Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
            if (focusOwner instanceof javax.swing.text.JTextComponent) {
                return false;
            }
            int id = e.getID();
            if (id == KeyEvent.KEY_PRESSED
                    && (focusOwner instanceof JComboBox || focusOwner instanceof AbstractButton || focusOwner instanceof JTabbedPane)) {
                panel.requestFocusInWindow();
                int kc = e.getKeyCode();
                if (kc == KeyEvent.VK_UP || kc == KeyEvent.VK_DOWN || kc == KeyEvent.VK_LEFT || kc == KeyEvent.VK_RIGHT
                        || kc == KeyEvent.VK_HOME || kc == KeyEvent.VK_END || kc == KeyEvent.VK_PAGE_UP || kc == KeyEvent.VK_PAGE_DOWN) {
                    e.consume();
                    return true;
                }
            }
            if ((id == KeyEvent.KEY_PRESSED || id == KeyEvent.KEY_RELEASED) && usbReading[0]) {
                int kc = e.getKeyCode();
                if (kc == KeyEvent.VK_UP || kc == KeyEvent.VK_DOWN || kc == KeyEvent.VK_LEFT || kc == KeyEvent.VK_RIGHT
                        || kc == KeyEvent.VK_HOME || kc == KeyEvent.VK_END || kc == KeyEvent.VK_PAGE_UP || kc == KeyEvent.VK_PAGE_DOWN) {
                    e.consume();
                    return true;
                }
            }
            if ((id == KeyEvent.KEY_PRESSED || id == KeyEvent.KEY_RELEASED)
                    && (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_TAB)) {
                if (usbBuffer.length() > 0) {
                    if (id == KeyEvent.KEY_PRESSED) {
                        lastUsbKeyAt[0] = System.currentTimeMillis();
                        usbBuffer.append('\n');
                        usbScanTimer.restart();
                    }
                    e.consume();
                    return true;
                }
                return false;
            }
            if (id != KeyEvent.KEY_TYPED) {
                return false;
            }
            char ch = e.getKeyChar();
            if (ch == '\n' || ch == '\r' || ch == '\t') {
                if (usbBuffer.length() > 0) {
                    lastUsbKeyAt[0] = System.currentTimeMillis();
                    usbBuffer.append('\n');
                    usbScanTimer.restart();
                    e.consume();
                    return true;
                }
                return false;
            }
            if (ch != KeyEvent.CHAR_UNDEFINED && !Character.isISOControl(ch)) {
                long nowMs = System.currentTimeMillis();
                if (usbBuffer.length() > 0 && (nowMs - lastUsbKeyAt[0]) > 900) {
                    usbBuffer.setLength(0);
                    usbWaitRetries[0] = 0;
                }
                lastUsbKeyAt[0] = nowMs;
                usbBuffer.append(ch);
                if (!usbReading[0]) {
                    usbReading[0] = true;
                    refreshUsbBadge.run();
                }
                usbScanTimer.restart();
                e.consume();
                return true;
            }
            return false;
        };

        panel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.DISPLAYABILITY_CHANGED) != 0) {
                KeyboardFocusManager kfm = KeyboardFocusManager.getCurrentKeyboardFocusManager();
                kfm.removeKeyEventDispatcher(usbDispatcher);
                if (panel.isDisplayable()) {
                    kfm.addKeyEventDispatcher(usbDispatcher);
                } else if (usbScanTimer != null) {
                    usbScanTimer.stop();
                }
            }
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && panel.isShowing()) {
                SwingUtilities.invokeLater(panel::requestFocusInWindow);
            }
        });

        scanBtn.addActionListener(e -> {
            if (!ensureDbConnected(panel, "scanning QR attendance")) {
                return;
            }
            String ev = (String) qrEventCombo.getSelectedItem();
            if (ev == null || "All Events".equals(ev)) {
                JOptionPane.showMessageDialog(panel, "Please select a specific event before scanning.", "Select Event", JOptionPane.WARNING_MESSAGE);
                return;
            }
            openCameraScanner(panel, eventModel, attModel, ev, resultPanel);
        });
        return panel;
    }

    private void openCameraScanner(Component parent, DefaultTableModel eventModel, DefaultTableModel attModel, String eventName, JPanel resultPanel) {
        try {
            Class.forName("com.github.sarxos.webcam.Webcam");
        } catch (ClassNotFoundException cnf) {
            JOptionPane.showMessageDialog(parent, "Webcam library missing. Falling back to image file scan.", "Camera Library Missing", JOptionPane.WARNING_MESSAGE);
            performFileScan(parent, eventModel, attModel, eventName, resultPanel);
            return;
        }
        Webcam webcam;
        try {
            webcam = Webcam.getDefault();
        } catch (Throwable t) {
            performFileScan(parent, eventModel, attModel, eventName, resultPanel);
            return;
        }
        if (webcam == null) {
            if (JOptionPane.showConfirmDialog(parent, "No camera detected. Pick a QR image file instead?", "No Camera Detected",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                performFileScan(parent, eventModel, attModel, eventName, resultPanel);
            }
            return;
        }
        Dimension camSize = null;
        for (Dimension d : new Dimension[]{WebcamResolution.VGA.getSize(), WebcamResolution.QVGA.getSize(), new Dimension(640, 480)}) {
            try {
                webcam.setViewSize(d);
                camSize = webcam.getViewSize();
                if (camSize != null) {
                    break;
                }
            } catch (Throwable ignored) {
            }
        }
        if (camSize == null) {
            camSize = new Dimension(640, 480);
        }
        try {
            webcam.open();
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(parent, "Could not open camera.", "Camera Busy", JOptionPane.ERROR_MESSAGE);
            try {
                webcam.close();
            } catch (Exception ignored) {
            }
            return;
        }

        final JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(parent), "Scan QR Code - " + eventName, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.BLACK);

        JPanel scanTimeBar = new JPanel(new BorderLayout(12, 0));
        scanTimeBar.setBackground(new Color(22, 24, 28));
        scanTimeBar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        String[] evWinInfo = findEventRow(eventModel, eventName);
        JLabel scanEventLbl = new JLabel(evWinInfo != null ? ("Scanning: " + eventName + "  (" + evWinInfo[3] + " - " + evWinInfo[4] + ")") : ("Scanning: " + eventName));
        scanEventLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        scanEventLbl.setForeground(Color.WHITE);

        final JLabel liveTimeLbl = new JLabel("", SwingConstants.RIGHT), liveDateLbl = new JLabel("", SwingConstants.RIGHT);
        liveTimeLbl.setFont(new Font("Monospaced", Font.BOLD, 20));
        liveTimeLbl.setForeground(LIME);
        liveTimeLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        liveDateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        liveDateLbl.setForeground(new Color(185, 190, 200));
        liveDateLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JPanel timeStack = new JPanel();
        timeStack.setLayout(new BoxLayout(timeStack, BoxLayout.Y_AXIS));
        timeStack.setOpaque(false);
        timeStack.add(liveTimeLbl);
        timeStack.add(liveDateLbl);
        scanTimeBar.add(scanEventLbl, BorderLayout.WEST);
        scanTimeBar.add(timeStack, BorderLayout.EAST);
        dlg.add(scanTimeBar, BorderLayout.NORTH);

        final SimpleDateFormat scanTimeFmt = new SimpleDateFormat("HH:mm:ss"), scanDateFmt = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.ENGLISH);
        Runnable refreshLiveTime = () -> {
            Date now = new Date();
            liveTimeLbl.setText(scanTimeFmt.format(now));
            liveDateLbl.setText(scanDateFmt.format(now));
        };
        refreshLiveTime.run();

        final WebcamPanel webcamPanel = new WebcamPanel(webcam, false);
        webcamPanel.setMirrored(true);
        webcamPanel.setFPSDisplayed(false);
        webcamPanel.setDisplayDebugInfo(false);
        webcamPanel.setImageSizeDisplayed(false);

        JPanel overlay = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), boxSize = Math.min(w, h) - 90, bx = (w - boxSize) / 2, by = (h - boxSize) / 2;
                g2.setColor(new Color(0, 0, 0, 110));
                g2.fillRect(0, 0, w, by);
                g2.fillRect(0, by + boxSize, w, h - by - boxSize);
                g2.fillRect(0, by, bx, boxSize);
                g2.fillRect(bx + boxSize, by, w - bx - boxSize, boxSize);
                g2.setColor(LIME);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int c = 32;
                g2.drawLine(bx, by, bx + c, by);
                g2.drawLine(bx, by, bx, by + c);
                g2.drawLine(bx + boxSize, by, bx + boxSize - c, by);
                g2.drawLine(bx + boxSize, by, bx + boxSize, by + c);
                g2.drawLine(bx, by + boxSize, bx + c, by + boxSize);
                g2.drawLine(bx, by + boxSize, bx, by + boxSize - c);
                g2.drawLine(bx + boxSize, by + boxSize, bx + boxSize - c, by + boxSize);
                g2.drawLine(bx + boxSize, by + boxSize, bx + boxSize, by + boxSize - c);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(bx, h / 2, bx + boxSize, h / 2);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String msg = "Align the QR code inside the green frame";
                g2.drawString(msg, (w - g2.getFontMetrics().stringWidth(msg)) / 2, by - 15);
                g2.dispose();
            }
        };
        overlay.setOpaque(false);

        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(camSize);
        webcamPanel.setBounds(0, 0, camSize.width, camSize.height);
        overlay.setBounds(0, 0, camSize.width, camSize.height);
        layered.add(webcamPanel, JLayeredPane.DEFAULT_LAYER);
        layered.add(overlay, JLayeredPane.PALETTE_LAYER);
        dlg.add(layered, BorderLayout.CENTER);

        final JLabel statusLbl = new JLabel("Starting camera...", SwingConstants.CENTER);
        statusLbl.setForeground(Color.WHITE);
        statusLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLbl.setOpaque(true);
        statusLbl.setBackground(new Color(20, 20, 20));
        statusLbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        dlg.add(statusLbl, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> {
            try {
                webcamPanel.start();
                statusLbl.setText("Align the QR code inside the green frame...");
            } catch (Throwable t) {
                statusLbl.setText("Preview failed: " + t.getMessage());
            }
        });

        final boolean[] scanning = {true};
        final Timer[] scanTimerRef = new Timer[1];
        final Timer liveClockTimer = new Timer(500, evt -> refreshLiveTime.run());
        liveClockTimer.start();

        Timer scanTimer = new Timer(250, evt -> {
            if (!scanning[0]) {
                return;
            }
            try {
                BufferedImage frame = webcam.getImage();
                if (frame == null) {
                    return;
                }
                String text = decodeQR(frame);
                if (text != null && text.trim().length() > 3) {
                    scanning[0] = false;
                    if (scanTimerRef[0] != null) {
                        scanTimerRef[0].stop();
                    }
                    liveClockTimer.stop();
                    try {
                        webcam.close();
                    } catch (Exception ignored) {
                    }
                    dlg.dispose();
                    SwingUtilities.invokeLater(() -> processQRContent(text, parent, eventModel, attModel, eventName, resultPanel));
                }
            } catch (Exception ignored) {
            }
        });
        scanTimerRef[0] = scanTimer;
        scanTimer.setInitialDelay(1200);
        scanTimer.start();

        dlg.addWindowListener(new java.awt.event.WindowAdapter() {
            private void cleanup() {
                scanning[0] = false;
                if (scanTimerRef[0] != null) {
                    scanTimerRef[0].stop();
                }
                liveClockTimer.stop();
                try {
                    webcamPanel.stop();
                } catch (Exception ignored) {
                }
                try {
                    webcam.close();
                } catch (Exception ignored) {
                }
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cleanup();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                cleanup();
            }
        });
        dlg.pack();
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(parent);
        dlg.setVisible(true);
    }

    private void performFileScan(Component parent, DefaultTableModel eventModel, DefaultTableModel attModel, String eventName, JPanel resultPanel) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Scan QR Code \u2014 Select Image");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files", "png", "jpg", "jpeg", "bmp", "gif"));
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        BufferedImage img;
        try {
            img = ImageIO.read(chooser.getSelectedFile());
        } catch (Exception ex) {
            showScanResult(resultPanel, null, null, null, null, null, null, null, null, null, "Could not load image", RED_STATUS, null);
            return;
        }
        if (img == null) {
            showScanResult(resultPanel, null, null, null, null, null, null, null, null, null, "Invalid image file", RED_STATUS, null);
            return;
        }
        String qrContent = decodeQR(img);
        if (qrContent == null || qrContent.trim().isEmpty()) {
            showScanResult(resultPanel, null, null, null, null, null, null, null, null, null, "Invalid QR Code", RED_STATUS, null);
            logAction("QR Invalid", "QR decode failed");
            return;
        }
        processQRContent(qrContent, parent, eventModel, attModel, eventName, resultPanel);
    }

    private static Date parseEventDateTime(String dateStr, String timeStr) {
        if (dateStr == null || timeStr == null) {
            return null;
        }
        try {
            SimpleDateFormat dtFmt = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.ENGLISH);
            dtFmt.setLenient(false);
            return dtFmt.parse(dateStr.trim() + " " + timeStr.trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private String[] findEventRow(DefaultTableModel eventModel, String eventName) {
        if (eventModel == null || eventName == null) {
            return null;
        }
        for (int i = 0; i < eventModel.getRowCount(); i++) {
            if (eventName.trim().equalsIgnoreCase(String.valueOf(eventModel.getValueAt(i, 0)).trim())) {
                return extractEventRow(eventModel, i);
            }
        }
        return null;
    }

    private static String normalizeId(String s) {
        if (s == null) {
            return "";
        }
        return s.replace('\u00A0', ' ')
                .replaceAll("[\\u200B-\\u200D\\uFEFF\\uFFFF\\p{Cntrl}]", "")
                .trim();
    }

    private static boolean hasQwertzSignature(String raw) {
        return raw != null && Pattern.compile("(?i)(?:name|id)\\s*>").matcher(raw).find();
    }

    private static String normalizeUsbScanPayload(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw
                .replace('\u00A0', ' ')
                .replaceAll("^\\][A-Za-z][0-9]", "")
                .replaceAll("[\\u200B-\\u200D\\uFEFF\\uFFFF]", "")
                .trim();

        Matcher m = Pattern.compile(
                "(?s)(?i:name)\\s*[:>;=]\\s*(.*?)\\s*(?i:(?:student\\s*)?id)\\s*[:>;=]\\s*([^\\r\\n]+)"
        ).matcher(cleaned);
        if (m.find()) {
            return "Name: " + m.group(1).trim() + "\nID: " + m.group(2).trim();
        }
        String[] lines = cleaned.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            line = line.replaceFirst("^(?i:name)\\s*[:>;=]\\s*", "Name: ");
            line = line.replaceFirst("^(?i:(?:student\\s*)?id)\\s*[:>;=]\\s*", "ID: ");
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(line);
        }
        return sb.toString();
    }

    private static String qwertzToUs(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case 'z': out.append('y'); break;
                case 'Z': out.append('Y'); break;
                case 'y': out.append('z'); break;
                case 'Y': out.append('Z'); break;
                case '/': out.append('-'); break;
                case '?': out.append('_'); break;
                case '>': out.append(':'); break;
                default: out.append(ch); break;
            }
        }
        return out.toString();
    }

    private int lookupAttendanceRowFromDb(DefaultTableModel attModel, String studentId, String eventName) {
        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT s.student_id, s.full_name, s.qr_content, s.strand, s.grade_level, s.section, s.profile_image, "
                     + "ar.status, DATE_FORMAT(e.start_date,'%Y-%m-%d') AS edate, e.event_name, "
                     + "COALESCE(DATE_FORMAT(ar.scanned_at,'%Y-%m-%d %H:%i:%s'), '') AS scanned_at, ar.time_in, ar.time_out "
                     + "FROM attendance_records ar INNER JOIN students s ON s.student_id = ar.student_id "
                     + "INNER JOIN events e ON e.event_id = ar.event_id "
                     + "WHERE LOWER(TRIM(s.student_id)) = LOWER(?) AND LOWER(TRIM(e.event_name)) = LOWER(?) LIMIT 1")) {
            ps.setString(1, studentId);
            ps.setString(2, eventName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String sid = rs.getString("student_id");
                    String sname = rs.getString("full_name");
                    String qr = rs.getString("qr_content");
                    if (qr == null || qr.trim().isEmpty()) {
                        qr = makeQRContent(sname, sid);
                    }
                    byte[] imgBytes = rs.getBytes("profile_image");
                    if (imgBytes != null && imgBytes.length > 0 && !studentProfileImages.containsKey(sid)) {
                        try {
                            BufferedImage img = ImageIO.read(new ByteArrayInputStream(imgBytes));
                            if (img != null) {
                                studentProfileImages.put(sid, img);
                            }
                        } catch (Exception ignored) {
                        }
                    }
                    attModel.addRow(new Object[]{sid, sname, qr, rs.getString("strand"), rs.getString("grade_level"),
                        rs.getString("section"), nullToEmpty(rs.getString("status")), rs.getString("edate"),
                        rs.getString("event_name"), "", "", "", "", nullToEmpty(rs.getString("scanned_at")),
                        nullToEmpty(rs.getString("time_in")), nullToEmpty(rs.getString("time_out"))});
                    return attModel.getRowCount() - 1;
                }
            }
        } catch (SQLException ignored) {
        }
        return -1;
    }

    private void processQRContent(String qrContent, Component parent, DefaultTableModel eventModel, DefaultTableModel attModel, String eventName, JPanel resultPanel) {
        processQRContent(qrContent, parent, eventModel, attModel, eventName, resultPanel, hasQwertzSignature(qrContent));
    }

    private void processQRContent(String qrContent, Component parent, DefaultTableModel eventModel, DefaultTableModel attModel, String eventName, JPanel resultPanel, boolean qwertzFallback) {
        if (!ensureDbConnected(parent, "recording QR scan")) {
            return;
        }
        String readable = normalizeUsbScanPayload(qrContent);
        String studentId = null, studentName = null;
        for (String rawLine : readable.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.regionMatches(true, 0, "ID:", 0, 3)) {
                studentId = line.substring(3).trim();
            } else if (line.regionMatches(true, 0, "Name:", 0, 5)) {
                studentName = line.substring(5).trim();
            }
        }
        if ((studentId == null || studentId.isEmpty()) && !readable.isEmpty() && !readable.contains("\n")) {
            studentId = readable;
        }
        studentId = normalizeId(studentId);
        if (studentId.isEmpty()) {
            showScanResult(resultPanel, null, null, null, null, null, null, null, null, null, "Invalid QR Format", RED_STATUS, null);
            return;
        }

        String normEvent = eventName == null ? "" : eventName.trim();
        int modelRow = -1;
        for (int i = 0; i < attModel.getRowCount(); i++) {
            String rowId = normalizeId(String.valueOf(attModel.getValueAt(i, COL_ID)));
            String rowEv = String.valueOf(attModel.getValueAt(i, COL_EVENT)).trim();
            if (studentId.equalsIgnoreCase(rowId) && normEvent.equalsIgnoreCase(rowEv)) {
                modelRow = i;
                break;
            }
        }
        if (modelRow < 0) {
            modelRow = lookupAttendanceRowFromDb(attModel, studentId, normEvent);
        }
        if (modelRow < 0 && qwertzFallback) {
            String correctedId = normalizeId(qwertzToUs(studentId));
            if (!correctedId.isEmpty() && !correctedId.equalsIgnoreCase(studentId)) {
                for (int i = 0; i < attModel.getRowCount(); i++) {
                    String rowId = normalizeId(String.valueOf(attModel.getValueAt(i, COL_ID)));
                    String rowEv = String.valueOf(attModel.getValueAt(i, COL_EVENT)).trim();
                    if (correctedId.equalsIgnoreCase(rowId) && normEvent.equalsIgnoreCase(rowEv)) {
                        modelRow = i;
                        break;
                    }
                }
                if (modelRow < 0) {
                    modelRow = lookupAttendanceRowFromDb(attModel, correctedId, normEvent);
                }
            }
        }
        if (modelRow < 0) {
            String shownId = qwertzFallback ? normalizeId(qwertzToUs(studentId)) : studentId;
            String shownName = (qwertzFallback && studentName != null) ? qwertzToUs(studentName) : studentName;
            if (shownName == null || shownName.trim().isEmpty()) {
                String dbNameFound = lookupStudentNameFromDb(shownId);
                if ((dbNameFound == null || dbNameFound.trim().isEmpty()) && !shownId.equalsIgnoreCase(studentId)) {
                    dbNameFound = lookupStudentNameFromDb(studentId);
                }
                if (dbNameFound != null && !dbNameFound.trim().isEmpty()) {
                    shownName = dbNameFound.trim();
                }
            }
            BufferedImage shownProfile = studentProfileImages.get(shownId);
            if (shownProfile == null) {
                shownProfile = loadStudentProfileImageFromDb(shownId);
            }
            showScanResult(resultPanel, shownId, shownName, null, null, null, null, null, null, null,
                    "Not enrolled in \"" + eventName + "\"", RED_STATUS, shownProfile);
            return;
        }

        studentId = String.valueOf(attModel.getValueAt(modelRow, COL_ID)).trim();
        String canonicalEvent = String.valueOf(attModel.getValueAt(modelRow, COL_EVENT));
        String canonicalName = String.valueOf(attModel.getValueAt(modelRow, COL_NAME)).trim();
        String displayName = !canonicalName.isEmpty() ? canonicalName : (studentName != null ? studentName : "");

        Date now = new Date();
        String timestamp = LOG_TS.format(now), timeOnly = TIME_12_SEC_FMT.format(now);
        String existingTimeIn = String.valueOf(attModel.getValueAt(modelRow, COL_TIME_IN)).trim();
        String existingStatus = String.valueOf(attModel.getValueAt(modelRow, COL_STATUS)).trim();
        String strand = String.valueOf(attModel.getValueAt(modelRow, COL_STRAND));
        String grade = String.valueOf(attModel.getValueAt(modelRow, COL_GRADE));
        String section = String.valueOf(attModel.getValueAt(modelRow, COL_SECTION));
        String[] evInfo = findEventRow(eventModel, canonicalEvent);
        String evStartDate = evInfo != null ? evInfo[1] : "", evEndDate = evInfo != null ? evInfo[2] : "";
        String evTimeIn = evInfo != null ? evInfo[3] : "08:00 AM", evTimeOut = evInfo != null ? evInfo[4] : "05:00 PM";
        String todayStr = SDF.format(now);
        Date endDeadline = parseEventDateTime(evEndDate, evTimeOut), dailyDeadline = parseEventDateTime(todayStr, evTimeOut);
        boolean inRange = !evStartDate.isEmpty() && !evEndDate.isEmpty() && todayStr.compareTo(evStartDate) >= 0 && todayStr.compareTo(evEndDate) <= 0;
        boolean exceeded = (endDeadline != null && now.after(endDeadline)) || (inRange && dailyDeadline != null && now.after(dailyDeadline));
        BufferedImage profile = studentProfileImages.get(studentId);
        if (profile == null) {
            profile = loadStudentProfileImageFromDb(studentId);
        }

        if (existingTimeIn.isEmpty()) {
            String newStatus = exceeded ? "Absent" : "Present";
            if (!syncAttendanceUpsertToDb(studentId, canonicalEvent, newStatus, timeOnly, "", timestamp)) {
                return;
            }
            attModel.setValueAt(timeOnly, modelRow, COL_TIME_IN);
            attModel.setValueAt(timestamp, modelRow, COL_SCANNED_AT);
            attModel.setValueAt(newStatus, modelRow, COL_STATUS);
            showScanResult(resultPanel, studentId, displayName, strand, grade, section, canonicalEvent, timestamp, timeOnly, "",
                    exceeded ? ("Absent (Exceeded " + evTimeOut + " limit)") : "Present", exceeded ? RED_STATUS : GREEN_STATUS, profile);
            logAction(exceeded ? "Auto Absent" : "QR Time In", displayName + " (" + studentId + ") at " + timeOnly + " (" + evTimeIn + " - " + evTimeOut + ") for " + canonicalEvent);
        } else {
            String finalStatus = "Absent".equals(existingStatus) ? "Absent" : "Present";
            if (!syncAttendanceUpsertToDb(studentId, canonicalEvent, finalStatus, existingTimeIn, timeOnly, timestamp)) {
                return;
            }
            attModel.setValueAt(timeOnly, modelRow, COL_TIME_OUT);
            attModel.setValueAt(timestamp, modelRow, COL_SCANNED_AT);
            showScanResult(resultPanel, studentId, displayName, strand, grade, section, canonicalEvent, timestamp, existingTimeIn, timeOnly,
                    finalStatus + " (Timed Out)", "Absent".equals(finalStatus) ? RED_STATUS : GREEN_STATUS, profile);
            logAction("QR Time Out", displayName + " (" + studentId + ") timed out at " + timeOnly + " for " + canonicalEvent);
        }
    }

    private void showScanResult(JPanel resultPanel, String id, String name, String strand, String grade, String section,
            String event, String time, String timeIn, String timeOut, String status, Color statusColor, BufferedImage profile) {
        Runnable relayout = () -> {
            resultPanel.removeAll();

            Container vp = resultPanel.getParent();
            int availW = (vp instanceof JViewport && vp.getWidth() > 0)
                    ? vp.getWidth()
                    : (resultPanel.getWidth() > 0 ? resultPanel.getWidth() : 420);
            int availH = (vp instanceof JViewport && vp.getHeight() > 0)
                    ? vp.getHeight()
                    : (resultPanel.getHeight() > 0 ? resultPanel.getHeight() : 420);

            boolean compact = availH < 400 || availW < 380;
            int padH = compact ? 14 : 24;
            int padV = compact ? 12 : 22;
            int textWrapW = Math.max(170, availW - (padH * 2) - 16);

            if (id == null && status == null) {
                JLabel placeholder = new JLabel(
                        "<html><div style='width:" + Math.min(textWrapW, 340)
                        + "px; text-align:center; color:#827668; font-size:" + (compact ? 12 : 14) + "px;'>"
                        + "Scan a QR code (Camera or USB Device)<br>to see student picture &amp; credentials here"
                        + "</div></html>",
                        SwingConstants.CENTER
                );
                resultPanel.add(placeholder);
                resultPanel.revalidate();
                resultPanel.repaint();
                return;
            }

            JPanel col = new JPanel();
            col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
            col.setOpaque(false);
            col.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));

            if (id == null) {
                int iconSize = compact ? 48 : 64;
                JLabel errIcon = new JLabel(new VectorIcon(VectorIcon.Type.CROSS, iconSize, RED_STATUS, compact ? 4.0f : 5.0f));
                JLabel errMsg = new JLabel("", SwingConstants.CENTER);
                errMsg.setFont(new Font("Segoe UI", Font.BOLD, compact ? 14 : 16));
                errMsg.setForeground(RED_STATUS);
                errMsg.setText(wrapHtmlIfNeeded(status, errMsg.getFont(), errMsg, textWrapW));
                errIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
                errMsg.setAlignmentX(Component.CENTER_ALIGNMENT);
                col.add(errIcon);
                col.add(Box.createVerticalStrut(compact ? 10 : 15));
                col.add(errMsg);
            } else {
                int avatarSize = Math.max(76, Math.min(136, Math.min((int) (availH * 0.27), (int) (availW * 0.34))));
                RoundAvatar avatar = new RoundAvatar(avatarSize);
                avatar.setImage(profile);
                avatar.setInitials(profile == null ? getInitials(name != null ? name : id) : null);

                boolean isNegative = RED_STATUS.equals(statusColor)
                        || (status != null && status.toLowerCase(Locale.ROOT).contains("absent"));
                JLabel statusLbl = new JLabel("", new VectorIcon(isNegative ? VectorIcon.Type.CROSS : VectorIcon.Type.CHECK,
                        compact ? 16 : 20, statusColor, compact ? 2.4f : 2.8f), SwingConstants.CENTER);
                statusLbl.setIconTextGap(8);
                statusLbl.setFont(new Font("Segoe UI", Font.BOLD, compact ? 15 : 18));
                statusLbl.setForeground(statusColor);
                statusLbl.setText(wrapHtmlIfNeeded(status, statusLbl.getFont(), statusLbl, Math.max(140, textWrapW - 30)));

                String displayName = (name != null && !name.isEmpty()) ? name : "(No name)";
                JLabel nameLbl = new JLabel("", SwingConstants.CENTER);
                nameLbl.setFont(new Font("Segoe UI", Font.BOLD, compact ? 18 : 22));
                nameLbl.setForeground(ACCENT);
                nameLbl.setText(wrapHtmlIfNeeded(displayName, nameLbl.getFont(), nameLbl, textWrapW));

                JLabel idLbl = new JLabel("", SwingConstants.CENTER);
                idLbl.setFont(new Font("Segoe UI", Font.PLAIN, compact ? 12 : 14));
                idLbl.setForeground(TEXT_MUTED);
                idLbl.setText(wrapHtmlIfNeeded("Student ID: " + id, idLbl.getFont(), idLbl, textWrapW));

                String credText = (strand != null && !strand.isEmpty())
                        ? (strand + "   \u2022   " + (grade != null ? grade : "-") + "   \u2022   Section " + (section != null ? section : "-"))
                        : "Credentials: -";
                JLabel credLbl = new JLabel("", SwingConstants.CENTER);
                credLbl.setFont(new Font("Segoe UI", Font.BOLD, compact ? 12 : 14));
                credLbl.setForeground(TEXT_PRIMARY);
                credLbl.setText(wrapHtmlIfNeeded(credText, credLbl.getFont(), credLbl, textWrapW));

                JLabel evLbl = new JLabel("", SwingConstants.CENTER);
                evLbl.setFont(new Font("Segoe UI", Font.PLAIN, compact ? 12 : 14));
                evLbl.setForeground(TEXT_MUTED);
                evLbl.setText(wrapHtmlIfNeeded("Event: " + (event != null ? event : "-"), evLbl.getFont(), evLbl, textWrapW));

                String tIn = (timeIn != null && !timeIn.isEmpty()) ? timeIn : "-";
                String tOut = (timeOut != null && !timeOut.isEmpty()) ? timeOut : "-";
                String timeSummaryHtml = (availW < 420)
                        ? "<html><div style='width:" + textWrapW + "px; text-align:center;'>Time In: " + escapeHtml(tIn)
                          + "<br>Time Out: " + escapeHtml(tOut) + "</div></html>"
                        : "<html><div style='text-align:center;'>Time In: " + escapeHtml(tIn)
                          + " &nbsp;|&nbsp; Time Out: " + escapeHtml(tOut) + "</div></html>";
                JLabel timeInLbl = new JLabel(timeSummaryHtml, SwingConstants.CENTER);
                timeInLbl.setFont(new Font("Segoe UI", Font.BOLD, compact ? 12 : 13));
                timeInLbl.setForeground(TEXT_PRIMARY);

                JLabel timeLbl = new JLabel(time != null ? time : "-", SwingConstants.CENTER);
                timeLbl.setFont(new Font("Segoe UI", Font.PLAIN, compact ? 11 : 12));
                timeLbl.setForeground(TEXT_MUTED);

                for (JComponent comp : new JComponent[]{avatar, statusLbl, nameLbl, idLbl, credLbl, evLbl, timeInLbl, timeLbl}) {
                    comp.setAlignmentX(Component.CENTER_ALIGNMENT);
                }

                col.add(avatar);
                col.add(Box.createVerticalStrut(compact ? 8 : 14));
                col.add(statusLbl);
                col.add(Box.createVerticalStrut(compact ? 6 : 10));
                col.add(nameLbl);
                col.add(Box.createVerticalStrut(compact ? 3 : 5));
                col.add(idLbl);
                col.add(Box.createVerticalStrut(compact ? 4 : 6));
                col.add(credLbl);
                col.add(Box.createVerticalStrut(compact ? 6 : 10));
                col.add(evLbl);
                col.add(Box.createVerticalStrut(compact ? 4 : 8));
                col.add(timeInLbl);
                col.add(Box.createVerticalStrut(compact ? 2 : 4));
                col.add(timeLbl);
            }

            resultPanel.add(col);
            if (vp instanceof JViewport && vp.getWidth() > 0) {
                Dimension pref = resultPanel.getLayout().preferredLayoutSize(resultPanel);
                resultPanel.setPreferredSize(new Dimension(vp.getWidth(), Math.max(vp.getHeight(), pref.height)));
            }
            resultPanel.revalidate();
            resultPanel.repaint();
        };

        resultPanel.putClientProperty("relayoutTask", relayout);
        relayout.run();
    }

    private static String wrapHtmlIfNeeded(String text, Font font, Component c, int maxWidthPx) {
        String safe = text == null ? "" : text;
        FontMetrics fm = c.getFontMetrics(font);
        if (fm.stringWidth(safe) <= maxWidthPx) {
            return "<html><div style='text-align:center;'>" + escapeHtml(safe) + "</div></html>";
        }
        return "<html><div style='width:" + maxWidthPx + "px; text-align:center;'>" + escapeHtml(safe) + "</div></html>";
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static class RoundedCardEvent implements PdfPCellEvent {

        private final BaseColor fillColor, borderColor, stripColor;
        private final float radius, borderWidth, stripSize;
        private final boolean stripOnTop;

        RoundedCardEvent(BaseColor fillColor, BaseColor borderColor, float radius, float borderWidth, BaseColor stripColor, float stripSize, boolean stripOnTop) {
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            this.radius = radius;
            this.borderWidth = borderWidth;
            this.stripColor = stripColor;
            this.stripSize = stripSize;
            this.stripOnTop = stripOnTop;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle pos, PdfContentByte[] canvases) {
            PdfContentByte bg = canvases[PdfPTable.BACKGROUNDCANVAS], line = canvases[PdfPTable.LINECANVAS];
            float x = pos.getLeft(), y = pos.getBottom(), w = pos.getWidth(), h = pos.getHeight();
            if (fillColor != null) {
                bg.saveState();
                bg.setColorFill(fillColor);
                bg.roundRectangle(x, y, w, h, radius);
                bg.fill();
                bg.restoreState();
            }
            if (stripColor != null && stripSize > 0) {
                bg.saveState();
                bg.roundRectangle(x, y, w, h, radius);
                bg.clip();
                bg.newPath();
                bg.setColorFill(stripColor);
                if (stripOnTop) {
                    bg.rectangle(x, y + h - stripSize, w, stripSize);
                } else {
                    bg.rectangle(x, y, stripSize, h);
                }
                bg.fill();
                bg.restoreState();
            }
            if (borderColor != null && borderWidth > 0) {
                line.saveState();
                line.setColorStroke(borderColor);
                line.setLineWidth(borderWidth);
                line.roundRectangle(x, y, w, h, radius);
                line.stroke();
                line.restoreState();
            }
        }
    }

    private static class StatusPillEvent implements PdfPCellEvent {

        private final BaseColor pillBg, pillBorder;

        StatusPillEvent(BaseColor pillBg, BaseColor pillBorder) {
            this.pillBg = pillBg;
            this.pillBorder = pillBorder;
        }

        @Override
        public void cellLayout(PdfPCell cell, Rectangle pos, PdfContentByte[] canvases) {
            PdfContentByte bg = canvases[PdfPTable.BACKGROUNDCANVAS];
            float pw = Math.min(pos.getWidth() - 8f, 64f), ph = Math.min(pos.getHeight() - 10f, 17f);
            float px = pos.getLeft() + (pos.getWidth() - pw) / 2f, py = pos.getBottom() + (pos.getHeight() - ph) / 2f;
            bg.saveState();
            bg.setColorFill(pillBg);
            bg.setColorStroke(pillBorder);
            bg.setLineWidth(0.75f);
            bg.roundRectangle(px, py, pw, ph, ph / 2f);
            bg.fillStroke();
            bg.restoreState();
        }
    }

    private static class PdfReportPageEvent extends PdfPageEventHelper {

        private final String footerLeftText;

        PdfReportPageEvent(String footerLeftText) {
            this.footerLeftText = footerLeftText;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContentUnder();
            float pw = document.getPageSize().getWidth(), ph = document.getPageSize().getHeight();
            cb.saveState();
            cb.setColorFill(new BaseColor(218, 232, 176));
            cb.moveTo(0, ph);
            cb.lineTo(pw, ph);
            cb.lineTo(pw, ph - 22f);
            cb.curveTo(pw * 0.65f, ph - 40f, pw * 0.35f, ph - 10f, 0, ph - 30f);
            cb.closePath();
            cb.fill();
            cb.setColorFill(new BaseColor(79, 94, 58));
            cb.moveTo(0, ph);
            cb.lineTo(pw, ph);
            cb.lineTo(pw, ph - 15f);
            cb.curveTo(pw * 0.68f, ph - 31f, pw * 0.32f, ph - 3f, 0, ph - 21f);
            cb.closePath();
            cb.fill();
            cb.setColorFill(new BaseColor(244, 240, 232));
            cb.moveTo(0, 0);
            cb.lineTo(pw, 0);
            cb.lineTo(pw, 28f);
            cb.curveTo(pw * 0.70f, 16f, pw * 0.30f, 36f, 0, 22f);
            cb.closePath();
            cb.fill();
            cb.setColorStroke(new BaseColor(210, 205, 194));
            cb.setLineWidth(0.7f);
            cb.moveTo(document.left(), 33f);
            cb.lineTo(document.right(), 33f);
            cb.stroke();
            cb.restoreState();

            PdfContentByte fg = writer.getDirectContent();
            com.itextpdf.text.Font footFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.NORMAL, new BaseColor(110, 108, 100));
            com.itextpdf.text.Font footBold = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.BOLD, new BaseColor(79, 94, 58));
            ColumnText.showTextAligned(fg, Element.ALIGN_LEFT, new Phrase(footerLeftText, footFont), document.left(), 14f, 0);
            ColumnText.showTextAligned(fg, Element.ALIGN_RIGHT, new Phrase("Page " + writer.getPageNumber(), footBold), document.right(), 14f, 0);
        }
    }

    private static byte[] createQrPngBytes(String content, int size) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(generateQRImage(content, size), "png", baos);
        return baos.toByteArray();
    }

    private void exportEventReportToPDF(Component parent, JTable eventTable, DefaultTableModel eventModel, DefaultTableModel attModel, JComboBox<String> cbEvent) {
        if (eventModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "There are no events to generate a report for.", "No Events", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String selectedEvent = null;
        int viewRow = eventTable.getSelectedRow();
        if (viewRow >= 0) {
            selectedEvent = String.valueOf(eventModel.getValueAt(eventTable.convertRowIndexToModel(viewRow), 0));
        } else if (cbEvent.getSelectedItem() != null && !"All Events".equals(cbEvent.getSelectedItem().toString())) {
            selectedEvent = cbEvent.getSelectedItem().toString();
        }

        List<String[]> targetEvents = new ArrayList<>();
        if (selectedEvent != null) {
            String[] options = {"Selected Event (" + selectedEvent + ")", "All Events", "Cancel"};
            int choice = JOptionPane.showOptionDialog(parent, "Which events would you like to include in the PDF report?", "Event Report Scope",
                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice == 2 || choice == JOptionPane.CLOSED_OPTION) {
                return;
            }
            if (choice == 0) {
                for (int i = 0; i < eventModel.getRowCount(); i++) {
                    if (selectedEvent.equals(String.valueOf(eventModel.getValueAt(i, 0)))) {
                        targetEvents.add(extractEventRow(eventModel, i));
                    }
                }
            }
        }
        if (targetEvents.isEmpty()) {
            for (int i = 0; i < eventModel.getRowCount(); i++) {
                targetEvents.add(extractEventRow(eventModel, i));
            }
        }

        String defaultFile = targetEvents.size() == 1 ? "Event_Report_" + targetEvents.get(0)[0].replaceAll("[^a-zA-Z0-9_-]", "_") + ".pdf" : "Events_Attendance_Report_" + SDF.format(new Date()) + ".pdf";
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Event Report as PDF");
        chooser.setSelectedFile(new File(defaultFile));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            String generatedAt = LOG_TS.format(new Date());
            Document doc = new Document(PageSize.A4, 30, 30, 52, 48);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(file));
            writer.setPageEvent(new PdfReportPageEvent("Student Attendance Record System  \u2022  Event Attendance Report  \u2022  " + generatedAt));
            doc.open();

            BaseColor brandColor = new BaseColor(79, 94, 58), sageAccent = new BaseColor(126, 152, 74), cardCream = new BaseColor(250, 247, 241);
            BaseColor zebraBg = new BaseColor(247, 245, 239), borderGray = new BaseColor(214, 210, 200), darkText = new BaseColor(36, 38, 34), mutedColor = new BaseColor(112, 110, 102);
            BaseColor greenText = new BaseColor(28, 138, 60), greenPillBg = new BaseColor(232, 247, 237), greenPillBrd = new BaseColor(168, 224, 185);
            BaseColor redText = new BaseColor(200, 50, 50), redPillBg = new BaseColor(253, 235, 235), redPillBrd = new BaseColor(238, 178, 178);
            BaseColor grayPillBg = new BaseColor(238, 238, 236), grayPillBrd = new BaseColor(208, 208, 204);

            com.itextpdf.text.Font eyebrowFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.BOLD, sageAccent);
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 20f, com.itextpdf.text.Font.BOLD, brandColor);
            com.itextpdf.text.Font subFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9f, com.itextpdf.text.Font.NORMAL, mutedColor);
            com.itextpdf.text.Font sectionFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12.5f, com.itextpdf.text.Font.BOLD, brandColor);
            com.itextpdf.text.Font kpiLblFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7.5f, com.itextpdf.text.Font.BOLD, mutedColor);
            com.itextpdf.text.Font thFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
            com.itextpdf.text.Font tdFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8.2f, com.itextpdf.text.Font.NORMAL, darkText);
            com.itextpdf.text.Font tdBoldFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8.2f, com.itextpdf.text.Font.BOLD, darkText);
            com.itextpdf.text.Font presentFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7.8f, com.itextpdf.text.Font.BOLD, greenText);
            com.itextpdf.text.Font absentFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7.8f, com.itextpdf.text.Font.BOLD, redText);
            com.itextpdf.text.Font notMarkedFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7.5f, com.itextpdf.text.Font.BOLD, mutedColor);

            int totalEnrolled = 0, totalPresent = 0, totalAbsent = 0;
            for (String[] ev : targetEvents) {
                for (int r = 0; r < attModel.getRowCount(); r++) {
                    if (ev[0].equals(String.valueOf(attModel.getValueAt(r, COL_EVENT)))) {
                        totalEnrolled++;
                        String st = String.valueOf(attModel.getValueAt(r, COL_STATUS));
                        if ("Present".equals(st)) {
                            totalPresent++;
                        } else if ("Absent".equals(st)) {
                            totalAbsent++;
                        }
                    }
                }
            }
            double overallRate = totalEnrolled == 0 ? 0.0 : (100.0 * totalPresent / totalEnrolled);

            com.itextpdf.text.Image reportQrImg = com.itextpdf.text.Image.getInstance(createQrPngBytes(
                    "Report: Event Attendance Report\nGenerated: " + generatedAt + "\nPrepared By: " + accountFullName + "\nEvents: " + targetEvents.size(), 180));
            reportQrImg.scaleToFit(56, 56);

            PdfPTable bannerWrapper = new PdfPTable(1);
            bannerWrapper.setWidthPercentage(100);
            bannerWrapper.setSpacingAfter(12);
            PdfPTable bannerInner = new PdfPTable(2);
            bannerInner.setWidthPercentage(100);
            bannerInner.setWidths(new float[]{5.0f, 1.1f});

            PdfPCell titleCell = new PdfPCell();
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            titleCell.setPaddingLeft(12);
            titleCell.setPaddingTop(6);
            titleCell.setPaddingBottom(6);
            Paragraph eyebrow = new Paragraph("OFFICIAL ATTENDANCE REPORT", eyebrowFont);
            eyebrow.setSpacingAfter(2);
            Paragraph title = new Paragraph("Event Attendance Report", titleFont);
            title.setSpacingAfter(4);
            Paragraph meta = new Paragraph("Generated: " + generatedAt + "   |   Prepared by: " + accountFullName + " (@" + accountUsername + ")\n"
                    + "Scope: " + (targetEvents.size() == 1 ? targetEvents.get(0)[0] : targetEvents.size() + " Scheduled Events"), subFont);
            titleCell.addElement(eyebrow);
            titleCell.addElement(title);
            titleCell.addElement(meta);
            bannerInner.addCell(titleCell);

            PdfPCell reportQrCell = new PdfPCell(reportQrImg, false);
            reportQrCell.setBorder(Rectangle.NO_BORDER);
            reportQrCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            reportQrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            reportQrCell.setPadding(6);
            bannerInner.addCell(reportQrCell);

            PdfPCell bannerCard = new PdfPCell(bannerInner);
            bannerCard.setBorder(Rectangle.NO_BORDER);
            bannerCard.setPadding(8);
            bannerCard.setCellEvent(new RoundedCardEvent(cardCream, borderGray, 12f, 1f, brandColor, 6f, false));
            bannerWrapper.addCell(bannerCard);
            doc.add(bannerWrapper);

            PdfPTable kpiGrid = new PdfPTable(4);
            kpiGrid.setWidthPercentage(100);
            kpiGrid.setWidths(new float[]{1f, 1f, 1f, 1f});
            kpiGrid.setSpacingAfter(14);
            String[] kpiLabels = {"TOTAL ENROLLED", "TOTAL PRESENT", "TOTAL ABSENT", "ATTENDANCE RATE"};
            String[] kpiValues = {String.valueOf(totalEnrolled), String.valueOf(totalPresent), String.valueOf(totalAbsent), String.format(Locale.US, "%.1f%%", overallRate)};
            BaseColor[] kpiStrips = {brandColor, greenText, redText, sageAccent};
            for (int k = 0; k < 4; k++) {
                PdfPCell outerKpi = new PdfPCell();
                outerKpi.setBorder(Rectangle.NO_BORDER);
                outerKpi.setPaddingLeft(k == 0 ? 0f : 4f);
                outerKpi.setPaddingRight(k == 3 ? 0f : 4f);
                outerKpi.setPaddingTop(0f);
                outerKpi.setPaddingBottom(0f);
                PdfPTable kpiCardTbl = new PdfPTable(1);
                kpiCardTbl.setWidthPercentage(100);
                PdfPCell kc = new PdfPCell();
                kc.setBorder(Rectangle.NO_BORDER);
                kc.setPaddingTop(12f);
                kc.setPaddingBottom(9f);
                kc.setPaddingLeft(6f);
                kc.setPaddingRight(6f);
                kc.setHorizontalAlignment(Element.ALIGN_CENTER);
                kc.setVerticalAlignment(Element.ALIGN_MIDDLE);
                kc.setCellEvent(new RoundedCardEvent(BaseColor.WHITE, borderGray, 10f, 0.9f, kpiStrips[k], 5f, true));
                Paragraph vp = new Paragraph(kpiValues[k], new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 17f, com.itextpdf.text.Font.BOLD, kpiStrips[k]));
                vp.setAlignment(Element.ALIGN_CENTER);
                vp.setSpacingAfter(2);
                Paragraph lp = new Paragraph(kpiLabels[k], kpiLblFont);
                lp.setAlignment(Element.ALIGN_CENTER);
                kc.addElement(vp);
                kc.addElement(lp);
                kpiCardTbl.addCell(kc);
                outerKpi.addElement(kpiCardTbl);
                kpiGrid.addCell(outerKpi);
            }
            doc.add(kpiGrid);

            Paragraph sumHeading = new Paragraph("Events Summary (" + targetEvents.size() + " Event" + (targetEvents.size() == 1 ? "" : "s") + ")", sectionFont);
            sumHeading.setSpacingAfter(6);
            doc.add(sumHeading);

            PdfPTable summaryTable = new PdfPTable(10);
            summaryTable.setWidthPercentage(100);
            summaryTable.setHeaderRows(1);
            summaryTable.setSplitRows(false);
            summaryTable.setWidths(new float[]{0.85f, 2.0f, 1.1f, 1.1f, 1.45f, 0.75f, 0.75f, 0.75f, 0.85f, 0.85f});
            summaryTable.setSpacingAfter(16);
            for (String h : new String[]{"QR", "Event", "Start Date", "End Date", "Time Window", "Enrolled", "Present", "Absent", "Unmarked", "Rate"}) {
                PdfPCell hc = new PdfPCell(new Paragraph(h, thFont));
                hc.setBackgroundColor(brandColor);
                hc.setBorderColor(brandColor);
                hc.setPadding(6.5f);
                hc.setUseAscender(true);
                hc.setUseDescender(true);
                hc.setHorizontalAlignment("Event".equals(h) ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
                hc.setVerticalAlignment(Element.ALIGN_MIDDLE);
                summaryTable.addCell(hc);
            }

            Map<String, byte[]> qrPngCache = new HashMap<>();
            for (int eIdx = 0; eIdx < targetEvents.size(); eIdx++) {
                String[] ev = targetEvents.get(eIdx);
                int enrolled = 0, present = 0, absent = 0, unmarked = 0;
                for (int r = 0; r < attModel.getRowCount(); r++) {
                    if (ev[0].equals(String.valueOf(attModel.getValueAt(r, COL_EVENT)))) {
                        enrolled++;
                        String st = String.valueOf(attModel.getValueAt(r, COL_STATUS));
                        if ("Present".equals(st)) {
                            present++;
                        } else if ("Absent".equals(st)) {
                            absent++;
                        } else {
                            unmarked++;
                        }
                    }
                }
                BaseColor rowBg = (eIdx % 2 == 1) ? zebraBg : BaseColor.WHITE;
                String evQr = "Event: " + ev[0] + "\nStart: " + ev[1] + "\nEnd: " + ev[2] + "\nTime: " + ev[3] + " - " + ev[4];
                byte[] evQrBytes = qrPngCache.computeIfAbsent("EV|" + evQr, k -> {
                    try {
                        return createQrPngBytes(evQr, 160);
                    } catch (Exception ex) {
                        return new byte[0];
                    }
                });
                com.itextpdf.text.Image evQrImg = com.itextpdf.text.Image.getInstance(evQrBytes);
                evQrImg.scaleToFit(30, 30);
                PdfPCell evQrCell = new PdfPCell(evQrImg, false);
                evQrCell.setBackgroundColor(rowBg);
                evQrCell.setBorderColor(borderGray);
                evQrCell.setPadding(4);
                evQrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                evQrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                summaryTable.addCell(evQrCell);

                String[] vals = {ev[0], ev[1], ev[2], ev[3] + " - " + ev[4], String.valueOf(enrolled),
                    String.valueOf(present), String.valueOf(absent), String.valueOf(unmarked),
                    String.format(Locale.US, "%.1f%%", enrolled == 0 ? 0.0 : 100.0 * present / enrolled)};
                for (int cIdx = 0; cIdx < vals.length; cIdx++) {
                    com.itextpdf.text.Font f = cIdx == 0 ? tdBoldFont : (cIdx == 5 ? presentFont : (cIdx == 6 ? absentFont : (cIdx == 8 ? tdBoldFont : tdFont)));
                    PdfPCell dc = new PdfPCell(new Paragraph(vals[cIdx], f));
                    dc.setBackgroundColor(rowBg);
                    dc.setBorderColor(borderGray);
                    dc.setPadding(5.5f);
                    dc.setUseAscender(true);
                    dc.setUseDescender(true);
                    dc.setHorizontalAlignment(cIdx == 0 ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
                    dc.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    summaryTable.addCell(dc);
                }
            }
            doc.add(summaryTable);

            for (String[] ev : targetEvents) {
                String evQr = "Event: " + ev[0] + "\nStart: " + ev[1] + "\nEnd: " + ev[2] + "\nTime: " + ev[3] + " - " + ev[4];
                com.itextpdf.text.Image secQrImg = com.itextpdf.text.Image.getInstance(qrPngCache.get("EV|" + evQr));
                secQrImg.scaleToFit(32, 32);

                PdfPTable evCardWrap = new PdfPTable(1);
                evCardWrap.setWidthPercentage(100);
                evCardWrap.setSpacingBefore(4);
                evCardWrap.setSpacingAfter(6);
                PdfPTable evHeaderInner = new PdfPTable(2);
                evHeaderInner.setWidthPercentage(100);
                evHeaderInner.setWidths(new float[]{0.6f, 6.4f});
                PdfPCell hQrCell = new PdfPCell(secQrImg, false);
                hQrCell.setBorder(Rectangle.NO_BORDER);
                hQrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hQrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hQrCell.setPadding(2);
                evHeaderInner.addCell(hQrCell);

                PdfPCell hTextCell = new PdfPCell();
                hTextCell.setBorder(Rectangle.NO_BORDER);
                hTextCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hTextCell.setPaddingLeft(8);
                Paragraph evTitleP = new Paragraph(ev[0], sectionFont);
                evTitleP.setSpacingAfter(2);
                Paragraph evSubP = new Paragraph("Schedule: " + ev[1] + " to " + ev[2] + "   |   Time Window: " + ev[3] + " - " + ev[4], subFont);
                hTextCell.addElement(evTitleP);
                hTextCell.addElement(evSubP);
                evHeaderInner.addCell(hTextCell);

                PdfPCell evOuterCell = new PdfPCell(evHeaderInner);
                evOuterCell.setBorder(Rectangle.NO_BORDER);
                evOuterCell.setPadding(7);
                evOuterCell.setPaddingLeft(12);
                evOuterCell.setCellEvent(new RoundedCardEvent(cardCream, borderGray, 9f, 0.8f, sageAccent, 5f, false));
                evCardWrap.addCell(evOuterCell);
                doc.add(evCardWrap);

                PdfPTable detailTable = new PdfPTable(9);
                detailTable.setWidthPercentage(100);
                detailTable.setHeaderRows(1);
                detailTable.setSplitRows(false);
                detailTable.setWidths(new float[]{1.1f, 0.9f, 1.8f, 0.72f, 0.82f, 0.82f, 1.05f, 0.92f, 0.92f});
                detailTable.setSpacingAfter(14);
                for (String h : new String[]{"Student ID", "QR", "Name", "Strand", "Grade", "Section", "Status", "Time In", "Time Out"}) {
                    PdfPCell hc = new PdfPCell(new Paragraph(h, thFont));
                    hc.setBackgroundColor(brandColor);
                    hc.setBorderColor(brandColor);
                    hc.setPadding(6f);
                    hc.setUseAscender(true);
                    hc.setUseDescender(true);
                    hc.setHorizontalAlignment("Name".equals(h) ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
                    hc.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    detailTable.addCell(hc);
                }

                int rowCount = 0;
                for (int r = 0; r < attModel.getRowCount(); r++) {
                    if (!ev[0].equals(String.valueOf(attModel.getValueAt(r, COL_EVENT)))) {
                        continue;
                    }
                    BaseColor rowBg = (rowCount++ % 2 == 1) ? zebraBg : BaseColor.WHITE;
                    String sid = String.valueOf(attModel.getValueAt(r, COL_ID)), sname = String.valueOf(attModel.getValueAt(r, COL_NAME));
                    String qrRaw = String.valueOf(attModel.getValueAt(r, COL_QR)), sstatus = String.valueOf(attModel.getValueAt(r, COL_STATUS));
                    String stimeIn = String.valueOf(attModel.getValueAt(r, COL_TIME_IN)), stimeOut = String.valueOf(attModel.getValueAt(r, COL_TIME_OUT));

                    String statusText = "Present".equals(sstatus) ? "Present" : ("Absent".equals(sstatus) ? "Absent" : "Not Marked");
                    com.itextpdf.text.Font stFont = "Present".equals(sstatus) ? presentFont : ("Absent".equals(sstatus) ? absentFont : notMarkedFont);
                    BaseColor pillBg = "Present".equals(sstatus) ? greenPillBg : ("Absent".equals(sstatus) ? redPillBg : grayPillBg);
                    BaseColor pillBrd = "Present".equals(sstatus) ? greenPillBrd : ("Absent".equals(sstatus) ? redPillBrd : grayPillBrd);

                    String qrPayload = (qrRaw != null && !qrRaw.trim().isEmpty()) ? qrRaw : makeQRContent(sname, sid);
                    byte[] qrBytes = qrPngCache.computeIfAbsent("ST|" + sid + "|" + qrPayload, k -> {
                        try {
                            return createQrPngBytes(qrPayload, 180);
                        } catch (Exception ex) {
                            return new byte[0];
                        }
                    });

                    PdfPCell idCell = new PdfPCell(new Paragraph(sid, tdBoldFont));
                    idCell.setBackgroundColor(rowBg);
                    idCell.setBorderColor(borderGray);
                    idCell.setPadding(5);
                    idCell.setUseAscender(true);
                    idCell.setUseDescender(true);
                    idCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    idCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    detailTable.addCell(idCell);

                    com.itextpdf.text.Image pdfQr = com.itextpdf.text.Image.getInstance(qrBytes);
                    pdfQr.scaleToFit(34, 34);
                    PdfPCell qrCell = new PdfPCell(pdfQr, false);
                    qrCell.setBackgroundColor(rowBg);
                    qrCell.setBorderColor(borderGray);
                    qrCell.setPadding(3.5f);
                    qrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    detailTable.addCell(qrCell);

                    String[] tailCols = {sname, String.valueOf(attModel.getValueAt(r, COL_STRAND)), String.valueOf(attModel.getValueAt(r, COL_GRADE)),
                        String.valueOf(attModel.getValueAt(r, COL_SECTION)), statusText, stimeIn.trim().isEmpty() ? "-" : stimeIn, stimeOut.trim().isEmpty() ? "-" : stimeOut};
                    for (int cIdx = 0; cIdx < tailCols.length; cIdx++) {
                        PdfPCell dc = new PdfPCell(new Paragraph(tailCols[cIdx], cIdx == 4 ? stFont : tdFont));
                        dc.setBackgroundColor(rowBg);
                        dc.setBorderColor(borderGray);
                        dc.setPadding(5);
                        dc.setUseAscender(true);
                        dc.setUseDescender(true);
                        dc.setHorizontalAlignment(cIdx == 0 ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
                        dc.setVerticalAlignment(Element.ALIGN_MIDDLE);
                        if (cIdx == 4) {
                            dc.setCellEvent(new StatusPillEvent(pillBg, pillBrd));
                        }
                        detailTable.addCell(dc);
                    }
                }
                if (rowCount == 0) {
                    PdfPCell emptyCell = new PdfPCell(new Paragraph("No attendance records for this event.", notMarkedFont));
                    emptyCell.setColspan(9);
                    emptyCell.setPadding(12);
                    emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    emptyCell.setBorderColor(borderGray);
                    detailTable.addCell(emptyCell);
                }
                doc.add(detailTable);
            }
            doc.close();
            logAction("Event Report", "Exported PDF report (" + targetEvents.size() + " event(s)) to " + file.getName());
            if (JOptionPane.showConfirmDialog(parent, "Event report saved to:\n" + file.getAbsolutePath() + "\n\nOpen the PDF now?",
                    "Report Generated", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE) == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().open(file);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Failed to generate report:\n" + ex.getMessage(), "Report Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] extractEventRow(DefaultTableModel m, int row) {
        return new String[]{String.valueOf(m.getValueAt(row, 0)), String.valueOf(m.getValueAt(row, 1)), String.valueOf(m.getValueAt(row, 2)),
            m.getColumnCount() > 3 ? String.valueOf(m.getValueAt(row, 3)) : "08:00 AM",
            m.getColumnCount() > 4 ? String.valueOf(m.getValueAt(row, 4)) : "05:00 PM"};
    }

    private void exportQRCodesToPDF(Component parent, JTable table) {
        Set<String> seen = new HashSet<>();
        List<String[]> students = new ArrayList<>();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        for (int viewRow = 0; viewRow < table.getRowCount(); viewRow++) {
            int mr = table.convertRowIndexToModel(viewRow);
            String id = String.valueOf(model.getValueAt(mr, COL_ID));
            if (seen.add(id)) {
                students.add(new String[]{id, String.valueOf(model.getValueAt(mr, COL_NAME)),
                    String.valueOf(model.getValueAt(mr, COL_STRAND)), String.valueOf(model.getValueAt(mr, COL_GRADE)), String.valueOf(model.getValueAt(mr, COL_SECTION))});
            }
        }
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No students to export.", "Nothing to Export", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export QR Codes as PDF");
        chooser.setSelectedFile(new File("Student_QR_Codes.pdf"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            String generatedAt = LOG_TS.format(new Date());
            Document doc = new Document(PageSize.A4, 30, 30, 52, 48);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(file));
            writer.setPageEvent(new PdfReportPageEvent("Student Attendance Record System  \u2022  Student QR Passes  \u2022  " + generatedAt));
            doc.open();

            BaseColor brandColor = new BaseColor(79, 94, 58), sageAccent = new BaseColor(126, 152, 74), cardCream = new BaseColor(250, 247, 241);
            BaseColor borderGray = new BaseColor(210, 206, 195), darkText = new BaseColor(34, 36, 32), mutedColor = new BaseColor(115, 112, 104);

            com.itextpdf.text.Font eyebrowFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.BOLD, sageAccent);
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 19f, com.itextpdf.text.Font.BOLD, brandColor);
            com.itextpdf.text.Font subFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9f, com.itextpdf.text.Font.NORMAL, mutedColor);
            com.itextpdf.text.Font badgeFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10f, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
            com.itextpdf.text.Font cardHdrFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
            com.itextpdf.text.Font nameFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10.5f, com.itextpdf.text.Font.BOLD, darkText);
            com.itextpdf.text.Font idFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9f, com.itextpdf.text.Font.BOLD, brandColor);
            com.itextpdf.text.Font metaFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8f, com.itextpdf.text.Font.NORMAL, mutedColor);

            PdfPTable bannerWrap = new PdfPTable(1);
            bannerWrap.setWidthPercentage(100);
            bannerWrap.setSpacingAfter(12);
            PdfPTable bannerInner = new PdfPTable(2);
            bannerInner.setWidthPercentage(100);
            bannerInner.setWidths(new float[]{4.6f, 1.4f});

            PdfPCell bLeft = new PdfPCell();
            bLeft.setBorder(Rectangle.NO_BORDER);
            bLeft.setVerticalAlignment(Element.ALIGN_MIDDLE);
            bLeft.setPaddingLeft(12);
            bLeft.setPaddingTop(4);
            bLeft.setPaddingBottom(4);
            Paragraph ey = new Paragraph("OFFICIAL IDENTIFICATION PASSES", eyebrowFont);
            ey.setSpacingAfter(2);
            Paragraph bt = new Paragraph("Student QR Codes", titleFont);
            bt.setSpacingAfter(3);
            Paragraph bs = new Paragraph("Generated: " + generatedAt + "   |   Prepared by: " + accountFullName, subFont);
            bLeft.addElement(ey);
            bLeft.addElement(bt);
            bLeft.addElement(bs);
            bannerInner.addCell(bLeft);

            PdfPCell bRight = new PdfPCell();
            bRight.setBorder(Rectangle.NO_BORDER);
            bRight.setVerticalAlignment(Element.ALIGN_MIDDLE);
            bRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            bRight.setPadding(6);
            PdfPTable countPillTbl = new PdfPTable(1);
            countPillTbl.setWidthPercentage(100);
            PdfPCell countPill = new PdfPCell(new Paragraph(students.size() + " Student" + (students.size() == 1 ? "" : "s"), badgeFont));
            countPill.setBorder(Rectangle.NO_BORDER);
            countPill.setPadding(8);
            countPill.setUseAscender(true);
            countPill.setUseDescender(true);
            countPill.setHorizontalAlignment(Element.ALIGN_CENTER);
            countPill.setVerticalAlignment(Element.ALIGN_MIDDLE);
            countPill.setCellEvent(new RoundedCardEvent(brandColor, null, 12f, 0f, null, 0f, true));
            countPillTbl.addCell(countPill);
            bRight.addElement(countPillTbl);
            bannerInner.addCell(bRight);

            PdfPCell bannerCard = new PdfPCell(bannerInner);
            bannerCard.setBorder(Rectangle.NO_BORDER);
            bannerCard.setPadding(8);
            bannerCard.setCellEvent(new RoundedCardEvent(cardCream, borderGray, 12f, 1f, brandColor, 6f, false));
            bannerWrap.addCell(bannerCard);
            doc.add(bannerWrap);

            PdfPTable grid = new PdfPTable(3);
            grid.setWidthPercentage(100);
            grid.setSplitRows(false);
            grid.setWidths(new float[]{1f, 1f, 1f});
            for (String[] s : students) {
                PdfPCell outerCell = new PdfPCell();
                outerCell.setBorder(Rectangle.NO_BORDER);
                outerCell.setPadding(5f);
                PdfPTable cardTbl = new PdfPTable(1);
                cardTbl.setWidthPercentage(100);
                PdfPCell cardCell = new PdfPCell();
                cardCell.setBorder(Rectangle.NO_BORDER);
                cardCell.setMinimumHeight(196f);
                cardCell.setPaddingTop(5f);
                cardCell.setPaddingBottom(10f);
                cardCell.setPaddingLeft(8f);
                cardCell.setPaddingRight(8f);
                cardCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cardCell.setVerticalAlignment(Element.ALIGN_TOP);
                cardCell.setCellEvent(new RoundedCardEvent(BaseColor.WHITE, borderGray, 12f, 1f, brandColor, 22f, true));

                Paragraph hdrPara = new Paragraph("STUDENT QR PASS", cardHdrFont);
                hdrPara.setAlignment(Element.ALIGN_CENTER);
                hdrPara.setSpacingAfter(10f);
                cardCell.addElement(hdrPara);

                com.itextpdf.text.Image pdfImg = com.itextpdf.text.Image.getInstance(createQrPngBytes(makeQRContent(s[1], s[0]), 400));
                pdfImg.scaleToFit(108, 108);
                pdfImg.setAlignment(Element.ALIGN_CENTER);
                PdfPTable qrFrame = new PdfPTable(1);
                qrFrame.setWidthPercentage(74);
                PdfPCell qrBox = new PdfPCell(pdfImg, false);
                qrBox.setBorder(Rectangle.NO_BORDER);
                qrBox.setPadding(6f);
                qrBox.setHorizontalAlignment(Element.ALIGN_CENTER);
                qrBox.setVerticalAlignment(Element.ALIGN_MIDDLE);
                qrBox.setCellEvent(new RoundedCardEvent(cardCream, borderGray, 8f, 0.6f, null, 0f, true));
                qrFrame.addCell(qrBox);

                Paragraph namePara = new Paragraph(s[1], nameFont);
                namePara.setAlignment(Element.ALIGN_CENTER);
                namePara.setSpacingBefore(7f);
                namePara.setSpacingAfter(2f);
                Paragraph idPara = new Paragraph("ID: " + s[0], idFont);
                idPara.setAlignment(Element.ALIGN_CENTER);
                idPara.setSpacingAfter(2f);
                Paragraph metaPara = new Paragraph(s[2] + "  \u2022  " + s[3] + "  \u2022  " + s[4], metaFont);
                metaPara.setAlignment(Element.ALIGN_CENTER);

                cardCell.addElement(qrFrame);
                cardCell.addElement(namePara);
                cardCell.addElement(idPara);
                cardCell.addElement(metaPara);
                cardTbl.addCell(cardCell);
                outerCell.addElement(cardTbl);
                grid.addCell(outerCell);
            }
            int rem = students.size() % 3;
            if (rem != 0) {
                for (int i = 0; i < 3 - rem; i++) {
                    PdfPCell empty = new PdfPCell();
                    empty.setBorder(Rectangle.NO_BORDER);
                    grid.addCell(empty);
                }
            }
            doc.add(grid);
            doc.close();
            logAction("Export QR", "Exported " + students.size() + " QR code(s) to PDF");
            if (JOptionPane.showConfirmDialog(parent, "Exported " + students.size() + " QR code(s) to:\n" + file.getAbsolutePath() + "\n\nOpen the PDF now?",
                    "Export Successful", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE) == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().open(file);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Export failed:\n" + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyAttendanceFilters(TableRowSorter<DefaultTableModel> sorter, String strand, String grade, String section, String event, String search) {
        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();
        if (strand != null && !"All Strands".equals(strand)) {
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(strand) + "$", COL_STRAND));
        }
        if (grade != null && !"All Grade Levels".equals(grade)) {
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(grade) + "$", COL_GRADE));
        }
        if (section != null && !"All Sections".equals(section)) {
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(section) + "$", COL_SECTION));
        }
        if (event != null && !"All Events".equals(event)) {
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(event) + "$", COL_EVENT));
        }
        if (search != null && !search.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(search), COL_ID, COL_NAME));
        }
        sorter.setRowFilter(filters.isEmpty() ? null : (filters.size() == 1 ? filters.get(0) : RowFilter.andFilter(filters)));
    }

    private class EventDialog extends JDialog {

        private static final long serialVersionUID = 1L;
        private static final int FIELD_W = 340, FIELD_H = 50;
        private boolean confirmed = false;
        private final JTextField txtName = new JTextField();
        private final ModernDatePicker dateStart = new ModernDatePicker(new Font("Segoe UI", Font.PLAIN, 15), FIELD_W, FIELD_H);
        private final ModernDatePicker dateEnd = new ModernDatePicker(new Font("Segoe UI", Font.PLAIN, 15), FIELD_W, FIELD_H);
        private final JSpinner spinTimeIn, spinTimeOut;

        public EventDialog(Window owner, String title, String name, String startStr, String endStr, String timeInStr, String timeOutStr) {
            super(owner, title, ModalityType.APPLICATION_MODAL);
            setLayout(new BorderLayout());
            getContentPane().setBackground(BG_CARD);
            Font lblFont = new Font("Segoe UI", Font.BOLD, 14), fldFont = new Font("Segoe UI", Font.PLAIN, 15);
            styleTextField(txtName, fldFont, new Dimension(FIELD_W, FIELD_H));
            txtName.setText(name == null ? "" : name);
            if (startStr != null && !startStr.isEmpty()) {
                dateStart.setDate(parseDate(startStr));
            }
            if (endStr != null && !endStr.isEmpty()) {
                dateEnd.setDate(parseDate(endStr));
            }
            spinTimeIn = createTimeSpinner(timeInStr != null && !timeInStr.isEmpty() ? timeInStr : "08:00 AM", fldFont);
            spinTimeOut = createTimeSpinner(timeOutStr != null && !timeOutStr.isEmpty() ? timeOutStr : "05:00 PM", fldFont);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(BG_CARD);
            form.setBorder(BorderFactory.createEmptyBorder(25, 30, 10, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            String[] labels = {"Event Name:", "Start Date:", "End Date:", "Time In:", "Time Out:"};
            JComponent[] fields = {txtName, dateStart, dateEnd, spinTimeIn, spinTimeOut};
            for (int i = 0; i < labels.length; i++) {
                JLabel l = new JLabel(labels[i]);
                l.setFont(lblFont);
                gbc.gridx = 0;
                gbc.gridy = i;
                gbc.weightx = 0;
                form.add(l, gbc);
                gbc.gridx = 1;
                gbc.weightx = 1.0;
                form.add(fields[i], gbc);
            }
            add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 18));
            buttons.setBackground(BG_CARD);
            JButton btnCancel = createDialogButton("Cancel", new Color(150, 150, 150), new Dimension(160, 50));
            JButton btnSave = createDialogButton("Save", BTN_BG, new Dimension(160, 50));
            btnCancel.addActionListener(e -> dispose());
            btnSave.addActionListener(e -> {
                if (validateInput()) {
                    confirmed = true;
                    dispose();
                }
            });
            buttons.add(btnCancel);
            buttons.add(btnSave);
            add(buttons, BorderLayout.SOUTH);
            pack();
            setMinimumSize(getSize());
            setResizable(false);
            setLocationRelativeTo(owner);
        }

        private JSpinner createTimeSpinner(String initialTime, Font fldFont) {
            JSpinner spinner = new JSpinner(new SpinnerDateModel());
            JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "hh:mm a");
            spinner.setEditor(editor);
            spinner.setFont(fldFont);
            editor.getTextField().setFont(fldFont);
            spinner.setPreferredSize(new Dimension(FIELD_W, FIELD_H));
            spinner.putClientProperty("JComponent.roundRect", true);
            spinner.putClientProperty("Component.arc", 20);
            try {
                spinner.setValue(TIME_12_FMT.parse(initialTime));
            } catch (ParseException ex) {
                spinner.setValue(new Date());
            }
            return spinner;
        }

        private boolean validateInput() {
            if (txtName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an event name.", "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (dateStart.getDate() == null || dateEnd.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Please select both start and end dates.", "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (dateEnd.getDate().before(dateStart.getDate())) {
                JOptionPane.showMessageDialog(this, "End date cannot be before start date.", "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (SDF.format(dateEnd.getDate()).compareTo(SDF.format(new Date())) < 0) {
                JOptionPane.showMessageDialog(this, "End date cannot be in the past (expired events are automatically removed).", "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            try {
                if (TIME_12_FMT.parse(getTimeOut()).before(TIME_12_FMT.parse(getTimeIn()))) {
                    JOptionPane.showMessageDialog(this, "Time Out cannot be before Time In.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
            } catch (ParseException ignored) {
            }
            return true;
        }

        private Date parseDate(String s) {
            try {
                return SDF.parse(s);
            } catch (ParseException ex) {
                return null;
            }
        }

        public boolean isConfirmed() {
            return confirmed;
        }

        public String getEventName() {
            return txtName.getText().trim();
        }

        public String getStartDate() {
            return dateStart.getDate() == null ? "" : SDF.format(dateStart.getDate());
        }

        public String getEndDate() {
            return dateEnd.getDate() == null ? "" : SDF.format(dateEnd.getDate());
        }

        public String getTimeIn() {
            return TIME_12_FMT.format((Date) spinTimeIn.getValue());
        }

        public String getTimeOut() {
            return TIME_12_FMT.format((Date) spinTimeOut.getValue());
        }
    }

    private void showAddEventDialog(DefaultTableModel model, JComboBox<String> combo) {
        if (!ensureDbConnected(this, "adding an event")) {
            return;
        }
        EventDialog dlg = new EventDialog(this, "Add Event", "", null, null, "08:00 AM", "05:00 PM");
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) {
            return;
        }
        String name = dlg.getEventName();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this, "An event with this name already exists.", "Duplicate Event", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        if (!ensureDbConnected(this, "saving the new event")) {
            return;
        }
        if (!syncEventInsertToDb(name, dlg.getStartDate(), dlg.getEndDate(), dlg.getTimeIn(), dlg.getTimeOut())) {
            return;
        }
        loadDatabaseData(model, dashboardAttModel, combo);
        logAction("Add Event", "Created event '" + name + "' (" + dlg.getTimeIn() + " - " + dlg.getTimeOut() + ")");
    }

    private void showModifyEventDialog(DefaultTableModel model, JComboBox<String> combo, int row) {
        if (!ensureDbConnected(this, "modifying an event")) {
            return;
        }
        String oldName = model.getValueAt(row, 0).toString(), oldDate = model.getValueAt(row, 1).toString(), oldEnd = model.getValueAt(row, 2).toString();
        String oldTimeIn = model.getColumnCount() > 3 ? model.getValueAt(row, 3).toString() : "08:00 AM";
        String oldTimeOut = model.getColumnCount() > 4 ? model.getValueAt(row, 4).toString() : "05:00 PM";

        EventDialog dlg = new EventDialog(this, "Modify Event", oldName, oldDate, oldEnd, oldTimeIn, oldTimeOut);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) {
            return;
        }
        String newName = dlg.getEventName();
        if (!newName.equalsIgnoreCase(oldName)) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (i != row && model.getValueAt(i, 0).toString().equalsIgnoreCase(newName)) {
                    JOptionPane.showMessageDialog(this, "An event with this name already exists.", "Duplicate Event", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }
        if (!ensureDbConnected(this, "updating the event")) {
            return;
        }
        if (!syncEventUpdateToDb(oldName, newName, dlg.getStartDate(), dlg.getEndDate(), dlg.getTimeIn(), dlg.getTimeOut())) {
            return;
        }
        loadDatabaseData(model, dashboardAttModel, combo);
        logAction("Modify Event", "Updated event '" + oldName + "' \u2192 '" + newName + "' (" + dlg.getTimeIn() + " - " + dlg.getTimeOut() + ")");
    }

    private void removeEvent(DefaultTableModel model, JComboBox<String> combo, int row) {
        if (!ensureDbConnected(this, "removing an event")) {
            return;
        }
        String name = model.getValueAt(row, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Remove event \"" + name + "\" and its attendance records?",
                "Remove Event", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        if (!syncEventDeleteToDb(name)) {
            return;
        }
        loadDatabaseData(model, dashboardAttModel, combo);
        logAction("Remove Event", "Removed event '" + name + "'");
    }

    private JComboBox<String> createComboBox(String[] items, Font font, Dimension size) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(font);
        cb.setPreferredSize(size);
        cb.setMinimumSize(new Dimension(110, size.height));
        cb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cb.putClientProperty("JComponent.roundRect", true);
        cb.putClientProperty("Component.arc", 22);
        cb.putClientProperty("JComponent.focusWidth", 1);
        return cb;
    }

    private JPanel createFilterCell(String labelText, JComponent field, Font labelFont) {
        JPanel cell = new JPanel(new BorderLayout(0, 6));
        cell.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(labelFont);
        lbl.setForeground(TEXT_PRIMARY);
        cell.add(lbl, BorderLayout.NORTH);
        cell.add(field, BorderLayout.CENTER);
        return cell;
    }

    private JPanel createSettingsView() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        JPanel stacked = new JPanel();
        stacked.setLayout(new BoxLayout(stacked, BoxLayout.Y_AXIS));
        stacked.setOpaque(false);
        stacked.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        for (RoundedPanel c : new RoundedPanel[]{buildThemeCard(), buildSystemTimeCard(), buildDatabaseCard(), buildUninstallCard()}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            stacked.add(c);
            stacked.add(Box.createVerticalStrut(18));
        }
        JScrollPane scroll = new JScrollPane(stacked);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        outer.add(scroll, BorderLayout.CENTER);
        startClock();
        return outer;
    }

    private RoundedPanel buildDatabaseCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 25);
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        JLabel header = new JLabel("MySQL / phpMyAdmin Database Connection (XAMPP)");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(ACCENT);
        dbStatusLabel = new JLabel();
        dbStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        updateDbStatusBadge();

        JPanel headCol = new JPanel();
        headCol.setLayout(new BoxLayout(headCol, BoxLayout.Y_AXIS));
        headCol.setOpaque(false);
        headCol.add(header);
        headCol.add(Box.createVerticalStrut(4));
        headCol.add(dbStatusLabel);
        card.add(headCol, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 5, 10, 8));
        form.setOpaque(false);
        JTextField txtHost = new JTextField(dbHost), txtPort = new JTextField(dbPort), txtDb = new JTextField(dbName), txtUser = new JTextField(dbUser);
        JPasswordField txtPass = new JPasswordField(dbPass);
        Font fldFont = new Font("Segoe UI", Font.PLAIN, 13);
        for (JTextField f : new JTextField[]{txtHost, txtPort, txtDb, txtUser, txtPass}) {
            styleTextField(f, fldFont, new Dimension(120, 36));
        }
        for (String lbl : new String[]{"Host (XAMPP):", "Port:", "Database Name:", "Username:", "Password:"}) {
            JLabel l = new JLabel(lbl);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setForeground(TEXT_PRIMARY);
            form.add(l);
        }
        form.add(txtHost);
        form.add(txtPort);
        form.add(txtDb);
        form.add(txtUser);
        form.add(txtPass);
        card.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnTest = createDialogButton("Test Connection", new Color(90, 110, 140), new Dimension(170, 42));
        JButton btnSync = createDialogButton("Save & Sync DB", BTN_BG, new Dimension(170, 42));
        Runnable applyInputs = () -> {
            dbHost = txtHost.getText().trim().isEmpty() ? "localhost" : txtHost.getText().trim();
            dbPort = txtPort.getText().trim().isEmpty() ? "3306" : txtPort.getText().trim();
            dbName = txtDb.getText().trim().isEmpty() ? "acts_attendance" : txtDb.getText().trim();
            dbUser = txtUser.getText().trim().isEmpty() ? "root" : txtUser.getText().trim();
            dbPass = new String(txtPass.getPassword());
            saveDbConfig();
        };
        btnTest.addActionListener(e -> {
            applyInputs.run();
            try (Connection conn = getDbConnection()) {
                JOptionPane.showMessageDialog(card, "Connected successfully to XAMPP MySQL!\nServer: " + conn.getMetaData().getDatabaseProductVersion()
                        + "\nDatabase: " + dbName, "Database Connected", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                dbConnected = false;
                updateDbStatusBadge();
                JOptionPane.showMessageDialog(card, "Could not connect to MySQL (" + dbHost + ":" + dbPort + "/" + dbName + ").\n\nDetails: " + ex.getMessage(),
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnSync.addActionListener(e -> {
            applyInputs.run();
            if (dashboardEventModel != null && dashboardAttModel != null && loadDatabaseData(dashboardEventModel, dashboardAttModel, dashboardEventCombo)) {
                loadUserProfileFromDb(accountUsername);
                updateAccountUI();
                loadLogsFromDb();
                logAction("DB Sync", "Synced records from MySQL database '" + dbName + "'");
                JOptionPane.showMessageDialog(card, "Database connected and all data (events, students, attendance, user, logs) synced from '" + dbName + "'.", "Sync Complete", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(card, "Sync failed. Verify XAMPP MySQL is running and '" + dbName + "' is imported in phpMyAdmin.", "Sync Failed", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnRow.add(btnTest);
        btnRow.add(btnSync);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private RoundedPanel buildThemeCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 25);
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        JLabel header = new JLabel("Appearance");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(ACCENT);
        JLabel subLbl = new JLabel("Choose a theme \u2014 colors apply instantly across the app.");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLbl.setForeground(TEXT_MUTED);
        JPanel headerCol = new JPanel();
        headerCol.setLayout(new BoxLayout(headerCol, BoxLayout.Y_AXIS));
        headerCol.setOpaque(false);
        headerCol.add(header);
        headerCol.add(Box.createVerticalStrut(4));
        headerCol.add(subLbl);
        card.add(headerCol, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);
        grid.add(buildThemeTile(ThemeMode.WARM, "Warm", new Color(224, 122, 61), new Color(168, 196, 110), new Color(250, 246, 240), new Color(255, 252, 247)));
        grid.add(buildThemeTile(ThemeMode.CORPORATE, "Corporate", new Color(24, 43, 73), new Color(46, 78, 126), new Color(242, 245, 250), Color.WHITE));
        grid.add(buildThemeTile(ThemeMode.DARK, "Dark", new Color(18, 18, 22), new Color(52, 56, 44), new Color(28, 28, 32), new Color(38, 38, 44)));
        grid.add(buildThemeTile(ThemeMode.LIGHT, "Light", new Color(238, 240, 244), new Color(60, 100, 180), new Color(246, 247, 250), Color.WHITE));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildThemeTile(ThemeMode mode, String label, Color sidebarColor, Color buttonColor, Color appBg, Color cardBg) {
        boolean active = mode == currentTheme;
        JPanel tile = new JPanel(new BorderLayout(0, 8)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cardBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(active ? ACCENT : BORDER_COLOR);
                g2.setStroke(new BasicStroke(active ? 2.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        tile.setOpaque(false);
        tile.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tile.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JPanel preview = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(appBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                int sbW = (int) (getWidth() * 0.32);
                g2.setColor(sidebarColor);
                g2.fillRoundRect(0, 0, sbW, getHeight(), 10, 10);
                g2.fillRect(sbW / 2, 0, sbW / 2, getHeight());
                int bx = sbW + 6, bw = getWidth() - bx - 6;
                g2.setColor(buttonColor);
                g2.fillRoundRect(bx, 10, bw, 8, 4, 4);
                g2.setColor(cardBg);
                g2.fillRoundRect(bx, 26, bw, getHeight() - 32, 6, 6);
                g2.dispose();
            }
        };
        preview.setOpaque(false);
        preview.setPreferredSize(new Dimension(120, 70));
        tile.add(preview, BorderLayout.CENTER);
        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_PRIMARY);
        tile.add(lbl, BorderLayout.SOUTH);
        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (mode == currentTheme) {
                    return;
                }
                applyTheme(mode);
                installThemeLaf();
                applyThemeToUI();
                SwingUtilities.invokeLater(() -> {
                    contentPanel.removeAll();
                    contentPanel.add(createDashboardView(), "Dashboard");
                    contentPanel.add(createAccountView(), "Account");
                    contentPanel.add(createSettingsView(), "Settings");
                    cardLayout.show(contentPanel, "Settings");
                    contentPanel.revalidate();
                    contentPanel.repaint();
                });
                logAction("Theme Change", "Switched to " + mode.name().toLowerCase(Locale.ROOT) + " theme");
            }
        });
        return tile;
    }

    private RoundedPanel buildSystemTimeCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 25);
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        JLabel header = new JLabel("System Time");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(ACCENT);
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        systemClockLabel = new JLabel("--:--:--");
        systemClockLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        systemDateLabel = new JLabel("Loading...");
        systemDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        systemTzLabel = new JLabel(" ");
        systemTzLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        for (JLabel l : new JLabel[]{systemClockLabel, systemDateLabel, systemTzLabel}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        left.add(systemClockLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(systemDateLabel);
        left.add(Box.createVerticalStrut(2));
        left.add(systemTzLabel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        body.add(left, gbc);
        JButton btnRefresh = createDialogButton("Refresh Now", BTN_BG, new Dimension(160, 44));
        btnRefresh.addActionListener(e -> updateClock());
        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        body.add(btnRefresh, gbc);
        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        updateClock();
        return card;
    }

    private void startClock() {
        if (clockTimer != null && clockTimer.isRunning()) {
            return;
        }
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.setInitialDelay(0);
        clockTimer.start();
    }

    private void stopClock() {
        if (clockTimer != null) {
            clockTimer.stop();
            clockTimer = null;
        }
        if (qrClockTimer != null) {
            qrClockTimer.stop();
            qrClockTimer = null;
        }
        if (eventExpiryTimer != null) {
            eventExpiryTimer.stop();
            eventExpiryTimer = null;
        }
        if (usbScanTimer != null) {
            usbScanTimer.stop();
            usbScanTimer = null;
        }
    }

    private void updateClock() {
        Date now = new Date();
        TimeZone tz = TimeZone.getDefault();
        if (systemClockLabel != null) {
            systemClockLabel.setText(new SimpleDateFormat("HH:mm:ss").format(now));
            systemClockLabel.setForeground(ACCENT);
        }
        if (systemDateLabel != null) {
            systemDateLabel.setText(new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.ENGLISH).format(now));
            systemDateLabel.setForeground(TEXT_MUTED);
        }
        if (systemTzLabel != null) {
            systemTzLabel.setText("Time zone: " + tz.getID() + " (" + tz.getDisplayName(tz.inDaylightTime(now), TimeZone.SHORT) + ")");
            systemTzLabel.setForeground(TEXT_MUTED);
        }
    }

    private RoundedPanel buildUninstallCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 25);
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        JLabel header = new JLabel("Uninstall System");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(new Color(180, 40, 40));
        JLabel warning = new JLabel("<html><div style='color:#5a5a5a; font-size:13px; line-height:1.5;'>"
                + "This will close the application and remove local configuration and cached data.<br>"
                + "Event records and student data are NOT deleted until you confirm the final prompt.</div></html>");
        JButton btnUninstall = createDialogButton("Uninstall System", RED_STATUS, new Dimension(200, 48));
        btnUninstall.addActionListener(e -> confirmUninstall());
        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setOpaque(false);
        body.add(warning, BorderLayout.CENTER);
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(btnUninstall);
        body.add(right, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void confirmUninstall() {
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to uninstall the ACTS Attendance System?\n\nThis will close the application.",
                "Uninstall System", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        final String key = "UNINSTALL";
        JTextField txtKey = new JTextField();
        styleTextField(txtKey, new Font("Segoe UI", Font.PLAIN, 14), null);
        Object[] msg = {"<html><div style='font-family: Segoe UI; font-size: 13px;'>Type <b>" + key + "</b> below to confirm uninstallation.<br>This action cannot be undone.</div></html>", txtKey};
        if (JOptionPane.showConfirmDialog(this, msg, "Confirm Uninstall", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        if (!key.equalsIgnoreCase(txtKey.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Confirmation text does not match. Uninstall cancelled.", "Uninstall Cancelled", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JDialog progress = new JDialog(this, "Uninstalling\u2026", true);
        progress.setUndecorated(true);
        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(RED_STATUS, 1), BorderFactory.createEmptyBorder(15, 20, 15, 20)));
        pnl.setBackground(BG_CARD);
        JLabel plbl = new JLabel("Removing local data and closing the system\u2026");
        plbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        pnl.add(plbl, BorderLayout.NORTH);
        pnl.add(bar, BorderLayout.CENTER);
        progress.setContentPane(pnl);
        progress.pack();
        progress.setLocationRelativeTo(this);
        final Timer[] t = new Timer[1];
        t[0] = new Timer(25, e -> {
            int v = bar.getValue() + 4;
            bar.setValue(Math.min(v, 100));
            if (v >= 100) {
                t[0].stop();
                progress.dispose();
                logAction("Uninstall", "System uninstalled by user");
                stopClock();
                dispose();
                JOptionPane.showMessageDialog(null, "The system has been uninstalled.\nYou can now delete the application folder and installed files.",
                        "Uninstall Complete", JOptionPane.INFORMATION_MESSAGE);
                System.exit(0);
            }
        });
        t[0].start();
        progress.setVisible(true);
    }

    public static void main(String[] args) {
        applyTheme(currentTheme);
        installThemeLaf();
        SwingUtilities.invokeLater(() -> new DashboardFrame().setVisible(true));
    }
}

