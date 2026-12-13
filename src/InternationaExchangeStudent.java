class InternationalExchangeStudent extends UniversityRoles {
    private String homeUniversity;
    private String visaStatus;
    private double surchargeDiscountRate = 0.0;

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = homeUniversity;
        this.visaStatus = visaStatus;
    }

    public String getHomeUniversity() {
        return homeUniversity;
    }

    public String getVisaStatus() {
        return visaStatus;
    }

    public boolean setVisaStatus(String visaStatus) {
        if (!visaStatus.equalsIgnoreCase("ACTIVE") && !visaStatus.equalsIgnoreCase("EXPIRED")) {
            System.out.println("[ERROR] Visa status must be ACTIVE or EXPIRED.");
            return false;
        }
        this.visaStatus = visaStatus.toUpperCase();
        return true;
    }

    @Override
    public String getListSummary(int index) {
        return index + ": [EXCHANGE] " + id + " - " + fullName + " (" + homeUniversity + ")";
    }

    @Override
    protected boolean canEnroll() {
        return "ACTIVE".equalsIgnoreCase(visaStatus);
    }

    @Override
    protected String getEnrollBlockedMessage() {
        return "[ERROR] Cannot enroll. Visa is not ACTIVE.";
    }

    @Override
    protected String getEnrollSuccessMessage(String courseCode, double units) {
        return "[ENROLL] Exchange student enrolled in " + courseCode + " (" + units + " units)";
    }

    @Override
    protected boolean canClear() {
        return balance <= 0 && "ACTIVE".equalsIgnoreCase(visaStatus);
    }

    @Override
    protected String getClearedSuffix() {
        return "for departure/exams";
    }

    @Override
    protected String getHoldMessage() {
        return "Check balance or visa status.";
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Exchange Student " + fullName + " from " + homeUniversity + " (Visa: " + visaStatus + ")");
    }

    @Override
    public double calculateTuitionOrStipend() {
        double adminFee = 5000.0;
        double foreignStudentSurcharge = 7500.0 * (1.0 - surchargeDiscountRate);
        balance = Math.max(0.0, adminFee + foreignStudentSurcharge - totalPaid);
        return balance;
    }

    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        if (amount > balance) {
            System.out.println("[ERROR] Payment exceeds remaining balance of PHP " + balance);
            return;
        }
        totalPaid += amount;
        balance = Math.max(0.0, balance - amount);
        System.out.println("[BILLING] Foreign wire/cash payment of PHP " + amount + ". Remaining: PHP " + balance);
    }

    @Override
    public void applyScholarshipOrGrant(double percentage) {
        if (!isValidRate(percentage)) return;
        this.surchargeDiscountRate = percentage;
        calculateTuitionOrStipend();
        System.out.println("[GRANT] Applied partner MOU discount to surcharge.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== EXCHANGE RECORD: " + fullName + " (" + homeUniversity + ") ===");
        System.out.println("Visa: " + visaStatus + " | Courses: " + courses + " | Due: PHP " + balance);
    }
}
