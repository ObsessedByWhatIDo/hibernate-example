package mortician;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;
import mortician.config.HibernateConfig;
import mortician.entity.Post;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;


public class HibernateExample {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(HibernateConfig.class);

        EntityManagerFactory entityManagerFactory = context.getBean(EntityManagerFactory.class);
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try{
            entityManager.getTransaction().begin();

            Query query = entityManager.createQuery("SELECT p FROM Post p LEFT JOIN FETCH p.comments");
            List<Post> posts = query.getResultList();

            for(Post p : posts){
                System.out.println(p.getTitle() + " -> " + p.getComments().size());
            }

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