package crawler.app;

import crawler.fetcher.URLFetcher;
import crawler.store.*;

import java.util.Set;

public class CrawlerMain {
    public static void main(String[] args) throws Exception {
        String startUrl = "http://localhost:8000/index.html";
        int maxDepth = 3;

        URLStore store = new URLStore();
        URLFetcher fetcher = new URLFetcher();

        long start = System.currentTimeMillis();
        store.addUrl(startUrl, 0);

        int crawled = 0;
        while(!store.isEmpty()) {
            URLDepth current = store.getNext();
            if(current.depth() > maxDepth) continue;

            crawled++;
            System.out.println(crawled + ". [depth " + current.depth() + "] " + current.url());

            Set<String> links = fetcher.fetchLinks(current.url());
            for (String link : links) {
                store.addUrl(link, current.depth() + 1);
            }
        }

        System.out.println("Pages crawled: " + crawled);
        System.out.println("Time: " + (System.currentTimeMillis() - start) + " ms");
    }
}
