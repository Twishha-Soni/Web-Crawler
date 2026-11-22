package crawler.app;

import crawler.store.URLStore;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RaceDemo {
    public static void main(String[] args) throws InterruptedException {
        final int THREADS = 16;
        final int URLS = 1_000_000;

        URLStore store = new URLStore();
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();

        Thread[] threads = new Thread[THREADS];
        for(int t=0; t<THREADS; t++) {
            threads[t] = new Thread(() -> {
                for(int i=0; i<URLS; i++) {
                    try {
                        if(store.addUrl("http://site/page" + i, 0)) {
                            successes.incrementAndGet();
                        }
                    } catch (Exception e) {
                        errors.incrementAndGet();
                    }
                }
            });
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        int queued = 0;
        while(store.getNext() != null) queued++;

        System.out.println("Expected successes   : " + URLS);
        System.out.println("Actual successes     : " + successes.get());
        System.out.println("Item in queue        : " + queued);
        System.out.println("Exceptions           : " + errors.get());
    }
}
