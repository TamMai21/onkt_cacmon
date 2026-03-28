import core.entity.*;
import infrastructure.db.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

public class DemoCreateDatabaseSchema {
    public static void main(String[] args) {

        EntityTransaction tx = null;
        try(EntityManager em = JPAUtil.getEntityManager()){
            tx = em.getTransaction();
            tx.begin();
            //CRUD operations
//
//            Person person1 = Student.builder().id("STU_678").firstName("Lan").lastName("Le").enrollmentDate(LocalDateTime.now()).build();
//            Person person2 = Instructor.builder().id("IST_678").firstName("John").lastName("Smith").hireDate(LocalDateTime.now()).build();
//
////            em.persist(person1);
////            em.persist(person2);
//
//            Course course1 = OnsiteCourse.builder().id("CS101").title("Computer basic").credits(3).days("MTT").location("H8.01").time(LocalDateTime.now()).build();
//            Course course2 = OnlineCourse.builder().id("Java1").title("Java basic").credits(3).url("http://learnings/java1").build();
//
////            em.persist(course1);
////            em.persist(course2);
//
//            Instructor instructor = em.find(Instructor.class, "IST_678");
////            System.out.println(instructor);
//            OfficeAssignment officeAssignment = OfficeAssignment.builder().instructor(instructor).location("H2.1").timestamp(LocalDateTime.now()).build();
//
////            em.persist(officeAssignment);
//
//            instructor.setOfficeAssignment(null);

//
//            instructor.setCourses(new HashSet<>(List.of(course1, course2)));
////            em.merge(instructor);
//
//            course2.setPrerequisites(new HashSet<>(List.of(course1)));
////            em.merge(course2);
//
//            Student student = em.find(Student.class, "STU_678");
//            Enrollment enrollment1 = Enrollment.builder().student(student).course(course1).semester("Spring 2025").grade(8.5).build();
//            Enrollment enrollment2 = Enrollment.builder().student(student).course(course2).semester("Spring 2026").build();
//
////            em.persist(enrollment1);
////            em.persist(enrollment2);
//
//            Enrollment.EnrollmentId enrollmentId = Enrollment.EnrollmentId.builder().student("STU_678").course("CS101").semester("Spring 2025").build();
//            Enrollment enrollment = em.find(Enrollment.class, enrollmentId);
//
////            System.out.println(enrollment);
//
//            Department department = Department.builder().id("FIT").name("Faculty of Information technology").build();
//



            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException(e);
        }
    }
}

//EntityTransaction tx = null;
//        try(EntityManager em = JPAUtil.getEntityManager()){
//tx = em.getTransaction();
//            tx.begin();
////CRUD operations
//            tx.commit();
//        } catch (RuntimeException e) {
//        if (tx != null && tx.isActive()) {
//        tx.rollback();
//            }
//                    throw new RuntimeException(e);
//        }
