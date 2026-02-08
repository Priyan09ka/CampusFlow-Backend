package com.school.sms.academic.classroom.entity;

import com.school.sms.student.entity.Student;
import com.school.sms.teacher.entity.Teacher;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Classroom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String className;
    private String section;
    @OneToMany(mappedBy = "classroom",cascade = CascadeType.ALL)
    private List<Student> students;

    @OneToOne
    @JoinColumn(name = "classteacher_id")
    private Teacher classTeacher;

    public Teacher getClassTeacher() {
        return classTeacher;
    }

    public void setClassTeacher(Teacher classTeacher) {
        this.classTeacher = classTeacher;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }
}
