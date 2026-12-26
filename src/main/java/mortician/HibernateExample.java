package mortician;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import mortician.config.HibernateConfig;
import mortician.entity.FacultyType;
import mortician.entity.Group;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class HibernateExample {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(HibernateConfig.class);

        EntityManagerFactory entityManagerFactory = context.getBean(EntityManagerFactory.class);
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try{
            entityManager.getTransaction().begin();

            Group group = new Group("4111", FacultyType.IT);
            entityManager.persist(group);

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