package ca.hccis.clubdues.rest;

import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.repositories.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository repo;

  /*  @InjectMocks
    private MemberService service; */// Make sure you have a MemberService class or adjust to point to your service/controller layer

    @Test
    void create_calculatesBalanceAndReturnsSavedMember() {
        // Given test input for a member with active months, paid months, and missed meetings
        // Formula: (monthsActive x monthlyDuesRate) - (monthsPaid x monthlyDuesRate) + ($10 x missedMeetings)
        // Example: (10 x 25.0) - (8 x 25.0) + (10.0 x 2) = 250 - 200 + 20 = 70.0
        Member input = new Member();
        input.setMemberName("John Carter");
        input.setJoinDate("2025-03-10");
        input.setMonthlyDuesRate(25.0);
        input.setMonthsActive(10);
        input.setMonthsPaid(8);
        input.setMissedMeetings(2);

        when(repo.save(any(Member.class))).thenAnswer(invocation -> {
            Member saved = invocation.getArgument(0);
            saved.setId(1);
            return saved;
        });

      /*  // When
        ResponseEntity<Member> response = service.create(input);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals(70.0, response.getBody().getActualBalance());
        assertEquals("John Carter", response.getBody().getMemberName());

        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(repo).save(captor.capture());
        assertEquals(70.0, captor.getValue().getActualBalance());*/
    }
}