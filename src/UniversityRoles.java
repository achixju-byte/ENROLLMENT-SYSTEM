import java.util.ArrayList;

abstract class UniversityRoles implements UniversityEntityOperations {
	protected String id;
	protected String fullName;
	protected ArrayList<Course> courses = new ArrayList<>();
	protected double totalUnits = 0.0;
	protected double balance = 0.0;
	protected double totalPaid = 0.0;
	protected boolean cleared = false;
	public UniversityRoles(String id, String fullName) {
		this.id = id;
		this.fullName = fullName;
	}

	public String getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public double getTotalUnits() {
		return totalUnits;
	}

	public double getBalance() {
		return balance;
	}

	public double getTotalPaid() {
		return totalPaid;
	}

	public boolean isCleared() {
		return cleared;
	}

	protected double getMaxUnits() {
		return Double.MAX_VALUE;
	}

	protected boolean canEnroll() {
		return true;
	}

	protected String getEnrollBlockedMessage() {
		return "[ERROR] Cannot enroll.";
	}

	protected String getEnrollSuccessMessage(String courseCode, double units) {
		return "[ENROLL] Added " + courseCode + " (" + units + " units) to " + fullName;
	}

	protected boolean isValidRate(double rate) {
		if (rate < 0.0 || rate > 1.0) {
			System.out.println("[ERROR] Invalid rate. Enter a decimal between 0.0 and 1.0.");
			return false;
		}
		return true;
	}

	@Override
	public String getListSummary(int index) {
		return index + ": [ROLE] " + id + " - " + fullName;
	}

	@Override
	public void enrollCourse(String courseCode, double units) {
		if (!canEnroll()) {
			System.out.println(getEnrollBlockedMessage());
			return;
		}
		if (units <= 0) {
			System.out.println("[ERROR] Invalid units.");
			return;
		}
		if (totalUnits + units > getMaxUnits()) {
			System.out.println("[ERROR] Max unit load (" + getMaxUnits() + ") exceeded for " + fullName);
			return;
		}
		courses.add(new Course(courseCode, units));
		totalUnits += units;
		System.out.println(getEnrollSuccessMessage(courseCode, units));
	}

	@Override
	public void dropCourse(String courseCode) {
		for (int i = 0; i < courses.size(); i++) {
			Course c = courses.get(i);
			if (c.getCourseCode().equalsIgnoreCase(courseCode)) {
				courses.remove(i);
				totalUnits = Math.max(0.0, totalUnits - c.getUnits());
				calculateTuitionOrStipend();
				System.out.println("[DROP] Dropped " + courseCode + " for " + fullName);
				return;
			}
		}
		System.out.println("[WARN] Course not found.");
	}

	@Override
	public void processPayment(double amount) {
		if (amount <= 0) {
			System.out.println("[ERROR] Invalid payment amount.");
			return;
		}
		if (amount > balance) {
			System.out.println("[ERROR] Payment exceeds current balance of PHP " + balance);
			return;
		}
		totalPaid += amount;
		balance = Math.max(0.0, balance - amount);
		System.out.println("[BILLING] Payment of PHP " + amount + " received. Remaining balance: PHP " + balance);
	}

	protected boolean canClear() {
		return balance <= 0;
	}

	protected String getClearedSuffix() {
		return "";
	}

	protected String getHoldMessage() {
		return "Remaining balance of PHP " + balance;
	}

	@Override
	public void approveClearance() {
		cleared = canClear();
		if (cleared) {
			String suffix = getClearedSuffix();
			System.out.println("[CLEARANCE] " + fullName + " is CLEARED" + (suffix.isEmpty() ? "." : " " + suffix + "."));
		} else {
			System.out.println("[CLEARANCE] HOLD: " + getHoldMessage());
		}
	}
}