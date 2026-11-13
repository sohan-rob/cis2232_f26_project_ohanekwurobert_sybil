package ca.hccis.clubdues.entity;

import ca.hccis.clubdues.jpa.entity.Member;

import java.util.ArrayList;
import java.util.List;

/**
 * ReportInput DTO to handle parameters and results for the Outstanding Balances Report.
 *
 * @author Sybil
 * @since 20261023
 */
public class ReportInput {

    private Double minimumBalance;
    private int memberCount;
    private double totalOwed;
    private List<Member> members;

    public ReportInput() {
        this.memberCount = 0;
        this.totalOwed = 0.0;
        this.members = new ArrayList<>();
    }

    public Double getMinimumBalance() {
        return minimumBalance;
    }

    public void setMinimumBalance(Double minimumBalance) {
        this.minimumBalance = minimumBalance;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public double getTotalOwed() {
        return totalOwed;
    }

    public void setTotalOwed(double totalOwed) {
        this.totalOwed = totalOwed;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members;
    }
}