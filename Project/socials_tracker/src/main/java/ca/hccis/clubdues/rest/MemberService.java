package ca.hccis.clubdues.rest;

import ca.hccis.clubdues.bo.MemberBO;
import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.repositories.MemberRepository;
import com.google.gson.Gson;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for accessing club member data using REST.
 *
 * @author Sybil
 */
@RestController
@OpenAPIDefinition(info =
@Info(title = "Club Member Service", version = "1", description = "Services to work with club member dues data"))
@RequestMapping("/api/MemberService/v1/members")
public class MemberService {

    private final MemberRepository repo;

    @Autowired
    public MemberService(MemberRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Service to get all the club members")
    @GetMapping
    public ResponseEntity<List<Member>> getAll() {

        Iterable<Member> membersIterable = repo.findAll();
        List<Member> members = new ArrayList<>();
        membersIterable.forEach(members::add);

        if (members.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(members);
    }

    @Operation(summary = "Service to get a single club member by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Member> getById(@PathVariable Integer id) {

        Optional<Member> theMember = repo.findById(id);
        if (theMember.isPresent()) {
            Gson gson = new Gson();
            String memberJson = gson.toJson(theMember.get());
            System.out.println();
            System.out.println(memberJson);
            System.out.println();
        }

        return theMember
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @Operation(summary = "Service to delete a club member by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        return repo.findById(id)
                .map(entity -> {
                    repo.delete(entity);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.noContent().build());
    }

    @Operation(summary = "Service to create a new club member")
    @PostMapping
    public ResponseEntity<Member> create(
            @Valid @RequestBody Member obj) {

        MemberBO.calculateBalance(obj);

        if (obj.getId() != null && obj.getId().equals(0)) {
            obj.setId(null);
        }

        Member saved;
        try {
            saved = repo.save(obj);
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Service to update an existing club member")
    @PutMapping("/{id}")
    public ResponseEntity<Member> update(
            @PathVariable Integer id,
            @Valid @RequestBody Member obj) {

        obj.setId(id);
        MemberBO.calculateBalance(obj);
        return ResponseEntity.ok(repo.save(obj));
    }
}