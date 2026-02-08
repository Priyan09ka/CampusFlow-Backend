package com.school.sms.academic.classroom.entity;

import com.school.sms.academic.subject.entity.Subject;
import com.school.sms.teacher.entity.Teacher;
import jakarta.persistence.*;

@Entity
public class SubjectTeacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne
    @JoinColumn(name = "classroom_id")
    private Classroom classroom;

}
