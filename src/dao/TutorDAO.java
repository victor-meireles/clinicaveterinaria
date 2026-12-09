package dao;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import model.Tutor;

public class TutorDAO {
	private EntityManagerFactory emf = Persistence.createEntityManagerFactory("clinicaveterinaria-pu");
	
	private EntityManager getEntityManager() {
		return emf.createEntityManager();
	}
	
	public void salvar(Tutor tutor) {
		EntityManager em = getEntityManager();
		try {
			em.getTransaction().begin();
			if (tutor.getId() == null) {
				em.persist(tutor);
			} else {
				em.merge(tutor);
			}
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}
	
	public void excluir(Tutor tutor) {
		EntityManager em = getEntityManager();
		try {
			em.getTransaction().begin();
			
			Tutor tutorEncontrado = em.find(Tutor.class, tutor.getId());
			if (tutorEncontrado != null) {
				em.remove(tutorEncontrado);
			}
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}
	
	public Tutor buscarId(Long id) {
		EntityManager em = getEntityManager();
		try {
			return em.find(Tutor.class, id);
		} finally {
			em.close();
		}
	}
	
	public List<Tutor> listarTodos() {
		EntityManager em = getEntityManager();
		try {
			return em.createQuery("SELECT t FROM Tutor t ORDER BY t.nome", Tutor.class).getResultList();
		} finally {
			em.close();
		}
	}
}
