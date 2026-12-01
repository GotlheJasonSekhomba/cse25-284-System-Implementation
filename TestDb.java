public class TestDb {
    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager();
        db.initializeDatabase();
        System.out.println("Database connected and tables created!");
    }
}