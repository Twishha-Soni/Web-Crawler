package crawler.store;

import java.util.*;

public class URLStore {
    private final Set<String> visited = new HashSet<>();
    private final Queue<URLDepth> queue = new LinkedList<>();

    public boolean addUrl(String url, int depth) {
        if(visited.add(url)) {
            queue.add(new URLDepth(url, depth));
            return true;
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
