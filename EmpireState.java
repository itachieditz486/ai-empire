package com.thesilentdemon.aiempires.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EmpireState {
    public int schemaVersion = 1;
    public List<ChatMemoryLine> recentMemory = new ArrayList<>();
    public List<String> chronicle = new ArrayList<>();
    public Map<String, Integer> wantedStars = new LinkedHashMap<>();
    public Map<String, Long> lastWantedChange = new LinkedHashMap<>();
    public long simulationTick = 0;

    public static final class ChatMemoryLine {
        public String dimension;
        public String speaker;
        public String text;
        public long timestamp;

        public ChatMemoryLine() {}
        public ChatMemoryLine(String dimension, String speaker, String text, long timestamp) {
            this.dimension = dimension;
            this.speaker = speaker;
            this.text = text;
            this.timestamp = timestamp;
        }
    }
}
