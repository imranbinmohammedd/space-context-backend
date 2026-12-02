package com.spacecontext.crm.controller;

import com.spacecontext.crm.model.Contact;
import com.spacecontext.crm.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contacts")
@CrossOrigin(origins = "*")
public class ContactController {

    @Autowired
    private ContactService contactService;

    // Create contact
    @PostMapping
    public Contact createContact(@RequestBody Contact contact) {
        return contactService.createContact(contact);
    }

    // Get all contacts
    @GetMapping
    public List<Contact> getAllContacts() {
        return contactService.getAllContacts();
    }

    // Get by id
    @GetMapping("/{id}")
    public Contact getContactById(@PathVariable Long id) {
        return contactService.getContactById(id);
    }

    // Get by status
    @GetMapping("/status/{status}")
    public List<Contact> getByStatus(@PathVariable String status) {
        return contactService.getContactsByStatus(status);
    }

    // Get follow-ups due
    @GetMapping("/follow-ups/due")
    public List<Contact> getFollowUpsDue() {
        return contactService.getFollowUpsDue();
    }

    // Search
    @GetMapping("/search")
    public List<Contact> search(@RequestParam String q) {
        return contactService.search(q);
    }

    // Update contact
    @PutMapping("/{id}")
    public Contact updateContact(@PathVariable Long id, @RequestBody Contact contact) {
        return contactService.updateContact(id, contact);
    }

    // Mark Follow-up
    @PutMapping("/{id}/follow-up")
    public Contact markFollowUp(@PathVariable Long id, @RequestBody Map<String, String> body) {
        LocalDate followUpDate = LocalDate.parse(body.get("followUpDate"));
        String notes = body.get("notes");
        return contactService.markFollowUp(id, followUpDate, notes);
    }

    // Mark Not Interested
    @PutMapping("/{id}/not-interested")
    public Contact markNotInterested(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String notes = body != null ? body.get("notes") : null;
        return contactService.markNotInterested(id, notes);
    }

    // Mark Interested
    @PutMapping("/{id}/interested")
    public Contact markInterested(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String notes = body != null ? body.get("notes") : null;
        return contactService.markInterested(id, notes);
    }
}