package com.stickynotes.model;

public class UserSession {
    private String token;
    private int userId;
    private String userName;
    private boolean defaultLogin;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public boolean isDefaultLogin() {
        return defaultLogin;
    }

    public void setDefaultLogin(boolean defaultLogin) {
        this.defaultLogin = defaultLogin;
    }
}
