package info.hccis.model.jpa;

import info.hccis.student.util.CisUtility;

public class Member {

    private Integer id;
    private String memberName;
    private String joinDate;
    private Double monthlyDuesRate;
    private Integer monthsActive;
    private Integer monthsPaid;
    private Integer missedMeetings;
    private Double actualBalance;

    public Member() {
        this.joinDate = CisUtility.getCurrentDate("yyyy-MM-dd");
        this.monthlyDuesRate = 0.0;
        this.monthsActive = 0;
        this.monthsPaid = 0;
        this.missedMeetings = 0;
        this.actualBalance = 0.0;
    }

    public void getInformation() {
        this.memberName = CisUtility.getInputString("Enter member name: ");
        this.joinDate = CisUtility.getInputString("Enter join date (yyyy-MM-dd): ");
        this.monthlyDuesRate = CisUtility.getInputDouble("Enter monthly dues rate: ");
        this.monthsActive = CisUtility.getInputInt("Enter months active: ");
        this.monthsPaid = CisUtility.getInputInt("Enter months paid: ");
        this.missedMeetings = CisUtility.getInputInt("Enter missed meetings count: ");
        calculateBalance();
    }

    public void calculateBalance() {
        double rate = (this.monthlyDuesRate != null) ? this.monthlyDuesRate : 0.0;
        int active = (this.monthsActive != null) ? this.monthsActive : 0;
        int paid = (this.monthsPaid != null) ? this.monthsPaid : 0;
        int missed = (this.missedMeetings != null) ? this.missedMeetings : 0;

        this.actualBalance = (active * rate) - (paid * rate) + (10.0 * missed);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(String joinDate) {
        this.joinDate = joinDate;
    }

    public Double getMonthlyDuesRate() {
        return monthlyDuesRate;
    }

    public void setMonthlyDuesRate(Double monthlyDuesRate) {
        this.monthlyDuesRate = monthlyDuesRate;
        calculateBalance();
    }

    public Integer getMonthsActive() {
        return monthsActive;
    }

    public void setMonthsActive(Integer monthsActive) {
        this.monthsActive = monthsActive;
        calculateBalance();
    }

    public Integer getMonthsPaid() {
        return monthsPaid;
    }

    public void setMonthsPaid(Integer monthsPaid) {
        this.monthsPaid = monthsPaid;
        calculateBalance();
    }

    public Integer getMissedMeetings() {
        return missedMeetings;
    }

    public void setMissedMeetings(Integer missedMeetings) {
        this.missedMeetings = missedMeetings;
        calculateBalance();
    }

    public Double getActualBalance() {
        return actualBalance;
    }

    public void setActualBalance(Double actualBalance) {
        this.actualBalance = actualBalance;
    }

    public void display() {
        System.out.println(this.toString());
    }

    @Override
    public String toString() {
        return "\n========== CLUB MEMBER ==========\n" +
                "Member ID:      " + id + "\n" +
                "Member Name:    " + memberName + "\n" +
                "Join Date:      " + joinDate + "\n" +
                "---------------------------------\n" +
                "Dues Rate:      $" + monthlyDuesRate + "\n" +
                "Months Active:  " + monthsActive + "\n" +
                "Months Paid:    " + monthsPaid + "\n" +
                "Missed Mtgs:    " + missedMeetings + "\n" +
                "Actual Balance: $" + actualBalance + "\n" +
                "=================================";
    }
}