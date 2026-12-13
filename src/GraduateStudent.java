class GraduateStudent extends UniversityRoles {
	private String thesisTopic;
	private double researchGrant = 0.0;

	public GraduateStudent(String id, String fullName, String thesisTopic) {
		super(id, fullName);
		this.thesisTopic = thesisTopic;
	}

	public String getThesisTopic() {
		return thesisTopic;
	}

	public void setThesisTopic(String thesisTopic) {
		this.thesisTopic = thesisTopic;
	}

	@Override
	public String getListSummary(int index) {
		return index + ": [GRAD] " + id + " - " + fullName + " (Thesis: " + thesisTopic + ")";
	}

	@Override
	protected double getMaxUnits() {
		return 12.0;
	}

	@Override
	protected String getEnrollSuccessMessage(String courseCode, double units) {
		return "[ENROLL] Added grad course " + courseCode + " (" + units + " units) to " + fullName;
	}

	@Override
	protected String getHoldMessage() {
		return "Balance remaining PHP " + balance;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Grad Student " + fullName + " (" + id + ") | Thesis: " + thesisTopic);
	}

	@Override
	public double calculateTuitionOrStipend() {
		double ratePerUnit = 2800.0;
		double labAndLibraryFee = 6000.0;
		double gross = (totalUnits * ratePerUnit) + labAndLibraryFee;
		balance = Math.max(0.0, gross - researchGrant - totalPaid);
		return balance;
	}

	@Override
	public void applyScholarshipOrGrant(double flatAmount) {
		if (flatAmount < 0) {
			System.out.println("[ERROR] Research grant cannot be negative.");
			return;
		}
		this.researchGrant = flatAmount;
		System.out.println("[GRANT] Applied research grant of PHP " + flatAmount + " to " + fullName);
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== GRADUATE RECORD: " + fullName + " [" + id + "] ===");
		System.out.println("Thesis: " + thesisTopic + " | Units: " + totalUnits);
		System.out.println("Courses: " + courses);
		System.out.println("Current Balance: PHP " + balance);
	}
}