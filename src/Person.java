public abstract class Person {
    private String firstName;
    private String lastName;
    private int birthYear;
    private Address address; // record

    protected Person() {}

    protected Person(String firstName, String lastName, int birthYear, Address address) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthYear = birthYear;
        this.address = address;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public int getBirthYear() { return birthYear; }
    public void setBirthYear(int birthYear) { this.birthYear = birthYear; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public String getFullName() {
        return (firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName);
    }

    public abstract String getRole();
}
