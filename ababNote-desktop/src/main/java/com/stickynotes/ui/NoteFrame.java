package com.stickynotes.ui;

import com.stickynotes.config.AppConfig;
import com.stickynotes.model.Note;
import com.stickynotes.model.UserSession;
import com.stickynotes.service.AuthService;
import com.stickynotes.service.NoteStorage;
import com.stickynotes.service.RemoteNoteService;
import com.stickynotes.service.SessionStorage;
import com.stickynotes.service.NoteSyncService;
import com.stickynotes.service.NoteWebSocketClient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * 便签主窗口。
 * 负责界面展示、用户交互，以及把远程正文应用到当前窗口。
 */
public class NoteFrame extends JFrame {
    private NoteStorage storage;
    private final RemoteNoteService remoteNoteService;
    private final NoteSyncService noteSyncService;
    private final NoteWebSocketClient noteWebSocketClient;
    private final AppConfig appConfig;
    private final UserSession userSession;
    private final SessionStorage sessionStorage;
    private Note note;
    private JTextArea textArea;
    private JButton closeButton;
    private JButton accountButton;
    private JButton settingsButton;
    private JToggleButton pinButton;
    private JPanel mainPanel;
    private int mouseX, mouseY;
    private boolean isResizing = false;
    private boolean isDragging = false;
    private static final int RESIZE_BORDER = 8;
    private JPopupMenu settingsMenu;
    private JPopupMenu accountMenu;
    private JSlider opacitySlider;
    private boolean isRemoteUpdating = false;

    /**
     * 初始化窗口、加载本地缓存，并启动自动同步。
     */
    public NoteFrame(UserSession userSession) {
        this.userSession = userSession;
        appConfig = new AppConfig();
        sessionStorage = new SessionStorage();
        remoteNoteService = new RemoteNoteService(appConfig, userSession);
        noteSyncService = new NoteSyncService(remoteNoteService);
        noteWebSocketClient = new NoteWebSocketClient(appConfig, userSession, this::applyRemoteContent);
        storage = new NoteStorage(remoteNoteService, userSession.getUserId());
        initUI();
        loadNote();
        startRealtimeSync();
        startAutoRefresh();
    }
    
    /**
     * 构建主窗口 UI 与相关交互事件。
     */
    private void initUI() {
        setTitle("便签 - " + userSession.getUserName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        
        // 主面板
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.decode("#FFE5B4"));
        mainPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        settingsButton = new JButton("≡");
        settingsButton.setPreferredSize(new Dimension(25, 25));
        settingsButton.setBorderPainted(false);
        settingsButton.setContentAreaFilled(false);
        settingsButton.setFocusPainted(false);
        settingsButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
        settingsButton.setForeground(Color.GRAY);
        settingsButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                settingsButton.setForeground(Color.DARK_GRAY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                settingsButton.setForeground(Color.GRAY);
            }
        });

        accountButton = new JButton("U");
        accountButton.setPreferredSize(new Dimension(28, 25));
        accountButton.setBorderPainted(false);
        accountButton.setContentAreaFilled(false);
        accountButton.setFocusPainted(false);
        accountButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        accountButton.setForeground(Color.GRAY);
        accountButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                accountButton.setForeground(Color.DARK_GRAY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                accountButton.setForeground(Color.GRAY);
            }
        });

        pinButton = new JToggleButton("TOP");
        pinButton.setPreferredSize(new Dimension(56, 25));
        pinButton.setBorderPainted(false);
        pinButton.setContentAreaFilled(false);
        pinButton.setFocusPainted(false);
        pinButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        pinButton.setForeground(Color.GRAY);
        pinButton.addActionListener(e -> updateAlwaysOnTop(pinButton.isSelected()));
        pinButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                pinButton.setForeground(Color.DARK_GRAY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                pinButton.setForeground(pinButton.isSelected() ? Color.BLACK : Color.GRAY);
            }
        });

        // 右上角关闭按钮
        closeButton = new JButton("×");
        closeButton.setPreferredSize(new Dimension(25, 25));
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
        closeButton.setForeground(Color.GRAY);
        closeButton.addActionListener(e -> System.exit(0));
        closeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeButton.setForeground(Color.RED);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                closeButton.setForeground(Color.GRAY);
            }
        });

        // 顶部面板（设置 + 关闭按钮）
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(accountButton);
        actionPanel.add(pinButton);
        actionPanel.add(settingsButton);
        actionPanel.add(closeButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(actionPanel, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 文本区域
        textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        textArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        textArea.setOpaque(false);
        
        textArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                saveNote(false);
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        settingsMenu = createSettingsMenu();
        accountMenu = createAccountMenu();
        settingsButton.addActionListener(e -> showSettingsMenu());
        accountButton.addActionListener(e -> showAccountMenu());

        add(mainPanel);

        // 鼠标监听器
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                isResizing = isNearBorder(e.getX(), e.getY());
                isDragging = !isResizing;
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                saveNote(false);
            }
        });
        
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (isResizing) {
                    int newWidth = getWidth();
                    int newHeight = getHeight();
                    
                    if (e.getX() >= getWidth() - RESIZE_BORDER) {
                        newWidth = e.getX();
                    }
                    if (e.getY() >= getHeight() - RESIZE_BORDER) {
                        newHeight = e.getY();
                    }
                    
                    setSize(newWidth, newHeight);
                } else if (isDragging) {
                    int newX = getLocationOnScreen().x + e.getX() - mouseX;
                    int newY = getLocationOnScreen().y + e.getY() - mouseY;
                    setLocation(newX, newY);
                }
            }
            
            @Override
            public void mouseMoved(MouseEvent e) {
                if (isNearBorder(e.getX(), e.getY())) {
                    setCursor(new Cursor(Cursor.SE_RESIZE_CURSOR));
                } else {
                    setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveNote(false);
                noteWebSocketClient.close();
                noteSyncService.stopPolling();
            }
        });
    }

    private void startRealtimeSync() {
        noteWebSocketClient.connect();
    }

    private void showAccountMenu() {
        accountMenu.show(accountButton, -110, accountButton.getHeight());
    }

    /**
     * 启动后台自动同步轮询。
     */
    private void startAutoRefresh() {
        noteSyncService.startPolling(
                appConfig.getSyncIntervalMs(),
                () -> isRemoteUpdating || textArea.hasFocus(),
                this::applyRemoteContent
        );
    }

    /**
     * 将远程正文应用到当前界面。
     *
     * @param remoteContent 从后端拉取到的正文内容
     */
    private void applyRemoteContent(String remoteContent) {
        if (isRemoteUpdating) {
            return;
        }

        String currentContent = note != null && note.getContent() != null ? note.getContent() : "";
        String safeRemoteContent = remoteContent == null ? "" : remoteContent;

        if (!safeRemoteContent.equals(currentContent)) {
            isRemoteUpdating = true;
            try {
                textArea.setText(safeRemoteContent);
                if (note != null) {
                    note.setContent(safeRemoteContent);
                    saveNote(true);
                }
            } finally {
                isRemoteUpdating = false;
            }
        }
    }

    /**
     * 展示设置菜单，并把当前透明度回显到滑块。
     */
    private void showSettingsMenu() {
        if (note != null) {
            opacitySlider.setValue(Math.round(note.getOpacity() * 100));
        }
        settingsMenu.show(settingsButton, -170, settingsButton.getHeight());
    }

    /**
     * 创建底部弹出的设置菜单。
     *
     * @return 设置菜单组件
     */
    private JPopupMenu createSettingsMenu() {
        JPopupMenu settingsMenu = new JPopupMenu();
        settingsMenu.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));

        JPanel opacityPanel = new JPanel(new BorderLayout(8, 0));
        opacityPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        opacityPanel.setBackground(Color.WHITE);

        JLabel opacityLabel = new JLabel("透明度");
        opacityLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        opacitySlider = new JSlider(30, 100, 85);
        opacitySlider.setPreferredSize(new Dimension(120, 20));
        opacitySlider.addChangeListener(e -> {
            float opacity = opacitySlider.getValue() / 100f;
            setOpacity(opacity);
            if (note != null) {
                note.setOpacity(opacity);
                if (!opacitySlider.getValueIsAdjusting()) {
                    saveNote(false);
                }
            }
        });

        opacityPanel.add(opacityLabel, BorderLayout.WEST);
        opacityPanel.add(opacitySlider, BorderLayout.CENTER);

        JPanel colorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        colorPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
        colorPanel.setBackground(Color.WHITE);

        JLabel colorLabel = new JLabel("颜色");
        colorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        colorPanel.add(colorLabel);
        colorPanel.add(createColorButton("浅黄", "#FFE5B4"));
        colorPanel.add(createColorButton("金色", "#FFD700"));
        colorPanel.add(createColorButton("浅橙", "#FFA07A"));
        colorPanel.add(createColorButton("浅蓝", "#87CEEB"));
        colorPanel.add(createColorButton("薄荷", "#98FB98"));
        colorPanel.add(createColorButton("粉色", "#FFC0CB"));

        JPanel settingsPanel = new JPanel(new BorderLayout());
        settingsPanel.setBackground(Color.WHITE);
        settingsPanel.add(opacityPanel, BorderLayout.NORTH);
        settingsPanel.add(colorPanel, BorderLayout.CENTER);

        settingsMenu.add(settingsPanel);

        return settingsMenu;
    }

    private JPopupMenu createAccountMenu() {
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem userItem = new JMenuItem("当前用户: " + userSession.getUserName());
        userItem.setEnabled(false);

        JMenuItem changePasswordItem = new JMenuItem("修改密码");
        changePasswordItem.addActionListener(e -> openChangePasswordDialog());

        JMenuItem registerItem = new JMenuItem("注册新账号");
        registerItem.addActionListener(e -> openRegisterDialog());

        JMenuItem reloginItem = new JMenuItem("重新登录");
        reloginItem.addActionListener(e -> relogin());

        popupMenu.add(userItem);
        popupMenu.add(registerItem);
        popupMenu.add(changePasswordItem);
        popupMenu.add(reloginItem);
        return popupMenu;
    }

    private void openRegisterDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        JTextField userNameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        panel.add(new JLabel("用户名"));
        panel.add(userNameField);
        panel.add(new JLabel("密码"));
        panel.add(passwordField);
        panel.add(new JLabel("确认密码"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "注册新账号",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String userName = userNameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        if (userName.isBlank() || password.isBlank()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String message = new AuthService(appConfig).register(userName, password);
            JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "注册失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openChangePasswordDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        JPasswordField oldPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        panel.add(new JLabel("旧密码"));
        panel.add(oldPasswordField);
        panel.add(new JLabel("新密码"));
        panel.add(newPasswordField);
        panel.add(new JLabel("确认新密码"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "修改密码",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        if (oldPassword.isBlank() || newPassword.isBlank()) {
            JOptionPane.showMessageDialog(this, "旧密码和新密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的新密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String message = new AuthService(appConfig).changePassword(userSession, oldPassword, newPassword);
            sessionStorage.clear();
            JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.INFORMATION_MESSAGE);
            relogin();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void relogin() {
        noteWebSocketClient.close();
        noteSyncService.stopPolling();
        saveNote(true);
        sessionStorage.clear();
        dispose();
        LoginDialog loginDialog = new LoginDialog(null);
        UserSession session = loginDialog.showDialog();
        if (session == null) {
            System.exit(0);
            return;
        }

        NoteFrame frame = new NoteFrame(session);
        frame.setVisible(true);
    }

    /**
     * 创建一个颜色选择按钮。
     *
     * @param name 颜色名称
     * @param colorCode 十六进制颜色值
     * @return 颜色按钮
     */
    private JButton createColorButton(String name, String colorCode) {
        JButton button = new JButton(name);
        button.setFocusPainted(false);
        button.setMargin(new Insets(3, 8, 3, 8));
        button.setBackground(Color.decode(colorCode));
        button.setOpaque(true);
        button.addActionListener(e -> {
            changeColor(colorCode);
            settingsMenu.setVisible(false);
        });
        return button;
    }

    /**
     * 修改窗口背景色，并保存当前便签状态。
     *
     * @param colorCode 十六进制颜色值
     */
    private void changeColor(String colorCode) {
        mainPanel.setBackground(Color.decode(colorCode));
        if (note != null) {
            note.setColor(colorCode);
            saveNote(false);
        }
    }

    /**
     * 切换窗口置顶状态，并保存当前便签状态。
     *
     * @param alwaysOnTop true 表示置顶，false 表示取消置顶
     */
    private void updateAlwaysOnTop(boolean alwaysOnTop) {
        setAlwaysOnTop(alwaysOnTop);
        pinButton.setSelected(alwaysOnTop);
        pinButton.setForeground(alwaysOnTop ? Color.BLACK : Color.GRAY);
        if (note != null) {
            note.setAlwaysOnTop(alwaysOnTop);
            saveNote(false);
        }
    }
    
    /**
     * 判断鼠标是否位于右下角缩放区域。
     *
     * @param x 鼠标 x 坐标
     * @param y 鼠标 y 坐标
     * @return true 表示在缩放热区内
     */
    private boolean isNearBorder(int x, int y) {
        return x >= getWidth() - RESIZE_BORDER && y >= getHeight() - RESIZE_BORDER;
    }
    
    /**
     * 加载本地缓存便签，并恢复窗口状态。
     */
    private void loadNote() {
        List<Note> notes = storage.getAllNotes();
        if (!notes.isEmpty()) {
            note = notes.get(0);
            textArea.setText(note.getContent());
            
            // 恢复窗口位置和大小
            if (note.getWidth() > 0 && note.getHeight() > 0) {
                setSize(note.getWidth(), note.getHeight());
            }
            if (note.getX() >= 0 && note.getY() >= 0) {
                setLocation(note.getX(), note.getY());
            } else {
                // 默认位置：右上角
                Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                int x = screenSize.width - getWidth() - 20;
                int y = 20;
                setLocation(x, y);
            }
            
            // 恢复透明度
            setOpacity(note.getOpacity());
            updateAlwaysOnTop(note.isAlwaysOnTop());

            // 恢复颜色
            mainPanel.setBackground(Color.decode(note.getColor()));
        } else {
            note = new Note();
            note.setId("user-" + userSession.getUserId());
            setSize(note.getWidth(), note.getHeight());
            setOpacity(note.getOpacity());
            updateAlwaysOnTop(note.isAlwaysOnTop());
            
            // 默认位置：右上角
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int x = screenSize.width - getWidth() - 20;
            int y = 20;
            setLocation(x, y);
        }
    }
    
    /**
     * 保存当前窗口状态和正文内容。
     *
     * @param localOnly true 表示只保存本地，不同步到远程正文
     */
    private void saveNote(boolean localOnly) {
        if (note != null) {
            note.setContent(textArea.getText());
            note.setX(getX());
            note.setY(getY());
            note.setWidth(getWidth());
            note.setHeight(getHeight());
            if (localOnly) {
                storage.saveNote(note, true);
            } else {
                storage.saveNote(note);
            }
        }
    }

}
