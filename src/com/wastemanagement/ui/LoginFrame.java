package com.wastemanagement.ui;

import com.wastemanagement.dao.DatabaseConnection;
import com.wastemanagement.exception.ValidationException;
import com.wastemanagement.model.User;
import com.wastemanagement.service.LoginService;
import com.wastemanagement.service.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;

/** Sign-in window. A successful login opens the dashboard inside MainFrame. */
public class LoginFrame extends JFrame {

    private final LoginService loginService = new LoginService();
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel messageLabel = new JLabel(" ");
    private final JButton loginButton = UiTheme.primaryButton("Sign in");

    public LoginFrame() {
        super("Login | Waste Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 600);
        setMinimumSize(new Dimension(440, 560));
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(banner(), BorderLayout.NORTH);
        root.add(form(), BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel banner() {
        JPanel banner = new JPanel(new GridBagLayout());
        banner.setBackground(UiTheme.PRIMARY);
        banner.setPreferredSize(new Dimension(480, 168));
        JLabel mark = new JLabel("WMS", SwingConstants.CENTER);
        mark.setFont(UiTheme.TITLE);
        mark.setForeground(Color.WHITE);
        JLabel title = new JLabel("Waste Management System", SwingConstants.CENTER);
        title.setFont(UiTheme.HEADER);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Greenfield collection desk", SwingConstants.CENTER);
        subtitle.setFont(UiTheme.BODY);
        subtitle.setForeground(new Color(0xC8E6C9));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 4, 0);
        banner.add(mark, c);
        c.gridy = 1;
        banner.add(title, c);
        c.gridy = 2;
        banner.add(subtitle, c);
        return banner;
    }

    private JPanel form() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(UiTheme.BACKGROUND);
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.LINE),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)));

        usernameField.setFont(UiTheme.BODY);
        passwordField.setFont(UiTheme.BODY);
        messageLabel.setFont(UiTheme.SMALL);
        messageLabel.setForeground(UiTheme.DANGER);

        loginButton.addActionListener(event -> attemptLogin());
        passwordField.addActionListener(event -> attemptLogin());

        JLabel hint = new JLabel("Sample admin: admin / Admin@123");
        hint.setFont(UiTheme.SMALL);
        hint.setForeground(UiTheme.MUTED);
        JLabel hint2 = new JLabel("Sample staff: staff / Staff@123");
        hint2.setFont(UiTheme.SMALL);
        hint2.setForeground(UiTheme.MUTED);

        addRow(card, 0, "Username", usernameField);
        addRow(card, 2, "Password", passwordField);
        GridBagConstraints c = fieldConstraints(4);
        c.gridwidth = 2;
        card.add(messageLabel, c);
        c = fieldConstraints(5);
        c.gridwidth = 2;
        c.insets = new Insets(8, 0, 8, 0);
        card.add(loginButton, c);
        c = fieldConstraints(6);
        c.gridwidth = 2;
        card.add(hint, c);
        c = fieldConstraints(7);
        c.gridwidth = 2;
        card.add(hint2, c);

        wrap.add(card);
        return wrap;
    }

    private void addRow(JPanel card, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.BODY);
        label.setForeground(UiTheme.TEXT);
        GridBagConstraints labelConstraints = fieldConstraints(row);
        labelConstraints.gridwidth = 2;
        card.add(label, labelConstraints);
        GridBagConstraints fieldConstraints = fieldConstraints(row + 1);
        fieldConstraints.gridwidth = 2;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.weightx = 1;
        card.add(field, fieldConstraints);
    }

    private GridBagConstraints fieldConstraints(int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        return c;
    }

    private void attemptLogin() {
        messageLabel.setText(" ");
        char[] secret = passwordField.getPassword();
        String password = new String(secret);
        Arrays.fill(secret, '\0');
        try {
            User user = loginService.login(usernameField.getText(), password);
            Session.start(user);
            dispose();
            new MainFrame(user).setVisible(true);
        } catch (ValidationException ex) {
            messageLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            Dialogs.error(this, DatabaseConnection.connectionHint(ex));
        } finally {
            password = null;
        }
    }
}
