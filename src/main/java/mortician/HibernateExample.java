package mortician;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import mortician.config.HibernateConfig;
import mortician.entity.FacultyType;
import mortician.entity.Group;
import mortician.entity.Student;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;

public class HibernateExample {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(HibernateConfig.class);

        EntityManagerFactory entityManagerFactory = context.getBean(EntityManagerFactory.class);
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try{
            entityManager.getTransaction().begin();

            Group group = entityManager.find(Group.class, 3);
            entityManager.remove(group);
//            Student student1 = new Student(19, "Poop", "Kal Jr.1", "Kalovich");
//            Student student2 = new Student(20, "Poop", "Kal Jr.2", "Kalovich");
//            Student student3 = new Student(21, "Poop", "Kal Jr.3", "Kalovich");
//            Group group = new Group("4111", FacultyType.IT);
//
//            group.addStudentToGroup(student1);
//            group.addStudentToGroup(student2);
//            group.addStudentToGroup(student3);
//
//            entityManager.persist(group);


            entityManager.getTransaction().commit();
        } catch (Exception exception) {
            System.out.println("Exception caught, executing rollback... ");
            exception.printStackTrace();
            if(entityManager.getTransaction().isActive())
                entityManager.getTransaction().rollback();
        } finally {
            entityManager.close();
        }

        context.close();

    }
}