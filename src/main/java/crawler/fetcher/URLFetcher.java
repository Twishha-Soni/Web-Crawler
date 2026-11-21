package crawler.fetcher;

import org.jsoup.Jsoup;
import org.jsoup.nodes.*;

import java.io.IOException;
import java.util.*;

public class URLFetcher {
    public Set<String> fetchLinks(String url) {
        Set<String> links = new HashSet<>();
        try {
            Document doc = Jsoup.connect(url)
                    .timeout(5000)
                    .get();
            for (Element a : doc.select("a[href]")) {
                String abs = a.absUrl("href");
                if(!abs.isEmpty()) {
                    links.add(abs);
                }
            }
            Thread.sleep(500);
        } catch (IOException e) {
            System.out.println("Failed: " + url + " -> " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return links;
    }
}
