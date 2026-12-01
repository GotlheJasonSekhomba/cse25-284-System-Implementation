import java.util.ArrayList;
import java.util.List;

public class BankController {
    private final List<User> users = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Account> allAccounts = new ArrayList<>();
    private User currentUser;
    private int customerCounter = 1;

    public BankController() {
        seedInitialUsers();
    }

    private void seedInitialUsers() {
        users.add(new BankEmployee("EMP-001", "Karlos Staff", "staff@karlosbank.bw", "staff123"));
        users.add(new BankEmployee("EMP-002", "Thabo Molefe", "thabo.staff@karlosbank.bw", "thabo123"));
        users.add(new BankEmployee("EMP-003", "Lesego Kgosi", "lesego.staff@karlosbank.bw", "lesego123"));
    }

    public User login(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || password == null) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        String target = usernameOrEmail.trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(target) && u.authenticate(password)) {
                currentUser = u;
                return u;
            }
        }
        throw new IllegalArgumentException("Invalid credentials.");
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isCurrentUserEmployee() {
        return currentUser != null && "EMPLOYEE".equalsIgnoreCase(currentUser.getRole());
    }

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    public BankEmployee registerEmployee(String employeeId, String fullName, String email, String password) {
        if (!isCurrentUserEmployee()) {
            throw new SecurityException("Only bank employees can add new staff members.");
        }
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        String cleanEmail = email.trim();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(cleanEmail)) {
                throw new IllegalArgumentException("A user with that email already exists.");
            }
        }
        String empId = (employeeId == null || employeeId.isBlank())
                ? String.format("EMP-%03d", users.size() + 1)
                : employeeId.trim();
        String name = (fullName == null || fullName.isBlank()) ? cleanEmail : fullName.trim();

        BankEmployee employee = new BankEmployee(empId, name, cleanEmail, password);
        users.add(employee);
        return employee;
    }

    public Customer registerCustomer(String firstName, String surname, String address,
                                   String phone, String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        String cleanEmail = email.trim();
        for (Customer c : customers) {
            if (c.getEmail().equalsIgnoreCase(cleanEmail)) {
                throw new IllegalArgumentException("Customer with this email already exists.");
            }
        }
        String custId = String.format("CUST-%04d", customerCounter++);
        Customer customer = new Customer(
                custId,
                firstName == null ? "" : firstName.trim(),
                surname == null ? "" : surname.trim(),
                address == null ? "" : address.trim(),
                phone == null ? "" : phone.trim(),
                cleanEmail,
                password
        );
        customers.add(customer);
        users.add(new User(cleanEmail, password, "CUSTOMER"));
        return customer;
    }

    public SavingsAccount openSavingsAccount(Customer customer, String accountNumber, double initialBalance, String branch) {
        SavingsAccount acc = new SavingsAccount(accountNumber, customer, initialBalance, branch);
        customer.addAccount(acc);
        allAccounts.add(acc);
        return acc;
    }

    public InvestmentAccount openInvestmentAccount(Customer customer, String accountNumber, double initialBalance, String branch) {
        InvestmentAccount acc = new InvestmentAccount(accountNumber, customer, initialBalance, branch);
        customer.addAccount(acc);
        allAccounts.add(acc);
        return acc;
    }

    public ChequeAccount openChequeAccount(Customer customer, String accountNumber, double initialBalance,
                                           String branch, String employerName, String employerAddress) {
        ChequeAccount acc = new ChequeAccount(accountNumber, customer, initialBalance, branch, employerName, employerAddress);
        customer.addAccount(acc);
        allAccounts.add(acc);
        return acc;
    }

    public void deposit(Account account, double amount) {
        if (account == null) throw new IllegalArgumentException("Account is required.");
        account.deposit(amount);
    }

    public void withdraw(Account account, double amount) {
        if (account == null) throw new IllegalArgumentException("Account is required.");
        account.withdraw(amount);
    }

    public void applyAllMonthlyInterest() {
        for (Account acc : allAccounts) {
            acc.applyMonthlyInterest();
        }
    }

    public boolean deleteCustomer(String customerId) {
        if (!isCurrentUserEmployee()) {
            throw new SecurityException("Only bank employees can delete customers.");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID is required.");
        }

        Customer target = null;
        for (Customer c : customers) {
            if (c.getCustomerId().equalsIgnoreCase(customerId.trim())) {
                target = c;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }

        for (Account acc : target.getAccounts()) {
            if (Math.abs(acc.getBalance()) > 0.0001) {
                throw new IllegalStateException(
                        "Cannot delete customer: account " + acc.getAccountNumber() + " has a non-zero balance."
                );
            }
        }

        allAccounts.removeAll(target.getAccounts());
        customers.remove(target);
        users.removeIf(u -> u.getUsername().equalsIgnoreCase(target.getEmail()) && "CUSTOMER".equalsIgnoreCase(u.getRole()));
        return true;
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    public int getAccountCount() {
        return allAccounts.size();
    }
}