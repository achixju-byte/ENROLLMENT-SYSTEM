import java.util.Scanner;

public class Records {
    public static void handleSpecialAdminUpdate(Scanner scanner, UniversityEntityOperations target) {
        System.out.println("1. Update Thesis Topic (Grad Only)");
        System.out.println("2. Update Visa Status (Exchange Only)");
        System.out.println("3. Update Stipend Amount (TA Only)");
        System.out.print("Select update: ");

        int sub;
        try {
            sub = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid option. Please Enter a number.");
            return;
        }

        switch (sub) {
            case 1 -> {
                if (target instanceof GraduateStudent grad) {
                    System.out.print("New Thesis Topic: ");
                    String topic = scanner.nextLine().trim().replaceAll("\\s+", " ");
                    if (topic.length() < 5 || !topic.matches(".*[A-Za-z].*")) {
                        System.out.println("[ERROR] Invalid thesis topic. Enter at least 5 characters with letters.");
                        return;
                    }
                    grad.setThesisTopic(toTitleCase(topic));
                    System.out.println("Updated successfully.");
                } else {
                    System.out.println("Selected record is not a Graduate Student.");
                }
            }
            case 2 -> {
                if (target instanceof InternationalExchangeStudent ex) {
                    System.out.print("New Visa Status (ACTIVE/EXPIRED): ");
                    if (ex.setVisaStatus(scanner.nextLine().trim())) {
                        System.out.println("Updated successfully.");
                    }
                } else {
                    System.out.println("Currently selected record is not an Exchange Student. Please try again.");
                }
            }
            case 3 -> {
                if (target instanceof TeachingAssistant ta) {
                    System.out.print("New Monthly Stipend: ");
                    try {
                        double stipend = Double.parseDouble(scanner.nextLine().trim());
                        if (stipend < 0) {
                            System.out.println("[ERROR] Stipend cannot be negative.");
                            return;
                        }
                        ta.setMonthlyStipend(stipend);
                        System.out.println("Updated successfully.");
                    } catch (NumberFormatException e) {
                        System.out.println("[ERROR] Invalid stipend amount. Enter a valid number.");
                    }
                } else {
                    System.out.println("Currently selected record is not a TA.");
                }
            }
            default -> System.out.println("Invalid option. Please try again.");
        }
    }
    
    public static String toTitleCase(String input) {
        String[] words = input.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                  .append(w.substring(1))
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
