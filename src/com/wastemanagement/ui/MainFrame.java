package com.wastemanagement.ui;

import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.model.User;
import com.wastemanagement.service.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** The window used after login. A sidebar opens the five module screens. */
public class MainFrame extends JFrame {

    private final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JButton> navigation = new LinkedHashMap<String, JButton>();
    private final DashboardFrame dashboardFrame;
    private final CategoryManagementFrame categoryFrame;
    private final AreaManagementFrame areaFrame;
    private final WasteCollectionFrame collectionFrame;
    private final ReportsFrame reportsFrame;

    public MainFrame(User user) {
        this(user, true);
    }

    /** Preview builds the same window without opening MySQL, so screens can be rendered from sample rows. */
    public static MainFrame preview(User user) {
        return new MainFrame(user, false);
    }

    private MainFrame(User user, boolean loadFromDatabase) {
        super("Waste Management System");
        this.user = user;
        this.dashboardFrame = new DashboardFrame();
        this.categoryFrame = new CategoryManagementFrame(user);
        this.areaFrame = new AreaManagementFrame(user);
        this.collectionFrame = new WasteCollectionFrame();
        this.reportsFrame = new ReportsFrame();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);
        build();
        if (loadFromDatabase) {
            showCard("dashboard");
        }
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar(), BorderLayout.WEST);
        content.setBackground(UiTheme.BACKGROUND);
        content.add(dashboardFrame, "dashboard");
        content.add(categoryFrame, "categories");
        content.add(areaFrame, "areas");
        content.add(collectionFrame, "collections");
        content.add(reportsFrame, "reports");
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel sidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(UiTheme.PRIMARY_DARK);
        side.setPreferredSize(new Dimension(230, 760));
        side.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        JPanel brand = new JPanel(new GridLayout(3, 1));
        brand.setOpaque(false);
        JLabel mark = new JLabel("WMS");
        mark.setFont(UiTheme.TITLE);
        mark.setForeground(Color.WHITE);
        JLabel name = new JLabel("Waste Management");
        name.setFont(UiTheme.BODY);
        name.setForeground(new Color(0xC8E6C9));
        JLabel person = new JLabel("<html>" + escape(user.getFullName()) + "<br>" + escape(user.getRole()) + "</html>");
        person.setFont(UiTheme.SMALL);
        person.setForeground(Color.WHITE);
        brand.add(mark);
        brand.add(name);
        brand.add(person);

        JPanel menu = new JPanel(new GridLayout(5, 1, 0, 6));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));
        addNav(menu, "Dashboard", "dashboard");
        addNav(menu, "Categories", "categories");
        addNav(menu, "Areas", "areas");
        addNav(menu, "Collections", "collections");
        addNav(menu, "Reports", "reports");

        JButton logout = new JButton("Log out");
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setFont(UiTheme.BODY);
        logout.setForeground(Color.WHITE);
        logout.setBackground(UiTheme.HIGHLIGHT);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        logout.putClientProperty("FlatLaf.style", "background: #EF6C00; foreground: #FFFFFF");
        logout.addActionListener(event -> logout());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(brand, BorderLayout.NORTH);
        top.add(menu, BorderLayout.CENTER);
        side.add(top, BorderLayout.NORTH);
        side.add(logout, BorderLayout.SOUTH);
        return side;
    }

    private void addNav(JPanel menu, String title, String card) {
        JButton button = new JButton(title);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UiTheme.BODY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        button.addActionListener(event -> showCard(card));
        navigation.put(card, button);
        styleNav(button, false);
        menu.add(button);
    }

    private void showCard(String card) {
        Refreshable screen = screenFor(card);
        try {
            if (screen != null && Session.currentUser() != null) {
                screen.refresh();
            }
        } catch (SQLException ex) {
            Dialogs.error(this, DatabaseConnection.connectionHint(ex));
        }
        cards.show(content, card);
        for (Map.Entry<String, JButton> entry : navigation.entrySet()) {
            styleNav(entry.getValue(), entry.getKey().equals(card));
        }
    }

    private Refreshable screenFor(String card) {
        if ("dashboard".equals(card)) {
            return dashboardFrame;
        }
        if ("categories".equals(card)) {
            return categoryFrame;
        }
        if ("areas".equals(card)) {
            return areaFrame;
        }
        if ("collections".equals(card)) {
            return collectionFrame;
        }
        if ("reports".equals(card)) {
            return reportsFrame;
        }
        return null;
    }

    private void styleNav(JButton button, boolean selected) {
        String style = selected
                ? "background: #2E7D32; foreground: #FFFFFF"
                : "background: #0D3B12; foreground: #E8F5E9";
        button.putClientProperty("FlatLaf.style", style);
        button.setForeground(Color.WHITE);
        button.setBackground(selected ? new Color(0x2E7D32) : UiTheme.PRIMARY_DARK);
    }

    private void logout() {
        if (!Dialogs.confirm(this, "Log out of the waste management system?")) {
            return;
        }
        Session.clear();
        dispose();
        new LoginFrame().setVisible(true);
    }

    public DashboardFrame getDashboardFrame() {
        return dashboardFrame;
    }

    public CategoryManagementFrame getCategoryFrame() {
        return categoryFrame;
    }

    public AreaManagementFrame getAreaFrame() {
        return areaFrame;
    }

    public WasteCollectionFrame getCollectionFrame() {
        return collectionFrame;
    }

    public ReportsFrame getReportsFrame() {
        return reportsFrame;
    }

    public void showPreview(String card) {
        cards.show(content, card);
        for (Map.Entry<String, JButton> entry : navigation.entrySet()) {
            styleNav(entry.getValue(), entry.getKey().equals(card));
        }
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;");
    }
}
