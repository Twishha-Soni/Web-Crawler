package crawler.task;

import crawler.fetcher.URLFetcher;
import crawler.store.URLDepth;
import crawler.store.URLStore;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Phaser;

public class CrawlerTask implements Runnable {
    private final URLStore store;
    private final URLFetcher fetcher;
    private final int maxDepth;
    private final ExecutorService executor;
    private final Phaser phaser;

    public CrawlerTask(URLStore store, URLFetcher fetcher, int maxDepth, ExecutorService executor, Phaser phaser) {
        this.store = store;
        this.fetcher = fetcher;
        this.maxDepth = maxDepth;
        this.executor = executor;
        this.phaser = phaser;
    }

    private Set<String> fetchWithRetry(String url) throws IOException {
        try {
            return fetcher.fetchLinks(url);
        } catch (IOException first) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return fetcher.fetchLinks(url);
        }
    }

    @Override
    public void run() {
        try {
            URLDepth current = store.getNext();
            if(current == null) return;

            store.markCrawled();
            System.out.println(Thread.currentThread().getName() + " -> " + current.url());

            Set<String> links;
            try {
                links = fetchWithRetry(current.url());
            } catch (IOException e) {
                store.markFailed();
                System.out.println("GAVE UP: " + current.url() + " -> " + e.getMessage());
                return;
            }
            if(current.depth() < maxDepth) {
                for (String link : links) {
                    if (store.addUrl(link, current.depth() + 1)) {
                        phaser.register();
                        executor.submit(new CrawlerTask(store, fetcher, maxDepth, executor, phaser));
                    }
                }
            }
        } finally {
            phaser.arriveAndDeregister();
        }
    }
}
