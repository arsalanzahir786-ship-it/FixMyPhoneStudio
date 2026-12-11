package app;

import javax.swing.*;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import ui.Dashboard;
import ui.Theme;
import repair.RepairShop;
import storage.DataStore;

// The login window. The button is the event source and this class is the listener.
public class FixMyPhoneMain extends JFrame implements ActionListener {
    private RepairShop shop;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public FixMyPhoneMain(RepairShop shop) {
        super("FixMyPhone Studio | Sign in");
        this.shop = shop;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(490, 540);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = Theme.panel(new GridLayout(0, 1, 0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        panel.add(Theme.label("FixMyPhone Studio", 27, true));
        panel.add(Theme.label("Sign in to your workspace", 15, false));

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = Theme.button("Sign in");
        loginButton.addActionListener(this);   // register the listener

        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(Theme.label("Are you a customer? Visit our website.", 14, false));
        JButton website = Theme.button("Visit Website");
        website.addActionListener(event -> {
            try { java.awt.Desktop.getDesktop().browse(java.net.URI.create(web.CustomerPortal.getUrl())); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, web.CustomerPortal.getUrl()); }
        });
        panel.add(website);
        panel.add(new JLabel(web.CustomerPortal.getUrl()));

        getRootPane().setDefaultButton(loginButton);   // Enter key presses the button
        add(panel);
    }

    // Called when the login button is clicked
    public void actionPerformed(ActionEvent e) {
        String name = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (shop.login(name, password)) {
            Dashboard dashboard = new Dashboard(shop, name);
            dashboard.setVisible(true);
            dispose();
            dashboard.showStockWarningAtSignIn();   // warns if some parts are about to run out
        } else {
            ui.DisappointedRobot.showError(this);
            passwordField.setText("");
        }
    }

    public static void showLogin(RepairShop shop) {
        FixMyPhoneMain window = new FixMyPhoneMain(shop);
        window.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Panel.background", Theme.BG);
            UIManager.put("TextField.border", Theme.cardBorder(8, 10, 8, 10));
            RepairShop shop = DataStore.load();
            try { new web.CustomerPortal(shop).start(); }
            catch (Exception portalError) {
                portalError.printStackTrace();
                JOptionPane.showMessageDialog(null, "Customer website could not start: " + portalError, "Website startup error", JOptionPane.ERROR_MESSAGE);
            }
            showLogin(shop);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
