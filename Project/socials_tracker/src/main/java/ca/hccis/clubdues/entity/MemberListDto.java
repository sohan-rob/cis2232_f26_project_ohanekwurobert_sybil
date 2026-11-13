package ca.hccis.clubdues.entity;

import ca.hccis.clubdues.jpa.entity.Member;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO to hold a list of club members for batch operations and forms.
 *
 * @author Sybil
 * @since 20261023
 */
public class MemberListDto {

    private List<Member> members;

    public MemberListDto() {
        this.members = new ArrayList<>();
    }

    public MemberListDto(List<Member> members) {
        this.members = members;
    }

    public void addMember(Member member) {
        this.members.add(member);
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members;
    }
}