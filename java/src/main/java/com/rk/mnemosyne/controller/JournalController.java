package com.rk.mnemosyne.controller;

import com.rk.mnemosyne.model.JournalEntry;
import com.rk.mnemosyne.service.JournalService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/journal")
@CrossOrigin
public class JournalController {

    private final JournalService journalService;

    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    @PostMapping
    public void createEntry(@RequestBody JournalEntry entry) {
        journalService.saveEntry(entry);
    }

//    Not required anymore
//    @GetMapping("/search")
//    public List<Document> search(@RequestParam("query") String query) {
//        return journalService.search(query);
//    }

    @GetMapping("/chat")
    public String chat(@RequestParam("query") String query,
                       @RequestParam(value = "chatId", required = false) String chatId) {
        String activeChatId = chatId != null ? chatId : UUID.randomUUID().toString();
        return journalService.chat(activeChatId, query);
    }
}
