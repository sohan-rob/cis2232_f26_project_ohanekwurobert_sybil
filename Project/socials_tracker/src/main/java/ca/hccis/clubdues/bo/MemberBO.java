package ca.hccis.clubdues.bo;

import ca.hccis.clubdues.dao.MemberDAO;
import ca.hccis.clubdues.entity.ExternalApiEntity;
import ca.hccis.clubdues.entity.ReportInput;
import ca.hccis.clubdues.jpa.entity.Member;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Business logic class for managing club member reports and operations.
 *
 * @author Sybil
 * @since 20261023
 */
public class MemberBO {

    private static final Logger logger = LoggerFactory.getLogger(MemberBO.class);

    /**
     * Processes the Outstanding Balances Report based on user input.
     *
     * @param reportInput The ReportInput object containing the minimum balance criterion.
     * @author Sybil
     * @since 20261023
     */
    public static void processOutstandingBalancesReport(ReportInput reportInput) {
        logger.info("Processing outstanding balances report with minimum balance: {}", reportInput.getMinimumBalance());

        // 1. Get all members using the DAO layer (already returns JPA Member entities)
        ArrayList<Member> allMembers = MemberDAO.selectAll();
        ArrayList<Member> matchingMembers = new ArrayList<>();

        double totalOwed = 0.0;
        double minBalance = reportInput.getMinimumBalance() != null ? reportInput.getMinimumBalance() : 0.0;

        // 2. Filter members based on the minimum balance
        if (allMembers != null) {
            for (Member current : allMembers) {
                double currentBalance = current.getActualBalance() != null ? current.getActualBalance() : 0.0;
                if (currentBalance >= minBalance) {
                    matchingMembers.add(current);
                    totalOwed += currentBalance;
                }
            }
        }

        // 3. Sort matching members by actualBalance in descending order (highest first)
        matchingMembers.sort(Comparator.comparingDouble((Member m) -> m.getActualBalance() != null ? m.getActualBalance() : 0.0).reversed());

        // 4. Set results, member count, and total owed back into reportInput
        reportInput.setMembers(matchingMembers);
        reportInput.setMemberCount(matchingMembers.size());
        reportInput.setTotalOwed(totalOwed);

        // 5. Delegate report file output to the DAO layer
        MemberDAO.writeReportToFile(reportInput);
    }

    public static double calculateBalance(Member member) {
        if (member.getMonthsActive() != null && member.getMonthlyDuesRate() != null &&
                member.getMonthsPaid() != null && member.getMissedMeetings() != null) {
            double balance = (member.getMonthsActive() * member.getMonthlyDuesRate())
                    - (member.getMonthsPaid() * member.getMonthlyDuesRate())
                    + (10.0 * member.getMissedMeetings());

            member.setActualBalance(balance);
            return balance;
        }
        member.setActualBalance(0.0);
        return 0.0;
    }

    /**
     * Calls the external API using the user's input from ExternalApiEntity
     * and sets the formatted result in output.
     *
     * @param search ExternalApiEntity holding input and output
     */
    public static void search(ca.hccis.clubdues.entity.ExternalApiEntity search) {
        if (search == null) {
            return;
        }
        String type = search.getInput() != null ? search.getInput().trim().toLowerCase() : "";
        if (type.isEmpty()) {
            search.setOutput("Please enter an activity type (e.g., social, recreational, education, charity).");
            return;
        }

        try {
            String encoded = java.net.URLEncoder.encode(type, java.nio.charset.StandardCharsets.UTF_8);
            String url = "https://bored-api.appbrewery.com/filter?type=" + encoded;
            String response = ca.hccis.clubdues.util.CisUtilityNetwork.connectToApi(url);

            org.json.JSONArray results = new org.json.JSONArray(response);
            if (results.length() > 0) {
                org.json.JSONObject first = results.getJSONObject(0);
                String activity = first.optString("activity", "Club Meetup");
                int participants = first.optInt("participants", 1);
                search.setOutput("Suggested Club Activity: " + activity + " (Participants: " + participants + ")");
            } else {
                search.setOutput("No activities found for type: " + type);
            }
        } catch (Exception e) {
            logger.error("Error in MemberBO.search", e);
            search.setOutput("Could not fetch activity suggestion.");
        }
    }

    /**
     * Prints the external API search input and output to the console.
     *
     * @param search ExternalApiEntity holding input and output
     */
    public static void printToConsole(ca.hccis.clubdues.entity.ExternalApiEntity search) {
        if (search == null) {
            System.out.println("ExternalApiEntity is null.");
            return;
        }
        System.out.println("=== External API Search ===");
        System.out.println("Input:  " + search.getInput());
        System.out.println("Output: " + search.getOutput());
        System.out.println("===========================");
    }
}