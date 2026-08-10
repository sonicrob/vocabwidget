package com.example.vocabdaily;

public final class DictionaryEntry {
    public final String word;
    public final String partOfSpeech;
    public final String definition;
    public final String example;

    public DictionaryEntry(String word, String partOfSpeech, String definition, String example) {
        this.word = word;
        this.partOfSpeech = partOfSpeech;
        this.definition = definition;
        this.example = example;
    }
}
