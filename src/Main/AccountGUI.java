import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AccountGUI extends JFrame {
    private final JLabel greetingLabel = new JLabel("Welcome");
    private final JLabel balanceLabel = new JLabel("Balance: BWP 0.00");
    private final JLabel detailsLabel = new JLabel("Type: - | Branch: -");
    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultComboBoxModel<String> accountModel = new DefaultComboBoxModel<>();
    private final JComboBox<String> accountCombo = new JComboBox<>(accountModel);
    private final JTextField amountField = new JTextField(12);
    private final JTextField deleteCustomerIdField = new JTextField(12);

    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    private final JButton depositButton = new JButton("Deposit");
    private final JButton withdrawButton = new JButton("Withdraw");
    private final JButton applyInterestButton = new JButton("Apply Monthly Interest");
    private final JButton deleteCustomerButton = new JButton("Delete Customer");
    private final JButton logoutButton = new JButton("Logout");

    private final JPanel employeePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

    private Runnable onAccountChanged;
    private AmountAction onDeposit;
    private AmountAction onWithdraw;
    private Runnable onApplyInterest;
    private CustomerDeleteAction onDeleteCustomer;
    private Runnable onLogout;

    @FunctionalInterface
    public interface AmountAction {
        void accept(String selectedAccount, String rawAmount);
    }

    @FunctionalInterface
    public interface CustomerDeleteAction {
        void accept(String customerId);
    }

    public AccountGUI() {
        super("Karlos Bank - Account Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 480);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topBar = new JPanel(new BorderLayout());
        greetingLabel.setFont(greetingLabel.getFont().deriveFont(Font.BOLD, 16f));
        topBar.add(greetingLabel, BorderLayout.WEST);
        topBar.add(logoutButton, BorderLayout.EAST);

        JPanel summaryPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        balanceLabel.setFont(balanceLabel.getFont().deriveFont(Font.BOLD, 15f));
        summaryPanel.add(balanceLabel);
        summaryPanel.add(detailsLabel);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        actionRow.add(new JLabel("Account:"));
        actionRow.add(accountCombo);
        actionRow.add(new JLabel("Amount (BWP):"));
        actionRow.add(amountField);
        actionRow.add(depositButton);
        actionRow.add(withdrawButton);
        actionRow.add(applyInterestButton);

        employeePanel.add(new JLabel("Customer ID:"));
        employeePanel.add(deleteCustomerIdField);
        employeePanel.add(deleteCustomerButton);
        employeePanel.setVisible(false);

        JPanel northContainer = new JPanel(new BorderLayout(6, 6));
        northContainer.add(topBar, BorderLayout.NORTH);
        northContainer.add(summaryPanel, BorderLayout.CENTER);

        JPanel controlsContainer = new JPanel(new BorderLayout(4, 4));
        controlsContainer.add(actionRow, BorderLayout.NORTH);
        controlsContainer.add(employeePanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.add(controlsContainer, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(historyList), BorderLayout.CENTER);

        root.add(northContainer, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(statusLabel, BorderLayout.SOUTH);

        setContentPane(root);
        wireListeners();
    }

    private void wireListeners() {
        accountCombo.addActionListener(e -> {
            if (onAccountChanged != null) {
                onAccountChanged.run();
            }
        });

        depositButton.addActionListener(e -> {
            if (onDeposit != null) {
                onDeposit.accept(getSelectedAccount(), amountField.getText());
            }
        });

        withdrawButton.addActionListener(e -> {
            if (onWithdraw != null) {
                onWithdraw.accept(getSelectedAccount(), amountField.getText());
            }
        });

        applyInterestButton.addActionListener(e -> {
            if (onApplyInterest != null) {
                onApplyInterest.run();
            }
        });

        deleteCustomerButton.addActionListener(e -> {
            if (onDeleteCustomer != null) {
                onDeleteCustomer.accept(deleteCustomerIdField.getText());
            }
        });

        logoutButton.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });
    }

    public void setEmployeeMode(boolean isEmployee) {
        employeePanel.setVisible(isEmployee);
        deleteCustomerButton.setVisible(isEmployee);
        revalidate();
        repaint();
    }

    public void setCustomerGreeting(String greeting) {
        greetingLabel.setText("Welcome, " + greeting);
    }

    public void setAccounts(List<String> accounts) {
        accountModel.removeAllElements();
        if (accounts != null) {
            for (String item : accounts) {
                accountModel.addElement(item);
            }
        }
    }

    public String getSelectedAccount() {
        Object selected = accountCombo.getSelectedItem();
        return selected == null ? null : selected.toString();
    }

    public void updateAccountDisplay(String balanceText, String detailsText) {
        balanceLabel.setText(balanceText);
        detailsLabel.setText(detailsText);
    }

    public void setTransactionHistory(List<String> lines) {
        historyModel.clear();
        if (lines != null) {
            for (String line : lines) {
                historyModel.addElement(line);
            }
        }
    }

    public void clearAmountInput() {
        amountField.setText("");
    }

    public void setStatusMessage(String message, boolean isError) {
        statusLabel.setText(message == null || message.isBlank() ? " " : message);
        statusLabel.setForeground(isError ? Color.RED : new Color(0, 120, 40));
    }

    public void setOnAccountChanged(Runnable listener) {
        this.onAccountChanged = listener;
    }

    public void setOnDeposit(AmountAction listener) {
        this.onDeposit = listener;
    }

    public void setOnWithdraw(AmountAction listener) {
        this.onWithdraw = listener;
    }

    public void setOnApplyInterest(Runnable listener) {
        this.onApplyInterest = listener;
    }

    public void setOnDeleteCustomer(CustomerDeleteAction listener) {
        this.onDeleteCustomer = listener;
    }

    public void setOnLogout(Runnable listener) {
        this.onLogout = listener;
    }
}