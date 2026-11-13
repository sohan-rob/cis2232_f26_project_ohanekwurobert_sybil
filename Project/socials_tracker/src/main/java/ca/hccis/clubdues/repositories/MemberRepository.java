package ca.hccis.clubdues.repositories;

import ca.hccis.clubdues.jpa.entity.Member;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;



/**
 * Spring Data JPA Repository for managing Member entities.
 *
 * @author Sybil
 * @since 20261023
 */
@Repository
public interface MemberRepository extends CrudRepository<Member, Integer> {

    /**
     * Use Spring Data JPA functionality to find a list of members containing the
     * string passed in as a parameter.
     *
     * @param memberName The member name to search for
     * @return The list of matching Member items
     * @since 20261023
     * @author Sybil
     */
    //https://www.baeldung.com/spring-jpa-like-queries
    List<Member> findByMemberNameContaining(String memberName);

}