import java.util.ArrayList;

class ExternalAuditor extends UniversityRoles {
    private String organization;
    private double appliedDiscount = 0.0;
    private boolean paymentStarted = false;
    private ArrayList<String> discountedCourses = new ArrayList<>();

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    public String getOrganization() {
        return organization;
    }

    @Override
    public String getListSummary(int index) {
        return index + ": [AUDITOR] " + id + " - " + fullName + " (" + organization + ")";
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + fullName + " from " + organization);
    }

    @Override
    public void enrollCourse(String courseCode, double units) {
        if (units <= 0 || units > 4) {
            System.out.println("[ERROR] Invalid course units.");
            return;
        }
        courses.add(new Course(courseCode, units));
        totalUnits += units;
        if (appliedDiscount > 0 && !paymentStarted) {
            discountedCourses.add(courseCode.toUpperCase());
        }
        calculateTuitionOrStipend();
        System.out.println("[AUDIT] Added " + courseCode + " (" + units + " units) to audit list.");
    }

    @Override
    public void dropCourse(String courseCode) {
        boolean removed = courses.removeIf(c -> c.getCourseCode().equalsIgnoreCase(courseCode));
        if (removed) {
            discountedCourses.removeIf(code -> code.equalsIgnoreCase(courseCode));
            totalUnits = 0.0;
            for (Course c : courses) {
                totalUnits += c.getUnits();
            }
            calculateTuitionOrStipend();
            System.out.println("[AUDIT] Removed " + courseCode);
        } else {
            System.out.println("[ERROR] Course not found.");
        }
    }

    @Override
    public double calculateTuitionOrStipend() {
        double totalTuition = 0.0;
        double discountedAmount = 0.0;
        for (Course course : courses) {
            double courseFee = course.getUnits() * 2000.0;
            totalTuition += courseFee;
            if (discountedCourses.contains(course.getCourseCode().toUpperCase())) {
                discountedAmount += courseFee * appliedDiscount;
            }
        }
        balance = Math.max(0.0, totalTuition - discountedAmount - totalPaid);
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
        paymentStarted = true;
        totalPaid += amount;
        balance = Math.max(0.0, balance - amount);
        System.out.println("[BILLING] Audit fee paid: PHP " + amount + ". Remaining: PHP " + balance);
    }

    @Override
    public void applyScholarshipOrGrant(double percentage) {
        if (percentage <= 0.0 || percentage >= 1.0) {
            System.out.println("[ERROR] Invalid discount. Enter a decimal (e.g., 0.50 for 50%).");
            return;
        }
        appliedDiscount = percentage;
        discountedCourses.clear();
        for (Course course : courses) {
            discountedCourses.add(course.getCourseCode().toUpperCase());
        }
        calculateTuitionOrStipend();
        System.out.println("[BILLING] Corporate partner discount applied.");
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + fullName + " ===");
        for (Course course : courses) {
            System.out.println(course.getCourseCode() + " (" + course.getUnits() + " units)");
        }
    }

    @Override
    public void approveClearance() {
        cleared = balance <= 0;
        System.out.println("[CLEARANCE] Library/Campus pass " + (cleared ? "ACTIVE" : "SUSPENDED"));
    }
}