package ca.hccis.clubdues.bo;

import ca.hccis.clubdues.dao.MemberDAO;
import ca.hccis.clubdues.entity.ExternalApiEntity;
import ca.hccis.clubdues.entity.ReportInput;
import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Business logic class for managing club member reports, balance calculations,
 * custom business validation, and external API operations.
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

    /**
     * Calculates the member's actual balance using the business formula:
     * (monthsActive * monthlyDuesRate) - (monthsPaid * monthlyDuesRate) + ($10 * missedMeetings).
     * Updates the member's actualBalance attribute and returns the calculated result.
     *
     * @param member The Member entity whose balance is being calculated
     * @return The calculated balance owed
     * @author Sybil
     * @since 20261023
     */
    public static double calculateBalance(Member member) {
        if (member != null && member.getMonthsActive() != null && member.getMonthlyDuesRate() != null &&
                member.getMonthsPaid() != null && member.getMissedMeetings() != null) {
            double balance = (member.getMonthsActive() * member.getMonthlyDuesRate())
                    - (member.getMonthsPaid() * member.getMonthlyDuesRate())
                    + (10.0 * member.getMissedMeetings());

            member.setActualBalance(balance);
            return balance;
        }
        if (member != null) {
            member.setActualBalance(0.0);
        }
        return 0.0;
    }

    /**
     * Performs custom business-rule validation not covered by standard Bean Validation annotations.
     * Rules enforced:
     * 1. Numeric values (rate, months active, months paid, missed meetings) cannot be negative.
     * 2. Months paid cannot exceed months active.
     * 3. Join date cannot be in the future.
     *
     * @param member The Member object to validate
     * @return A list of validation error messages (empty if valid)
     * @author Sybil
     * @since 20261213
     */
    public static List<String> validateBusinessRules(Member member) {
        List<String> errors = new ArrayList<>();
        if (member == null) {
            errors.add("Member data cannot be null.");
            return errors;
        }

        if (member.getMonthlyDuesRate() != null && member.getMonthlyDuesRate() < 0) {
            errors.add("Monthly dues rate cannot be negative.");
        }
        if (member.getMonthsActive() != null && member.getMonthsActive() < 0) {
            errors.add("Months active cannot be negative.");
        }
        if (member.getMonthsPaid() != null && member.getMonthsPaid() < 0) {
            errors.add("Months paid cannot be negative.");
        }
        if (member.getMissedMeetings() != null && member.getMissedMeetings() < 0) {
            errors.add("Missed meetings cannot be negative.");
        }

        // Business Rule 1: Months paid cannot exceed months active
        if (member.getMonthsActive() != null && member.getMonthsPaid() != null
                && member.getMonthsPaid() > member.getMonthsActive()) {
            errors.add("Months paid (" + member.getMonthsPaid()
                    + ") cannot exceed months active (" + member.getMonthsActive() + ").");
        }

        // Business Rule 2: Join date cannot be in the future
        if (member.getJoinDate() != null && !member.getJoinDate().isBlank()) {
            try {
                LocalDate parsedJoinDate = LocalDate.parse(member.getJoinDate().trim());
                if (parsedJoinDate.isAfter(LocalDate.now())) {
                    errors.add("Join date cannot be in the future.");
                }
            } catch (DateTimeParseException e) {
                errors.add("Join date must be a valid date in yyyy-MM-dd format.");
            }
        }

        return errors;
    }

    /**
     * Calls the Open Library Search API using the user's book/topic query from ExternalApiEntity
     * and parses the nested JSON object and arrays (docs, author_name, subjects) into formatted output
     * for the Friends Book & Social Club reading list.
     *
     * @param search ExternalApiEntity holding input and output
     * @author Sybil
     * @since 20261213
     */
    public static void search(ExternalApiEntity search) {
        if (search == null) {
            return;
        }
        String query = search.getInput() != null ? search.getInput().trim() : "";
        if (query.isEmpty()) {
            search.setOutput("Please enter a book title, author, or topic (e.g., mystery, sci-fi, Orwell).");
            return;
        }

        try {
            String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = "https://openlibrary.org/search.json?q=" + encoded + "&limit=3";
            String response = CisUtilityNetwork.connectToApi(url);

            JSONObject root = new JSONObject(response);
            int numFound = root.optInt("numFound", 0);
            JSONArray docs = root.optJSONArray("docs");

            if (docs != null && docs.length() > 0) {
                StringBuilder sb = new StringBuilder();
                sb.append("Found ").append(numFound).append(" matching books. Top Club Picks:\n\n");

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject book = docs.getJSONObject(i);
                    String title = book.optString("title", "Unknown Title");
                    int firstPublishYear = book.optInt("first_publish_year", 0);
                    int editionCount = book.optInt("edition_count", 0);

                    // Parse nested author_name JSONArray
                    String authors = "Unknown Author";
                    JSONArray authorArray = book.optJSONArray("author_name");
                    if (authorArray != null && authorArray.length() > 0) {
                        List<String> authorList = new ArrayList<>();
                        for (int j = 0; j < authorArray.length(); j++) {
                            authorList.add(authorArray.getString(j));
                        }
                        authors = String.join(", ", authorList);
                    }

                    // Parse nested subject JSONArray (first 3 tags)
                    String subjects = "General Fiction";
                    JSONArray subjectArray = book.optJSONArray("subject");
                    if (subjectArray != null && subjectArray.length() > 0) {
                        List<String> tagList = new ArrayList<>();
                        for (int k = 0; k < Math.min(3, subjectArray.length()); k++) {
                            tagList.add(subjectArray.getString(k));
                        }
                        subjects = String.join(", ", tagList);
                    }

                    sb.append(i + 1).append(". \"").append(title).append("\" by ").append(authors);
                    if (firstPublishYear > 0) {
                        sb.append(" (First published: ").append(firstPublishYear).append(")");
                    }
                    sb.append(" — Editions: ").append(editionCount)
                            .append(" | Topics: ").append(subjects).append("\n");
                }

                search.setOutput(sb.toString());
            } else {
                search.setOutput("No book club picks found matching: " + query);
            }
        } catch (Exception e) {
            logger.error("Error in MemberBO.search", e);
            search.setOutput("Could not fetch book club recommendations at this time.");
        }
    }

    /**
     * Prints the external API search input and output to the console.
     *
     * @param search ExternalApiEntity holding input and output
     */
    public static void printToConsole(ExternalApiEntity search) {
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