package crawler.store;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

public class URLStore {
    private final ConcurrentHashMap<String, Boolean> visited = new ConcurrentHashMap<>();
    private final BlockingQueue<URLDepth> queue = new LinkedBlockingDeque<>();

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
}
