import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private List<User> users;

    public AuthService() {
        users = new ArrayList<>();
        // Default admin
        users.add(new User("admin", "admin123", Role.ADMIN));
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public boolean registerStudent(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                return false; // User already exists
            }
        }
        users.add(new User(username, password, Role.STUDENT));
        return true;
    }
}
