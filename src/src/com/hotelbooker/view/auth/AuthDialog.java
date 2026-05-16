package com.hotelbooker.view.auth;

import com.hotelbooker.HotelBookerApp;

import javax.swing.*;

/**
 * Modal dialog that hosts the AuthPanel (login / signup).
 */
public class AuthDialog extends JDialog {
    private AuthPanel panel;
    private HotelBookerApp app;

    public AuthDialog(HotelBookerApp parent) {
        super(parent, "Authentication", true);
        this.app = parent;
        init();
    }

    private void init() {
        panel = new AuthPanel(app);
        setUndecorated(false);
        getContentPane().add(panel);
        pack();
        setSize(420, 420);
        setLocationRelativeTo(getParent());
    }

    public void showLogin() {
        panel.showLogin();
        setVisible(true);
    }

    public void showSignup() {
        panel.showSignup();
        setVisible(true);
    }
}
