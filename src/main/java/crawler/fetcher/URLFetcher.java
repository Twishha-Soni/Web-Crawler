package crawler.fetcher;

import org.jsoup.Jsoup;
import org.jsoup.nodes.*;

import java.io.IOException;
import java.util.*;
import java.net.URI;

public class URLFetcher {
    public Set<String> fetchLinks(String url) throws IOException {
        Set<String> links = new HashSet<>();
        Document doc = Jsoup.connect(url)
                .timeout(5000)
                .get();
        String host = URI.create(url).getHost();
        for (Element a : doc.select("a[href]")) {
            String abs = a.absUrl("href");
            int hash = abs.indexOf('#');
            if(hash >= 0) abs = abs.substring(0, hash);
            if(abs.isEmpty()) continue;
            try {
                if(host != null && host.equals(URI.create(abs).getHost())) {
                    links.add(abs);
                }
            } catch (IllegalArgumentException ignored) {}
        }
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return links;
    }
}
