public class Course {
    private String courseCode;
    private double units;

    public Course(String courseCode, double units) {
        this.courseCode = courseCode;
        this.units = units;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public double getUnits() {
        return units;
    }

    @Override
    public String toString() {
        return courseCode + " (" + units + " units)";
    }
}
