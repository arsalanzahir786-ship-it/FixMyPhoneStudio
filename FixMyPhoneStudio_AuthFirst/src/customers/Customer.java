package customers;

import java.io.Serializable;

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private final String contact;
    private String email;   // website account of this customer (null if none)

    public Customer(String name, String contact) {
        if (name.isBlank() || contact.isBlank()) {
            throw new IllegalArgumentException("Name and contact required.");
        }
        this.name = name.trim();
        this.contact = contact.trim();
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean hasWebAccount() {
        return email != null && !email.isBlank();
    }

    public void setName(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name required.");
        }
        this.name = name.trim();
    }
}
