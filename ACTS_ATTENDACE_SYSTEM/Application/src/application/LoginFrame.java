package application;

import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class LoginFrame extends JFrame {

    /* ------------------------- Shared palette / sizes ------------------------- */
    private static final Color ACCENT      = new Color(40, 167, 69);
    private static final Color ACCENT_DARK = new Color(28, 132, 52);
    private static final Color LABEL_GREY  = new Color(90, 90, 90);
    private static final Color SUBTLE_GREY = new Color(110, 110, 110);
    private static final Color INK         = new Color(30, 30, 30);

    private static final int CARD_ARC   = 32;
    private static final int FIELD_ARC  = 22;
    private static final int BUTTON_ARC = 28;

    private static final String TITLE_FONT_FAMILY = resolveFontFamily(
            "Georgia", "DejaVu Serif", "Palatino Linotype", "Cambria", Font.SERIF);

    private static final String HEADING_FONT_FAMILY = resolveFontFamily(
            "Poppins", "Montserrat", "Century Gothic", "Trebuchet MS", "Ubuntu", "DejaVu Sans", Font.SANS_SERIF);

    /* ------------------------- Database configuration ------------------------- */
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "acts_attendance";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel;

    /* ------------------------- Responsive UI references ------------------------- */
    private BufferedImage rawLogo;
    private JLabel logoLabel;
    private JPanel rightSpacer;
    private ResponsiveTitleLabel titleLabel;

    private RoundedPanel loginPanel;
    private RoundedPanel registerPanel;

    private JLabel lblWelcome;
    private JLabel lblSubtitle;
    private JLabel lblRegTitle;
    private JLabel lblRegComment;

    private final List<JComponent> sizedInputs = new ArrayList<>();
    private final List<AnimatedButton> sizedButtons = new ArrayList<>();

    private int lastLayoutWidth = -1;
    private int lastLayoutHeight = -1;

    public LoginFrame() {
        setTitle("ACTS QR Code-Based Event Attendance Monitoring and Records Management System");
        setSize(1280, 820);
        setMinimumSize(new Dimension(540, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // TOP HEADER
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(10, 0, 8, 0);
        contentPanel.add(buildHeader(), gbc);

        // CARD CONTAINER
        cardPanel = new JPanel(cardLayout) {
            @Override
            public Dimension getPreferredSize() {
                for (Component c : getComponents()) {
                    if (c.isVisible()) {
                        return c.getPreferredSize();
                    }
                }
                return super.getPreferredSize();
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.add(buildLoginPanel(), "LOGIN");
        cardPanel.add(buildRegisterPanel(), "REGISTER");

        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(4, 16, 24, 16);
        contentPanel.add(cardPanel, gbc);

        // Transparent scroll pane prevents text compression on very small screens
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        backgroundPanel.add(scrollPane, BorderLayout.CENTER);

        backgroundPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveLayout(backgroundPanel.getWidth(), backgroundPanel.getHeight());
            }
        });

        cardLayout.show(cardPanel, "LOGIN");
        updateResponsiveLayout(getWidth(), getHeight());
    }

    /* ================================ DATABASE ================================ */
    private static Connection getDbConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException ex) {
                throw new SQLException("MySQL JDBC driver not found.", ex);
            }
        }
        String url = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila&connectTimeout=2500";
        return DriverManager.getConnection(url, DB_USER, DB_PASS);
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not connect to the MySQL database (" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME + ").\n"
                        + "Please make sure XAMPP/MySQL is running and the database is imported.\n\nDetails: "
                        + ex.getMessage(),
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
    }

    /* ================================ HEADER ================================ */
    private JPanel buildHeader() {
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setOpaque(false);
        GridBagConstraints hgbc = new GridBagConstraints();

        try {
            URL logoUrl = getClass().getResource("/images/main.png");
            if (logoUrl != null) {
                rawLogo = ImageIO.read(logoUrl);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        logoLabel = new JLabel();
        updateLogoIcon(200);

        hgbc.gridx = 0;
        hgbc.gridy = 0;
        hgbc.anchor = GridBagConstraints.WEST;
        hgbc.insets = new Insets(8, 24, 0, 14);
        headerPanel.add(logoLabel, hgbc);

        titleLabel = new ResponsiveTitleLabel(
                "ACTS QR Code-Based Event Attendance Monitoring and Records Management System", 36);

        hgbc.gridx = 1;
        hgbc.weightx = 1.0;
        hgbc.anchor = GridBagConstraints.CENTER;
        hgbc.fill = GridBagConstraints.HORIZONTAL;
        hgbc.insets = new Insets(8, 10, 0, 10);
        headerPanel.add(titleLabel, hgbc);

        rightSpacer = new JPanel();
        rightSpacer.setOpaque(false);
        rightSpacer.setPreferredSize(new Dimension(200, 200));
        rightSpacer.setMinimumSize(new Dimension(0, 0));

        hgbc.gridx = 2;
        hgbc.weightx = 0.0;
        hgbc.anchor = GridBagConstraints.EAST;
        hgbc.fill = GridBagConstraints.NONE;
        hgbc.insets = new Insets(8, 14, 0, 24);
        headerPanel.add(rightSpacer, hgbc);

        return headerPanel;
    }

    private void updateLogoIcon(int logoSize) {
        if (rawLogo == null || logoLabel == null) {
            return;
        }
        Image scaledLogo = rawLogo.getScaledInstance(logoSize, logoSize, Image.SCALE_SMOOTH);
        BufferedImage circularLogo = new BufferedImage(logoSize, logoSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = circularLogo.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new Ellipse2D.Float(0, 0, logoSize, logoSize));
        g2.drawImage(scaledLogo, 0, 0, logoSize, logoSize, null);
        g2.dispose();
        logoLabel.setIcon(new ImageIcon(circularLogo));
    }

    /* ================================ LOGIN CARD ================================ */
    private JPanel buildLoginPanel() {
        loginPanel = new RoundedPanel(new GridBagLayout(), CARD_ARC);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(44, 72, 44, 72));

        GridBagConstraints pbc = new GridBagConstraints();
        pbc.gridx = 0;
        pbc.anchor = GridBagConstraints.WEST;
        pbc.fill = GridBagConstraints.HORIZONTAL;
        pbc.weightx = 1.0;

        final int FIELD_WIDTH = 460;
        final int FIELD_HEIGHT = 48;

        lblWelcome = new JLabel("Welcome Back!");
        lblWelcome.setFont(new Font(HEADING_FONT_FAMILY, Font.BOLD, 32));
        lblWelcome.setForeground(INK);
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        pbc.gridy = 0;
        pbc.insets = new Insets(0, 0, 6, 0);
        loginPanel.add(lblWelcome, pbc);

        lblSubtitle = new JLabel("Please login to your account");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitle.setForeground(SUBTLE_GREY);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        pbc.gridy = 1;
        pbc.insets = new Insets(0, 0, 24, 0);
        loginPanel.add(lblSubtitle, pbc);

        pbc.gridy = 2;
        pbc.insets = new Insets(0, 0, 8, 0);
        loginPanel.add(fieldLabel("Username"), pbc);

        RoundedTextField txtUser = textField(FIELD_WIDTH, FIELD_HEIGHT);
        sizedInputs.add(txtUser);
        pbc.gridy = 3;
        pbc.insets = new Insets(0, 0, 16, 0);
        loginPanel.add(txtUser, pbc);

        pbc.gridy = 4;
        pbc.insets = new Insets(0, 0, 8, 0);
        loginPanel.add(fieldLabel("Password"), pbc);

        RoundedPasswordField txtPass = passwordField(FIELD_WIDTH, FIELD_HEIGHT);
        sizedInputs.add(txtPass);
        pbc.gridy = 5;
        pbc.insets = new Insets(0, 0, 12, 0);
        loginPanel.add(txtPass, pbc);

        JCheckBox chkShowPass = new JCheckBox("Show Password");
        chkShowPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkShowPass.setOpaque(false);
        chkShowPass.setFocusPainted(false);
        chkShowPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkShowPass.addActionListener(e -> {
            if (chkShowPass.isSelected()) {
                txtPass.setEchoChar((char) 0);
            } else {
                txtPass.setEchoChar('•');
            }
        });
        pbc.gridy = 6;
        pbc.insets = new Insets(0, 0, 22, 0);
        loginPanel.add(chkShowPass, pbc);

        AnimatedButton btnLogin = new AnimatedButton("LOGIN", ACCENT, ACCENT_DARK, BUTTON_ARC);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btnLogin.setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));
        btnLogin.setMinimumSize(new Dimension(220, FIELD_HEIGHT));
        btnLogin.addActionListener(e -> handleLogin(txtUser, txtPass));
        txtPass.addActionListener(e -> handleLogin(txtUser, txtPass));
        sizedButtons.add(btnLogin);

        pbc.gridy = 7;
        pbc.insets = new Insets(0, 0, 14, 0);
        loginPanel.add(btnLogin, pbc);

        pbc.gridy = 8;
        pbc.insets = new Insets(0, 0, 0, 0);
        loginPanel.add(linkRow("Don't have an account?", "Register",
                e -> showCard("REGISTER")), pbc);

        return loginPanel;
    }

    /* ================================ REGISTER CARD ================================ */
    private JPanel buildRegisterPanel() {
        registerPanel = new RoundedPanel(new GridBagLayout(), CARD_ARC);
        registerPanel.setBorder(BorderFactory.createEmptyBorder(34, 72, 34, 72));

        GridBagConstraints pbc = new GridBagConstraints();
        pbc.gridx = 0;
        pbc.anchor = GridBagConstraints.WEST;
        pbc.fill = GridBagConstraints.HORIZONTAL;
        pbc.weightx = 1.0;

        final int FIELD_WIDTH = 460;
        final int FIELD_HEIGHT = 44;

        lblRegTitle = new JLabel("Create new Account");
        lblRegTitle.setFont(new Font(HEADING_FONT_FAMILY, Font.BOLD, 30));
        lblRegTitle.setForeground(INK);
        lblRegTitle.setHorizontalAlignment(SwingConstants.CENTER);
        pbc.gridy = 0;
        pbc.insets = new Insets(0, 0, 6, 0);
        registerPanel.add(lblRegTitle, pbc);

        lblRegComment = new JLabel("Fill in the details to get started");
        lblRegComment.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblRegComment.setForeground(SUBTLE_GREY);
        lblRegComment.setHorizontalAlignment(SwingConstants.CENTER);
        pbc.gridy = 1;
        pbc.insets = new Insets(0, 0, 18, 0);
        registerPanel.add(lblRegComment, pbc);

        pbc.gridy = 2;
        pbc.insets = new Insets(0, 0, 6, 0);
        registerPanel.add(fieldLabel("Full Name"), pbc);

        RoundedTextField txtFullName = textField(FIELD_WIDTH, FIELD_HEIGHT);
        sizedInputs.add(txtFullName);
        pbc.gridy = 3;
        pbc.insets = new Insets(0, 0, 12, 0);
        registerPanel.add(txtFullName, pbc);

        pbc.gridy = 4;
        pbc.insets = new Insets(0, 0, 6, 0);
        registerPanel.add(fieldLabel("Username"), pbc);

        RoundedTextField txtUser = textField(FIELD_WIDTH, FIELD_HEIGHT);
        sizedInputs.add(txtUser);
        pbc.gridy = 5;
        pbc.insets = new Insets(0, 0, 12, 0);
        registerPanel.add(txtUser, pbc);

        pbc.gridy = 6;
        pbc.insets = new Insets(0, 0, 6, 0);
        registerPanel.add(fieldLabel("Create new password"), pbc);

        RoundedPasswordField txtNewPass = passwordField(FIELD_WIDTH, FIELD_HEIGHT);
        sizedInputs.add(txtNewPass);
        pbc.gridy = 7;
        pbc.insets = new Insets(0, 0, 12, 0);
        registerPanel.add(txtNewPass, pbc);

        pbc.gridy = 8;
        pbc.insets = new Insets(0, 0, 6, 0);
        registerPanel.add(fieldLabel("Confirm password"), pbc);

        RoundedPasswordField txtConfirmPass = passwordField(FIELD_WIDTH, FIELD_HEIGHT);
        sizedInputs.add(txtConfirmPass);
        pbc.gridy = 9;
        pbc.insets = new Insets(0, 0, 16, 0);
        registerPanel.add(txtConfirmPass, pbc);

        AnimatedButton btnRegister = new AnimatedButton("REGISTER", ACCENT, ACCENT_DARK, BUTTON_ARC);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btnRegister.setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));
        btnRegister.setMinimumSize(new Dimension(220, FIELD_HEIGHT));
        btnRegister.addActionListener(e ->
                handleRegister(txtFullName, txtUser, txtNewPass, txtConfirmPass));
        sizedButtons.add(btnRegister);

        pbc.gridy = 10;
        pbc.insets = new Insets(0, 0, 12, 0);
        registerPanel.add(btnRegister, pbc);

        pbc.gridy = 11;
        pbc.insets = new Insets(0, 0, 0, 0);
        registerPanel.add(linkRow("Already have an account?", "Login",
                e -> showCard("LOGIN")), pbc);

        return registerPanel;
    }

    /* ================================ Responsive Layout ================================ */
    private void updateResponsiveLayout(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (Math.abs(width - lastLayoutWidth) < 8 && Math.abs(height - lastLayoutHeight) < 8) {
            return;
        }
        lastLayoutWidth = width;
        lastLayoutHeight = height;

        // Bigger logo sizing across breakpoints
        int logoSize = width < 760 ? 105 : (width < 1100 || height < 780 ? 155 : 210);
        updateLogoIcon(logoSize);

        boolean showRightSpacer = width >= 900;
        rightSpacer.setVisible(showRightSpacer);
        rightSpacer.setPreferredSize(showRightSpacer ? new Dimension(logoSize, logoSize) : new Dimension(0, 0));

        // Bigger header title sizing
        int titleFontSize = width < 680 ? 22 : (width < 960 ? 27 : (width < 1280 || height < 780 ? 32 : 38));
        int availableTitleWidth = width - logoSize - (showRightSpacer ? logoSize : 0) - 96;
        titleLabel.updateSizing(titleFontSize, Math.max(220, availableTitleWidth));

        // Card & field sizing
        int padH = width < 680 ? 28 : (width < 1000 ? 48 : 72);
        int padVLogin = height < 740 ? 22 : (height < 860 ? 30 : 42);
        int padVReg = height < 760 ? 18 : (height < 880 ? 24 : 34);

        int fieldWidth = Math.max(260, Math.min(480, width - (padH * 2) - 48));
        int fieldHeight = height < 740 ? 40 : (height < 860 ? 44 : 50);

        loginPanel.setBorder(BorderFactory.createEmptyBorder(padVLogin, padH, padVLogin, padH));
        registerPanel.setBorder(BorderFactory.createEmptyBorder(padVReg, padH, padVReg, padH));

        int headingSize = width < 680 ? 24 : (height < 760 ? 28 : 32);
        lblWelcome.setFont(new Font(HEADING_FONT_FAMILY, Font.BOLD, headingSize));
        lblRegTitle.setFont(new Font(HEADING_FONT_FAMILY, Font.BOLD, Math.max(22, headingSize - 2)));

        int subSize = width < 680 ? 13 : 15;
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, subSize));
        lblRegComment.setFont(new Font("Segoe UI", Font.PLAIN, subSize));

        for (JComponent field : sizedInputs) {
            field.setPreferredSize(new Dimension(fieldWidth, fieldHeight));
            field.setMinimumSize(new Dimension(fieldWidth, fieldHeight));
        }
        for (AnimatedButton btn : sizedButtons) {
            btn.setPreferredSize(new Dimension(fieldWidth, fieldHeight));
            btn.setMinimumSize(new Dimension(fieldWidth, fieldHeight));
        }

        revalidate();
        repaint();
    }

    /* ================================ Card switching ================================ */
    private void showCard(String name) {
        cardLayout.show(cardPanel, name);
        cardPanel.revalidate();
        cardPanel.repaint();
    }

    /* ================================ Login / Register ================================ */
    private void handleLogin(JTextField txtUser, JPasswordField txtPass) {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your username and password.",
                    "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = getDbConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT username, password FROM users WHERE username = ? LIMIT 1")) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbUser = rs.getString("username");
                    String dbPass = rs.getString("password");
                    if (pass.equals(dbPass)) {
                        openDashboard(dbUser);
                        return;
                    }
                }
            }

            // Record failed login attempt
            try (PreparedStatement logPs = conn.prepareStatement(
                    "INSERT INTO login_logs (username, status) VALUES (?, 'Failed')")) {
                logPs.setString(1, user);
                logPs.executeUpdate();
            } catch (SQLException ignored) {
            }

            JOptionPane.showMessageDialog(this,
                    "Invalid username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void openDashboard(String username) {
        DashboardFrame dashboard = new DashboardFrame();
        dashboard.setLoggedInUser(username);
        dashboard.setVisible(true);
        dispose();
    }

    private void handleRegister(JTextField txtFullName, JTextField txtUser,
                                JPasswordField txtNewPass, JPasswordField txtConfirmPass) {
        String fullName = txtFullName.getText().trim();
        String user     = txtUser.getText().trim();
        String pass     = new String(txtNewPass.getPassword());
        String confirm  = new String(txtConfirmPass.getPassword());

        if (fullName.isEmpty() || user.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Fill in the details to get started.",
                    "Create new Account", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this,
                    "The passwords do not match.",
                    "Create new Account", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = getDbConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT 1 FROM users WHERE username = ? LIMIT 1")) {
                checkPs.setString(1, user);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Username '" + user + "' is already taken. Please choose another.",
                                "Create new Account", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try (PreparedStatement insertPs = conn.prepareStatement(
                    "INSERT INTO users (username, full_name, password) VALUES (?, ?, ?)")) {
                insertPs.setString(1, user);
                insertPs.setString(2, fullName);
                insertPs.setString(3, pass);
                insertPs.executeUpdate();
            }

            try (PreparedStatement logPs = conn.prepareStatement(
                    "INSERT INTO action_logs (username, action_name, details) VALUES (?, 'Register', ?)")) {
                logPs.setString(1, user);
                logPs.setString(2, "Registered new account for " + fullName);
                logPs.executeUpdate();
            } catch (SQLException ignored) {
            }

            txtFullName.setText("");
            txtUser.setText("");
            txtNewPass.setText("");
            txtConfirmPass.setText("");

            JOptionPane.showMessageDialog(this,
                    "Account created for " + fullName + "! You can now log in.",
                    "Create new Account", JOptionPane.INFORMATION_MESSAGE);

            showCard("LOGIN");
        } catch (SQLIntegrityConstraintViolationException dupEx) {
            JOptionPane.showMessageDialog(this,
                    "Username '" + user + "' is already taken. Please choose another.",
                    "Create new Account", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    /* ================================ UI helpers ================================ */
    private static String resolveFontFamily(String... families) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String wanted : families) {
            for (String avail : available) {
                if (avail.equalsIgnoreCase(wanted)) {
                    return avail;
                }
            }
        }
        return Font.SERIF;
    }

    private static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(LABEL_GREY);
        return label;
    }

    private static RoundedTextField textField(int w, int h) {
        RoundedTextField field = new RoundedTextField(FIELD_ARC);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(w, h));
        field.setMinimumSize(new Dimension(w, h));
        return field;
    }

    private static RoundedPasswordField passwordField(int w, int h) {
        RoundedPasswordField field = new RoundedPasswordField(FIELD_ARC);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(w, h));
        field.setMinimumSize(new Dimension(w, h));
        return field;
    }

    private static JPanel linkRow(String plainText, String linkText, ActionListener action) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        row.setOpaque(false);

        JLabel label = new JLabel(plainText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(SUBTLE_GREY);
        row.add(label);

        JButton link = new JButton(linkText);
        link.setFont(new Font("Segoe UI", Font.BOLD, 14));
        link.setForeground(ACCENT);
        link.setOpaque(false);
        link.setContentAreaFilled(false);
        link.setBorderPainted(false);
        link.setFocusPainted(false);
        link.setMargin(new Insets(0, 0, 0, 0));
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        link.addActionListener(action);
        row.add(link);

        return row;
    }

    /* ================================ ResponsiveTitleLabel ================================ */
    static class ResponsiveTitleLabel extends JComponent {
        private final String text;
        private int fontSize;
        private int maxWidthHint = 800;

        ResponsiveTitleLabel(String text, int initialFontSize) {
            this.text = text;
            this.fontSize = initialFontSize;
            setOpaque(false);
        }

        void updateSizing(int fontSize, int maxWidthHint) {
            this.fontSize = fontSize;
            this.maxWidthHint = maxWidthHint;
            revalidate();
            repaint();
        }

        private Font titleFont() {
            return new Font(TITLE_FONT_FAMILY, Font.BOLD, fontSize);
        }

        private List<String> wrapLines(FontMetrics fm, int maxWidth) {
            List<String> lines = new ArrayList<>();
            String[] words = text.split("\\s+");
            StringBuilder current = new StringBuilder();

            for (String word : words) {
                if (current.length() == 0) {
                    current.append(word);
                } else {
                    String candidate = current + " " + word;
                    if (fm.stringWidth(candidate) <= maxWidth) {
                        current.append(' ').append(word);
                    } else {
                        lines.add(current.toString());
                        current = new StringBuilder(word);
                    }
                }
            }
            if (current.length() > 0) {
                lines.add(current.toString());
            }
            return lines;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(titleFont());
            int wrapW = getWidth() > 40 ? getWidth() - 12 : Math.max(220, maxWidthHint - 12);
            List<String> lines = wrapLines(fm, wrapW);
            int lineHeight = (int) (fm.getHeight() * 1.15);
            int totalH = Math.max(lineHeight, lines.size() * lineHeight + 12);
            return new Dimension(wrapW, totalH);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

            Font font = titleFont();
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();

            int wrapW = Math.max(160, getWidth() - 12);
            List<String> lines = wrapLines(fm, wrapW);

            int lineHeight = (int) (fm.getHeight() * 1.15);
            int blockHeight = lines.size() * lineHeight;
            int startY = (getHeight() - blockHeight) / 2 + fm.getAscent();

            g2.setColor(Color.WHITE);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                int x = (getWidth() - fm.stringWidth(line)) / 2;
                int y = startY + i * lineHeight;
                g2.drawString(line, x, y);
            }
            g2.dispose();
        }
    }

    /* ================================ RoundedPanel ================================ */
    static class RoundedPanel extends JPanel {
        private final int arc;

        RoundedPanel(LayoutManager layout, int arc) {
            super(layout);
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

            g2.setColor(new Color(226, 233, 226));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* ================================ Rounded Text Fields ================================ */
    static class RoundedTextField extends JTextField {
        private final int arc;

        RoundedTextField(int arc) {
            this.arc = arc;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintRoundedFieldBackground(g, getWidth(), getHeight(), arc, hasFocus());
            super.paintComponent(g);
        }
    }

    static class RoundedPasswordField extends JPasswordField {
        private final int arc;

        RoundedPasswordField(int arc) {
            this.arc = arc;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintRoundedFieldBackground(g, getWidth(), getHeight(), arc, hasFocus());
            super.paintComponent(g);
        }
    }

    private static void paintRoundedFieldBackground(Graphics g, int w, int h, int arc, boolean focused) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(focused ? Color.WHITE : new Color(248, 250, 248));
        g2.fill(new RoundRectangle2D.Float(1, 1, w - 2f, h - 2f, arc, arc));

        if (focused) {
            g2.setColor(ACCENT);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, arc, arc));
        } else {
            g2.setColor(new Color(205, 214, 205));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2f, h - 2f, arc, arc));
        }

        g2.dispose();
    }

    /* ================================ AnimatedButton ================================ */
    static class AnimatedButton extends JButton {

        private final Color baseColor;
        private final Color pressedColor;
        private final int arc;

        private float scale = 1f;
        private float targetScale = 1f;

        private float rippleRadius = 0f;
        private boolean rippleActive = false;

        private final Timer animator;
        private boolean animating = false;

        AnimatedButton(String text, Color baseColor, Color pressedColor, int arc) {
            super(text);
            this.baseColor = baseColor;
            this.pressedColor = pressedColor;
            this.arc = arc;

            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            animator = new Timer(12, e -> {
                boolean changed = false;

                if (Math.abs(scale - targetScale) > 0.002f) {
                    scale += (targetScale - scale) * 0.22f;
                    changed = true;
                } else {
                    scale = targetScale;
                }

                if (rippleActive) {
                    rippleRadius += 14f;
                    if (rippleRadius > Math.max(getWidth(), getHeight()) * 1.25f) {
                        rippleActive = false;
                    }
                    changed = true;
                }

                if (!changed && Math.abs(scale - targetScale) < 0.002f && !rippleActive) {
                    stopAnimation();
                }

                repaint();
            });

            getModel().addChangeListener(e -> {
                boolean pressed = getModel().isPressed() && getModel().isArmed();
                targetScale = pressed ? 0.94f : 1f;
                if (pressed) {
                    rippleRadius = 0f;
                    rippleActive = true;
                }
                startAnimation();
            });
        }

        private void startAnimation() {
            if (!animating) {
                animating = true;
                animator.start();
            }
        }

        private void stopAnimation() {
            if (animating) {
                animating = false;
                animator.stop();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.translate(w / 2.0, h / 2.0);
            g2.scale(scale, scale);
            g2.translate(-w / 2.0, -h / 2.0);

            Color fill = getModel().isPressed() ? pressedColor
                    : (getModel().isRollover() ? baseColor.brighter() : baseColor);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, arc, arc);

            if (rippleActive) {
                Shape oldClip = g2.getClip();
                g2.clip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillOval((int) (w / 2f - rippleRadius), (int) (h / 2f - rippleRadius),
                        (int) (rippleRadius * 2), (int) (rippleRadius * 2));
                g2.setClip(oldClip);
            }

            super.paintComponent(g2);

            g2.dispose();
        }
    }

    /* ================================ Background panel ================================ */
    static class BackgroundPanel extends JPanel {
        private BufferedImage originalImage;
        private Image scaledImage;
        private int lastWidth = -1;
        private int lastHeight = -1;

        public BackgroundPanel() {
            try {
                URL imgUrl = getClass().getResource("/images/school.png");
                if (imgUrl != null) {
                    originalImage = ImageIO.read(imgUrl);
                } else {
                    File f1 = new File("images/school.png");
                    if (f1.exists()) {
                        originalImage = ImageIO.read(f1);
                    } else {
                        File f2 = new File("src/images/school.png");
                        if (f2.exists()) {
                            originalImage = ImageIO.read(f2);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    lastWidth = getWidth();
                    lastHeight = getHeight();
                    if (originalImage != null && lastWidth > 0 && lastHeight > 0) {
                        scaledImage = originalImage.getScaledInstance(lastWidth, lastHeight, Image.SCALE_SMOOTH);
                    }
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int width = getWidth();
            int height = getHeight();

            if (originalImage != null) {
                if (scaledImage == null || width != lastWidth || height != lastHeight) {
                    lastWidth = width;
                    lastHeight = height;
                    scaledImage = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                }
                g.drawImage(scaledImage, 0, 0, this);
            } else {
                g.setColor(new Color(34, 139, 34));
                g.fillRect(0, 0, width, height);
            }

            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(new Color(0, 128, 0, 130));
            g2d.fillRect(0, 0, width, height);
            g2d.dispose();
        }
    }

    /* ================================ main ================================ */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}