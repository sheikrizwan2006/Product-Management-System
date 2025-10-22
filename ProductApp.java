import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

// ---------------- PRODUCT CLASS ----------------
class Product {
    String serial;
    String name;
    LocalDateTime dateTime;
    double quantity;
    String unit;

    Product(String serial, String name, LocalDateTime dateTime, double quantity, String unit) {
        this.serial = serial;
        this.name = name;
        this.dateTime = dateTime;
        this.quantity = quantity;
        this.unit = unit;
    }
}

// ---------------- PRODUCT MANAGER ----------------
class ProductManagerUI extends JFrame {
    private final List<Product> products = new ArrayList<>();
    private final Set<String> existingKeys = new HashSet<>();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JTable table;
    private DefaultTableModel model;
    private JTextField nameField, quantityField;
    private JComboBox<String> unitBox;
    private JLabel nextLabel;

    public ProductManagerUI() {
        setTitle("🌈 Product Management Dashboard");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("➕ Add Product", buildAddPanel());
        tabs.addTab("📦 Inventory", buildInventoryPanel());
        tabs.addTab("🔍 Next Product", buildNextPanel());
        add(tabs);

        refreshInventory();
        showNext();
    }

    private JPanel buildAddPanel() {
        JPanel panel = new JPanel(null);

        JLabel lbl1 = new JLabel("Product Name");
        lbl1.setBounds(50, 50, 120, 25);
        panel.add(lbl1);

        nameField = new JTextField();
        nameField.setBounds(180, 50, 200, 25);
        panel.add(nameField);

        JLabel lbl2 = new JLabel("Quantity");
        lbl2.setBounds(50, 90, 120, 25);
        panel.add(lbl2);

        quantityField = new JTextField();
        quantityField.setBounds(180, 90, 80, 25);
        panel.add(quantityField);

        unitBox = new JComboBox<>(new String[]{"Ton", "Kg", "Rod"});
        unitBox.setBounds(270, 90, 100, 25);
        panel.add(unitBox);

        JButton addBtn = new JButton("Add Product");
        addBtn.setBounds(180, 130, 150, 30);
        panel.add(addBtn);

        JLabel message = new JLabel("", SwingConstants.CENTER);
        message.setBounds(100, 180, 300, 25);
        panel.add(message);

        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String qtyStr = quantityField.getText().trim();
            if (name.isEmpty() || qtyStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fill all fields");
                return;
            }
            try {
                double qty = Double.parseDouble(qtyStr);
                String unit = (String) unitBox.getSelectedItem();
                String serial = generateSerial();
                products.add(new Product(serial, name, LocalDateTime.now(), qty, unit));
                message.setText("✅ Added product " + serial);
                refreshInventory();
                showNext();
                nameField.setText("");
                quantityField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity");
            }
        });
        return panel;
    }

    private JPanel buildInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        model = new DefaultTableModel(new Object[]{"Serial", "Name", "Date", "Quantity"}, 0);
        table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildNextPanel() {
        JPanel panel = new JPanel(null);
        JLabel lbl = new JLabel("Next Product (Oldest)");
        lbl.setBounds(50, 50, 200, 25);
        panel.add(lbl);
        nextLabel = new JLabel("", SwingConstants.LEFT);
        nextLabel.setBounds(50, 80, 400, 80);
        panel.add(nextLabel);
        return panel;
    }

    private String generateSerial() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random r = new Random();
        String s;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 5; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
            s = sb.toString();
        } while (existingKeys.contains(s));
        existingKeys.add(s);
        return s;
    }

    private void refreshInventory() {
        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[]{p.serial, p.name, p.dateTime.format(dateFormat), p.quantity + " " + p.unit});
        }
    }

    private void showNext() {
        if (products.isEmpty()) {
            nextLabel.setText("No products available");
            return;
        }
        products.sort(Comparator.comparing(p -> p.dateTime));
        Product next = products.get(0);
        nextLabel.setText("<html>Serial: " + next.serial + "<br>Name: " + next.name + "<br>Qty: " + next.quantity + " " + next.unit + "</html>");
    }
}

// ---------------- LOGIN SYSTEM ----------------
class LoginUI extends JFrame {
    private static final HashMap<String, String> users = new HashMap<>();

    private JTextField userField;
    private JPasswordField passField;
    private JTextField regUser;
    private JPasswordField regPass, regConfirm;
    private JLabel messageLabel;

    public LoginUI() {
        setTitle("🔐 Login / Sign Up");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Login", buildLoginPanel());
        tabs.add("Sign Up", buildSignupPanel());
        add(tabs);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(null);
        JLabel u = new JLabel("Username");
        u.setBounds(50, 50, 100, 25);
        panel.add(u);
        userField = new JTextField();
        userField.setBounds(150, 50, 180, 25);
        panel.add(userField);

        JLabel p = new JLabel("Password");
        p.setBounds(50, 90, 100, 25);
        panel.add(p);
        passField = new JPasswordField();
        passField.setBounds(150, 90, 180, 25);
        panel.add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 130, 100, 30);
        panel.add(loginBtn);
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setBounds(50, 170, 300, 25);
        panel.add(messageLabel);

        loginBtn.addActionListener(e -> handleLogin());
        return panel;
    }

    private JPanel buildSignupPanel() {
        JPanel panel = new JPanel(null);
        JLabel u = new JLabel("Username");
        u.setBounds(50, 40, 100, 25);
        panel.add(u);
        regUser = new JTextField();
        regUser.setBounds(150, 40, 180, 25);
        panel.add(regUser);

        JLabel p = new JLabel("Password");
        p.setBounds(50, 80, 100, 25);
        panel.add(p);
        regPass = new JPasswordField();
        regPass.setBounds(150, 80, 180, 25);
        panel.add(regPass);

        JLabel c = new JLabel("Confirm");
        c.setBounds(50, 120, 100, 25);
        panel.add(c);
        regConfirm = new JPasswordField();
        regConfirm.setBounds(150, 120, 180, 25);
        panel.add(regConfirm);

        JButton registerBtn = new JButton("Sign Up");
        registerBtn.setBounds(150, 160, 100, 30);
        panel.add(registerBtn);

        registerBtn.addActionListener(e -> handleSignup());
        return panel;
    }

    private void handleLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword());
        if (users.containsKey(u) && users.get(u).equals(p)) {
            dispose(); // close login window
            new ProductManagerUI().setVisible(true); // open main system
        } else {
            messageLabel.setText("❌ Invalid credentials");
        }
    }

    private void handleSignup() {
        String u = regUser.getText().trim();
        String p = new String(regPass.getPassword());
        String c = new String(regConfirm.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields required");
            return;
        }
        if (!p.equals(c)) {
            JOptionPane.showMessageDialog(this, "Passwords don't match");
            return;
        }
        if (users.containsKey(u)) {
            JOptionPane.showMessageDialog(this, "User already exists");
            return;
        }
        users.put(u, p);
        JOptionPane.showMessageDialog(this, "✅ Account created! You can login now.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
    }
}
