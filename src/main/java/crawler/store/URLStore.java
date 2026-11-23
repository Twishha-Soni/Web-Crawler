package crawler.store;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicInteger;

public class URLStore {
    private final ConcurrentHashMap<String, Boolean> visited = new ConcurrentHashMap<>();
    private final BlockingQueue<URLDepth> queue = new LinkedBlockingDeque<>();
    private final AtomicInteger crawled = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();

    public boolean addUrl(String url, int depth) {
        if(visited.putIfAbsent(url, Boolean.TRUE) == null) {
            return queue.offer(new URLDepth(url, depth));
        }
        return false;
    }

    public URLDepth getNext() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public void markCrawled() {
        crawled.incrementAndGet();
    }

    public int getCrawledCount() {
        return crawled.get();
    }

    public void markFailed() {
        failed.incrementAndGet();
    }

    public int getFailedCount() {
        return failed.get();
    }
}
