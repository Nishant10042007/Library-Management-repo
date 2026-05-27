import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LibraryService {

    private List<Book> books;
    private List<Member> members;
    private List<Transaction> transactions;

    private int bookCounter;
    private int memberCounter;
    private int transactionCounter;

    // ─── Constructor: Load persisted data ────────────────────────────────────
    public LibraryService() {
        books        = FileHandler.loadBooks();
        members      = FileHandler.loadMembers();
        transactions = FileHandler.loadTransactions();

        int[] counters = FileHandler.loadCounters();
        bookCounter        = counters[0];
        memberCounter      = counters[1];
        transactionCounter = counters[2];
    }

    // ─── Save all data to files ───────────────────────────────────────────────
    public void saveAll() {
        FileHandler.saveBooks(books);
        FileHandler.saveMembers(members);
        FileHandler.saveTransactions(transactions);
        FileHandler.saveCounters(bookCounter, memberCounter, transactionCounter);
        System.out.println("\n  ✔ All data saved successfully.");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 1 — Add Book
    // ═════════════════════════════════════════════════════════════════════════
    public void addBook(String title, String author, String genre, int copies) {
        if (title.isBlank() || author.isBlank()) {
            System.out.println("  [ERROR] Title and Author cannot be empty.");
            return;
        }
        if (copies <= 0) {
            System.out.println("  [ERROR] Number of copies must be at least 1.");
            return;
        }
        String bookId = String.format("BK%04d", bookCounter++);
        Book book = new Book(bookId, title.trim(), author.trim(), genre.trim(), copies);
        books.add(book);
        System.out.println("\n  ✔ Book added successfully!");
        System.out.println("  " + book);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 2 — View All Books
    // ═════════════════════════════════════════════════════════════════════════
    public void viewAllBooks() {
        if (books.isEmpty()) {
            System.out.println("  No books in the library yet.");
            return;
        }
        printLine(110);
        System.out.printf("  | %-8s | %-30s | %-20s | %-15s | %-11s | %-14s |%n",
                "Book ID", "Title", "Author", "Genre", "Total", "Available");
        printLine(110);
        for (Book b : books) {
            System.out.println("  " + b);
        }
        printLine(110);
        System.out.println("  Total Books: " + books.size());
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 3 — Search Book
    // ═════════════════════════════════════════════════════════════════════════
    public void searchBook(String keyword) {
        String kw = keyword.toLowerCase().trim();
        List<Book> results = books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(kw)
                        || b.getAuthor().toLowerCase().contains(kw)
                        || b.getGenre().toLowerCase().contains(kw)
                        || b.getBookId().toLowerCase().contains(kw))
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            System.out.println("  No books found matching: \"" + keyword + "\"");
        } else {
            System.out.println("\n  Search Results for: \"" + keyword + "\"");
            printLine(110);
            System.out.printf("  | %-8s | %-30s | %-20s | %-15s | %-11s | %-14s |%n",
                    "Book ID", "Title", "Author", "Genre", "Total", "Available");
            printLine(110);
            for (Book b : results) {
                System.out.println("  " + b);
            }
            printLine(110);
            System.out.println("  " + results.size() + " result(s) found.");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 4 — Update Book
    // ═════════════════════════════════════════════════════════════════════════
    public void updateBook(String bookId, String newTitle, String newAuthor, String newGenre, int newCopies) {
        Book book = findBookById(bookId);
        if (book == null) {
            System.out.println("  [ERROR] Book ID \"" + bookId + "\" not found.");
            return;
        }
        if (!newTitle.isBlank())  book.setTitle(newTitle.trim());
        if (!newAuthor.isBlank()) book.setAuthor(newAuthor.trim());
        if (!newGenre.isBlank())  book.setGenre(newGenre.trim());
        if (newCopies > 0) {
            int issued = book.getTotalCopies() - book.getAvailableCopies();
            if (newCopies < issued) {
                System.out.println("  [ERROR] Cannot reduce copies below currently issued count (" + issued + ").");
                return;
            }
            book.setAvailableCopies(newCopies - issued);
            book.setTotalCopies(newCopies);
        }
        System.out.println("\n  ✔ Book updated successfully!");
        System.out.println("  " + book);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 5 — Delete Book
    // ═════════════════════════════════════════════════════════════════════════
    public void deleteBook(String bookId) {
        Book book = findBookById(bookId);
        if (book == null) {
            System.out.println("  [ERROR] Book ID \"" + bookId + "\" not found.");
            return;
        }
        boolean hasActiveIssue = transactions.stream()
                .anyMatch(t -> t.getBookId().equals(bookId) && !t.isReturned());
        if (hasActiveIssue) {
            System.out.println("  [ERROR] Cannot delete book — it has active issued copies.");
            return;
        }
        books.remove(book);
        System.out.println("  ✔ Book \"" + book.getTitle() + "\" (ID: " + bookId + ") deleted successfully.");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 6 — Register Member
    // ═════════════════════════════════════════════════════════════════════════
    public void registerMember(String name, String email, String phone) {
        if (name.isBlank() || email.isBlank()) {
            System.out.println("  [ERROR] Name and Email cannot be empty.");
            return;
        }
        boolean emailExists = members.stream()
                .anyMatch(m -> m.getEmail().equalsIgnoreCase(email.trim()));
        if (emailExists) {
            System.out.println("  [ERROR] A member with this email already exists.");
            return;
        }
        String memberId = String.format("MB%04d", memberCounter++);
        Member member = new Member(memberId, name.trim(), email.trim(), phone.trim(), LocalDate.now().toString());
        members.add(member);
        System.out.println("\n  ✔ Member registered successfully!");
        System.out.println("  " + member);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 7 — View Members
    // ═════════════════════════════════════════════════════════════════════════
    public void viewAllMembers() {
        if (members.isEmpty()) {
            System.out.println("  No members registered yet.");
            return;
        }
        printLine(110);
        System.out.printf("  | %-8s | %-20s | %-25s | %-12s | %-18s |%n",
                "Member ID", "Name", "Email", "Phone", "Membership Date");
        printLine(110);
        for (Member m : members) {
            System.out.println("  " + m);
        }
        printLine(110);
        System.out.println("  Total Members: " + members.size());
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 8 — Issue Book
    // ═════════════════════════════════════════════════════════════════════════
    public void issueBook(String memberId, String bookId) {
        Member member = findMemberById(memberId);
        if (member == null) {
            System.out.println("  [ERROR] Member ID \"" + memberId + "\" not found.");
            return;
        }
        Book book = findBookById(bookId);
        if (book == null) {
            System.out.println("  [ERROR] Book ID \"" + bookId + "\" not found.");
            return;
        }
        if (!book.isAvailable()) {
            System.out.println("  [ERROR] No copies available for \"" + book.getTitle() + "\".");
            return;
        }
        // Check if member already has this book issued
        boolean alreadyIssued = transactions.stream()
                .anyMatch(t -> t.getMemberId().equals(memberId)
                        && t.getBookId().equals(bookId)
                        && !t.isReturned());
        if (alreadyIssued) {
            System.out.println("  [ERROR] Member already has this book issued.");
            return;
        }

        String txnId = String.format("TXN%05d", transactionCounter++);
        String today = LocalDate.now().toString();
        Transaction txn = new Transaction(txnId, memberId, bookId, today);
        transactions.add(txn);

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        System.out.println("\n  ✔ Book issued successfully!");
        System.out.printf("  Transaction ID : %s%n", txnId);
        System.out.printf("  Member         : %s (%s)%n", member.getName(), memberId);
        System.out.printf("  Book           : %s (%s)%n", book.getTitle(), bookId);
        System.out.printf("  Issue Date     : %s%n", today);
        System.out.printf("  Due Date       : %s%n", txn.getDueDate());
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 9 — Return Book
    // ═════════════════════════════════════════════════════════════════════════
    public void returnBook(String transactionId) {
        Transaction txn = findTransactionById(transactionId);
        if (txn == null) {
            System.out.println("  [ERROR] Transaction ID \"" + transactionId + "\" not found.");
            return;
        }
        if (txn.isReturned()) {
            System.out.println("  [ERROR] This book has already been returned.");
            return;
        }

        String today = LocalDate.now().toString();
        double fine = txn.calculateFine();

        txn.setReturnDate(today);
        txn.setReturned(true);
        txn.setFineAmount(fine);

        Book book = findBookById(txn.getBookId());
        if (book != null) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
        }

        Member member = findMemberById(txn.getMemberId());
        System.out.println("\n  ✔ Book returned successfully!");
        System.out.printf("  Transaction ID : %s%n", transactionId);
        if (member != null) System.out.printf("  Member         : %s%n", member.getName());
        if (book   != null) System.out.printf("  Book           : %s%n", book.getTitle());
        System.out.printf("  Return Date    : %s%n", today);

        if (fine > 0) {
            System.out.printf("  ⚠ Fine Due      : Rs. %.2f%n", fine);
        } else {
            System.out.println("  No fine. Returned on time!");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 10 — Fine Calculation
    // ═════════════════════════════════════════════════════════════════════════
    public void calculateFine(String transactionId) {
        Transaction txn = findTransactionById(transactionId);
        if (txn == null) {
            System.out.println("  [ERROR] Transaction ID \"" + transactionId + "\" not found.");
            return;
        }

        double fine = txn.calculateFine();
        Book book = findBookById(txn.getBookId());
        Member member = findMemberById(txn.getMemberId());

        System.out.println("\n  ── Fine Calculation ──────────────────────────────");
        System.out.printf("  Transaction ID : %s%n", transactionId);
        if (member != null) System.out.printf("  Member         : %s (%s)%n", member.getName(), member.getMemberId());
        if (book   != null) System.out.printf("  Book           : %s (%s)%n", book.getTitle(), book.getBookId());
        System.out.printf("  Issue Date     : %s%n", txn.getIssueDate());
        System.out.printf("  Due Date       : %s%n", txn.getDueDate());
        System.out.printf("  Status         : %s%n", txn.isReturned() ? "Returned on " + txn.getReturnDate() : "Not yet returned");

        if (fine > 0) {
            System.out.printf("  Fine Rate      : Rs. 2.00 per day%n");
            System.out.printf("  ⚠ Total Fine   : Rs. %.2f%n", fine);
        } else {
            System.out.println("  Fine           : Rs. 0.00 (No overdue)");
        }
        System.out.println("  ─────────────────────────────────────────────────");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // FEATURE 11 — View Issued Books / Transaction History
    // ═════════════════════════════════════════════════════════════════════════
    public void viewTransactionHistory(String filter) {
        // filter: "all", "active", "returned"
        List<Transaction> filtered;
        switch (filter.toLowerCase()) {
            case "active":
                filtered = transactions.stream().filter(t -> !t.isReturned()).collect(Collectors.toList());
                break;
            case "returned":
                filtered = transactions.stream().filter(Transaction::isReturned).collect(Collectors.toList());
                break;
            default:
                filtered = new ArrayList<>(transactions);
        }

        if (filtered.isEmpty()) {
            System.out.println("  No transactions found.");
            return;
        }

        System.out.println("\n  Transaction History [" + filter.toUpperCase() + "]");
        printLine(120);
        System.out.printf("  | %-12s | %-9s | %-8s | %-12s | %-12s | %-10s | %-10s |%n",
                "Txn ID", "Member ID", "Book ID", "Issue Date", "Due Date", "Status", "Fine (Rs)");
        printLine(120);
        for (Transaction t : filtered) {
            String status = t.isReturned() ? "Returned" : "Active";
            double fine = t.isReturned() ? t.getFineAmount() : t.calculateFine();
            System.out.printf("  | %-12s | %-9s | %-8s | %-12s | %-12s | %-10s | %-10s |%n",
                    t.getTransactionId(), t.getMemberId(), t.getBookId(),
                    t.getIssueDate(), t.getDueDate(), status,
                    fine > 0 ? String.format("%.2f", fine) : "-");
        }
        printLine(120);
        System.out.println("  Total: " + filtered.size() + " record(s).");
    }

    // ─── Helper: Find by ID ──────────────────────────────────────────────────
    public Book findBookById(String bookId) {
        return books.stream().filter(b -> b.getBookId().equalsIgnoreCase(bookId)).findFirst().orElse(null);
    }

    public Member findMemberById(String memberId) {
        return members.stream().filter(m -> m.getMemberId().equalsIgnoreCase(memberId)).findFirst().orElse(null);
    }

    public Transaction findTransactionById(String txnId) {
        return transactions.stream().filter(t -> t.getTransactionId().equalsIgnoreCase(txnId)).findFirst().orElse(null);
    }

    private void printLine(int len) {
        System.out.println("  " + "─".repeat(len));
    }

    // ─── Stats summary ───────────────────────────────────────────────────────
    public void showStats() {
        long activeIssues = transactions.stream().filter(t -> !t.isReturned()).count();
        long overdueBooks = transactions.stream()
                .filter(t -> !t.isReturned() && t.calculateFine() > 0).count();
        System.out.println("  Books in Library : " + books.size());
        System.out.println("  Registered Members: " + members.size());
        System.out.println("  Active Issues    : " + activeIssues);
        System.out.println("  Overdue Books    : " + overdueBooks);
    }
}
