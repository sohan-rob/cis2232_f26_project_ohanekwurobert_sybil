package ca.hccis.clubdues.controllers;

import ca.hccis.clubdues.bo.MemberBO;
import ca.hccis.clubdues.entity.ExternalApiEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CIS-2232 | Club Dues Application Project | Controller for club activity suggestions.
 *
 * Calls the external web service via MemberBO and displays the results on externalapi/activities.html.
 *
 * @author Sybil
 */
@Controller
@RequestMapping("/activities")
public class ExternalApiController {

    private static final String VIEW = "externalapi/activities";

    /**
     * Display the club activities page and suggestion form.
     */
    @GetMapping("")
    public String showActivitiesPage(Model model) {
        model.addAttribute("externalApiEntity", new ExternalApiEntity());
        return VIEW;
    }

    /**
     * Process the requested activity type through MemberBO and return the updated view.
     *
     * @param activityEntity input and output data for the activity suggestion
     */
    @PostMapping("/suggest")
    public String suggestActivity(Model model, @ModelAttribute("externalApiEntity") ExternalApiEntity activityEntity) {
        MemberBO.search(activityEntity);
        MemberBO.printToConsole(activityEntity);

        model.addAttribute("externalApiEntity", activityEntity);
        return VIEW;
    }
}