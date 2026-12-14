package ca.hccis.clubdues.bo;

import ca.hccis.clubdues.jpa.entity.Member;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

/**
 * Unit tests for MemberBO calculation and business validation rules.
 *
 * @author Sybil
 * @since 20261213
 */
class MemberBOTest {

    @Test
    void calculateBalance_standardValues() {
        Member member = new Member();
        member.setMonthlyDuesRate(20.0);
        member.setMonthsActive(10);
        member.setMonthsPaid(8);
        member.setMissedMeetings(2);

        // Formula: (10 * 20.0) - (8 * 20.0) + (10.0 * 2) = 60.0
        double actual = MemberBO.calculateBalance(member);

        Assertions.assertEquals(60.0, actual);
        Assertions.assertEquals(60.0, member.getActualBalance());
    }

    @Test
    void calculateBalance_zeroValuesReturnsZero() {
        Member member = new Member();
        member.setMonthlyDuesRate(0.0);
        member.setMonthsActive(0);
        member.setMonthsPaid(0);
        member.setMissedMeetings(0);

        double actual = MemberBO.calculateBalance(member);

        Assertions.assertEquals(0.0, actual);
        Assertions.assertEquals(0.0, member.getActualBalance());
    }

    @Test
    void calculateBalance_mixedValues() {
        Member member = new Member();
        member.setMonthlyDuesRate(25.0);
        member.setMonthsActive(6);
        member.setMonthsPaid(4);
        member.setMissedMeetings(3);

        double expected = (6 * 25.0) - (4 * 25.0) + (10.0 * 3); // 80.0
        double actual = MemberBO.calculateBalance(member);

        Assertions.assertEquals(expected, actual);
        Assertions.assertEquals(expected, member.getActualBalance());
    }

    @Test
    void validateBusinessRules_monthsPaidExceedsMonthsActive_returnsError() {
        Member member = new Member();
        member.setMemberName("Test Member");
        member.setJoinDate("2026-01-10");
        member.setMonthlyDuesRate(25.0);
        member.setMonthsActive(4);
        member.setMonthsPaid(6);
        member.setMissedMeetings(0);

        List<String> errors = MemberBO.validateBusinessRules(member);

        Assertions.assertFalse(errors.isEmpty());
        Assertions.assertTrue(errors.get(0).contains("Months paid"));
    }

    @Test
    void validateBusinessRules_futureJoinDate_returnsError() {
        Member member = new Member();
        member.setMemberName("Future Member");
        member.setJoinDate(LocalDate.now().plusDays(10).toString());
        member.setMonthlyDuesRate(25.0);
        member.setMonthsActive(1);
        member.setMonthsPaid(1);
        member.setMissedMeetings(0);

        List<String> errors = MemberBO.validateBusinessRules(member);

        Assertions.assertFalse(errors.isEmpty());
        Assertions.assertTrue(errors.get(0).contains("future"));
    }
}