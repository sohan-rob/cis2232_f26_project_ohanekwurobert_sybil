package ca.hccis.clubdues.controllers;

import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.repositories.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

/**
 * Controller to administer Member CRUD operations and club tracking.
 *
 * @author Sybil
 * @since 20261023
 */
@Controller
@RequestMapping("/member")
public class MemberController {

    private final MemberRepository memberRepository;

    @Autowired
    public MemberController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    private static final Logger logger = LoggerFactory.getLogger(MemberController.class);

    @RequestMapping("")
    public String home(Model model, HttpSession session) {
        Iterable<Member> members = memberRepository.findAll();
        model.addAttribute("members", members);
        model.addAttribute("memberSearch", new Member()); // Fixed: matches th:object="${memberSearch}"
        return "member/list";
    }

    /**
     * Page to delete a member entity
     *
     * @param id ID of the member
     * @return redirect to the list page
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/delete/{id}")
    public String delete(Model model, @PathVariable int id) {
        try {
            memberRepository.deleteById(id);
            model.addAttribute("messageSuccess", "Member deleted successfully");
        } catch (Exception e) {
            model.addAttribute("messageError", "Exception deleting member");
        }
        Iterable<Member> members = memberRepository.findAll();
        model.addAttribute("members", members);
        model.addAttribute("memberSearch", new Member()); // Fixed: matches th:object="${memberSearch}"
        return "member/list";
    }

    /**
     * Page to add a new member entity
     *
     * @param model Model
     * @return add view
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/add")
    public String add(Model model, HttpSession session) {
        Member member = new Member();
        model.addAttribute("member", member);
        model.addAttribute("memberSearch", new Member());
        return "member/add";
    }

    /**
     * Page to edit an existing member
     *
     * @param id ID of the member
     * @param model Model
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model, HttpSession session) {
        Optional<Member> memberOpt = memberRepository.findById(id);
        if (memberOpt.isPresent()) {
            model.addAttribute("member", memberOpt.get());
            return "member/add";
        }

        model.addAttribute("messageError", "Could not load the member");
        Iterable<Member> members = memberRepository.findAll();
        model.addAttribute("members", members);
        model.addAttribute("memberSearch", new Member()); // Fixed: matches th:object="${memberSearch}"
        return "member/list";
    }

    /**
     * Submit method that processes add and edit form submissions
     *
     * @param model Model
     * @param request HttpServletRequest
     * @param member Member being added or modified
     * @param bindingResult BindingResult
     * @return view name
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/submit")
    public String submit(Model model, HttpServletRequest request, @Valid @ModelAttribute("member") Member member, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            logger.error("Validation error during member form submission");
            for (ObjectError error : bindingResult.getAllErrors()) {
                logger.error("{}-{}-{}", error.getObjectName(), error.toString(), error.getDefaultMessage());
            }
            model.addAttribute("member", member);
            model.addAttribute("memberSearch", new Member());
            return "member/add";
        }

        memberRepository.save(member);
        return "redirect:/member";
    }

    /**
     * Search for a member by name
     *
     * @param model Model
     * @param member Member object containing search term
     * @return view for list
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/search")
    public String search(Model model, @ModelAttribute("memberSearch") Member member) {
        List<Member> matchingMembers = memberRepository.findByMemberNameContaining(member.getMemberName());

        model.addAttribute("members", matchingMembers);
        model.addAttribute("memberSearch", member); // Fixed: ensures form retains search value
        logger.debug("Searched for member name: {}", member.getMemberName());
        return "member/list";
    }
}