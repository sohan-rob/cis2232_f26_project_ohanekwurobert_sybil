package ca.hccis.clubdues.bo;

import ca.hccis.clubdues.jpa.entity.Member;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MemberBOTest {

    @Test
    void calculateBalance_standardValues() {
        Member member = new Member();
        member.setMonthlyDuesRate(20.0);
        member.setMonthsActive(10);
        member.setMonthsPaid(8);
        member.setMissedMeetings(2);

        // Formula: (monthsActive x monthlyDuesRate) - (monthsPaid x monthlyDuesRate) + ($10 x missedMeetings)
        // (10 * 20.0) - (8 * 20.0) + (10.0 * 2) = 200 - 160 + 20 = 60.0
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

        double expected = (6 * 25.0) - (4 * 25.0) + (10.0 * 3); // 150 - 100 + 30 = 80.0

        double actual = MemberBO.calculateBalance(member);

        Assertions.assertEquals(expected, actual);
        Assertions.assertEquals(expected, member.getActualBalance());
    }
}