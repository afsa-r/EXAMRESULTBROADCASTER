import java.io.Serializable;

/**
 * Model class representing an exam result
 */
public class ExamResult implements Serializable {
    private String studentId;
    private String studentName;
    private String subject;
    private double score;
    private String grade;
    private String timestamp;

    public ExamResult(String studentId, String studentName, String subject, double score) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.score = score;
        this.grade = calculateGrade(score);
        this.timestamp = java.time.LocalDateTime.now().toString();
    }

    private String calculateGrade(double score) {
        if (score >= 90) return "A+";
        if (score >= 85) return "A";
        if (score >= 80) return "B+";
        if (score >= 75) return "B";
        if (score >= 70) return "C+";
        if (score >= 65) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    // Getters
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getSubject() { return subject; }
    public double getScore() { return score; }
    public String getGrade() { return grade; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("RESULT|%s|%s|%s|%.2f|%s|%s", 
            studentId, studentName, subject, score, grade, timestamp);
    }

    public static ExamResult fromString(String data) {
        String[] parts = data.split("\\|");
        if (parts.length >= 5 && parts[0].equals("RESULT")) {
            try {
                String studentId = parts[1];
                String studentName = parts[2];
                String subject = parts[3];
                double score = Double.parseDouble(parts[4]);
                ExamResult result = new ExamResult(studentId, studentName, subject, score);
                if (parts.length > 5) result.grade = parts[5];
                if (parts.length > 6) result.timestamp = parts[6];
                return result;
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}

