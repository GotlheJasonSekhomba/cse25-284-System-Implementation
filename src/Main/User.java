public class User {
    private final String username;
    private final String password;
    private final String role; // "EMPLOYEE" or "CUSTOMER" should be inputted

    public User(String username, String password, String role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role is required.");
        }
        this.username = username.trim();
        this.password = password;
        this.role = role.trim().toUpperCase();
    }

    public boolean authenticate(String inputUsername, String inputPassword) {
        if (inputUsername == null || inputPassword == null) {
            return false;
        }
        return username.equalsIgnoreCase(inputUsername.trim()) && password.equals(inputPassword);
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isEmployee() {
        return "EMPLOYEE".equals(role);
    }
}