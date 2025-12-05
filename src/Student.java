public final class Student extends Person implements AcademicRole, Contactable {
    private String jmbag;
    private String email;
    private String phone;

    public Student() {}

    public String getJmbag() { return jmbag; }
    public void setJmbag(String jmbag) { this.jmbag = jmbag; }

    @Override public String getEmail() { return email; }
    @Override public void setEmail(String email) { this.email = email; }

    @Override public String getPhone() { return phone; }
    @Override public void setPhone(String phone) { this.phone = phone; }

    @Override public String getRole() { return "STUDENT"; }
    @Override public String roleName() { return "Student"; }

    @Override public String toString() {
        return getFullName() + " (" + (jmbag == null ? "" : jmbag) + ")";
    }
}
