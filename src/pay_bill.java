
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;
import java.util.regex.Pattern;

public class pay_bill extends JFrame implements ActionListener {
    String meter, month, amount;
    int year;
    LastBill parent;
    JTextField upiField;
    JButton b1, b2;

    public pay_bill(String meter, String month, int year, double amount, LastBill parent) {
        this.meter = meter;
        this.month = month;
        this.year = year;
        this.amount = String.valueOf(amount);
        this.parent = parent;

        setTitle("Online Bill Payment");
        setSize(550, 650);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(Color.WHITE);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel info = new JLabel("<html><center>Pay <b>₹" + amount + "</b> for " + month + " " + year + "<br>bill using the QR code below.</center></html>", JLabel.CENTER);
        info.setFont(new Font("Tahoma", Font.PLAIN, 18));
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(info);
        header.add(Box.createRigidArea(new Dimension(0, 20)));

        // QR Code display
        String qrPath = "C:\\Users\\admin\\Downloads\\Electricity_Billing_System-master\\Electricity_Billing_System-master\\images\\Electricity QR image.jpeg";
        ImageIcon icon = new ImageIcon(qrPath);
        JLabel qrLabel = new JLabel();
        if (icon.getIconWidth() <= 0) {
            qrLabel.setText("QR Image not found. Check image path.");
            qrLabel.setForeground(Color.RED);
            qrLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
            // Also show dialog as required
            SwingUtilities.invokeLater(() -> {
                 JOptionPane.showMessageDialog(this, "QR Image not found. Check image path.");
            });
        } else {
            Image img = icon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            qrLabel.setIcon(new ImageIcon(img));
        }
        qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(qrLabel);

        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel upiLabel = new JLabel("UPI ID:");
        upiLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        upiField = new JTextField(20);
        upiField.setFont(new Font("Tahoma", Font.PLAIN, 14));

        gbc.gridx = 0; gbc.gridy = 0;
        center.add(upiLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        center.add(upiField, gbc);

        add(center, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        b1 = new JButton("Submit Payment");
        b1.setBackground(new Color(33, 150, 243));
        b1.setForeground(Color.WHITE);
        b1.setFont(new Font("Tahoma", Font.BOLD, 14));
        b1.setFocusPainted(false);
        b1.addActionListener(this);

        b2 = new JButton("Cancel");
        b2.setBackground(new Color(244, 67, 54));
        b2.setForeground(Color.WHITE);
        b2.setFont(new Font("Tahoma", Font.BOLD, 14));
        b2.setFocusPainted(false);
        b2.addActionListener(this);

        btnPanel.add(b1);
        btnPanel.add(b2);
        add(btnPanel, BorderLayout.SOUTH);
    }

    // Default constructor to maintain compatibility with existing Project.java calls if needed
    public pay_bill() {
        this("0", "None", 2024, 0.0, null);
        // If opened without parameters, show an instruction
        JOptionPane.showMessageDialog(null, "Please select a bill to pay from the 'Last Bill' window.");
        SwingUtilities.invokeLater(() -> this.setVisible(false));
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            String upi = upiField.getText().trim();
            if (!validateUPI(upi)) {
                JOptionPane.showMessageDialog(null, "Invalid UPI format. Please use format: user@upi");
                return;
            }

            if (meter.equals("0")) {
                JOptionPane.showMessageDialog(null, "No valid bill selected for payment.");
                return;
            }

            processPayment(upi);
        } else {
            this.setVisible(false);
        }
    }

    private boolean validateUPI(String upi) {
        String regex = "^[a-zA-Z0-9.-_]{2,}@[a-zA-Z]{2,}$";
        return Pattern.matches(regex, upi);
    }

    private void processPayment(String upi) {
        conn c = new conn();
        try {
            c.c.setAutoCommit(false);

            // 1. Update bills table status
            PreparedStatement psUpdate = c.c.prepareStatement(
                "UPDATE bills SET status = 'Paid' WHERE meter_number = ? AND month = ? AND year = ?"
            );
            psUpdate.setString(1, meter);
            psUpdate.setString(2, month);
            psUpdate.setInt(3, year);
            int rowsAffected = psUpdate.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Bill record not found in database.");
            }

            // 2. Insert into paid_bills table
            PreparedStatement psInsert = c.c.prepareStatement(
                "INSERT INTO paid_bills (username, meter_number, month, year, amount, upi_id) VALUES (?, ?, ?, ?, ?, ?)"
            );
            psInsert.setString(1, "admin"); // Placeholder for login session as per original structure
            psInsert.setString(2, meter);
            psInsert.setString(3, month);
            psInsert.setInt(4, year);
            psInsert.setDouble(5, Double.parseDouble(amount));
            psInsert.setString(6, upi);
            psInsert.executeUpdate();

            c.c.commit();
            JOptionPane.showMessageDialog(null, "Payment recorded successfully.");
            
            // Auto-refresh Last Bill table if it was the parent
            if (parent != null) {
                parent.fetchData();
            }
            this.setVisible(false);

        } catch (Exception e) {
            try { if (c.c != null) c.c.rollback(); } catch (SQLException se) { se.printStackTrace(); }
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Payment failed: " + e.getMessage());
        } finally {
            try { if (c.c != null) c.c.setAutoCommit(true); } catch (SQLException se) { se.printStackTrace(); }
        }
    }

    public static void main(String[] args) {
        new pay_bill("1001", "January", 2024, 500.0, null).setVisible(true);
    }
}