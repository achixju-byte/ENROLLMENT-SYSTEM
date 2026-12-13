class RegularUndergrad extends UniversityRoles {
	private String program;
	private double discountRate = 0.0;

	public RegularUndergrad(String id, String fullName, String program) {
		super(id, fullName);
		this.program = program;
	}

	public String getProgram() {
		return program;
	}

	public double getDiscountRate() {
		return discountRate;
	}

	public void setProgram(String program) {
		this.program = program;
	}

	@Override
	public String getListSummary(int index) {
		return index + ": [UNDERGRAD] " + id + " - " + fullName + " (" + program + ")";
	}

	@Override
	protected double getMaxUnits() {
		return 24.0;
	}

	@Override
	protected String getClearedSuffix() {
		return "for exams";
	}

	@Override
	protected String getHoldMessage() {
		return fullName + " still owes PHP " + balance;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Undergrad " + fullName + " (" + id + ") registered under " + program);
	}

	@Override
	public double calculateTuitionOrStipend() {
		double ratePerUnit = 1500.0;
		double miscFee = 4500.0;
		double gross = (totalUnits * ratePerUnit) + miscFee;
		double discounted = gross - (gross * discountRate);
		balance = Math.max(0.0, discounted - totalPaid);
		return balance;
	}

	@Override
	public void applyScholarshipOrGrant(double percentage) {
		if (!isValidRate(percentage)) return;
		this.discountRate = percentage;
		System.out.println("[GRANT] Applied " + (percentage * 100) + "% discount to " + fullName);
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== OFFICIAL RECORD: " + fullName + " [" + id + "] ===");
		System.out.println("Program: " + program + " | Units: " + totalUnits);
		System.out.println("Courses: " + courses);
		System.out.println("Current Balance: PHP " + balance);
	}
}
