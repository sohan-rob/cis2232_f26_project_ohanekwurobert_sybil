package ca.hccis.clubdues.controllers;

import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.repositories.MemberRepository;
import ca.hccis.clubdues.util.CisUtility;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Base controller which controls general functionality in the app.
 *
 * @author Sybil
 * @since 20261023
 */
@Controller
public class BaseController {

    private final MemberRepository memberRepository;

    @Autowired
    public BaseController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    /**
     * Send the user to the welcome view.
     * Loads members, sorts them by actual balance (highest first), and sets current date in session.
     *
     * @param session HttpSession
     * @param model Model
     * @return index view name
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/")
    public String home(HttpSession session, Model model) {

        // Set the current date in the session
        String currentDate = CisUtility.getCurrentDate("yyyy-MM-dd");
        session.setAttribute("currentDate", currentDate);

        // Load all members and sort by actualBalance descending (highest first)
        ArrayList<Member> members = new ArrayList<>();
        memberRepository.findAll().forEach(members::add);
        members.sort(Comparator.comparingDouble(Member::getActualBalance).reversed());

        model.addAttribute("members", members);

        return "index";
    }

    /**
     * Send the user to the about view.
     *
     * @return about view name
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/about")
    public String about() {
        return "other/about";
    }
}