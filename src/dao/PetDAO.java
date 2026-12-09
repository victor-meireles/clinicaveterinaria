package dao;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import model.Pet;

public class PetDAO {
		private EntityManagerFactory emf = Persistence.createEntityManagerFactory("clinicaveterinaria-pu");
		
		private EntityManager getEntityManager() {
			return emf.createEntityManager();
		}
		
		public void salvar(Pet pet) {
			EntityManager em = getEntityManager();
	        try {
	            em.getTransaction().begin();
	            if (pet.getId() == null) {
	            	em.persist(pet);
	            } else {
	            	em.merge(pet);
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
		
		public boolean excluir(Long id) {
			if (id == null) {
				return false;
			}
			EntityManager em = getEntityManager();
	        try {
	            em.getTransaction().begin();
	            Pet petEncontrado = em.find(Pet.class, id);
	            if (petEncontrado == null) {
	                em.getTransaction().rollback();
	                return false;
	            } else {
	            em.remove(petEncontrado);
	            em.getTransaction().commit();
	            return true;
	            }
	        } catch (Exception e) {
	            if (em.getTransaction().isActive()) {
	                em.getTransaction().rollback();
	            }
	            throw e;
	        } finally {
	            em.close();
	        }
	    }
		
		public Pet buscarId(Long id) {
			if (id == null) {
				return null;
			}
			EntityManager em = getEntityManager();
			try {
				return em.find(Pet.class, id);
			} finally {
				em.close();
			}
		}
		
		public List<Pet> pesquisarPorNome(String nome) {
		    EntityManager em = getEntityManager();
		    try {
		        CriteriaBuilder cb = em.getCriteriaBuilder();
		        CriteriaQuery<Pet> cq = cb.createQuery(Pet.class);
		        Root<Pet> root = cq.from(Pet.class);
		        cq.select(root).where(cb.like(root.get("nome"), "%" + nome + "%"));
		        //select * from pet where nome like %na%;
		        return em.createQuery(cq).getResultList();
		    } finally {
		        em.close();
		    }
		}
		   
		public List<Pet> pesquisaPorNome(String nome) {
		    EntityManager em = getEntityManager();
		    try {
		        CriteriaBuilder cb = em.getCriteriaBuilder();
		        CriteriaQuery<Pet> cq = cb.createQuery(Pet.class);
		        Root<Pet> root = cq.from(Pet.class);
		        cq.select(root).where(
		            cb.like(root.get("nome"), "%" + nome.trim() + "%"));
		        //select * from pet where nome like %no%;
		        return em.createQuery(cq).getResultList();
		    } finally {
		        em.close();
		    }
		}
		
		public List<Pet> listarTodos() {
			EntityManager em = getEntityManager();
	        try {
	            return em.createQuery("SELECT p FROM Pet p", Pet.class).getResultList();
	        } finally {
	            em.close();
	        }
		}
		
		
	}
