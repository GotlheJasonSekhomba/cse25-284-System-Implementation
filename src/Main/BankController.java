import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BankController {
    private final List<User> users = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Account> allAccounts = new ArrayList<>();
    private User currentUser;

    public BankController() {
        users.add(new BankEmployee("staff@karlosbank.bw", "staff123", "EMP-001", "Bank Teller"));
        users.add(new BankEmployee("thabo.staff@karlosbank.bw", "thabo123", "EMP-002", "Senior Teller"));
        users.add(new BankEmployee("lesego.staff@karlosbank.bw", "lesego123", "EMP-003", "Branch Officer"));

        Customer demoCustomer = registerCustomer(
            "Gotlhe", "Sekhomba", "Gaborone", "+26770000000", "gotlhe@karlosbank.bw", "pass123"
        );
        openSavingsAccount(demoCustomer, "SAV-1001", 1500.00, "Gaborone Main");
        openChequeAccount(demoCustomer, "CHQ-2001", 2500.00, "Gaborone Main", "Karlos Corp", "CBD Gaborone");
        openInvestmentAccount(demoCustomer, "INV-3001", 5000.00, "Gaborone Main");
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        String target = username.trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(target) && u.authenticate(password)) {
                currentUser = u;
                return u;
            }
        }
        throw new IllegalArgumentException("Invalid username or password.");
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isCurrentUserEmployee() {
        return currentUser != null && currentUser.isEmployee();
    }

    public Customer registerCustomer(String firstName, String surname, String address,
                                     String phone, String email, String password) {
        if (firstName == null || firstName.isBlank() || surname == null || surname.isBlank()) {
            throw new IllegalArgumentException("First name and surname are required.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email (login username) is required.");
        }
        String cleanEmail = email.trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(cleanEmail)) {
                throw new IllegalArgumentException("A user with this email already exists.");
            }
        }
        String id = String.format("CUST-%03d", customers.size() + 1);
        String pass = (password == null || password.isBlank()) ? "1234" : password;
        Customer customer = new Customer(
            id,
            firstName.trim(),
            surname.trim(),
            address == null ? "" : address.trim(),
            phone == null ? "" : phone.trim(),
            cleanEmail
        );
        customers.add(customer);
        users.add(customer);
        return customer;
    }

    public Customer findCustomerById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return null;
        }
        String target = customerId.trim();
        for (Customer c : customers) {
            if (c.getCustomerId().equalsIgnoreCase(target)) {
                return c;
            }
        }
        return null;
    }

    public void deleteCustomer(String customerId) {
        if (!isCurrentUserEmployee()) {
            throw new SecurityException("Access denied: Only bank employees can delete customers.");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Please select or enter a customer ID.");
        }
        Customer target = findCustomerById(customerId);
        if (target == null) {
            throw new IllegalArgumentException("Customer not found: " + customerId.trim());
        }
        for (Account acc : target.getAccounts()) {
            if (Math.abs(acc.getBalance()) > 0.0001) {
                throw new IllegalStateException(
                    "Cannot delete customer while account " + acc.getAccountNumber()
                    + " still has a balance of BWP " + String.format("%.2f", acc.getBalance()) + "."
                );
            }
        }
        allAccounts.removeAll(target.getAccounts());
        users.removeIf(u -> u == target);
        customers.remove(target);
    }

    public SavingsAccount openSavingsAccount(Customer customer, String accNo, double initialDeposit, String branch) {
        SavingsAccount acc = new SavingsAccount(accNo, initialDeposit, branch, customer);
        customer.addAccount(acc);
        allAccounts.add(acc);
        return acc;
    }

    public InvestmentAccount openInvestmentAccount(Customer customer, String accNo, double initialDeposit, String branch) {
        InvestmentAccount acc = new InvestmentAccount(accNo, initialDeposit, branch, customer);
        customer.addAccount(acc);
        allAccounts.add(acc);
        return acc;
    }

    public ChequeAccount openChequeAccount(Customer customer, String accNo, double initialDeposit,
                                           String branch, String employerName, String employerAddress) {
        ChequeAccount acc = new ChequeAccount(accNo, initialDeposit, branch, customer, employerName, employerAddress);
        customer.addAccount(acc);
        allAccounts.add(acc);
        return acc;
    }

    public void deposit(Account account, double amount) {
        account.deposit(amount);
    }

    public void withdraw(Account account, double amount) {
        account.withdraw(amount);
    }

    public void applyAllMonthlyInterest() {
        for (Account acc : allAccounts) {
            acc.applyMonthlyInterest();
        }
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public List<Account> getAllAccounts() {
        return Collections.unmodifiableList(allAccounts);
    }
}