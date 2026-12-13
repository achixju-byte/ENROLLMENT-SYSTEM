interface UniversityEntityOperations {
	void registerToSystem();
	void enrollCourse(String courseCode, double units);
	String getListSummary(int index);
	void dropCourse(String courseCode);
	double calculateTuitionOrStipend();
	void processPayment(double amount);
	void applyScholarshipOrGrant(double percentage);
	void issueTranscriptOrRecord();
	void approveClearance();
}
