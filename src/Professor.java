public final class Professor extends Person implements AcademicRole, Contactable {
    private String email;
    private String phone;
    private String title; // npr. "doc.dr.sc."

    public Professor() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override public String getEmail() { return email; }
    @Override public void setEmail(String email) { this.email = email; }

    @Override public String getPhone() { return phone; }
    @Override public void setPhone(String phone) { this.phone = phone; }

    @Override public String getRole() { return "PROFESSOR"; }
    @Override public String roleName() { return "Professor"; }

    @Override public String toString() {
        String t = (title == null || title.isBlank()) ? "" : (title + " ");
        return t + getFullName();
    }
}
