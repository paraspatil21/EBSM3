
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import java.sql.*;
import java.util.Vector;

public class LastBill extends JFrame implements ActionListener {
    JLabel l1;
    JComboBox<String> c1;
    JButton b1;
    JTable table;
    DefaultTableModel model;

    public LastBill() {
        super("Last Bill Details");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel p1 = new JPanel();
        p1.setBackground(Color.WHITE);
        p1.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        l1 = new JLabel("Meter Number: ");
        l1.setFont(new Font("Tahoma", Font.BOLD, 14));

        c1 = new JComboBox<>();
        for (int i = 1001; i <= 1100; i++) {
            c1.addItem(String.valueOf(i));
        }

        b1 = new JButton("Fetch Records");
        b1.setBackground(new Color(33, 150, 243));
        b1.setForeground(Color.WHITE);
        b1.setFocusPainted(false);
        b1.addActionListener(this);

        p1.add(l1);
        p1.add(c1);
        p1.add(b1);

        String[] columnNames = { "Month", "Year", "Amount", "Status", "Action" };
        model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Only Action column is editable for button interaction
            }
        };

        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Tahoma", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(33, 150, 243));
        table.getTableHeader().setForeground(Color.WHITE);

        table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane jsp = new JScrollPane(table);
        jsp.getViewport().setBackground(Color.WHITE);

        add(p1, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            fetchData();
        }
    }

    public void fetchData() {
        model.setRowCount(0);
        String meter = (String) c1.getSelectedItem();
        try {
            conn c = new conn();
            PreparedStatement ps = c.c.prepareStatement(
                    "SELECT month, year, amount, status FROM bills WHERE meter_number = ? ORDER BY year DESC, month DESC");
            ps.setString(1, meter);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("month"));
                row.add(rs.getInt("year"));
                row.add(rs.getDouble("amount"));
                row.add(rs.getString("status"));
                row.add(rs.getString("status")); // For the action button renderer/editor
                model.addRow(row);
            }
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null, "No records found for meter number " + meter);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error fetching data: " + e.getMessage());
        }
    }

    // Custom Button Renderer
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBorderPainted(false);
            setFont(new Font("Tahoma", Font.BOLD, 12));
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            String status = (String) value;
            if ("Paid".equals(status)) {
                setText("Paid");
                setBackground(new Color(76, 175, 80)); // Green
            } else {
                setText("Pay Now");
                setBackground(new Color(255, 152, 0)); // Orange/Warning color for attention
            }
            setForeground(Color.WHITE);
            return this;
        }
    }

    // Custom Button Editor
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int row;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setFont(new Font("Tahoma", Font.BOLD, 12));
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            this.row = row;
            label = (String) value;
            if ("Paid".equals(label)) {
                button.setText("Paid");
                button.setBackground(new Color(76, 175, 80));
            } else {
                button.setText("Pay Now");
                button.setBackground(new Color(255, 152, 0));
            }
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                String status = (String) model.getValueAt(row, 3);
                if ("Paid".equals(status)) {
                    JOptionPane.showMessageDialog(button, "No action required. Bill already paid.");
                } else {
                    String meter = (String) c1.getSelectedItem();
                    String month = (String) model.getValueAt(row, 0);
                    int year = (int) model.getValueAt(row, 1);
                    double amount = (double) model.getValueAt(row, 2);

                    new pay_bill(meter, month, year, amount, LastBill.this).setVisible(true);
                }
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    public static void main(String[] args) {
        new LastBill().setVisible(true);
    }
}