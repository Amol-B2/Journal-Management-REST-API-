package com.Project.journalApp.controller;

import com.Project.journalApp.entity.JournalEntry;
import com.Project.journalApp.entity.User;
import com.Project.journalApp.service.JournalEntryService;
import com.Project.journalApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/journal")
public class JournalEntryControllerV2 {

    @Autowired
    private JournalEntryService journalEntryService;


    @Autowired
    private UserService userService;

    // GET all entries of a user
    @GetMapping
    public ResponseEntity<?> getAllJournalEntriesOfUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();

        User user = userService.findByUserName(userName);
        List<JournalEntry> all = user.getJournalEntries();

        if (all != null && !all.isEmpty()) {
            return new ResponseEntity<>(all, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // CREATE journal entry
    @PostMapping
    public ResponseEntity<JournalEntry> createEntry(@RequestBody JournalEntry myEntry) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        try {
            journalEntryService.saveEntry(myEntry, username);
            return new ResponseEntity<>(myEntry, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("id/{myId}")
    public ResponseEntity<?> getJournalEntryById(@PathVariable String myId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userService.findByUserName(username);

        boolean ownsEntry = user.getJournalEntries()
                .stream()
                .anyMatch(x -> x.getMyId().equals(myId));   // compare Strings

        if (ownsEntry) {
            return journalEntryService.findById(myId)
                    .map(entry -> new ResponseEntity<>(entry, HttpStatus.OK))
                    .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }



    @DeleteMapping("/id/{id}")
    public ResponseEntity<?> deleteJournalEntryById(@PathVariable String myId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        journalEntryService.deleteById(myId, username);  // now ID is String
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("id/{id}")
    public ResponseEntity<?> updateJournalById(
            @PathVariable String myId,             // changed Long → String
            @RequestBody JournalEntry newEntry
    ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();

        User user = userService.findByUserName(userName);

        boolean ownsEntry = user.getJournalEntries()
                .stream()
                .anyMatch(x -> x.getMyId().equals(myId));  // compare Strings now

        if (ownsEntry) {

            return journalEntryService.findById(myId)  // no need for String.valueOf()
                    .map(old -> {

                        old.setTitle(
                                newEntry.getTitle() != null && !newEntry.getTitle().isBlank()
                                        ? newEntry.getTitle()
                                        : old.getTitle()
                        );

                        old.setContent(
                                newEntry.getContent() != null && !newEntry.getContent().isBlank()
                                        ? newEntry.getContent()
                                        : old.getContent()
                        );

                        journalEntryService.saveEntry(old);

                        return new ResponseEntity<>(old, HttpStatus.OK);
                    })
                    .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }







}
