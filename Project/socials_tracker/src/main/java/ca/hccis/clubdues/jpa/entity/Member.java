package ca.hccis.clubdues.jpa.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "Member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(min = 1, max = 50, message = "Member name must be between 1 and 50 characters")
    @NotNull(message = "Member name is required")
    @Column(name = "memberName", nullable = false, length = 50)
    private String memberName;

    @Size(max = 10, message = "Join date must be in yyyy-MM-dd format")
    @NotNull(message = "Join date is required")
    @Column(name = "joinDate", nullable = false, length = 10)
    private String joinDate;

    @NotNull(message = "Monthly dues rate is required")
    @Column(name = "monthlyDuesRate")
    private Double monthlyDuesRate;

    @NotNull(message = "Months active is required")
    @Column(name = "monthsActive")
    private Integer monthsActive;

    @NotNull(message = "Months paid is required")
    @Column(name = "monthsPaid")
    private Integer monthsPaid;

    @NotNull(message = "Missed meetings count is required")
    @Column(name = "missedMeetings")
    private Integer missedMeetings;

    @Column(name = "actualBalance")
    private Double actualBalance;

    public Member() {
        this.monthlyDuesRate = 0.0;
        this.monthsActive = 0;
        this.monthsPaid = 0;
        this.missedMeetings = 0;
        this.actualBalance = 0.0;
    }

    @PrePersist
    @PreUpdate
    public void calculateBalance() {
        if (this.monthsActive != null && this.monthlyDuesRate != null &&
                this.monthsPaid != null && this.missedMeetings != null) {
            this.actualBalance = (this.monthsActive * this.monthlyDuesRate)
                    - (this.monthsPaid * this.monthlyDuesRate)
                    + (10.0 * this.missedMeetings);
        } else {
            this.actualBalance = 0.0;
        }
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }

    public Double getMonthlyDuesRate() { return monthlyDuesRate; }
    public void setMonthlyDuesRate(Double monthlyDuesRate) { this.monthlyDuesRate = monthlyDuesRate; calculateBalance(); }

    public Integer getMonthsActive() { return monthsActive; }
    public void setMonthsActive(Integer monthsActive) { this.monthsActive = monthsActive; calculateBalance(); }

    public Integer getMonthsPaid() { return monthsPaid; }
    public void setMonthsPaid(Integer monthsPaid) { this.monthsPaid = monthsPaid; calculateBalance(); }

    public Integer getMissedMeetings() { return missedMeetings; }
    public void setMissedMeetings(Integer missedMeetings) { this.missedMeetings = missedMeetings; calculateBalance(); }

    public Double getActualBalance() { return actualBalance; }
    public void setActualBalance(Double actualBalance) { this.actualBalance = actualBalance; }
}