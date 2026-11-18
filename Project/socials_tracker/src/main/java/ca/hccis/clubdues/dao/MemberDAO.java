package ca.hccis.clubdues.dao;

import ca.hccis.clubdues.jpa.entity.Member;
import ca.hccis.clubdues.entity.ReportInput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * Data Access Object (DAO) for managing Member database operations using JDBC
 * and handling report file generation.
 *
 * @author Sybil
 * @since 20261023
 */
public class MemberDAO {

    private static ResultSet rs;
    private static Connection conn = null;
    private static final Logger logger = LoggerFactory.getLogger(MemberDAO.class);

    /**
     * Constructor to establish a JDBC database connection using application.properties.
     */
    public MemberDAO() {
        String propFileName = "application";
        ResourceBundle rb = ResourceBundle.getBundle(propFileName);
        String connectionString = rb.getString("spring.datasource.url");
        String userName = rb.getString("spring.datasource.username");
        String password = rb.getString("spring.datasource.password");

        try {
            conn = DriverManager.getConnection(connectionString, userName, password);
        } catch (SQLException e) {
            logger.error("Error connecting to the database: {}", e.toString());
        }
    }

    /**
     * Select all members from the database.
     *
     * @return ArrayList of Member objects
     * @author Sybil
     * @since 20261023
     */
    public static ArrayList<Member> selectAll() {
        ArrayList<Member> members = null;
        Statement stmt = null;

        try {
            if (conn == null) {
                new MemberDAO();
            }

            stmt = conn.createStatement();
            String sqlStatement = "SELECT * FROM clubmemberdues;";
            rs = stmt.executeQuery(sqlStatement);

            members = loadList(rs);

        } catch (SQLException e) {
            logger.error("Error executing selectAll for members: {}", e.toString());
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) {
                    stmt.close();
                }
            } catch (SQLException ex) {
                logger.error("There was an error closing the statement: {}", ex.toString());
            }
        }
        return members;
    }

    /**
     * Helper method to load results from a ResultSet into an ArrayList of Member objects.
     *
     * @param rs ResultSet from database query
     * @return ArrayList of Member objects
     * @throws SQLException if a database access error occurs
     * @author Sybil
     * @since 20261023
     */
    public static ArrayList<Member> loadList(ResultSet rs) throws SQLException {
        ArrayList<Member> members = new ArrayList<>();

        while (rs.next()) {
            Member member = new Member();
            member.setId(rs.getInt("id"));
            member.setMemberName(rs.getString("memberName"));
            member.setJoinDate(rs.getString("joinDate"));
            member.setMonthlyDuesRate(rs.getDouble("monthlyDuesRate"));
            member.setMonthsActive(rs.getInt("monthsActive"));
            member.setMonthsPaid(rs.getInt("monthsPaid"));
            member.setMissedMeetings(rs.getInt("missedMeetings"));
            member.setActualBalance(rs.getDouble("actualBalance"));

            members.add(member);
        }
        return members;
    }

    /**
     * Helper method to write the outstanding balances report data to a text file
     * inside the c:\cis2232\ directory with a timestamped filename.
     *
     * @param reportInput The processed ReportInput containing the results.
     * @author Sybil
     * @since 20261023
     */
    public static void writeReportToFile(ReportInput reportInput) {
        String directoryPath = "c:\\cis2232\\";

        // Ensure directory exists
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Generate timestamped filename (e.g., OutstandingBalancesReport20261023143015.txt)
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = directoryPath + "OutstandingBalancesReport" + timestamp + ".txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("==================================================");
            writer.println("   FRIENDS BOOK & SOCIAL CLUB - DUES TRACKER");
            writer.println("           OUTSTANDING BALANCES REPORT");
            writer.println("==================================================");
            writer.println("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("Minimum Balance Filter: $" + String.format("%.2f", reportInput.getMinimumBalance()));
            writer.println("--------------------------------------------------");
            writer.printf("%-20s | %-10s | %-6s | %-6s | %-10s\n", "Name", "Join Date", "Active", "Paid", "Balance Owed");
            writer.println("--------------------------------------------------");

            if (reportInput.getMembers() != null && !reportInput.getMembers().isEmpty()) {
                for (Member m : reportInput.getMembers()) {
                    writer.printf("%-20s | %-10s | %6d | %6d | $%10.2f\n",
                            m.getMemberName(),
                            m.getJoinDate(),
                            m.getMonthsActive(),
                            m.getMonthsPaid(),
                            m.getActualBalance());
                }
            } else {
                writer.println("No members found matching the criteria.");
            }

            writer.println("--------------------------------------------------");
            writer.println("Summary:");
            writer.println("Total Members Listed: " + reportInput.getMemberCount());
            writer.printf("Total Amount Owed:     $%.2f\n", reportInput.getTotalOwed());
            writer.println("==================================================");

            logger.info("Outstanding balances report successfully written to file: {}", fileName);

        } catch (Exception e) {
            logger.error("Error writing outstanding balances report to file: {}", e.getMessage());
            e.printStackTrace();
        }
    }
}