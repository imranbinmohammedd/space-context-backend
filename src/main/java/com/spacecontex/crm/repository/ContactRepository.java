package com.spacecontext.crm.repository;

import com.spacecontext.crm.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    Optional<Contact> findByContactId(String contactId);

    List<Contact> findByStatus(String status);

    List<Contact> findByAssignedTo(String assignedTo);

    List<Contact> findByStatusAndFollowUpDateLessThanEqual(String status, LocalDate date);

    List<Contact> findByPhoneContainingIgnoreCase(String phone);

    List<Contact> findByNameContainingIgnoreCase(String name);
}