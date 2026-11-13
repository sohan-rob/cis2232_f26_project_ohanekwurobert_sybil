package ca.hccis.clubdues.graphql;

import ca.hccis.clubdues.jpa.entity.Member;

/**
 * Input DTO for GraphQL Member mutations.
 *
 * @author Sybil
 * @since 20261023
 */
public class MemberInput {

    private String memberName;
    private String joinDate;
    private Double monthlyDuesRate;
    private Integer monthsActive;
    private Integer monthsPaid;
    private Integer missedMeetings;

    /**
     * Converts this input DTO into the JPA Member entity.
     *
     * @return JPA Member entity
     */
    public Member toEntity() {
        Member member = new Member();
        member.setMemberName(this.memberName);
        member.setJoinDate(this.joinDate);
        member.setMonthlyDuesRate(this.monthlyDuesRate);
        member.setMonthsActive(this.monthsActive);
        member.setMonthsPaid(this.monthsPaid);
        member.setMissedMeetings(this.missedMeetings);
        return member;
    }

    // Getters and Setters
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }

    public Double getMonthlyDuesRate() { return monthlyDuesRate; }
    public void setMonthlyDuesRate(Double monthlyDuesRate) { this.monthlyDuesRate = monthlyDuesRate; }

    public Integer getMonthsActive() { return monthsActive; }
    public void setMonthsActive(Integer monthsActive) { this.monthsActive = monthsActive; }

    public Integer getMonthsPaid() { return monthsPaid; }
    public void setMonthsPaid(Integer monthsPaid) { this.monthsPaid = monthsPaid; }

    public Integer getMissedMeetings() { return missedMeetings; }
    public void setMissedMeetings(Integer missedMeetings) { this.missedMeetings = missedMeetings; }
}