package com.nada;

import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.it.ItalianAnalyzer;
import org.apache.lucene.analysis.miscellaneous.PerFieldAnalyzerWrapper;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.StoredFields;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;


public class SearchFiles {
    public static void main(String[] args) throws Exception {
        Directory directory = FSDirectory.open(Paths.get("index"));
        IndexReader reader = DirectoryReader.open(directory);
        IndexSearcher searcher = new IndexSearcher(reader);

        Map<String, Analyzer> perFieldAnalyzers = new HashMap<>();
        perFieldAnalyzers.put("nome", new SimpleAnalyzer()); 
        perFieldAnalyzers.put("contenuto", new ItalianAnalyzer());
        Analyzer analyzer = new PerFieldAnalyzerWrapper(new StandardAnalyzer(), perFieldAnalyzers);

        Scanner sc = new Scanner(System.in);
        System.out.println("Scrivi la tua query (es. nome parola o contenuto \"frase da cercare\"):");

        String input = sc.nextLine();
        String field;
        String queryText;

        if (input.startsWith("nome ")) {
            field = "nome";
            queryText = input.substring(5);
        } else if (input.startsWith("contenuto ")) {
            field = "contenuto";
            queryText = input.substring(10);
        } else {
            System.out.println("La query deve iniziare con 'nome' o 'contenuto'");
            sc.close();
            return;
        }
        
        QueryParser parser = new QueryParser(field, analyzer);
        Query query = parser.parse(queryText);

        TopDocs hits = searcher.search(query, 10);

        System.out.println("\nRisultati trovati: " + hits.totalHits.value());

        StoredFields storedFields = searcher.storedFields();
        for (ScoreDoc sd : hits.scoreDocs) {
            Document doc = storedFields.document(sd.doc);
            System.out.println("\n File: " + doc.get("nome"));
            System.out.println("   Score: " + sd.score);
        }

        sc.close();
        reader.close();
    }
}
