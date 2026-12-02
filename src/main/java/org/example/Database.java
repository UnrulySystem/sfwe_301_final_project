/*
* Database.java
* Aidan Gonzalez
* SFWE 301, Fall 2026
* The purpose of this program is to define a subsystem in the front end
* that acts like the backend in terms of providing a database in which
* the front end can request and get data.
 */

package org.example;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;
import java.util.ArrayList;

// Needed for data lookup

public class Database {
    // This represents the directory in which jbdc will look for related data
    private static final String DATABASEDIRECTORY = "local_database";
    private static final String jdbcUrlPrefix = "jdbc:relique:csv:" + DATABASEDIRECTORY;



    // Connection support to client
    private static final int PORT = 50000;
    private static ServerSocket server;
    private static Socket socket;

    // I/O for Database
    private static BufferedReader clientInput;
    private static PrintWriter serverOutput;

    // All commands in which the database will check for in the initial command loop
    public static final String REQUESTLOGIN = "requestLogin";
    public static final String REQUESTSCHOLARSHIP = "requestScholarships";
    public static final String GENERATESCHOLARSHIP = "generateScholarship";
    public static final String SUBMITSCHOLARSHIP = "submitScholarship";
    public static final String REQUESTAPPLICATIONS = "requestApplications";
    public static final String REVIEWAPPLICATION = "reviewApplication";
    public static final String REQUESTNOTIFICATIONS = "requestNotifications";
    public static final String GENERATEHELPTICKET = "generateHelpTicket";


    public static void main(String[] args) throws IOException {
        // Establish initial connection
        server = new ServerSocket(PORT);
        System.out.println("Awaiting client connection to database...");
        socket = server.accept();

        // Setup I/O for communication
        clientInput = new BufferedReader((new InputStreamReader(socket.getInputStream())));
        serverOutput = new PrintWriter(socket.getOutputStream(), true);

        // Search for commands until exit requested
        String command = clientInput.readLine();
        while (command != null && !command.isBlank()) {
            System.out.println(command);
            if (command.equals("EXIT")) break;

            processCommand(command);
            command = clientInput.readLine();
        }
        server.close();
    }

    /*
     * Given that the client/database knows that it should be sent a
     * message in the form of an integer that is preceded by # such as "#5"
     * This method will attempt to convert that format of message into
     * the corresponding number
     * If the message is empty, or in the incorrect format, 0 will be returned by
     * default
     */
    public static int getNumericMessage(BufferedReader messageInput) throws IOException {
        String message; char firstChar; String potentNumber;

        message = messageInput.readLine();
        if (message.isEmpty()) return 0;

        // At least 1 character must exist
        firstChar = message.charAt(0);
        if (firstChar != '#') return 0;

        // The message is in fact meant to be considered a number
        potentNumber = message.substring(1);
        try {
            return Integer.parseInt(potentNumber);
        } catch (NumberFormatException e) {
            return 0;
        }
    }


    public static int boolToInt(boolean curBool) {
        if (curBool) return 1;
        return 0;
    }

    private static void processCommand(String command) throws IOException {
        switch (command) {
            case REQUESTLOGIN: requestLogin(); break;
            case REQUESTSCHOLARSHIP: requestScholarship(); break;
            case SUBMITSCHOLARSHIP: submitScholarship(); break;
            case GENERATESCHOLARSHIP: generateScholarship(); break;
            case REQUESTAPPLICATIONS: requestApplications(); break;
            case REVIEWAPPLICATION: reviewApplication(); break;
            case GENERATEHELPTICKET: generateHelpTicket(); break;
            case REQUESTNOTIFICATIONS: requestNotifications(); break;
            default: break;
        }
    }

    /*
     * Client Sends
     * username
     * password
     * Database Sends if login successful
     * #1
     * <Student, Provider, or Reviewer>
     * Database Sends if login unsuccessful
     * #0
     * NA
     */
    private static void requestLogin() throws IOException {
        String username; String password; String userrole;

        // Get specified additional information from client
        username = clientInput.readLine();
        password = clientInput.readLine();

        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
            Statement stmt = con.createStatement()) {

            // Connection was made, now try the query
            String query = "SELECT role FROM UserDetails WHERE UserDetails.name='"
                    + username + "' AND UserDetails.password='"
                    +password +"'";

            try (ResultSet rs = stmt.executeQuery(query)) {

                // There is an entry that matched
                if (rs.next()) {
                    userrole = rs.getString("role");
                    serverOutput.println("#1"); serverOutput.println(userrole);
                    return;
                }

                // There was no entry that matched
                serverOutput.println("#0"); serverOutput.println("NA");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            serverOutput.println("#0"); serverOutput.println("NA");
        }
    }

    /*
     * Client Sends
     * <Student name>
     * <title or '' if no matching should be done>
     * #<0 or 1 as if a freshman can apply>
     * #<0 or 1 as if a sophomore can apply>
     * #<0 or 1 as if a junior can apply>
     * #<0 or 1 as if a senior can apply>
     * Database sends for each scholarship
     * #1
     * title
     * creator
     * type
     * description
     * #<0 or 1 for if the student is able to apply>
     * Database sends when there are no more scholarships
     * #0
     */
    public static void requestScholarship() throws IOException{
        String titleToMatch, userrole, username; String query;
        String curTitle,curName,curType,curDescription;
        boolean freshmanAble, sophomoreAble, juniorAble, seniorAble;
        int userAbleToApply;

        // Get specified additional information from client
        username = clientInput.readLine();
        titleToMatch = clientInput.readLine();
        freshmanAble = getNumericMessage(clientInput) == 1;
        sophomoreAble = getNumericMessage(clientInput) == 1;
        juniorAble = getNumericMessage(clientInput) == 1;
        seniorAble = getNumericMessage(clientInput) == 1;

        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
             Statement stmt = con.createStatement()) {
            // Attempt to get the user's role for implicit filtering
            query = "SELECT year FROM UserDetails WHERE name='" + username +"'";
            try (ResultSet rs = stmt.executeQuery(query)) {
                // The user data is formatted correct and has a role
                if (rs.next()) {
                    userrole = rs.getString("year");
                } else {
                    // The role could not get collected, show no scholarships
                    serverOutput.println("#0");
                    return;
                }
            }

            // We know the user has a valid role, now get the scholarships
            query = "SELECT title, name, type, description, ";
            query += "freshmanAble, sophomoreAble, juniorAble, seniorAble FROM Scholarships";


            try (ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    // Does the scholarship match what the student wants?
                    if (!passesFilter(titleToMatch, freshmanAble, sophomoreAble,
                            juniorAble, seniorAble, rs)) continue;


                    curTitle = rs.getString("title");
                    curName = rs.getString("name");

                    // Has the student already applied?
                    if (studentAlreadyApplied(username, curTitle, curName)) {
                        continue;
                    }
                    curType = rs.getString("type");
                    curDescription = rs.getString("description");
                    userAbleToApply = 1;
                    if (!canUserApply(rs, userrole)) {
                        userAbleToApply = 0;
                    }
                    serverOutput.println("#1");
                    serverOutput.println(curTitle);
                    serverOutput.println(curName);
                    serverOutput.println(curType);
                    serverOutput.println(curDescription);
                    serverOutput.println("#" + userAbleToApply);
                }

                // There are no more scholarships
                serverOutput.println("#0");
            }


        } catch (Exception e) {
            serverOutput.println("#0");
        }
    }

    /*
     Client Sends
     * <Student name>
     * <Scholarship title>
     * <Scholarship creator>
     * Database sends nothing, as per the search, the student should not have
     * access to the scholarship after the first submission
     */
    private static void submitScholarship() throws IOException {
        String studentName, scholarshipTitle, scholarshipCreator, entry;

        studentName = clientInput.readLine();
        scholarshipTitle = clientInput.readLine();
        scholarshipCreator = clientInput.readLine();
        FileWriter curFile;
        try {
            curFile = new FileWriter(
                    new File(DATABASEDIRECTORY + "/Applications.csv"),
                    true
            );
            entry = "" + studentName + "," + scholarshipTitle + "," +scholarshipCreator + "\n";
            curFile.write(entry);
            curFile.close();

        } catch (Exception e) {
            return; // No reason to do anything if it fails
        }

    }

    /*
     Client Sends
     * <Scholarship title>
     * <Scholarship creator>
     * <Scholarship Description>
     * <Scholarship type>
     * #<0 or 1 as if a freshman can apply>
     * #<0 or 1 as if a sophomore can apply>
     * #<0 or 1 as if a junior can apply>
     * #<0 or 1 as if a senior can apply>
     * Database send if scholarship was added
     * Scholarship was added!
     * Database sends if scholarship was not added due to duplicate title
     * Cannot use the same scholarship name twice!
     * Database sends if unknown error
     * Failed to add scholarship!
     */
    private static void generateScholarship() throws IOException{
        String ScholarshipName, ScholarshipCreator, ScholarshipDescript, ScholarshipType;
        int freshmanAble,sophomoreAble,juniorAble,seniorAble;
        String query,entry;

        ScholarshipName = clientInput.readLine();
        ScholarshipCreator = clientInput.readLine();
        ScholarshipDescript = clientInput.readLine();
        ScholarshipType = clientInput.readLine();
        freshmanAble = getNumericMessage(clientInput);
        sophomoreAble = getNumericMessage(clientInput);
        juniorAble = getNumericMessage(clientInput);
        seniorAble = getNumericMessage(clientInput);

        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
             Statement stmt = con.createStatement()) {
            // Verify that user is not making a duplicate
            query = "SELECT * FROM Scholarships WHERE ";
            query += "Scholarships.name = '" + ScholarshipCreator + "' AND ";
            query += "Scholarships.title = '" + ScholarshipName +"'";
            try (ResultSet rs = stmt.executeQuery(query)) {
                // The user has already made a scholarship under this title!
                if (rs.next()) {
                    serverOutput.println("Cannot use the same scholarship name twice!");
                    return;
                }
            }
        } catch (Exception e) {
            serverOutput.println("Failed to add scholarship!");
        }

        // No duplicate threat, add unique scholarship
        FileWriter curFile;
        try {
            curFile = new FileWriter(
                    new File(DATABASEDIRECTORY + "/Scholarships.csv"),
                    true
            );
            entry = ScholarshipName + "," + ScholarshipCreator + ",";
            entry += ScholarshipType + "," + ScholarshipDescript + ",";
            entry += freshmanAble +"," + sophomoreAble +","+juniorAble+","+seniorAble+"\n";

            curFile.write(entry);
            curFile.close();
            serverOutput.println("Scholarship was added!");

        } catch (Exception e) {
            serverOutput.println("Failed to add scholarship!");
        }
    }

    /*
     * Client sends nothing
     * For each application not reviewed, it sends
     * #1
     * <Student name>
     * <Scholarship name>
     * <Scholarship creator>
     * Once there are no more applications
     * #0
     */
    private static void requestApplications() throws IOException {
        String studentName, scholarshipTitle, scholarshipCreator, query;

        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
             Statement stmt = con.createStatement()) {

            query = "SELECT name, title, creator FROM Applications";


            try (ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    studentName = rs.getString("name");
                    scholarshipTitle = rs.getString("title");
                    scholarshipCreator = rs.getString("creator");
                    // Do not rereview application
                    if (alreadyReviewed(studentName, scholarshipTitle, scholarshipCreator)) {
                        continue;
                    }
                    serverOutput.println("#1");
                    serverOutput.println(studentName);
                    serverOutput.println(scholarshipTitle);
                    serverOutput.println(scholarshipCreator);
                }
                serverOutput.println("#0");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            serverOutput.println("#0");
        }
    }

    /*
     * Client sends the following
     * <Student name>
     * <Scholarship name>
     * <Scholarship creator>
     * #<Rating>
     * Database send if rating was added
     * #1
     * Database sends if rating was not added
     * #0
     */
    private static void reviewApplication() throws IOException{
        String studentName, scholarshipTitle, scholarshipCreator, entry;
        int rating;

        studentName = clientInput.readLine();
        scholarshipTitle = clientInput.readLine();
        scholarshipCreator = clientInput.readLine();
        rating = getNumericMessage(clientInput);

        FileWriter curFile;
        try {
            curFile = new FileWriter(
                    new File(DATABASEDIRECTORY + "/ReviewedApplications.csv"),
                    true
            );
            entry = studentName + "," + scholarshipTitle + ",";
            entry += scholarshipCreator + "," + rating +"\n";
            curFile.write(entry);
            curFile.close();
            serverOutput.println("#1");

        } catch (Exception e) {
            serverOutput.println("#0");
        }
    }

    /*
     * Client sends the following
     * <username>
     * <message>
     * Database send if ticket was added
     * #1
     * Database sends if ticket was not added
     * #0
     */
    private static void generateHelpTicket() throws IOException{
        String username, message, entry;

        username = clientInput.readLine();
        message = clientInput.readLine();

        FileWriter curFile;
        try {
            curFile = new FileWriter(
                    new File(DATABASEDIRECTORY + "/HelpTickets.csv"),
                    true
            );
            entry = username + "," + message + "\n";
            curFile.write(entry);
            curFile.close();
            serverOutput.println("#1");

        } catch (Exception e) {
            serverOutput.println("#0");
        }
    }

    /*
     * Client sends
     * <username>
     * For each message, it sends
     * #1
     * <message>
     * Once there are no more messages
     * #0
     */
    private static void requestNotifications() throws IOException {
        String studentName, message, query;

        studentName = clientInput.readLine();
        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
             Statement stmt = con.createStatement()) {

            query = "SELECT name,message FROM Notifications WHERE name = '" + studentName + "'";


            try (ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    message = rs.getString("message");
                    serverOutput.println("#1");
                    serverOutput.println(message);
                }
                serverOutput.println("#0");
            }

        } catch (Exception e) {
            serverOutput.println("#0");
        }
    }

    /*
     * Ensures that any scholarship is checked to see if the client requested this
     * type of scholarship. Checks if the title provided matches the with the scholarship
     * and checks to see if the scholarship contains at least one year that the user filtered
     * for
     */
    private static boolean passesFilter(String titleToMatch, boolean freshmanAble, boolean sophomoreAble,
                                        boolean juniorAble, boolean seniorAble, ResultSet rs) throws SQLException{
        boolean canFreshman, canSophomore, canJunior, canSenior;
        String curTitle = rs.getString("title");
        canFreshman = rs.getInt("freshmanAble") == 1;
        canSophomore = rs.getInt("sophomoreAble") == 1;
        canJunior = rs.getInt("juniorAble") == 1;
        canSenior = rs.getInt("seniorAble") == 1;

        // The title did not match what was given
        if (!titleToMatch.isBlank() && !curTitle.startsWith(titleToMatch)) return false;

        // The filter allows any match to be valid
        if (canFreshman && freshmanAble) return true;
        if (canSophomore && sophomoreAble) return true;
        if (canJunior && juniorAble) return true;
        if (canSenior && seniorAble) return true;

        return false;
    }

    /*
     * Checks to see if a user can even apply for the filters that
     * they searched with excluding the title matching
     */
    private static boolean canUserApply(ResultSet rs, String userrole) throws SQLException {
        if (rs.getInt("freshmanAble") == 1 && userrole.equals("Freshman")) return true;
        if (rs.getInt("sophomoreAble") == 1 && userrole.equals("Sophomore")) return true;
        if (rs.getInt("juniorAble") == 1 && userrole.equals("Junior")) return true;
        if (rs.getInt("seniorAble") == 1 && userrole.equals("Senior")) return true;
        return false;
    }

    private static boolean studentAlreadyApplied(String username, String scholarTitle,
                                                 String scholarCreator) throws IOException {
        String query;
        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
             Statement stmt = con.createStatement()) {

            query = "SELECT * FROM Applications WHERE ";
            query += "name = '" + username + "' AND ";
            query += "title = '" + scholarTitle + "' AND ";
            query += "creator = '" + scholarCreator + "'";

            try (ResultSet rs = stmt.executeQuery(query)) {
                if (rs.next()) return true;
                return false;
            }
        } catch (Exception e) {
            return true;
        }
    }

    private static boolean alreadyReviewed(String studentName,
                                           String scholarshipTitle,
                                           String scholarshipCreator) {
        String query;
        try (Connection con = DriverManager.getConnection(jdbcUrlPrefix);
             Statement stmt = con.createStatement()) {

            query = "SELECT * FROM ReviewedApplications WHERE ";
            query += "name = '" + studentName + "' AND ";
            query += "title = '" + scholarshipTitle + "' AND ";
            query += "creator = '" + scholarshipCreator + "'";

            try (ResultSet rs = stmt.executeQuery(query)) {
                if (rs.next()) return true;
                return false;
            }
        } catch (Exception e) {
            return true;
        }
    }
}
