import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class KarlosBankApp extends JFrame {
    private final BankController controller;
    private final LoginGUI loginGUI;
    private final AccountGUI accountGUI;

    public KarlosBankApp() {
        super("Karlos Bank Management System");
        this.controller = new BankController();
        this.loginGUI = new LoginGUI();
        this.accountGUI = new AccountGUI();

        // Seed sample customer and accounts for immediate testing
        Customer sample = controller.registerCustomer(
                "Gotlhe", "Sekhomba", "Kanye, Botswana", "+267 71 000 000", "gotlhe@karlosbank.bw", "pass123"
        );
        controller.openSavingsAccount(sample, "SAV-1001", 1500.00, "Kanye Branch");
        controller.openInvestmentAccount(sample, "INV-2001", 5000.00, "Gaborone CBD");
        controller.openChequeAccount(sample, "CHQ-3001", 850.00, "Kanye Branch", "Karlos Tech", "Main Rd, Kanye");

        wireLoginEvents();
        wireAccountEvents();
    }

    private void wireLoginEvents() {
        loginGUI.setOnLogin((username, password) -> {
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                loginGUI.setStatusMessage("Please enter both username/email and password.");
                return;
            }
            try {
                User loggedIn = controller.login(username, password);
                loginGUI.clearFields();
                loginGUI.setVisible(false);
                openAccountScreenFor(loggedIn);
            } catch (Exception ex) {
                loginGUI.setStatusMessage(ex.getMessage());
            }
        });


    accountGUI.setOnAddStaff(() -> {
    if (!controller.isCurrentUserEmployee()) {
        accountGUI.setStatusMessage("Only bank employees can add new staff members.", true);
        return;
    }

    JTextField idField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField emailField = new JTextField();
    JPasswordField passField = new JPasswordField();

    JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
    panel.add(new JLabel("Employee ID (optional):"));
    panel.add(idField);
    panel.add(new JLabel("Full Name:"));
    panel.add(nameField);
    panel.add(new JLabel("Staff Email (Login):"));
    panel.add(emailField);
    panel.add(new JLabel("Password:"));
    panel.add(passField);

    int result = JOptionPane.showConfirmDialog(
            accountGUI, panel, "Add Bank Staff Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
    );
    if (result == JOptionPane.OK_OPTION) {
        try {
            BankEmployee created = controller.registerEmployee(
                    idField.getText(),
                    nameField.getText(),
                    emailField.getText(),
                    new String(passField.getPassword())
            );
            accountGUI.setStatusMessage(
                    "Added staff member " + created.getFullName() + " (" + created.getUsername() + ").",
                    false
            );
        } catch (Exception ex) {
            accountGUI.setStatusMessage(ex.getMessage(), true);
        }
    }
});
    
    
        loginGUI.setOnRegister(() -> {
            JTextField firstField = new JTextField();
            JTextField surnameField = new JTextField();
            JTextField addressField = new JTextField();
            JTextField phoneField = new JTextField();
            JTextField emailField = new JTextField();
            JPasswordField passField = new JPasswordField();

            JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
            panel.add(new JLabel("First Name:"));
            panel.add(firstField);
            panel.add(new JLabel("Surname:"));
            panel.add(surnameField);
            panel.add(new JLabel("Address:"));
            panel.add(addressField);
            panel.add(new JLabel("Phone:"));
            panel.add(phoneField);
            panel.add(new JLabel("Email (Login):"));
            panel.add(emailField);
            panel.add(new JLabel("Password:"));
            panel.add(passField);

            int result = JOptionPane.showConfirmDialog(
                    loginGUI, panel, "Register New Customer", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );
            if (result == JOptionPane.OK_OPTION) {
                try {
                    Customer created = controller.registerCustomer(
                            firstField.getText(),
                            surnameField.getText(),
                            addressField.getText(),
                            phoneField.getText(),
                            emailField.getText(),
                            new String(passField.getPassword())
                    );
                    controller.openSavingsAccount(
                            created,
                            "SAV-" + (1000 + controller.getAccountCount() + 1),
                            250.00,
                            "Kanye Branch"
                    );
                    loginGUI.setStatusMessage("");
                    JOptionPane.showMessageDialog(
                            loginGUI,
                            "Registered " + created.getFullName() + " (" + created.getCustomerId() + ") with a starter Savings account."
                    );
                } catch (Exception ex) {
                    loginGUI.setStatusMessage(ex.getMessage());
                }
            }
        });
    }

    private void wireAccountEvents() {
        accountGUI.setOnAccountChanged(this::refreshSelectedAccountView);

        accountGUI.setOnDeposit((selectedLabel, rawAmount) -> {
            Account acc = findAccountFromSelection(selectedLabel);
            if (acc == null) {
                accountGUI.setStatusMessage("Please select an account first.", true);
                return;
            }
            try {
                double amount = parseAmount(rawAmount);
                controller.deposit(acc, amount);
                accountGUI.clearAmountInput();
                accountGUI.setStatusMessage(String.format("Deposited BWP %.2f into %s.", amount, acc.getAccountNumber()), false);
                refreshSelectedAccountView();
            } catch (Exception ex) {
                accountGUI.setStatusMessage(ex.getMessage(), true);
            }
        });

        accountGUI.setOnWithdraw((selectedLabel, rawAmount) -> {
            Account acc = findAccountFromSelection(selectedLabel);
            if (acc == null) {
                accountGUI.setStatusMessage("Please select an account first.", true);
                return;
            }
            try {
                double amount = parseAmount(rawAmount);
                controller.withdraw(acc, amount);
                accountGUI.clearAmountInput();
                accountGUI.setStatusMessage(String.format("Withdrew BWP %.2f from %s.", amount, acc.getAccountNumber()), false);
                refreshSelectedAccountView();
            } catch (Exception ex) {
                accountGUI.setStatusMessage(ex.getMessage(), true);
            }
        });

        accountGUI.setOnApplyInterest(() -> {
            try {
                controller.applyAllMonthlyInterest();
                accountGUI.setStatusMessage("Monthly interest applied across accounts.", false);
                refreshSelectedAccountView();
            } catch (Exception ex) {
                accountGUI.setStatusMessage(ex.getMessage(), true);
            }
        });

        accountGUI.setOnDeleteCustomer(customerId -> {
            try {
                boolean deleted = controller.deleteCustomer(customerId);
                if (deleted) {
                    accountGUI.setStatusMessage("Deleted customer " + customerId + ".", false);
                    refreshAccountDropdown();
                } else {
                    accountGUI.setStatusMessage("Could not delete customer " + customerId + ".", true);
                }
            } catch (Exception ex) {
                accountGUI.setStatusMessage(ex.getMessage(), true);
            }
        });

        accountGUI.setOnLogout(() -> {
            controller.logout();
            accountGUI.setVisible(false);
            loginGUI.clearFields();
            loginGUI.setVisible(true);
        });
    }

    private void openAccountScreenFor(User user) {
        boolean isEmployee = controller.isCurrentUserEmployee();
        accountGUI.setEmployeeMode(isEmployee);

        if (isEmployee && user instanceof BankEmployee emp) {
            accountGUI.setCustomerGreeting(emp.getFullName() + " (Staff)");
        } else {
            Customer matched = findCustomerByEmail(user.getUsername());
            accountGUI.setCustomerGreeting(matched != null ? matched.getFullName() : user.getUsername());
        }

        refreshAccountDropdown();
        accountGUI.setStatusMessage("Signed in as " + user.getUsername() + " [" + user.getRole() + "].", false);
        accountGUI.setVisible(true);
    }

    private void refreshAccountDropdown() {
        List<String> labels = new ArrayList<>();
        for (Customer c : controller.getCustomers()) {
            for (Account acc : c.getAccounts()) {
                labels.add(acc.getAccountNumber() + " (" + acc.getAccountType() + ") - " + c.getCustomerId());
            }
        }
        accountGUI.setAccounts(labels);
        refreshSelectedAccountView();
    }

    private void refreshSelectedAccountView() {
        Account acc = findAccountFromSelection(accountGUI.getSelectedAccount());
        if (acc == null) {
            accountGUI.updateAccountDisplay("Balance: BWP 0.00", "Type: - | Branch: -");
            accountGUI.setTransactionHistory(List.of("No account selected."));
            return;
        }
        accountGUI.updateAccountDisplay(
                String.format("Balance: BWP %.2f", acc.getBalance()),
                "Type: " + acc.getAccountType() + " | Branch: " + acc.getBranch()
        );
        List<String> lines = new ArrayList<>();
        for (Transaction tx : acc.getTransactions()) {
            lines.add(tx.toString());
        }
        accountGUI.setTransactionHistory(lines);
    }

    private Account findAccountFromSelection(String selection) {
        if (selection == null || selection.isBlank()) return null;
        String accNum = selection.split("\\s+")[0].trim();
        for (Customer c : controller.getCustomers()) {
            for (Account acc : c.getAccounts()) {
                if (acc.getAccountNumber().equalsIgnoreCase(accNum)) {
                    return acc;
                }
            }
        }
        return null;
    }

    private Customer findCustomerByEmail(String email) {
        if (email == null) return null;
        for (Customer c : controller.getCustomers()) {
            if (email.equalsIgnoreCase(c.getEmail())) {
                return c;
            }
        }
        return null;
    }

    private double parseAmount(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Please enter an amount.");
        }
        double value = Double.parseDouble(raw.trim());
        if (value <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        return value;
    }

    public void start() {
        loginGUI.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KarlosBankApp().start());
    }
}
