/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.login.loginapp;

/**
 *
 * @author masem
 */
import java.io.*;
import java.util.*;

public class LoginApp {
    private final List<User> users = new ArrayList<>();

    public static void main(String[] args) {
        LoginApp app = new LoginApp();
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("── Account Registration ──");

            // Allow multiple accounts until user decides to stop
            while (true) {
                System.out.print("First Name: ");
                String firstName = scanner.nextLine().trim();

                System.out.print("Last Name: ");
                String lastName = scanner.nextLine().trim();

                System.out.print("Username: ");
                String username = scanner.nextLine().trim();

                System.out.print("Password: ");
                String password = scanner.nextLine();

                System.out.print("Cell Phone: ");
                String cellPhone = scanner.nextLine().trim();

                app.registerUser(firstName, lastName, username, password, cellPhone);

                System.out.print("Do you want to add another account? (yes/no): ");
                String choice = scanner.nextLine().trim();
                if (!choice.equalsIgnoreCase("yes")) break;
            }

            // Login phase
            System.out.println("\n── Login ──");
            System.out.print("Enter username: ");
            String loginUsername = scanner.nextLine().trim();

            System.out.print("Enter password: ");
            String loginPassword = scanner.nextLine();

            String loginStatus = app.returnLoginStatus(loginUsername, loginPassword);
            System.out.println(loginStatus);

            User loggedIn = app.getUserByCredentials(loginUsername, loginPassword);
            if (loggedIn != null) {
                System.out.println("You have successfully logged in!\n");
                System.out.println("Welcome to QuickChat.");

                // set sender name for messages
                Message.setSenderName(loggedIn.getFullName());

                System.out.print("How many messages do you want to send? ");
                int numMessages;
                try {
                    numMessages = Integer.parseInt(scanner.nextLine().trim());
                    if (numMessages < 0) numMessages = 0;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Returning to menu.\n");
                    numMessages = 0;
                }

                boolean chatRunning = true;
                int msgCount = 0;

                while (chatRunning) {
                    System.out.println("\n--- QUICKCHAT ---");
                    System.out.println("1) Send Messages");
                    System.out.println("2) Show recently sent messages");
                    System.out.println("3) Stored Messages");
                    System.out.println("4) Quit");
                    System.out.print("Your choice: ");
                    String chatChoice = scanner.nextLine().trim();

                    switch (chatChoice) {
                        case "1" -> {
                            while (msgCount < numMessages) {
                                msgCount++;
                                System.out.println("\n--- MESSAGE " + msgCount + " of " + numMessages + " ---");

                                Message msg = new Message(msgCount, scanner);

                                // Recipient validation
                                String cell;
                                while (true) {
                                    System.out.print("Recipient cell (e.g. +27831234567): ");
                                    cell = scanner.nextLine().trim();
                                    String cellCheck = msg.checkRecipientCell(cell);
                                    System.out.println(cellCheck);
                                    if (cellCheck.equals("Cell number accepted.")) break;
                                }
                                msg.setRecipient(cell);

                                // Message text validation
                                String text;
                                while (true) {
                                    System.out.print("Message (max 250 chars): ");
                                    text = scanner.nextLine();
                                    if (text.length() > 250) {
                                        System.out.println("Please enter a message of less than 250 characters.");
                                    } else if (text.trim().isEmpty()) {
                                        System.out.println("Message cannot be empty.");
                                    } else {
                                        System.out.println("Message received.");
                                        break;
                                    }
                                }
                                msg.setMessageText(text);

                                // Build hash
                                String hash = msg.createMessageHash();

                                // Show details
                                System.out.println("\n--- MESSAGE DETAILS ---");
                                System.out.println("Message ID   : " + msg.getMessageID());
                                System.out.println("Message Hash : " + hash);
                                System.out.println("Recipient    : " + msg.getRecipient());
                                System.out.println("Message      : " + msg.getMessageText());

                                // Send/discard/store
                                String result = msg.sentMessage();
                                System.out.println(result);
                            }

                            System.out.println("\nAll messages have been entered.");
                            System.out.println(Message.printMessages());
                            System.out.println("Total messages sent: " + Message.returnTotalMessages());
                        }

                        case "2" -> System.out.println(Message.printMessages());

                        case "3" -> StoredMessagesMenu.show(scanner);

                        case "4" -> {
                            System.out.println(Message.printMessages());
                            System.out.println("Total messages sent: " + Message.returnTotalMessages());
                            chatRunning = false;
                        }

                        default -> System.out.println("Please enter 1, 2, 3, or 4.");
                    }
                }
            }

            // Show all accounts created
            System.out.println("\n── All Registered Users ──");
            app.printAllUsers();
        }
    }

    public void registerUser(String firstName, String lastName,
                             String username, String password,
                             String cellPhone) {
        User newUser = new User(firstName, lastName, username, password, cellPhone);
        users.add(newUser);
        System.out.println("Account created! Welcome, " + firstName + ".");
    }

    public boolean loginUser(String username, String password) {
        return getUserByCredentials(username, password) != null;
    }

    public String returnLoginStatus(String username, String password) {
        User u = getUserByCredentials(username, password);
        if (u != null) {
            return "Welcome " + u.getFirstName() + " " + u.getLastName() + ", it is great to see you again.";
        }
        return "Username or password incorrect, please try again.";
    }

    private User getUserByCredentials(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) return user;
        }
        return null;
    }

    public void printAllUsers() {
        for (User user : users) {
            System.out.println("First Name: " + user.getFirstName());
            System.out.println("Last Name:  " + user.getLastName());
            System.out.println("Username:   " + user.getUsername());
            System.out.println("Password:   " + mask(user.getPassword()));
            System.out.println("Cell Phone: " + user.getCellPhone());
            System.out.println("---------------------------");
        }
    }

    private String mask(String s) {
        if (s == null) return "";
        return "*".repeat(Math.max(0, Math.min(8, s.length())));
    }
}

class User {
    private final String firstName;
    private final String lastName;
    private final String username;
    private final String password;
    private final String cellPhone;

    public User(String firstName, String lastName, String username, String password, String cellPhone) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.username  = username;
        this.password  = password;
        this.cellPhone = cellPhone;
    }

    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getCellPhone() { return cellPhone; }
    public String getFullName()  { return firstName + " " + lastName; }
}

class Message {
    private final String messageID;
    private final int messageNumber;
    private String recipient;
    private String messageText;
    private String messageHash;
    private final Scanner scanner;

    // centralized storage arrays
    private static final ArrayList<String> allSentMessages = new ArrayList<>();
    private static final ArrayList<String> sentMessagesArray = new ArrayList<>();
    private static final ArrayList<String> disregardedMessages = new ArrayList<>();
    private static final ArrayList<String> storedMessagesArray = new ArrayList<>();
    private static final ArrayList<String> messageHashArray = new ArrayList<>();
    private static final ArrayList<String> messageIDArray = new ArrayList<>();
    private static int totalMessagesSent = 0;

    // sender name for stored messages
    static String senderName = "Unknown Sender";

    public Message(int messageNumber, Scanner scanner) {
        this.messageNumber = messageNumber;
        this.scanner = scanner;
        this.messageID = generateID();
    }

    private String generateID() {
        long id = (long)(Math.random() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id);
    }

    public static void setSenderName(String name) {
        if (name != null && !name.trim().isEmpty()) senderName = name;
    }

    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    public String checkRecipientCell(String cell) {
        if (cell != null && cell.startsWith("+") && cell.length() <= 12) return "Cell number accepted.";
        return "Invalid cell number. Must start with + and be no more than 12 characters.";
    }

    public String createMessageHash() {
        String idStart = messageID.length() >= 2 ? messageID.substring(0, 2) : messageID;
        String[] words = (messageText == null || messageText.trim().isEmpty()) ? new String[] {"", ""} : messageText.trim().split("\\s+");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord = words.length > 0 ? words[words.length - 1] : "";
        messageHash = (idStart + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
        return messageHash;
    }

    public String sentMessage() {
        System.out.println("\nWhat would you like to do?");
        System.out.println("1) Send Message");
        System.out.println("2) Discard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Your choice: ");
        String choice = scanner.nextLine().trim();

        String entry = messageID + "\t" + messageHash + "\t" + recipient
                + "\t" + messageText + "\t" + senderName;

        switch (choice) {
            case "1" -> {
                totalMessagesSent++;
                allSentMessages.add("ID: " + messageID + "  |  Hash: " + messageHash +
                        "  |  To: " + recipient + "  |  Msg: " + messageText);
                sentMessagesArray.add(entry);
                messageHashArray.add(messageHash);
                messageIDArray.add(messageID);
                return "Message successfully sent.";
            }
            case "2" -> {
                disregardedMessages.add(entry);
                return "Message discarded.";
            }
            case "3" -> {
                storeMessage();              // still writes to JSON as before
                storedMessagesArray.add(entry);
                messageHashArray.add(messageHash);
                messageIDArray.add(messageID);
                return "Message successfully stored.";
            }
            default -> {
                return "Invalid choice.";
            }
        }
    }

    private void storeMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"messageID\": \"").append(escapeJson(messageID)).append("\",\n");
        sb.append("  \"sender\": \"").append(escapeJson(senderName)).append("\",\n");
        sb.append("  \"recipient\": \"").append(escapeJson(recipient)).append("\",\n");
        sb.append("  \"message\": \"").append(escapeJson(messageText)).append("\",\n");
        sb.append("  \"hash\": \"").append(escapeJson(messageHash)).append("\"\n");
        sb.append("}\n");

        try (FileWriter fw = new FileWriter("stored_messages.json", true)) {
            fw.write(sb.toString());
            System.out.println("Saved to stored_messages.json");
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    public static String printMessages() {
        if (allSentMessages.isEmpty()) return "No messages were sent this session.";
        StringBuilder sb = new StringBuilder("\n===== ALL SENT MESSAGES =====\n");
        for (String msg : allSentMessages) {
            sb.append("→ ").append(msg).append("\n");
        }
        return sb.toString();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    // File-based stored messages loader (simple JSON lines as written above)
    public static void loadStoredMessagesFromFile() {
        storedMessagesArray.clear();
        File file = new File("stored_messages.json");
        if (!file.exists()) { System.out.println("No stored messages file found."); return; }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String id = "", hash = "", recip = "", msg = "", sender = "";

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if      (line.contains("\"messageID\""))  id     = jsonValue(line);
                else if (line.contains("\"sender\""))     sender = jsonValue(line);
                else if (line.contains("\"recipient\""))  recip  = jsonValue(line);
                else if (line.contains("\"message\""))    msg    = jsonValue(line);
                else if (line.contains("\"hash\""))       hash   = jsonValue(line);
                else if (line.startsWith("}") && !id.isEmpty()) {
                    storedMessagesArray.add(id + "\t" + hash + "\t" + recip + "\t" + msg + "\t" + sender);
                    if (!messageIDArray.contains(id))     messageIDArray.add(id);
                    if (!messageHashArray.contains(hash)) messageHashArray.add(hash);
                    id = ""; hash = ""; recip = ""; msg = ""; sender = "";
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    private static String jsonValue(String line) {
        int keyClose = line.indexOf('"', line.indexOf('"') + 1);
        int colon    = line.indexOf(':', keyClose);
        if (colon < 0) return "";
        String val = line.substring(colon + 1).trim();
        if (val.endsWith(",")) val = val.substring(0, val.length() - 1).trim();
        if (val.startsWith("\"") && val.endsWith("\"")) return val.substring(1, val.length() - 1);
        return val;
    }

    public static String displayStoredSenderRecipient() {
        if (storedMessagesArray.isEmpty()) return "No stored messages found.";
        StringBuilder sb = new StringBuilder("\n--- STORED MESSAGES: SENDER & RECIPIENT ---\n");
        for (String raw : storedMessagesArray) {
            String[] p = raw.split("\t", -1);
            String sender = (p.length > 4 && !p[4].isEmpty()) ? p[4] : senderName;
            sb.append("Sender: ").append(sender)
              .append("  |  Recipient: ").append(p[2]).append("\n");
        }
        return sb.toString();
    }

    // Simple helpers used by StoredMessagesMenu (stubs you can expand)
    public static String getLongestMessage() {
        loadStoredMessagesFromFile();
        String longest = "";
        for (String raw : storedMessagesArray) {
            String[] p = raw.split("\t", -1);
            if (p.length > 3 && p[3].length() > longest.length()) longest = p[3];
        }
        return longest.isEmpty() ? "No stored messages." : longest;
    }

    public static String searchMessageByID(String id) {
        loadStoredMessagesFromFile();
        for (String raw : storedMessagesArray) {
            if (raw.startsWith(id + "\t")) return raw;
        }
        return "No message with that ID found.";
    }

    public static String searchMessagesByRecipient(String recip) {
        loadStoredMessagesFromFile();
        StringBuilder sb = new StringBuilder();
        for (String raw : storedMessagesArray) {
            String[] p = raw.split("\t", -1);
            if (p.length > 2 && p[2].equals(recip)) sb.append(raw).append("\n");
        }
        return sb.length() == 0 ? "No messages for that recipient." : sb.toString();
    }

    public static String deleteMessageByHash(String hash) {
        loadStoredMessagesFromFile();
        boolean removed = false;
        Iterator<String> it = storedMessagesArray.iterator();
        while (it.hasNext()) {
            String raw = it.next();
            String[] p = raw.split("\t", -1);
            if (p.length > 1 && p[1].equals(hash)) {
                it.remove();
                removed = true;
            }
        }
        if (removed) {
            // rewrite file
            try (FileWriter fw = new FileWriter("stored_messages.json", false)) {
                for (String raw : storedMessagesArray) {
                    String[] p = raw.split("\t", -1);
                    StringBuilder sb = new StringBuilder();
                    sb.append("{\n");
                    sb.append("  \"messageID\": \"").append(escapeStatic(p,0)).append("\",\n");
                    sb.append("  \"sender\": \"").append(escapeStatic(p,4)).append("\",\n");
                    sb.append("  \"recipient\": \"").append(escapeStatic(p,2)).append("\",\n");
                    sb.append("  \"message\": \"").append(escapeStatic(p,3)).append("\",\n");
                    sb.append("  \"hash\": \"").append(escapeStatic(p,1)).append("\"\n");
                    sb.append("}\n");
                    fw.write(sb.toString());
                }
            } catch (IOException e) {
                return "Deleted from memory but failed to rewrite file: " + e.getMessage();
            }
            return "Message(s) deleted.";
        }
        return "No message with that hash found.";
    }

    private static String escapeStatic(String[] p, int idx) {
        if (p.length <= idx) return "";
        return p[idx].replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    public static String displayFullReport() {
        loadStoredMessagesFromFile();
        if (storedMessagesArray.isEmpty()) return "No stored messages.";
        StringBuilder sb = new StringBuilder("\n--- FULL STORED MESSAGES REPORT ---\n");
        for (String raw : storedMessagesArray) {
            sb.append(raw).append("\n");
        }
        return sb.toString();
    }

    public void setRecipient(String r) { recipient = r; }
    public void setMessageText(String m) { messageText = m; }

    public String getMessageID() { return messageID; }
    public String getMessageHash() { return messageHash; }
    public String getRecipient() { return recipient; }
    public String getMessageText() { return messageText; }
}

class StoredMessagesMenu {

    static void show(Scanner scanner) {
        Message.loadStoredMessagesFromFile(); // refresh from JSON on every entry
        boolean running = true;

        while (running) {
            System.out.println("\n--- STORED MESSAGES ---");
            System.out.println("a) Sender & recipient of all stored messages");
            System.out.println("b) Longest message");
            System.out.println("c) Search by message ID");
            System.out.println("d) Search by recipient");
            System.out.println("e) Delete message by hash");
            System.out.println("f) Full message report");
            System.out.println("q) Back to QuickChat menu");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().toLowerCase().trim();

            switch (choice) {
                case "a" -> System.out.println(Message.displayStoredSenderRecipient());
                case "b" -> System.out.println("Longest message: " + Message.getLongestMessage());
                case "c" -> {
                    System.out.print("Enter message ID: ");
                    System.out.println(Message.searchMessageByID(scanner.nextLine().trim()));
                }
                case "d" -> {
                    System.out.print("Enter recipient number: ");
                    System.out.println(Message.searchMessagesByRecipient(scanner.nextLine().trim()));
                }
                case "e" -> {
                    System.out.print("Enter message hash: ");
                    System.out.println(Message.deleteMessageByHash(scanner.nextLine().trim()));
                }
                case "f" -> System.out.println(Message.displayFullReport());
                case "q" -> running = false;
                default -> System.out.println("Invalid. Enter a-f or q.");
            }
        }
    }
}
