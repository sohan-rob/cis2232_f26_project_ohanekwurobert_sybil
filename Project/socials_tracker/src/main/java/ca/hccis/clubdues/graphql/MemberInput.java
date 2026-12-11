package ca.hccis.clubdues.graphql;

import ca.hccis.clubdues.jpa.entity.Member;

/**
 * Input class used to receive club member information
 * through GraphQL queries and mutations.
 *
 * @author Sybil
 */
public class MemberInput {

    public String memberName;
    public String joinDate;
    public Double monthlyDuesRate;
    public Integer monthsActive;
    public Integer monthsPaid;
    public Integer missedMeetings;
    public Double actualBalance;

    /**
     * Converts this input object into a Member JPA entity.
     *
     * @return Member entity populated with the input values
     */
    public Member toEntity() {
        Member e = new Member();

        if (this.memberName != null) {
            e.setMemberName(this.memberName);
        }
        if (this.joinDate != null) {
            e.setJoinDate(this.joinDate);
        }
        if (this.monthlyDuesRate != null) {
            e.setMonthlyDuesRate(this.monthlyDuesRate);
        }
        if (this.monthsActive != null) {
            e.setMonthsActive(this.monthsActive);
        }
        if (this.monthsPaid != null) {
            e.setMonthsPaid(this.monthsPaid);
        }
        if (this.missedMeetings != null) {
            e.setMissedMeetings(this.missedMeetings);
        }
        if (this.actualBalance != null) {
            e.setActualBalance(this.actualBalance);
        }

        // actualBalance can also be computed via MemberBO.calculateBalance(e) before save
        return e;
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
    }

    public Integer getMonthsActive() {
        return monthsActive;
    }

    public void setMonthsActive(Integer monthsActive) {
        this.monthsActive = monthsActive;
    }

    public Integer getMonthsPaid() {
        return monthsPaid;
    }

    public void setMonthsPaid(Integer monthsPaid) {
        this.monthsPaid = monthsPaid;
    }

    public Integer getMissedMeetings() {
        return missedMeetings;
    }

    public void setMissedMeetings(Integer missedMeetings) {
        this.missedMeetings = missedMeetings;
    }

    public Double getActualBalance() {
        return actualBalance;
    }

    public void setActualBalance(Double actualBalance) {
        this.actualBalance = actualBalance;
    }
}