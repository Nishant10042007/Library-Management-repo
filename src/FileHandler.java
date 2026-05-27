import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private static final String BOOKS_FILE       = "data/books.dat";
    private static final String MEMBERS_FILE     = "data/members.dat";
    private static final String TRANSACTIONS_FILE = "data/transactions.dat";
    private static final String COUNTER_FILE     = "data/counters.dat";

    // ─── Ensure data directory exists ──────────────────────────────────────────
    public static void ensureDataDirectory() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // ─── Generic Save ───────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private static <T> void saveList(List<T> list, String filename) {
        ensureDataDirectory();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save to " + filename + ": " + e.getMessage());
        }
    }

    // ─── Generic Load ───────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String filename) {
        File f = new File(filename);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("  [ERROR] Could not load from " + filename + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ─── Books ──────────────────────────────────────────────────────────────────
    public static void saveBooks(List<Book> books) {
        saveList(books, BOOKS_FILE);
    }

    public static List<Book> loadBooks() {
        return loadList(BOOKS_FILE);
    }

    // ─── Members ────────────────────────────────────────────────────────────────
    public static void saveMembers(List<Member> members) {
        saveList(members, MEMBERS_FILE);
    }

    public static List<Member> loadMembers() {
        return loadList(MEMBERS_FILE);
    }

    // ─── Transactions ────────────────────────────────────────────────────────────
    public static void saveTransactions(List<Transaction> transactions) {
        saveList(transactions, TRANSACTIONS_FILE);
    }

    public static List<Transaction> loadTransactions() {
        return loadList(TRANSACTIONS_FILE);
    }

    // ─── Counters (ID auto-increment) ───────────────────────────────────────────
    public static void saveCounters(int bookCount, int memberCount, int transactionCount) {
        ensureDataDirectory();
        try (PrintWriter pw = new PrintWriter(new FileWriter(COUNTER_FILE))) {
            pw.println(bookCount);
            pw.println(memberCount);
            pw.println(transactionCount);
        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save counters: " + e.getMessage());
        }
    }

    public static int[] loadCounters() {
        int[] counters = {1, 1, 1};
        File f = new File(COUNTER_FILE);
        if (!f.exists()) return counters;
        try (BufferedReader br = new BufferedReader(new FileReader(COUNTER_FILE))) {
            counters[0] = Integer.parseInt(br.readLine().trim());
            counters[1] = Integer.parseInt(br.readLine().trim());
            counters[2] = Integer.parseInt(br.readLine().trim());
        } catch (IOException | NumberFormatException e) {
            System.out.println("  [WARN] Could not read counters, starting fresh.");
        }
        return counters;
    }
}
