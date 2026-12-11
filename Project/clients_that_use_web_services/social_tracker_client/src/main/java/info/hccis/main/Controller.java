package info.hccis.main;

import info.hccis.model.jpa.Member;
import com.google.gson.Gson;
import info.hccis.student.util.CisUtility;
import info.hccis.student.util.UtilityRest;
import org.json.JSONArray;

import java.util.HashMap;
import java.util.Scanner;

public class Controller {

    final public static String MENU = "\nMain Menu \nA) Add\n"
            + "U) Update\n"
            + "V) View\n"
            + "D) Delete\n"
            + "X) eXit";
    final static Scanner input = new Scanner(System.in);
    private static final String URL_STRING = "http://localhost:8080/api/MemberService/v1/members";

    public static void main(String[] args) {
        boolean endProgram = false;
        do {
            System.out.println(MENU);
            String choice = input.nextLine();
            Member member;
            String url;
            switch (choice.toUpperCase()) {
                case "A":
                    member = create();
                    url = URL_STRING;
                    System.out.println("Url=" + url);
                    Member memberTemp = (Member) UtilityRest.addUsingRest(url, member);
                    if (memberTemp != null) {
                        System.out.println("Added new entity:" + memberTemp);
                    }
                    break;
                case "U":
                    member = update();
                    if (member != null) {
                        url = URL_STRING;
                        System.out.println("Url=" + url);
                        member = UtilityRest.updateUsingRest(url + "/" + member.getId(), member);
                        if (member != null) {
                            System.out.println("Updated entity:" + member);
                        }
                    }
                    break;
                case "D":
                    int id = CisUtility.getInputInt("Enter id to delete");
                    UtilityRest.deleteUsingRest(URL_STRING, id);
                    break;
                case "V":
                    view(false);
                    break;
                case "X":
                    endProgram = true;
                    break;
                default:
                    System.out.println("INVALID OPTION");
            }
        } while (!endProgram);
    }

    /**
     * Create a Member object by prompting the user for input.
     *
     * @return new Member instance
     * @author Sybil
     */
    public static Member create() {
        Member member = new Member();
        promptForMemberDetails(member);
        return member;
    }

    /**
     * Update an existing Member object by prompting the user for input.
     *
     * @return updated Member instance, or null if not found
     * @author Sybil
     */
    public static Member update() {
        System.out.println("Here are the members");
        HashMap<Integer, Member> map = view(true);
        int idToUpdate = CisUtility.getInputInt("Which id?");

        Member member = map.get(idToUpdate);
        if (member == null) {
            System.out.println("Member not found for id " + idToUpdate);
            return null;
        }
        promptForMemberDetails(member);
        return member;
    }

    private static void promptForMemberDetails(Member member) {
        member.setMemberName(CisUtility.getInputString("Member name"));
        member.setJoinDate(CisUtility.getInputString("Join date (yyyy-MM-dd)"));
        member.setMonthlyDuesRate(CisUtility.getInputDouble("Monthly dues rate"));
        member.setMonthsActive(CisUtility.getInputInt("Months active"));
        member.setMonthsPaid(CisUtility.getInputInt("Months paid"));
        member.setMissedMeetings(CisUtility.getInputInt("Missed meetings"));
        member.calculateBalance();
    }

    public static HashMap<Integer, Member> view(boolean condensed) {
        String jsonReturned = UtilityRest.getJsonFromRest(URL_STRING);
        HashMap<Integer, Member> membersMap = new HashMap<>();
        if (jsonReturned != null && !jsonReturned.isEmpty()) {
            JSONArray jsonArray = new JSONArray(jsonReturned);
            System.out.println("Here are the rows");
            Gson gson = new Gson();
            for (int currentIndex = 0; currentIndex < jsonArray.length(); currentIndex++) {
                Member current = gson.fromJson(jsonArray.getJSONObject(currentIndex).toString(), Member.class);
                membersMap.put(current.getId(), current);
                if (condensed) {
                    System.out.println(current.getId() + " " + current.getMemberName()
                            + " (Joined: " + current.getJoinDate() + ", Balance: $" + current.getActualBalance() + ")");
                } else {
                    System.out.println("ID: " + current.getId()
                            + " | Name: " + current.getMemberName()
                            + " | Join Date: " + current.getJoinDate()
                            + " | Rate: $" + current.getMonthlyDuesRate()
                            + " | Active: " + current.getMonthsActive()
                            + " | Paid: " + current.getMonthsPaid()
                            + " | Missed: " + current.getMissedMeetings()
                            + " | Balance: $" + current.getActualBalance());
                }
            }
        }
        return membersMap;
    }
}