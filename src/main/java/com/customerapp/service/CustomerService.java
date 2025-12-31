package com.customerapp.service;

import com.customerapp.entity.Customer;
import com.customerapp.entity.Order;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import java.util.List;

/**
 * CustomerService demonstrates:
 * 1. Creating EntityManager from EntityManagerFactory
 * 2. Managing entity lifecycle (Transient → Managed → Detached → Removed)
 * 3. CRUD operations
 * 4. Transaction management
 */
public class CustomerService {

    private final EntityManagerFactory emf;

    /**
     * Constructor receives the EntityManagerFactory (created once at app startup)
     */
    public CustomerService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    /**
     * CREATE: Save a new customer to database
     *
     * ENTITY LIFECYCLE:
     * 1. Customer object created → TRANSIENT (not known to Hibernate)
     * 2. em.persist() called → MANAGED (tracked by Hibernate)
     * 3. tx.commit() → SQL INSERT sent to MySQL
     * 4. em.close() → Customer becomes DETACHED
     */
    public Customer createCustomer(String name, String email, String phone) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Step 1: Create new Customer object (TRANSIENT state)
            Customer customer = new Customer(name, email, phone);
            System.out.println("Customer created (TRANSIENT): " + customer);

            // Step 2: Tell Hibernate to manage this object (MANAGED state)
            em.persist(customer);
            System.out.println("Customer persisted (MANAGED): " + customer.getId() + " (ID auto-generated)");

            // Step 3: Commit transaction - SQL INSERT executed on MySQL
            tx.commit();
            System.out.println("Transaction committed. Customer saved to database.");

            // Customer is now DETACHED (session closed)
            return customer;

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error creating customer: " + e.getMessage());
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * READ: Retrieve customer by ID
     *
     * WHAT HAPPENS:
     * 1. em.find() checks L1 Cache (Persistence Context)
     *    - If found → return immediately (NO SQL query)
     *    - If not found → Query MySQL
     * 2. ResultSet mapped to Customer entity using Mapping Metadata
     * 3. Customer stored in L1 Cache
     */
    public Customer getCustomerById(Long customerId) {
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("\n--- Reading Customer by ID: " + customerId + " ---");

            // This triggers SQL: SELECT * FROM customers WHERE id = ?
            Customer customer = em.find(Customer.class, customerId);

            if (customer != null) {
                System.out.println("Customer found: " + customer);
                // Customer is now MANAGED
                return customer;
            } else {
                System.out.println("No customer found with ID: " + customerId);
                return null;
            }

        } finally {
            em.close();
        }
    }

    /**
     * READ ALL: Get all customers
     *
     * USES JPQL (Java Persistence Query Language)
     * NOT raw SQL - Hibernate converts it using Dialect
     */
    public List<Customer> getAllCustomers() {
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("\n--- Fetching All Customers ---");

            // JPQL: SELECT c FROM Customer c
            // Hibernate converts to: SELECT customer0_.id, customer0_.name, ... FROM customers customer0_
            List<Customer> customers = em.createQuery("SELECT c FROM Customer c", Customer.class)
                    .getResultList();

            System.out.println("Found " + customers.size() + " customers");
            customers.forEach(System.out::println);

            return customers;

        } finally {
            em.close();
        }
    }

    /**
     * UPDATE: Modify a customer
     *
     * ENTITY LIFECYCLE:
     * 1. Find customer (MANAGED)
     * 2. Modify its fields
     * 3. Commit → Hibernate detects changes (dirty checking) → SQL UPDATE sent
     */
    public Customer updateCustomer(Long customerId, String newName, String newPhone) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Step 1: Fetch the customer (MANAGED state)
            Customer customer = em.find(Customer.class, customerId);

            if (customer == null) {
                System.out.println("Customer not found: " + customerId);
                return null;
            }

            System.out.println("\n--- Updating Customer ---");
            System.out.println("Before: " + customer);

            // Step 2: Modify fields (still MANAGED)
            customer.setName(newName);
            customer.setPhone(newPhone);
            System.out.println("After modification (in memory): " + customer);

            // Step 3: Commit - Hibernate detects the change and sends UPDATE
            tx.commit();
            System.out.println("Committed. SQL UPDATE sent to MySQL");

            return customer;

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error updating customer: " + e.getMessage());
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * DELETE: Remove a customer
     *
     * ENTITY LIFECYCLE:
     * 1. Find customer (MANAGED)
     * 2. em.remove() → Entity marked for deletion
     * 3. Commit → SQL DELETE executed
     */
    public void deleteCustomer(Long customerId) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Step 1: Fetch the customer (MANAGED state)
            Customer customer = em.find(Customer.class, customerId);

            if (customer == null) {
                System.out.println("Customer not found: " + customerId);
                return;
            }

            System.out.println("\n--- Deleting Customer ---");
            System.out.println("Deleting: " + customer);

            // Step 2: Tell Hibernate to delete (MANAGED → REMOVED)
            em.remove(customer);
            System.out.println("Customer marked for deletion");

            // Step 3: Commit - SQL DELETE executed
            tx.commit();
            System.out.println("Committed. SQL DELETE sent to MySQL");

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error deleting customer: " + e.getMessage());
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * ADVANCED: Demonstrates persistence context behavior
     *
     * Shows that calling find() twice returns the SAME object from cache
     */
    public void demonstratePersistenceContext(Long customerId) {
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("\n--- Demonstrating L1 Cache (Persistence Context) ---");

            // First find - queries database
            System.out.println("First find()...");
            Customer customer1 = em.find(Customer.class, customerId);
            System.out.println("Customer1 object ID: " + System.identityHashCode(customer1));

            // Second find - returns from L1 cache (NO database query!)
            System.out.println("\nSecond find()...");
            Customer customer2 = em.find(Customer.class, customerId);
            System.out.println("Customer2 object ID: " + System.identityHashCode(customer2));

            // Verify they're the SAME object in memory
            System.out.println("Same object in memory? " + (customer1 == customer2));
            System.out.println("This is L1 Cache optimization - second query avoided!");

        } finally {
            em.close();
        }
    }

    /**
     * ADVANCED: Shows difference between MANAGED and DETACHED entities
     */
    public void demonstrateManagedVsDetached(Long customerId) {
        System.out.println("\n--- Demonstrating MANAGED vs DETACHED ---");

        // Scenario 1: Modify while MANAGED (inside transaction)
        System.out.println("\n1. MANAGED Entity (inside EntityManager):");
        EntityManager em1 = emf.createEntityManager();
        EntityTransaction tx1 = em1.getTransaction();

        try {
            tx1.begin();
            Customer customer = em1.find(Customer.class, customerId);
            System.out.println("   Customer fetched (MANAGED): " + customer.getName());
            customer.setPhone("999-9999");
            System.out.println("   Phone changed to: 999-9999");
            tx1.commit();
            System.out.println("   Committed - change persisted to DB");
        } finally {
            em1.close();
        }

        // Scenario 2: Modify after em.close() (DETACHED entity)
        System.out.println("\n2. DETACHED Entity (after EntityManager closed):");
        EntityManager em2 = emf.createEntityManager();
        Customer customer = em2.find(Customer.class, customerId);
        System.out.println("   Customer fetched: " + customer.getName());
        em2.close();
        // Now customer is DETACHED

        customer.setPhone("888-8888");
        System.out.println("   Phone changed to: 888-8888");
        System.out.println("   But change is NOT in DB - Hibernate doesn't track detached entities!");

        // To persist detached entity changes, must merge it
        EntityManager em3 = emf.createEntityManager();
        EntityTransaction tx3 = em3.getTransaction();
        try {
            tx3.begin();
            Customer managedCustomer = em3.merge(customer);
            System.out.println("   Used em.merge() to reattach entity");
            tx3.commit();
            System.out.println("   Now the change is persisted to DB");
        } finally {
            em3.close();
        }
    }
}