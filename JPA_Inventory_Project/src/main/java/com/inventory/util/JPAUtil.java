package com.inventory.util;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JPAUtil {
	private static final String PERSISTENCE_UNIT = "inventoryPU";
    private static EntityManagerFactory emf;
    
    static {
    	 try {
    	    	emf  = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
    	    	
    	    }catch(Exception e) {
    	    	System.err.println("Failed to initialize EMF: " + e.getMessage());
    	    	e.printStackTrace();
    	    }
    }
    //Get a new EntityManager
    public static EntityManager getEntityManager() {
    	return emf.createEntityManager();

    }
    
    //call once at application exit
    public static void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            System.out.println("EntityManagerFactory closed.");
        }
    }


}
