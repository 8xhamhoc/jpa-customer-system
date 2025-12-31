package com.customerapp;

import com.customerapp.entity.Customer;
import com.customerapp.service.CustomerService;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * MAIN APPLICATION - Demonstrates EntityManagerFactory and Session lifecycle
 *
 * ENTITY LIFECYCLE:
 *
 * TRANSIENT → (em.persist) → MANAGED → (em.close) → DETACHED → (em.merge) → MANAGED
 *                        ↓ (tx.commit)
 *                     DATABASE
 *
 * 1. TRANSIENT: Object exists in Java but Hibernate doesn't know about it
 * 2. MANAGED: Hibernate is tracking it, changes will be persisted
 * 3. DETACHED: EntityManager closed, Hibernate no longer tracks it
 * 4. REMOVED: Marked for deletion
 */
public class App {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("JPA/Hibernate Customer Management System");
        System.out.println("========================================\n");

        // ===== STEP 1: Create EntityManagerFactory (ONE-TIME, expensive) =====
        System.out.println("STEP 1: Creating EntityManagerFactory...");
        System.out.println("This reads persistence.xml, creates dialect, connection pool, etc.");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("CustomerPU");
        System.out.println("✓ EntityManagerFactory created successfully\n");

        // ===== STEP 2: Create Service =====
        CustomerService service = new CustomerService(emf);

        // ===== STEP 3: CRUD Operations =====

        // CREATE
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ CREATE: Insert new customers           ║");
        System.out.println("╚════════════════════════════════════════╝");
        Customer customer1 = service.createCustomer("Alice Wonder", "alice@example.com", "111-2222");
        Customer customer2 = service.createCustomer("Charlie Brown", "charlie@example.com", "333-4444");

        // READ
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ READ: Fetch customer by ID             ║");
        System.out.println("╚════════════════════════════════════════╝");
        service.getCustomerById(customer1.getId());

        // READ ALL
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ READ ALL: Fetch all customers          ║");
        System.out.println("╚════════════════════════════════════════╝");
        service.getAllCustomers();

        // UPDATE
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ UPDATE: Modify customer                ║");
        System.out.println("╚════════════════════════════════════════╝");
        service.updateCustomer(customer1.getId(), "Alice Wonderland", "555-6666");

        // DELETE
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ DELETE: Remove customer                ║");
        System.out.println("╚════════════════════════════════════════╝");
        service.deleteCustomer(customer2.getId());

        // ADVANCED: Persistence Context
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ ADVANCED: L1 Cache Behavior            ║");
        System.out.println("╚════════════════════════════════════════╝");
        service.demonstratePersistenceContext(customer1.getId());

        // ADVANCED: Managed vs Detached
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ ADVANCED: Entity State Management      ║");
        System.out.println("╚════════════════════════════════════════╝");
        service.demonstrateManagedVsDetached(customer1.getId());

        // ===== CLEANUP: Close EntityManagerFactory =====
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║ CLEANUP: Closing EntityManagerFactory  ║");
        System.out.println("╚════════════════════════════════════════╝");
        emf.close();
        System.out.println("✓ EntityManagerFactory closed");
        System.out.println("\nApplication completed successfully!");
    }
}