package com.nada;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.CharArraySet;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.it.ItalianAnalyzer;
import org.apache.lucene.analysis.miscellaneous.PerFieldAnalyzerWrapper;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

public class IndexFiles {

    public static void main(String[] args) throws Exception {

        long start = System.currentTimeMillis();
        Directory directory = FSDirectory.open(Paths.get("index"));

        Map<String, Analyzer> perFieldAnalyzers = new HashMap<>();
        CharArraySet stopWords = new CharArraySet(Arrays.asList("di", "a", "da", "in", "dei", "del"), true);

        perFieldAnalyzers.put("nome", new SimpleAnalyzer()); 
        perFieldAnalyzers.put("contenuto", new ItalianAnalyzer()); 

        Analyzer analyzer = new PerFieldAnalyzerWrapper(new StandardAnalyzer(), perFieldAnalyzers);

        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        IndexWriter writer = new IndexWriter(directory, config);

        Path folderPath = Paths.get("C:\\Users\\nadah\\OneDrive\\Desktop\\IngegeriaDeiDati\\homework2Test");

        Files.walk(folderPath)
                .filter(p -> p.toString().endsWith(".txt"))
                .forEach(p -> {
                    try {
                        // Crea documento per ciascun file
                        Document doc = new Document();

                        // Campo nome file
                        doc.add(new TextField("nome", p.getFileName().toString(), Field.Store.YES));

                        // Campo contenuto file
                        String content = new String(Files.readAllBytes(p));
                        doc.add(new TextField("contenuto", content, Field.Store.YES));

                        // Aggiungi documento all’indice
                        writer.addDocument(doc);

                        System.out.println("Indicizzato file: " + p.getFileName());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

        writer.commit();
        writer.close();
         long end = System.currentTimeMillis();
        System.out.println("\nIndicizzazione completata in " + (end - start) + " ms");
    }
}
