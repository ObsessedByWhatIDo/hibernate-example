package mortician;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;
import mortician.config.HibernateConfig;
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

            Query query = entityManager.createQuery("SELECT firstName, lastName FROM Student  WHERE age >= 19 AND age <= 22");
            List<Object[]> studentList = query.getResultList();
            for(Object[] studentsColumns : studentList){
                String firstName = (String) studentsColumns[0];
                String lastName = (String) studentsColumns[1];
                System.out.println(firstName + " " + lastName);
            }
            System.out.println(studentList);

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