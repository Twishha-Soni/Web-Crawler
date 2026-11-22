package crawler.app;

import crawler.fetcher.URLFetcher;
import crawler.store.*;
import crawler.task.CrawlerTask;

import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;

public class CrawlerMain {
    public static void main(String[] args) throws Exception {
        String startUrl = "http://localhost:8000/big/p0.html";
        int maxDepth = 3;

        URLStore store = new URLStore();
        URLFetcher fetcher = new URLFetcher();
        ExecutorService executor = Executors.newFixedThreadPool(10);
        Phaser phaser = new Phaser(1);

        long start = System.currentTimeMillis();
        store.addUrl(startUrl, 0);

        phaser.register();
        executor.submit(new CrawlerTask(store, fetcher, 3, executor, phaser));

        phaser.arriveAndAwaitAdvance();
        executor.shutdownNow();

        System.out.println("Elapsed: " + (System.currentTimeMillis() - start) + " ms");
    }
}
