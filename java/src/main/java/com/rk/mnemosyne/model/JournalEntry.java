package com.rk.mnemosyne.model;

import java.util.Map;

public record JournalEntry(String content, Map<String, Object> metadata) {
}