package ca.hccis.clubdues.bo;

import ca.hccis.clubdues.entity.ReportInput;
import java.util.ArrayList;

/**
 * Validation Business Object for ReportInput parameters
 * (such as the minimum balance for the outstanding balances report).
 *
 * @author Sybil
 * @since 20261023
 */
public class ReportInputValidationBO {

    /**
     * Validates the minimum balance input for the report.
     * Checks if the value is provided and is 0 or greater.
     *
     * @param reportInput The ReportInput containing the minimumBalance to check.
     * @return ArrayList of error message strings (empty if valid)
     * @author Sybil
     * @since 20261023
     */
    public static ArrayList<String> validateMinimumBalance(ReportInput reportInput) {
        ArrayList<String> errors = new ArrayList<>();

        Double minBalance = reportInput.getMinimumBalance();

        if (minBalance == null) {
            errors.add("Minimum balance is required and must be a number.");
        } else if (minBalance < 0) {
            errors.add("Minimum balance must be 0 or greater.");
        }

        return errors;
    }
}