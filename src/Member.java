import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String memberId;
    private String name;
    private String email;
    private String phone;
    private String membershipDate;

    public Member(String memberId, String name, String email, String phone, String membershipDate) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membershipDate = membershipDate;
    }

    // Getters
    public String getMemberId()        { return memberId; }
    public String getName()            { return name; }
    public String getEmail()           { return email; }
    public String getPhone()           { return phone; }
    public String getMembershipDate()  { return membershipDate; }

    // Setters
    public void setName(String name)    { this.name = name; }
    public void setEmail(String email)  { this.email = email; }
    public void setPhone(String phone)  { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("| %-8s | %-20s | %-25s | %-12s | Joined: %-12s |",
                memberId, name, email, phone, membershipDate);
    }
}
