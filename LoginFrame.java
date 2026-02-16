package UAS;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername = new JTextField(20);
    private JPasswordField txtPassword = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Login Marketplace");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
        init();
    }

    private void init() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(txtUsername, c);
        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(txtPassword, c);
        JButton btnLogin = new JButton("Login");
        c.gridx = 1; c.gridy = 2; p.add(btnLogin, c);

        btnLogin.addActionListener(e -> attemptLogin());

        add(p);
    }

    private void attemptLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi username & password.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT user_id, fullname FROM users WHERE username = ? AND password = ?";
        try (Connection conn = KoneksiOracle.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SwingUtilities.invokeLater(() -> new MarketplaceFrame().setVisible(true));
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Login gagal. Cek username/password.", "Login", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error koneksi: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
