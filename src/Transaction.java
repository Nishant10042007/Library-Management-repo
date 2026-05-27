import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final double FINE_PER_DAY = 2.0; // Rs. 2 per day
    private static final int MAX_DAYS = 0;          // 14-day lending period

    private String transactionId;
    private String memberId;
    private String bookId;
    private String issueDate;
    private String returnDate;       // null if not yet returned
    private boolean returned;
    private double fineAmount;

    public Transaction(String transactionId, String memberId, String bookId, String issueDate) {
        this.transactionId = transactionId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.returnDate = null;
        this.returned = false;
        this.fineAmount = 0.0;
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getMemberId()      { return memberId; }
    public String getBookId()        { return bookId; }
    public String getIssueDate()     { return issueDate; }
    public String getReturnDate()    { return returnDate; }
    public boolean isReturned()      { return returned; }
    public double getFineAmount()    { return fineAmount; }

    // Setters
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }
    public void setReturned(boolean returned)    { this.returned = returned; }
    public void setFineAmount(double fine)       { this.fineAmount = fine; }

    /**
     * Calculates fine based on today's date (or return date if already returned).
     */
    public double calculateFine() {
        LocalDate issue = LocalDate.parse(issueDate);
        LocalDate checkDate = returned ? LocalDate.parse(returnDate) : LocalDate.now();
        long daysHeld = ChronoUnit.DAYS.between(issue, checkDate);
        long overdueDays = daysHeld - MAX_DAYS;
        return overdueDays > 0 ? overdueDays * FINE_PER_DAY : 0.0;
    }

    public int getDueAfterDays() {
        return MAX_DAYS;
    }

    public String getDueDate() {
        return LocalDate.parse(issueDate).plusDays(MAX_DAYS).toString();
    }

    @Override
    public String toString() {
        String status = returned
                ? "Returned on " + returnDate + (fineAmount > 0 ? " | Fine: Rs." + fineAmount : " | No Fine")
                : "Issued (Due: " + getDueDate() + ")";
        return String.format("| %-12s | Member: %-8s | Book: %-8s | Issued: %-12s | %s |",
                transactionId, memberId, bookId, issueDate, status);
    }
}
