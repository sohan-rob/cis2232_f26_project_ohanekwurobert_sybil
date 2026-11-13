package ca.hccis.clubdues.entity;

/**
 * Business Entity class to hold member attributes and handle balance calculations.
 * Used by JDBC DAO and Business Logic layers.
 *
 * @author Sybil
 * @since 20261023
 */
public class Member {

    private int id;
    private String memberName;
    private String joinDate;
    private double monthlyDuesRate;
    private int monthsActive;
    private int monthsPaid;
    private int missedMeetings;
    private double actualBalance;

    public Member() {
    }

    /**
     * Calculates and updates the member's actual balance based on active months,
     * paid months, dues rate, and missed meetings.
     * Formula: (monthsActive x monthlyDuesRate) - (monthsPaid x monthlyDuesRate) + ($10 x missedMeetings)
     */
    public void calculateBalance() {
        this.actualBalance = (this.monthsActive * this.monthlyDuesRate)
                - (this.monthsPaid * this.monthlyDuesRate)
                + (10.0 * this.missedMeetings);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }

    public double getMonthlyDuesRate() { return monthlyDuesRate; }
    public void setMonthlyDuesRate(double monthlyDuesRate) {
        this.monthlyDuesRate = monthlyDuesRate;
        calculateBalance();
    }

    public int getMonthsActive() { return monthsActive; }
    public void setMonthsActive(int monthsActive) {
        this.monthsActive = monthsActive;
        calculateBalance();
    }

    public int getMonthsPaid() { return monthsPaid; }
    public void setMonthsPaid(int monthsPaid) {
        this.monthsPaid = monthsPaid;
        calculateBalance();
    }

    public int getMissedMeetings() { return missedMeetings; }
    public void setMissedMeetings(int missedMeetings) {
        this.missedMeetings = missedMeetings;
        calculateBalance();
    }

    public double getActualBalance() { return actualBalance; }
    public void setActualBalance(double actualBalance) { this.actualBalance = actualBalance; }
}