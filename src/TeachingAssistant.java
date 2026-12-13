class TeachingAssistant extends UniversityRoles {
	private String assignedCourse;
	private double monthlyStipend = 18000.0;

	public TeachingAssistant(String id, String fullName, String assignedCourse) {
		super(id, fullName);
		this.assignedCourse = assignedCourse;
	}

	public String getAssignedCourse() {
		return assignedCourse;
	}

	public double getMonthlyStipend() {
		return monthlyStipend;
	}

	public void setMonthlyStipend(double monthlyStipend) {
		if (monthlyStipend < 0) {
			System.out.println("[ERROR] Stipend cannot be negative.");
			return;
		}
		this.monthlyStipend = monthlyStipend;
	}

	@Override
	public String getListSummary(int index) {
		return index + ": [TA] " + id + " - " + fullName + " (Assisting: " + assignedCourse + ")";
	}

	@Override
	protected String getEnrollSuccessMessage(String courseCode, double units) {
		return "[ENROLL] TA " + fullName + " enrolled in " + courseCode + " (" + units + " units)";
	}

	@Override
	protected String getHoldMessage() {
		return "TA owes PHP " + balance;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Teaching Assistant " + fullName + " assigned to assist " + assignedCourse);
	}

	@Override
	public double calculateTuitionOrStipend() {
		double grossTuition = (totalUnits * 2800.0) + 6000.0;
		balance = Math.max(0.0, grossTuition - monthlyStipend - totalPaid);
		return balance;
	}

	@Override
	public void applyScholarshipOrGrant(double percentage) {
		if (!isValidRate(percentage)) return;
		monthlyStipend += (monthlyStipend * percentage);
		System.out.println("[PAYROLL] Increased TA stipend to PHP " + monthlyStipend);
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== TA RECORD: " + fullName + " (Assisting: " + assignedCourse + ") ===");
		System.out.println("Enrolled: " + courses + " | Net Ledger: PHP " + balance);
	}
}