package ca.hccis.clubdues.controllers;

import ca.hccis.clubdues.bo.MemberBO;
import ca.hccis.clubdues.entity.ReportInput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

/**
 * Controller to administer reports of the Friends Book & Social Club Dues Tracker.
 *
 * @author Sybil
 * @since 20261023
 */
@Controller
@RequestMapping("/report")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    /**
     * Handles the base /report endpoint - displays the main reports list page.
     *
     * Entry point from the Reports menu in the navigation bar. Lists the reports
     * available to the treasurer (currently the Outstanding Balances Report).
     *
     * @param model Spring MVC model for passing data to the view
     * @param session HTTP session for storing request-scoped data
     * @return View name "report/list" - the reports landing page
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("")
    public String home(Model model, HttpSession session) {
        logger.info("Running the reports controller base method");
        return "report/list";
    }

    /**
     * Handles GET request to /report/outstandingBalances - displays the report input form.
     *
     * Initializes an empty ReportInput object and passes it to the view so the
     * treasurer can enter the minimum balance.
     *
     * @param model Spring MVC model for passing data to the view
     * @return View name "report/reportOutstandingBalances" - the input form
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/outstandingBalances")
    public String reportOutstandingBalances(Model model) {
        logger.info("Running the reports controller outstanding balances method");

        // Initialize empty form object for the view
        model.addAttribute("reportInput", new ReportInput());
        return "report/reportOutstandingBalances";
    }

    /**
     * Handles POST request to /report/outstandingBalances/submit - runs the report.
     *
     * Validates the minimum balance (required, 0 or greater), then calls the Business
     * Object layer to retrieve the matching members (sorted by actualBalance, highest
     * first), work out the summary (count and total owed), and write the results to
     * the text file in c:\cis2232\. If no members match, the message
     * "No members found with a balance of at least $X" is added to the model.
     *
     * @param model Spring MVC model for passing data to the view
     * @param reportInput Form data containing the minimumBalance
     * @param result Binding result, used to catch values that are not numbers
     * @return View name "report/reportOutstandingBalances" - same page with results or message
     * @author Sybil
     * @since 20261023
     */
    @RequestMapping("/outstandingBalances/submit")
    public String reportOutstandingBalancesSubmit(Model model,
                                                  @ModelAttribute("reportInput") ReportInput reportInput,
                                                  BindingResult result) {

        // Log the value submitted from the form for debugging
        logger.info("Minimum balance from input form: {}", reportInput.getMinimumBalance());

        // Validate: required and must be a number
        if (result.hasErrors() || reportInput.getMinimumBalance() == null) {
            model.addAttribute("message", "Minimum balance is required and must be a number");
            model.addAttribute("reportInput", reportInput);
            return "report/reportOutstandingBalances";
        }

        // Validate: must be 0 or greater
        if (reportInput.getMinimumBalance() < 0) {
            model.addAttribute("message", "Minimum balance must be 0 or greater");
            model.addAttribute("reportInput", reportInput);
            return "report/reportOutstandingBalances";
        }

        try {
            // Call BO layer: DAO (JDBC) lookup, sort, summary and file output.
            // Populates reportInput with members, memberCount and totalOwed.
            MemberBO.processOutstandingBalancesReport(reportInput);
        } catch (Exception e) {
            logger.error("Error running the outstanding balances report", e);
            model.addAttribute("message", "The report could not be run. Please try again.");
            model.addAttribute("reportInput", reportInput);
            return "report/reportOutstandingBalances";
        }

        // Check if no members were found and add the user-friendly message
        if (reportInput.getMembers() == null || reportInput.getMembers().isEmpty()) {
            model.addAttribute("message", String.format(
                    "No members found with a balance of at least $%.2f", reportInput.getMinimumBalance()));
            logger.info("No members found for the outstanding balances report");
        }

        // Pass the ReportInput object (with results) back to the view
        model.addAttribute("reportInput", reportInput);

        return "report/reportOutstandingBalances"; // Re-render the same page with results
    }

}