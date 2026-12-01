import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginGUI extends JFrame {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton registerButton;
    private final JLabel statusLabel;

    private BiConsumer<String, String> onLoginHandler;
    private Runnable onRegisterHandler;

    public LoginGUI() {
        super("Karlos Bank - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 300);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 2, 4));
        JLabel titleLabel = new JLabel("Karlos Bank Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

        JLabel subtitleLabel = new JLabel("Staff & Customer Sign In", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.DARK_GRAY);

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 12));
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        formPanel.add(new Label("Username / Email:").getLabel());
        formPanel.add(usernameField);
        formPanel.add(new Label("Password:").getLabel());
        formPanel.add(passwordField);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        loginButton = new JButton("Log In");
        registerButton = new JButton("Register Customer");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(176, 0, 32));

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        getRootPane().setDefaultButton(loginButton);

        loginButton.addActionListener(e -> {
            if (onLoginHandler != null) {
                onLoginHandler.accept(getUsername(), getPassword());
            } else if (getUsername().isBlank() || getPassword().isBlank()) {
                setStatusMessage("Please enter both username/email and password.");
            } else {
                setStatusMessage("");
                JOptionPane.showMessageDialog(this, "Welcome, " + getUsername().trim() + "!");
            }
        });

        registerButton.addActionListener(e -> {
            if (onRegisterHandler != null) {
                onRegisterHandler.run();
            }
        });
    }

    public String getUsername() {
        return usernameField.getText();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
    }

    public void setStatusMessage(String message) {
        statusLabel.setText((message == null || message.isBlank()) ? " " : message);
    }

    public void setOnLogin(BiConsumer<String, String> handler) {
        this.onLoginHandler = handler;
    }

    public void setOnRegister(Runnable handler) {
        this.onRegisterHandler = handler;
    }

    private static class Label {
        private final JLabel label;

        Label(String text) {
            this.label = new JLabel(text);
        }

        JLabel getLabel() {
            return label;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginGUI().setVisible(true));
    }
}