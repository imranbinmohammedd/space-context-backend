package com.spacecontext.crm.service;

import com.spacecontext.crm.model.Contact;
import com.spacecontext.crm.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactService {

    @Autowired
    private ContactRepository contactRepository;

    // Create new contact
    public Contact createContact(Contact contact) {
        long count = contactRepository.count() + 1;
        contact.setContactId(String.format("CT-%04d", count));
        contact.setStatus(contact.getStatus() == null ? "New" : contact.getStatus());
        contact.setCreatedAt(LocalDateTime.now());
        contact.setUpdatedAt(LocalDateTime.now());
        return contactRepository.save(contact);
    }

    // Get all contacts
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    // Get by id
    public Contact getContactById(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));
    }

    // Get by status
    public List<Contact> getContactsByStatus(String status) {
        return contactRepository.findByStatus(status);
    }

    // Get follow-ups due today or earlier
    public List<Contact> getFollowUpsDue() {
        return contactRepository.findByStatusAndFollowUpDateLessThanEqual(
                "Follow-up",
                LocalDate.now()
        );
    }

    // Update contact
    public Contact updateContact(Long id, Contact updated) {
        Contact contact = getContactById(id);

        if (updated.getName() != null) contact.setName(updated.getName());
        if (updated.getPhone() != null) contact.setPhone(updated.getPhone());
        if (updated.getEmail() != null) contact.setEmail(updated.getEmail());
        if (updated.getSource() != null) contact.setSource(updated.getSource());
        if (updated.getLocation() != null) contact.setLocation(updated.getLocation());
        if (updated.getNotes() != null) contact.setNotes(updated.getNotes());
        if (updated.getStatus() != null) contact.setStatus(updated.getStatus());
        if (updated.getFollowUpDate() != null) contact.setFollowUpDate(updated.getFollowUpDate());
        if (updated.getAssignedTo() != null) contact.setAssignedTo(updated.getAssignedTo());

        contact.setUpdatedAt(LocalDateTime.now());
        return contactRepository.save(contact);
    }

    // Mark as Follow-up
    public Contact markFollowUp(Long id, LocalDate followUpDate, String notes) {
        Contact contact = getContactById(id);
        contact.setStatus("Follow-up");
        contact.setFollowUpDate(followUpDate);
        if (notes != null && !notes.isBlank()) {
            contact.setNotes(notes);
        }
        contact.setLastCalledAt(LocalDateTime.now());
        contact.setUpdatedAt(LocalDateTime.now());
        return contactRepository.save(contact);
    }

    // Mark as Not Interested
    public Contact markNotInterested(Long id, String notes) {
        Contact contact = getContactById(id);
        contact.setStatus("Not Interested");
        if (notes != null && !notes.isBlank()) {
            contact.setNotes(notes);
        }
        contact.setLastCalledAt(LocalDateTime.now());
        contact.setUpdatedAt(LocalDateTime.now());
        return contactRepository.save(contact);
    }

    // Mark as Interested
    public Contact markInterested(Long id, String notes) {
        Contact contact = getContactById(id);
        contact.setStatus("Interested");
        if (notes != null && !notes.isBlank()) {
            contact.setNotes(notes);
        }
        contact.setLastCalledAt(LocalDateTime.now());
        contact.setUpdatedAt(LocalDateTime.now());
        return contactRepository.save(contact);
    }

    // Search by phone or name
    public List<Contact> search(String query) {
        List<Contact> byPhone = contactRepository.findByPhoneContainingIgnoreCase(query);
        if (!byPhone.isEmpty()) return byPhone;
        return contactRepository.findByNameContainingIgnoreCase(query);
    }
}