package com.fishing;

import java.io.*;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Set;

public class FishCollection {
    private static final String COLLECTION_FILE = "collection.dat";
    private Set<String> collectedFish;

    public FishCollection() {
        collectedFish = new HashSet<>();
        loadCollection();
    }

    private void loadCollection() {
        try {
            Path path = Paths.get(COLLECTION_FILE);
            if (Files.exists(path)) {
                BufferedReader reader = Files.newBufferedReader(path);
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isEmpty()) {
                        collectedFish.add(line);
                    }
                }
                reader.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addFish(FishType fishType) {
        if (fishType.isRare() && !collectedFish.contains(fishType.getName())) {
            collectedFish.add(fishType.getName());
            saveCollection();
        }
    }

    private void saveCollection() {
        try {
            BufferedWriter writer = Files.newBufferedWriter(Paths.get(COLLECTION_FILE));
            for (String fish : collectedFish) {
                writer.write(fish);
                writer.newLine();
            }
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isCollected(FishType fishType) {
        return collectedFish.contains(fishType.getName());
    }

    public Set<String> getCollectedFish() {
        return new HashSet<>(collectedFish);
    }

    public int getCollectionCount() {
        return collectedFish.size();
    }

    public int getTotalRareFish() {
        int count = 0;
        for (FishType type : FishType.values()) {
            if (type.isRare()) {
                count++;
            }
        }
        return count;
    }
}