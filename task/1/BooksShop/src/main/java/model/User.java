package model;


public record User(String firstName, String lastName) { //TODO: add id
    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
