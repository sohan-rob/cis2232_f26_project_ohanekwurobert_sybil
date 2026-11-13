package ca.hccis.clubdues.graphql;

import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.repositories.MemberRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * GraphQL Controller for managing Member queries and mutations.
 *
 * @author Sybil
 * @since 20261023
 */
@Controller
public class MemberGraphQLController {

    private final MemberRepository repo;

    public MemberGraphQLController(MemberRepository repo) {
        this.repo = repo;
    }

    @QueryMapping
    public List<Member> members() {
        List<Member> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    @QueryMapping
    public Member memberById(@Argument Integer id) {
        Optional<Member> opt = repo.findById(id);
        return opt.orElse(null);
    }

    @QueryMapping
    public List<Member> findByName(@Argument String name) {
        return repo.findByMemberNameContaining(name);
    }

    @MutationMapping
    public Member createMember(@Argument MemberInput input) {
        Member entity = input.toEntity();
        entity.calculateBalance();
        return repo.save(entity);
    }

    @MutationMapping
    public Member updateMember(@Argument Integer id, @Argument MemberInput input) {
        Member entity = input.toEntity();
        entity.setId(id);
        entity.calculateBalance();
        return repo.save(entity);
    }

    @MutationMapping
    public Boolean deleteMember(@Argument Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}