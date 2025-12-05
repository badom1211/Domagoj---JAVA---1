import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Enrollment {
    private Student student;
    private Course course;
    private LocalDateTime dateTime;

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public String toString(DateTimeFormatter fmt){
        String s = (student==null? "(nema studenta)" : student.toString());
        String c = (course==null? "(nema kolegija)" : course.toString());
        String d = (dateTime==null? "(nema datuma)" : dateTime.format(fmt));
        return s + " upisan na " + c + " " + d;
    }
    @Override public String toString(){ return toString(DateTimeFormatter.ISO_LOCAL_DATE_TIME); }
}
