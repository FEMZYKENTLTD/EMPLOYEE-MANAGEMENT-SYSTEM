package com.femzyk;

import javafx.beans.property.*;

/**
 * Employee model — JavaFX Properties for live TableView binding.
 * Each field has a Property, getter, setter, and property accessor.
 *
 * Author: Olufemi Keripe (femzyk)
 * CS 1102 Unit 8
 */
public class Employee {

    private final IntegerProperty id;
    private final StringProperty  name;
    private final IntegerProperty age;
    private final StringProperty  department;
    private final DoubleProperty  salary;

    // Constructor with DB id (used when loading from SQLite)
    public Employee(int id, String name, int age, String department, double salary) {
        this.id         = new SimpleIntegerProperty(id);
        this.name       = new SimpleStringProperty(name);
        this.age        = new SimpleIntegerProperty(age);
        this.department = new SimpleStringProperty(department);
        this.salary     = new SimpleDoubleProperty(salary);
    }

    // Constructor without id (used when inserting new record)
    public Employee(String name, int age, String department, double salary) {
        this(0, name, age, department, salary);
    }

    // ── ID ──
    public int getId()               { return id.get(); }
    public void setId(int v)         { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    // ── Name ──
    public String getName()               { return name.get(); }
    public void setName(String v)         { name.set(v); }
    public StringProperty nameProperty()  { return name; }

    // ── Age ──
    public int getAge()                    { return age.get(); }
    public void setAge(int v)              { age.set(v); }
    public IntegerProperty ageProperty()   { return age; }

    // ── Department ──
    public String getDepartment()              { return department.get(); }
    public void setDepartment(String v)        { department.set(v); }
    public StringProperty departmentProperty() { return department; }

    // ── Salary ──
    public double getSalary()              { return salary.get(); }
    public void setSalary(double v)        { salary.set(v); }
    public DoubleProperty salaryProperty() { return salary; }

    @Override
    public String toString() {
        return String.format("%-18s | Age: %2d | Dept: %-15s | Salary: $%,.2f",
                getName(), getAge(), getDepartment(), getSalary());
    }
}
