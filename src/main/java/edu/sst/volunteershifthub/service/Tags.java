package edu.sst.volunteershifthub.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Shared clean-up for tag lists: trims each tag and drops duplicates, keeping the original order. */
final class Tags {

    private Tags() {
    }

    static List<String> normalize(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String tag : tags) {
            unique.add(tag.trim());
        }
        return new ArrayList<>(unique);
    }
}
