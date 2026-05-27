import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final LibraryService service = new LibraryService();
    private static final AuthService authService = new AuthService();

    public static void main(String[] args) {
        FileHandler.ensureDataDirectory();
        showWelcome();

        boolean systemRunning = true;

        while (systemRunning) {
            User loggedInUser = null;
            while (loggedInUser == null) {
                loggedInUser = login();
                if (loggedInUser == null) {
                    System.out.println("  [!] Invalid username or password. Try again.");
                }
            }

            boolean sessionRunning = true;
            while (sessionRunning) {
                showMainMenu(loggedInUser);
                int choice = readInt("  Enter your choice: ");

                switch (choice) {
                    case 1  -> { if (requiresAdmin(loggedInUser)) addBook(); }
                    case 2  -> service.viewAllBooks();
                    case 3  -> searchBook();
                    case 4  -> { if (requiresAdmin(loggedInUser)) updateBook(); }
                    case 5  -> { if (requiresAdmin(loggedInUser)) deleteBook(); }
                    case 6  -> { if (requiresAdmin(loggedInUser)) registerMember(); }
                    case 7  -> { if (requiresAdmin(loggedInUser)) service.viewAllMembers(); }
                    case 8  -> issueBook();
                    case 9  -> returnBook();
                    case 10 -> calculateFine();
                    case 11 -> { if (requiresAdmin(loggedInUser)) viewTransactions(); }
                    case 12 -> { if (requiresAdmin(loggedInUser)) service.saveAll(); }
                    case 13 -> { if (requiresAdmin(loggedInUser)) registerStudentUser(); }
                    case 99 -> {
                        System.out.println("\n  Logging out...");
                        sessionRunning = false;
                    }
                    case 0  -> {
                        service.saveAll();
                        System.out.println("\n  Goodbye! Library data has been saved.\n");
                        sessionRunning = false;
                        systemRunning = false;
                    }
                    default -> System.out.println("  [!] Invalid choice.");
                }

                if (sessionRunning) {
                    System.out.print("\n  Press ENTER to continue...");
                    sc.nextLine();
                }
            }
        }
        sc.close();
    }

    private static User login() {
        System.out.println("\n  ── Login ─────────────────────────");
        String username = readString("  Username: ");
        String password = readString("  Password: ");

        User user = authService.login(username, password);
        if (user != null) {
            System.out.println("\n  [+] Login successful! Welcome, " + user.getUsername() + ".");
        }
        return user;
    }

    private static boolean requiresAdmin(User user) {
        if (user.getRole() != Role.ADMIN) {
            System.out.println("  Access Denied: Admin privileges required.");
            return false;
        }
        return true;
    }

    // ─── Menus ────────────────────────────────────────────────────────────────
    private static void showWelcome() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║        LIBRARY MANAGEMENT SYSTEM             ║");
        System.out.println("  ║            Java Console App                  ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.print("\n  Loading saved data... ");
        service.showStats();
    }

    private static void showMainMenu(User user) {
        System.out.println("\n  ┌─────────────────────────────────┐");
        System.out.println("  │          MAIN MENU              │");
        System.out.println("  ├─────────────────────────────────┤");
        
        if (user.getRole() == Role.ADMIN) {
            System.out.println("  │  BOOK MANAGEMENT                │");
            System.out.println("  │   1.  Add Book                  │");
            System.out.println("  │   2.  View All Books            │");
            System.out.println("  │   3.  Search Book               │");
            System.out.println("  │   4.  Update Book               │");
            System.out.println("  │   5.  Delete Book               │");
            System.out.println("  ├─────────────────────────────────┤");
            System.out.println("  │  MEMBER MANAGEMENT              │");
            System.out.println("  │   6.  Register Member           │");
            System.out.println("  │   7.  View All Members          │");
            System.out.println("  │  13.  Register Student          │");
            System.out.println("  ├─────────────────────────────────┤");
            System.out.println("  │  TRANSACTIONS                   │");
            System.out.println("  │   8.  Issue Book                │");
            System.out.println("  │   9.  Return Book               │");
            System.out.println("  │  10.  Fine Calculation          │");
            System.out.println("  │  11.  Transaction History       │");
            System.out.println("  ├─────────────────────────────────┤");
            System.out.println("  │  12.  Save Data                 │");
        } else {
            System.out.println("  │  BOOK MANAGEMENT                │");
            System.out.println("  │   2.  View All Books            │");
            System.out.println("  │   3.  Search Book               │");
            System.out.println("  ├─────────────────────────────────┤");
            System.out.println("  │  TRANSACTIONS                   │");
            System.out.println("  │   8.  Issue Book                │");
            System.out.println("  │   9.  Return Book               │");
            System.out.println("  │  10.  Fine Calculation          │");
            System.out.println("  ├─────────────────────────────────┤");
        }
        
        System.out.println("  │  99.  Log Out                   │");
        System.out.println("  │   0.  Exit (Auto-Saves)         │");
        System.out.println("  └─────────────────────────────────┘");
    }

    // ─── Feature 13: Register Student (User) ─────────────────────────────────
    private static void registerStudentUser() {
        System.out.println("\n  ── Register Student User ─────────");
        String username = readString("  New Username: ");
        String password = readString("  New Password: ");
        boolean success = authService.registerStudent(username, password);
        if (success) {
            System.out.println("  [+] Student registered successfully!");
        } else {
            System.out.println("  [!] User already exists. Registration failed.");
        }
    }

    // ─── Feature 1: Add Book ─────────────────────────────────────────────────
    private static void addBook() {
        System.out.println("\n  ── Add New Book ──────────────────");
        String title  = readString("  Title       : ");
        String author = readString("  Author      : ");
        String genre  = readString("  Genre       : ");
        int copies    = readInt("  No. Copies  : ");
        service.addBook(title, author, genre, copies);
    }

    // ─── Feature 3: Search Book ───────────────────────────────────────────────
    private static void searchBook() {
        System.out.println("\n  ── Search Book ───────────────────");
        System.out.println("  (Search by Title / Author / Genre / Book ID)");
        String keyword = readString("  Keyword: ");
        service.searchBook(keyword);
    }

    // ─── Feature 4: Update Book ───────────────────────────────────────────────
    private static void updateBook() {
        System.out.println("\n  ── Update Book ───────────────────");
        System.out.println("  (Leave blank to keep existing value)");
        String bookId    = readString("  Book ID     : ");
        String newTitle  = readStringOptional("  New Title   : ");
        String newAuthor = readStringOptional("  New Author  : ");
        String newGenre  = readStringOptional("  New Genre   : ");
        System.out.print("  New Copies (0 = keep) : ");
        int newCopies = readIntSafe();
        service.updateBook(bookId, newTitle, newAuthor, newGenre, newCopies);
    }

    // ─── Feature 5: Delete Book ───────────────────────────────────────────────
    private static void deleteBook() {
        System.out.println("\n  ── Delete Book ───────────────────");
        String bookId = readString("  Book ID to delete: ");
        System.out.print("  Are you sure? (yes/no): ");
        String confirm = sc.nextLine().trim();
        if (confirm.equalsIgnoreCase("yes")) {
            service.deleteBook(bookId);
        } else {
            System.out.println("  Deletion cancelled.");
        }
    }

    // ─── Feature 6: Register Member ──────────────────────────────────────────
    private static void registerMember() {
        System.out.println("\n  ── Register New Member ───────────");
        String name  = readString("  Full Name   : ");
        String email = readString("  Email       : ");
        String phone = readString("  Phone       : ");
        service.registerMember(name, email, phone);
    }

    // ─── Feature 8: Issue Book ────────────────────────────────────────────────
    private static void issueBook() {
        System.out.println("\n  ── Issue Book ────────────────────");
        String memberId = readString("  Member ID   : ");
        String bookId   = readString("  Book ID     : ");
        service.issueBook(memberId, bookId);
    }

    // ─── Feature 9: Return Book ───────────────────────────────────────────────
    private static void returnBook() {
        System.out.println("\n  ── Return Book ───────────────────");
        String txnId = readString("  Transaction ID: ");
        service.returnBook(txnId);
    }

    // ─── Feature 10: Fine Calculation ────────────────────────────────────────
    private static void calculateFine() {
        System.out.println("\n  ── Fine Calculation ──────────────");
        String txnId = readString("  Transaction ID: ");
        service.calculateFine(txnId);
    }

    // ─── Feature 11: View Transactions ───────────────────────────────────────
    private static void viewTransactions() {
        System.out.println("\n  ── Transaction History ───────────");
        System.out.println("  Filter: 1) All  2) Active (Not Returned)  3) Returned");
        int choice = readInt("  Choice (1/2/3): ");
        String filter = switch (choice) {
            case 2  -> "active";
            case 3  -> "returned";
            default -> "all";
        };
        service.viewTransactionHistory(filter);
    }

    // ─── Input Helpers ────────────────────────────────────────────────────────
    private static String readString(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        while (line.isBlank()) {
            System.out.print("  [!] Cannot be empty. " + prompt);
            line = sc.nextLine().trim();
        }
        return line;
    }

    private static String readStringOptional(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a valid number.");
            }
        }
    }

    private static int readIntSafe() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
