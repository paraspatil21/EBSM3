
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

public class calculate_bill extends JFrame implements ActionListener {
    JLabel l1, l2, l3, l4, l5, nameLabel;
    JTextField t1;
    JComboBox<String> c1, c2, c3;
    JButton b1, b2;

    public calculate_bill() {
        super("Calculate Electricity Bill");
        setSize(600, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        l1 = new JLabel("Meter Number");
        l2 = new JLabel("Consumer Name");
        l3 = new JLabel("Month");
        l4 = new JLabel("Year");
        l5 = new JLabel("Units Consumed");

        nameLabel = new JLabel("-");
        nameLabel.setFont(new Font("Tahoma", Font.BOLD, 14));

        c1 = new JComboBox<>();
        for (int i = 1001; i <= 1100; i++) {
            c1.addItem(String.valueOf(i));
        }

        c2 = new JComboBox<>(new String[] { "January", "February", "March", "April", "May", "June", "July", "August",
                "September", "October", "November", "December" });

        c3 = new JComboBox<>();
        for (int i = 2024; i <= 2030; i++) {
            c3.addItem(String.valueOf(i));
        }

        t1 = new JTextField(15);

        b1 = new JButton("Calculate");
        b1.setBackground(new Color(33, 150, 243));
        b1.setForeground(Color.WHITE);
        b1.setFocusPainted(false);

        b2 = new JButton("Cancel");
        b2.setBackground(new Color(244, 67, 54));
        b2.setForeground(Color.WHITE);
        b2.setFocusPainted(false);

        // Layout
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(l1, gbc);
        gbc.gridx = 1;
        gbc.gridy = 0;
        add(c1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(l2, gbc);
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(nameLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(l3, gbc);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(c2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        add(l4, gbc);
        gbc.gridx = 1;
        gbc.gridy = 3;
        add(c3, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        add(l5, gbc);
        gbc.gridx = 1;
        gbc.gridy = 4;
        add(t1, gbc);

        JPanel btnP = new JPanel();
        btnP.setBackground(Color.WHITE);
        btnP.add(b1);
        btnP.add(b2);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(btnP, gbc);

        b1.addActionListener(this);
        b2.addActionListener(this);

        c1.addActionListener(e -> fetchConsumerName());
        fetchConsumerName(); // Initial fetch
    }

    private void fetchConsumerName() {
        String meter = (String) c1.getSelectedItem();
        try {
            conn c = new conn();
            PreparedStatement ps = c.c.prepareStatement("SELECT name FROM customer WHERE meter_number = ?");
            ps.setString(1, meter);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameLabel.setText(rs.getString("name"));
            } else {
                nameLabel.setText("Not Found");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private double calculateAmount(int units) {
        double amount = 0;
        if (units <= 100) {
            amount = units * 5;
        } else if (units <= 200) {
            amount = (100 * 5) + (units - 100) * 7;
        } else {
            amount = (100 * 5) + (100 * 7) + (units - 200) * 10;
        }
        return amount;
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            String meter = (String) c1.getSelectedItem();
            String month = (String) c2.getSelectedItem();
            String year = (String) c3.getSelectedItem();
            String unitsText = t1.getText();

            if (nameLabel.getText().equals("Not Found") || nameLabel.getText().equals("-")) {
                JOptionPane.showMessageDialog(null, "Consumer not found for selected meter number.");
                return;
            }

            try {
                int units = Integer.parseInt(unitsText);
                if (units < 0)
                    throw new NumberFormatException();

                double amount = calculateAmount(units);

                conn c = new conn();
                PreparedStatement ps = c.c.prepareStatement(
                        "INSERT INTO bills (meter_number, consumer_name, month, year, units, amount, status) VALUES (?, ?, ?, ?, ?, ?, 'Not Paid')");
                ps.setString(1, meter);
                ps.setString(2, nameLabel.getText());
                ps.setString(3, month);
                ps.setInt(4, Integer.parseInt(year));
                ps.setInt(5, units);
                ps.setDouble(6, amount);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(null, "Bill generated successfully.");
                this.setVisible(false);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Please enter a valid positive numeric value for units.");
            } catch (SQLIntegrityConstraintViolationException e) {
                JOptionPane.showMessageDialog(null, "Bill already generated for selected month and year.");
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) { // Duplicate entry for key UNIQUE
                    JOptionPane.showMessageDialog(null, "Bill already generated for selected month and year.");
                } else {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "An error occurred: " + e.getMessage());
            }
        } else if (ae.getSource() == b2) {
            this.setVisible(false);
        }
    }

    public static void main(String[] args) {
        new calculate_bill().setVisible(true);
    }
}