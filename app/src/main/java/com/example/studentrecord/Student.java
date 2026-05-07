package com.example.studentrecord;

public class Student {
    private int id;
    private String name;
    private String rollNo;
    private String course;
    private String department;
    private String contact;
    private String email;
    private String imageUri;
    private String syllabusUri;

    public Student() {}

    public Student(int id, String name, String rollNo, String course, String department, String contact, String email, String imageUri, String syllabusUri) {
        this.id = id; this.name = name; this.rollNo = rollNo;
        this.course = course; this.department = department;
        this.contact = contact; this.email = email;
        this.imageUri = imageUri;
        this.syllabusUri = syllabusUri;
    }

    public Student(String name, String rollNo, String course, String department, String contact, String email, String imageUri, String syllabusUri) {
        this.name = name; this.rollNo = rollNo;
        this.course = course; this.department = department;
        this.contact = contact; this.email = email;
        this.imageUri = imageUri;
        this.syllabusUri = syllabusUri;
    }

    // Constructor without syllabusUri for backward compatibility if needed, 
    // but better to update all usages.
    public Student(int id, String name, String rollNo, String course, String department, String contact, String email, String imageUri) {
        this(id, name, rollNo, course, department, contact, email, imageUri, null);
    }

    public Student(String name, String rollNo, String course, String department, String contact, String email, String imageUri) {
        this(name, rollNo, course, department, contact, email, imageUri, null);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public String getSyllabusUri() { return syllabusUri; }
    public void setSyllabusUri(String syllabusUri) { this.syllabusUri = syllabusUri; }
}
