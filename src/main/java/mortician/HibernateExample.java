package mortician;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import mortician.config.HibernateConfig;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class HibernateExample {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(HibernateConfig.class);
        EntityManagerFactory entityManagerFactory = context.getBean(EntityManagerFactory.class);
        EntityManager entityManager = entityManagerFactory.createEntityManager();

    }
}