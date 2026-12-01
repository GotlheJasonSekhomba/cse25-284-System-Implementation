public class BankEmployee extends User {
    private final String employeeId;
    private final String fullName;

    public BankEmployee(String username, String password, String employeeId, String fullName) {
        super(username, password, "EMPLOYEE");
        this.employeeId = employeeId;
        this.fullName = fullName;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getFullName() {
        return fullName;
    }
}