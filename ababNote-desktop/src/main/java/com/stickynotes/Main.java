package com.stickynotes;

import com.formdev.flatlaf.FlatLightLaf;
import com.stickynotes.model.UserSession;
import com.stickynotes.service.AuthService;
import com.stickynotes.service.SessionStorage;
import com.stickynotes.ui.LoginDialog;
import com.stickynotes.ui.NoteFrame;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // 设置外观
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        // 在事件调度线程中启动 GUI
        SwingUtilities.invokeLater(() -> {
            SessionStorage sessionStorage = new SessionStorage();
            AuthService authService = new AuthService();
            UserSession session = sessionStorage.load();
            if (session == null || !session.isDefaultLogin() || !authService.validateSession(session)) {
                sessionStorage.clear();
                LoginDialog loginDialog = new LoginDialog(null);
                session = loginDialog.showDialog();
            }

            if (session == null) {
                System.exit(0);
                return;
            }

            NoteFrame frame = new NoteFrame(session);
            frame.setVisible(true);
        });
    }
}
