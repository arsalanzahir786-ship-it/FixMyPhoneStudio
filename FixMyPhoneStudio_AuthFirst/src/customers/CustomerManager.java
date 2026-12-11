package customers;

import repair.RepairJob;
import repair.RepairShop;
import java.util.List;

public class CustomerManager {
    private RepairShop shop;

    public CustomerManager(RepairShop shop) {
        this.shop = shop;
    }

    // Adds the customer, unless a customer with the same contact already exists
    public void register(String name, String contact) {
        for (Customer c : shop.getCustomers()) {
            if (c.getContact().equals(contact.trim())) {
                return;
            }
        }
        shop.getCustomers().add(new Customer(name, contact));
    }

    // Links a website account (email) to the customer with this contact.
    // The customer is created if it does not exist. Old repair orders with the same
    // contact are attached to the website account too.
    public Customer linkWebAccount(String name, String contact, String email) {
        String cleanContact = contact.trim();
        String cleanEmail = email.trim().toLowerCase();
        Customer found = null;
        for (Customer c : shop.getCustomers()) {
            if (c.getContact().equals(cleanContact)) {
                found = c;
            }
        }
        if (found == null) {
            found = new Customer(name, cleanContact);
            shop.getCustomers().add(found);
        } else if (found.hasWebAccount() && !found.getEmail().equals(cleanEmail)) {
            throw new IllegalArgumentException("This contact number is already linked to another website account.");
        }
        found.setEmail(cleanEmail);
        for (RepairJob job : shop.getJobs()) {
            boolean sameContact = job.getContact().trim().equals(cleanContact);
            if (sameContact && job.getPortalEmail() == null) {
                job.setPortalEmail(cleanEmail);
            }
        }
        return found;
    }

    // Website email of the customer with this contact (null if there is no website account)
    public String emailFor(String contact) {
        for (Customer c : shop.getCustomers()) {
            if (c.getContact().equals(contact.trim()) && c.hasWebAccount()) {
                return c.getEmail();
            }
        }
        return null;
    }

    // Returns all customers (customers from repair jobs are added first)
    public List<Customer> all() {
        for (RepairJob job : shop.getJobs()) {
            register(job.getDevice().getOwnerName(), job.getContact());
        }
        return shop.getCustomers();
    }

    // Counts how many repairs this customer has
    public int repairCount(Customer customer) {
        int count = 0;
        for (RepairJob job : shop.getJobs()) {
            if (job.getContact().trim().equals(customer.getContact())) {
                count++;
            }
        }
        return count;
    }

    // Deletes a customer. A customer who still has repair orders cannot be deleted,
    // because the list is filled again from the orders (see all()).
    public void delete(Customer customer) {
        int count = repairCount(customer);
        if (count > 0) {
            throw new IllegalStateException("This customer has " + count
                    + " repair order(s). Delete those orders first.");
        }
        shop.getCustomers().remove(customer);
    }
}
