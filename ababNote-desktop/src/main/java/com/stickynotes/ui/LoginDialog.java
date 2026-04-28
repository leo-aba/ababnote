package com.stickynotes.ui;

import com.stickynotes.model.UserSession;
import com.stickynotes.service.AuthService;
import com.stickynotes.service.SessionStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginDialog extends JDialog {
    private final JTextField userNameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton loginButton = new JButton("登录");
    private final JButton registerButton = new JButton("注册");
    private final JCheckBox defaultLoginCheckBox = new JCheckBox("默认登录");
    private final SessionStorage sessionStorage = new SessionStorage();
    private UserSession userSession;

    public LoginDialog(Frame owner) {
        super(owner, "用户登录", true);
        initUI();
    }

    public UserSession showDialog() {
        setVisible(true);
        return userSession;
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("用户名"), gbc);

        gbc.gridx = 1;
        panel.add(userNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("密码"), gbc);

        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        defaultLoginCheckBox.setOpaque(false);
        panel.add(defaultLoginCheckBox, gbc);

        gbc.gridy = 3;
        gbc.gridwidth = 2;
        statusLabel.setForeground(new Color(180, 60, 60));
        panel.add(statusLabel, gbc);

        gbc.gridy = 4;
        gbc.gridwidth = 1;
        loginButton.addActionListener(e -> attemptLogin());
        panel.add(loginButton, gbc);

        gbc.gridx = 1;
        registerButton.addActionListener(e -> attemptRegister());
        panel.add(registerButton, gbc);

        passwordField.addActionListener(e -> attemptLogin());
        userNameField.addActionListener(e -> passwordField.requestFocusInWindow());

        setContentPane(panel);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void attemptLogin() {
        String userName = userNameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (userName.isEmpty() || password.isEmpty()) {
            statusLabel.setText("请输入用户名和密码");
            return;
        }

        loginButton.setEnabled(false);
        statusLabel.setForeground(new Color(90, 90, 90));
        statusLabel.setText("正在登录...");

        SwingWorker<UserSession, Void> worker = new SwingWorker<>() {
            @Override
            protected UserSession doInBackground() throws Exception {
                return new AuthService().login(userName, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    userSession = get();
                    userSession.setDefaultLogin(defaultLoginCheckBox.isSelected());
                    if (userSession.isDefaultLogin()) {
                        sessionStorage.save(userSession);
                    } else {
                        sessionStorage.clear();
                    }
                    dispose();
                } catch (Exception e) {
                    statusLabel.setForeground(new Color(180, 60, 60));
                    statusLabel.setText(e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void attemptRegister() {
        String userName = userNameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (userName.isEmpty() || password.isEmpty()) {
            statusLabel.setForeground(new Color(180, 60, 60));
            statusLabel.setText("请输入用户名和密码");
            return;
        }

        loginButton.setEnabled(false);
        registerButton.setEnabled(false);
        statusLabel.setForeground(new Color(90, 90, 90));
        statusLabel.setText("正在注册...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return new AuthService().register(userName, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                registerButton.setEnabled(true);
                try {
                    String message = get();
                    statusLabel.setForeground(new Color(40, 120, 70));
                    statusLabel.setText(message);
                } catch (Exception e) {
                    statusLabel.setForeground(new Color(180, 60, 60));
                    statusLabel.setText(e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
                }
            }
        };
        worker.execute();
    }
}
