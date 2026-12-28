package com.niilopoutanen.rss_feed.parser;

import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

public class FeedFinder {
    private URL url;
    private URL result;
    public static boolean isValidFeed(String url){
        if(url == null || url.isEmpty()){
            return false;
        }
        try{
            FeedFinder feedFinder = new FeedFinder();
            feedFinder.find(url);
            URL result = feedFinder.getResult();
            if(result == null || result.toString().isEmpty()){
                return false;
            }
        }
        catch (RSSException r){
            return false;
        }

        return true;
    }
    public URL find(String urlStr) throws RSSException {
        this.url = WebUtils.formatUrl(urlStr);

        try{
            if(this.url != null && WebUtils.rssExists(this.url)){
                this.result = this.url;
                return result;
            }
        }
        catch (IOException ignored) {}


        lookup();

        return result;
    }

    public URL getResult(){
        return result;
    }
    private void lookup() throws RSSException{
        try{
            Document document = WebUtils.connect(url);
            Elements links = document.select("link[type=application/rss+xml]");
            if(links.size() > 0){
                result = new URL(url, links.get(0).attr("href"));
            }
            else{
                fallback();
            }
        }
        catch (IOException e) {
            fallback();
        }
    }

    private void fallback(){
        List<String> urlPaths = Arrays.asList(
                  "",
                  "/feed",
                  "/rss",
                  "/.rss",
                  "/blog",
                  "/atom",


                  "/rss/uutiset.xml",
                  "/rss/uutiset",
                  "/rss/news.xml",
                  "/rss.xml",
                  "/rss/rss.xml",
                  "/rss/feed",

                  "/atom.xml",

                  "/feed/home",
                  "/feed/rss",
                  "/feed/rss.xml",
                  "/feed/news",

                  "/news/rss.xml"
        );

        for (String path : urlPaths) {
            try {
                String urlStr = url + path;
                URL url = new URL(urlStr);
                Document document = WebUtils.connect(url);
                boolean urlExists = document.hasText();
                boolean feedExists = WebUtils.isRss(document) || WebUtils.isAtom(document);
                if (feedExists && urlExists) {
                    this.result = url;
                    return;
                }
            }
            catch (Exception ignored) {
                // Ignore exceptions and try the next URL
            }
        }
    }
}
