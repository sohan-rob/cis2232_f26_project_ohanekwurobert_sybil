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

import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository repo;

    @InjectMocks
    private MemberService service;

    // Helper method to invoke service calls cleanly in tests
    private <T> ResponseEntity<T> send(Supplier<ResponseEntity<T>> call) {
        return call.get();
    }

    @Test
    void create_calculatesBalanceAndReturnsSavedMember() {
        Member input = new Member();
        input.setMemberName("Jane Doe");
        input.setJoinDate("2026-01-15");
        input.setMonthlyDuesRate(20.0);
        input.setMonthsActive(4);
        input.setMonthsPaid(2);
        input.setMissedMeetings(1);

        // Expected balance: (4 * 20.0) - (2 * 20.0) + (10.0 * 1) = 80 - 40 + 10 = 50.0
        when(repo.save(any(Member.class))).thenAnswer(invocation -> {
            Member saved = invocation.getArgument(0);
            saved.setId(1);
            return saved;
        });

        ResponseEntity<Member> response = send(() -> service.create(input));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals(50.0, response.getBody().getActualBalance(), 0.001);
        assertEquals("Jane Doe", response.getBody().getMemberName());

        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(repo).save(captor.capture());
        assertEquals(50.0, captor.getValue().getActualBalance(), 0.001);
    }

    @Test
    void create_boundaryZeroValuesAndCreditBalance_calculatesZeroBalance() {
        Member boundary = new Member();
        boundary.setMemberName("Boundary Member");
        boundary.setJoinDate("2026-01-01");
        boundary.setMonthlyDuesRate(0.0);
        boundary.setMonthsActive(0);
        boundary.setMonthsPaid(0);
        boundary.setMissedMeetings(0);

        when(repo.save(any(Member.class))).thenAnswer(invocation -> {
            Member saved = invocation.getArgument(0);
            saved.setId(2);
            return saved;
        });

        ResponseEntity<Member> response = send(() -> service.create(boundary));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getId());
        assertEquals(0.0, response.getBody().getActualBalance(), 0.001);
    }

    @Test
    void create_whenRepositoryThrowsException_returns400BadRequest() {
        Member invalidOrFailing = new Member();
        invalidOrFailing.setMemberName(null);
        invalidOrFailing.setJoinDate("2026-01-15");
        invalidOrFailing.setMonthlyDuesRate(20.0);
        invalidOrFailing.setMonthsActive(1);
        invalidOrFailing.setMonthsPaid(0);
        invalidOrFailing.setMissedMeetings(0);

        when(repo.save(any(Member.class))).thenThrow(new RuntimeException("Constraint or DB error"));

        ResponseEntity<Member> response = send(() -> service.create(invalidOrFailing));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(repo).save(any(Member.class));
    }

    @Test
    void getById_whenMissing_returns204NoContent() {
        when(repo.findById(999)).thenReturn(Optional.empty());

        ResponseEntity<Member> response = send(() -> service.getById(999));

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void delete_whenExists_deletesAndReturnsOk_whenMissing_returnsNoContent() {
        Member existing = new Member();
        existing.setId(5);
        when(repo.findById(5)).thenReturn(Optional.of(existing));
        when(repo.findById(404)).thenReturn(Optional.empty());

        ResponseEntity<Void> deleted = send(() -> service.delete(5));
        ResponseEntity<Void> missing = send(() -> service.delete(404));

        assertEquals(HttpStatus.OK, deleted.getStatusCode());
        assertEquals(HttpStatus.NO_CONTENT, missing.getStatusCode());
        verify(repo, times(1)).delete(existing);
    }
}