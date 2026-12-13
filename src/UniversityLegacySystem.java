import java.util.ArrayList;
import java.util.Scanner;

public class UniversityLegacySystem {

	public static ArrayList<UniversityEntityOperations> database = new ArrayList<>();

	public static Scanner scanner = new Scanner(System.in);

	public static void main(String[] args) {
		database.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
		database.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
		database.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
		database.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
		database.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));

		boolean running = true;

		while (running) {
			printMenu();
			int choice = Integer.parseInt(scanner.nextLine().trim());

			switch (choice) {
			case 0 -> {
					running = false;
					System.out.println("Shutting down University Enrollment System...");
				}
			case 1 -> listRecords();
			case 2 -> registerPerson();
			case 3 -> enrollCourseAction();
			case 4 -> dropCourseAction();
			case 5 -> assessAndGrantAction();
			case 6 -> paymentAction();
			case 7 -> recordAndClearanceAction();
			case 8 -> specialAdminUpdateAction();
				default -> System.out.println("Invalid option.");
			}
		}
		scanner.close();
	}

	private static void printMenu() {
		System.out.println("\n=======================================================");
		System.out.println("   UNIVERSITY ENROLLMENT & BILLING SYSTEM (LEGACY v1)  ");
		System.out.println("=======================================================");
		System.out.println("1. List All Registered Records");
		System.out.println("2. Register New Person");
		System.out.println("3. Enroll Course");
		System.out.println("4. Drop Course");
		System.out.println("5. Assess Tuition / Billing & Apply Grant");
		System.out.println("6. Process Payment");
		System.out.println("7. View Official Record & Check Clearance");
		System.out.println("8. Special Administrative Update");
		System.out.println("0. Exit System");
		System.out.print("Select option: ");
	}

	private static void listRecords() {
		for (int i = 0; i < database.size(); i++) {
			System.out.println(database.get(i).getListSummary(i));
		}
	}

	private static void registerPerson() {
		System.out.print("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
		int type = Integer.parseInt(scanner.nextLine().trim());

		System.out.print("Enter ID (format YYYY-NNN, e.g., 2026-006): ");
		String id = scanner.nextLine().trim().toUpperCase();
		if (!id.matches("\\d{4}-\\d{3,4}")) {
			System.out.println("[ERROR] Invalid ID format. Follow YYYY-NNN (e.g., 2026-006).");
			return;
		}

		System.out.print("Enter Full Name: ");
		String name = scanner.nextLine();

		UniversityEntityOperations created = switch (type) {
		case 1 -> {
				System.out.print("Enter Degree Program: ");
				yield new RegularUndergrad(id, name, scanner.nextLine());
			}
		case 2 -> {
				System.out.print("Enter Thesis Topic: ");
				yield new GraduateStudent(id, name, scanner.nextLine());
			}
		case 3 -> {
				System.out.print("Enter Home University: ");
				String uni = scanner.nextLine();
				System.out.print("Enter Visa Status (ACTIVE/EXPIRED): ");
				yield new InternationalExchangeStudent(id, name, uni, scanner.nextLine());
			}
		case 4 -> {
				System.out.print("Enter Assigned Course to Assist: ");
				yield new TeachingAssistant(id, name, scanner.nextLine());
			}
		case 5 -> {
				System.out.print("Enter External Organization: ");
				yield new ExternalAuditor(id, name, scanner.nextLine());
			}
			default -> null;
		};

		if (created == null) {
			System.out.println("[ERROR] Unknown type.");
			return;
		}
		created.registerToSystem();
		database.add(created);
	}

	private static void enrollCourseAction() {
		UniversityEntityOperations entity = selectEntity();
		if (entity == null) return;

		System.out.print("Course Code (e.g., IT202): ");
		String code = scanner.nextLine().trim().toUpperCase();
		if (!code.matches("[A-Z]{2,6}[0-9]{3}")) {
			System.out.println("[ERROR] Invalid course code format.");
			return;
		}
		System.out.print("Units: ");
		double units = Double.parseDouble(scanner.nextLine().trim());
		entity.enrollCourse(code, units);
	}

	private static void dropCourseAction() {
		UniversityEntityOperations entity = selectEntity();
		if (entity == null) return;

		System.out.print("Enter course code to drop: ");
		String courseCode = scanner.nextLine().trim().toUpperCase();
		entity.dropCourse(courseCode);
	}

	private static void assessAndGrantAction() {
		UniversityEntityOperations entity = selectEntity();
		if (entity == null) return;

		double initialDue = entity.calculateTuitionOrStipend();
		System.out.println("[ASSESSMENT] Initial Computed Amount: PHP " + initialDue);
		System.out.print("Apply Grant/Discount? (y/n): ");
		if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
			if (entity instanceof GraduateStudent) {
				System.out.print("Enter flat research grant in PHP: ");
			} else {
				System.out.print("Enter discount rate (e.g., 0.20 for 20%): ");
			}
			double val = Double.parseDouble(scanner.nextLine().trim());

			if (!(entity instanceof GraduateStudent) && (val < 0 || val > 1)) {
				System.out.println("[ERROR] Invalid discount input.");
				return;
			}
			entity.applyScholarshipOrGrant(val);

			System.out.println("[ASSESSMENT] Updated Amount: PHP " + entity.calculateTuitionOrStipend());
		}
	}

	private static void paymentAction() {
		UniversityEntityOperations entity = selectEntity();
		if (entity == null) return;

		entity.calculateTuitionOrStipend();

		System.out.print("Enter Payment Amount (PHP): ");
		try {
			double amt = Double.parseDouble(scanner.nextLine().trim());
			if (amt <= 0) {
				System.out.println("[ERROR] Payment amount cannot be less than 1. Please try again.");
				return;
			}
			entity.processPayment(amt);
		} catch (NumberFormatException e) {
			System.out.println("[ERROR] Invalid payment amount. Please enter numbers only.");
		}
	}

	private static void recordAndClearanceAction() {
		UniversityEntityOperations entity = selectEntity();
		if (entity == null) return;

		entity.issueTranscriptOrRecord();
		entity.approveClearance();
	}

	private static void specialAdminUpdateAction() {
		UniversityEntityOperations target = selectEntity();
		if (target == null) return;

		Records.handleSpecialAdminUpdate(scanner, target);
	}

	public static UniversityEntityOperations selectEntity() {
		if (database.isEmpty()) {
			System.out.println("[ERROR] No records available.");
			return null;
		}
		System.out.print("Enter Record Index (0 to " + (database.size() - 1) + "): ");
		int idx = Integer.parseInt(scanner.nextLine().trim());
		if (idx < 0 || idx >= database.size()) {
			System.out.println("[ERROR] Invalid index.");
			return null;
		}
		return database.get(idx);
	}
}