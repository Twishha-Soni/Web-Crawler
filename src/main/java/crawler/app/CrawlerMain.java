package crawler.app;

import crawler.fetcher.URLFetcher;
import crawler.store.*;
import crawler.task.CrawlerTask;

import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;

public class CrawlerMain {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Start URL: ");
        String startUrl = sc.nextLine().trim();

        System.out.print("Max Depth: ");
        int maxDepth = sc.nextInt();

        System.out.print("Threads: ");
        int threads = sc.nextInt();

        URLStore store = new URLStore();
        URLFetcher fetcher = new URLFetcher();
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        Phaser phaser = new Phaser(1);

        long start = System.currentTimeMillis();
        store.addUrl(startUrl, 0);

        phaser.register();
        executor.submit(new CrawlerTask(store, fetcher, maxDepth, executor, phaser));

        phaser.arriveAndAwaitAdvance();
        executor.shutdownNow();

        System.out.println("Pages Crawled: " + store.getCrawledCount());
        System.out.println("Failed Pages: " + store.getFailedCount());
        System.out.println("Elapsed: " + (System.currentTimeMillis() - start) + " ms");
    }
}
