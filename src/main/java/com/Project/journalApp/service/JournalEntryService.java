package com.Project.journalApp.service;

import com.Project.journalApp.entity.JournalEntry;
import com.Project.journalApp.entity.User;
import com.Project.journalApp.repository.JournalEntryRepository;
import jakarta.persistence.Cacheable;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class JournalEntryService {


    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public void saveEntry(JournalEntry journalEntry, String username) {
        User user = userService.findByUserName(username);
        journalEntry.setUser(user);
        journalEntry.setDate(LocalDateTime.now());   // set time
        JournalEntry saved = journalEntryRepository.save(journalEntry);
        user.getJournalEntries().add(saved);
        userService.saveEntry(user);
    }

    public void saveEntry(JournalEntry journalEntry) {
        journalEntryRepository.save(journalEntry);
    }


    public List<JournalEntry> getAll(){
        return journalEntryRepository.findAll();
    }


    public Optional<JournalEntry> findById(String myId){
        return journalEntryRepository.findById(myId);
    }


    public void deleteById(String myId, String username) {
        User user = userService.findByUserName(username);

        boolean removed = user.getJournalEntries()
                .removeIf(x -> x.getMyId().equals(myId));  // USE getMyId()

        if (removed) {
            userService.saveEntry(user);
            journalEntryRepository.deleteById(myId);       // ID is Long → correct
        }
    }



}
//  controller (calls)---> service (calls)---> Repository


