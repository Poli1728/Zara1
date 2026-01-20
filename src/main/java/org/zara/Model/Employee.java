package org.zara.Model;

import javafx.beans.property.*;

public class Employee {

    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty role;
    private final DoubleProperty salary;
    private final StringProperty photo;

    public Employee(String name, String role, double salary, String photo) {
        this(0, name, role, salary, photo);
    }

    public Employee(int id, String name, String role, double salary, String photo) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.role = new SimpleStringProperty(role);
        this.salary = new SimpleDoubleProperty(salary);
        this.photo = new SimpleStringProperty(photo);
    }


    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }


    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }


    public String getRole() { return role.get(); }
    public void setRole(String value) { role.set(value); }
    public StringProperty roleProperty() { return role; }


    public double getSalary() { return salary.get(); }
    public void setSalary(double value) { salary.set(value); }
    public DoubleProperty salaryProperty() { return salary; }

    public String getPhoto() { return photo.get(); }
    public void setPhoto(String value) { photo.set(value); }
    public StringProperty photoProperty() { return photo; }
}