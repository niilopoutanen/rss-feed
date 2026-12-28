package com.niilopoutanen.rss_feed.parser;

import com.niilopoutanen.rss_feed.parser.parsers.AtomParser;
import com.niilopoutanen.rss_feed.parser.parsers.RssParser;
import com.niilopoutanen.rss_feed.rss.Post;
import com.niilopoutanen.rss_feed.rss.Source;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.net.URL;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Parser {
    private static final int MAX_SIMULTANEOUS_LOADS = 4;
    public Source source;
    public List<Post> posts = new ArrayList<>();

    public Parser(){

    }
    public static boolean isValid(Source source){
        if(source == null || source.url == null || source.url.isEmpty()){
            return false;
        }
        try{
            FeedFinder feedFinder = new FeedFinder();
            feedFinder.find(source.url);
            URL result = feedFinder.getResult();
            if(result == null || source.url.isEmpty()){
                return false;
            }
            source.url = result.toString();
        }
        catch (RSSException r){
            return false;
        }

        return true;
    }
    public void load(String url){
        if(url == null || url.isEmpty()) return;

        Document document = WebUtils.connect(url);
        parse(document);
        if(source != null){
            source.url = url;
        }
    }
    public static List<Post> loadMultiple(List<Source> sources){
        List<Post> posts = new ArrayList<>();
        List<Future<List<Post>>> results = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(MAX_SIMULTANEOUS_LOADS);

        for(Source source : sources){
            if(source == null || !source.visible) continue;
            results.add(executor.submit(() -> {
                Parser parser = new Parser();
                parser.load(source.url);
                return parser.posts;
            }));
        }
        executor.shutdown();

        for(Future<List<Post>> result : results){
            try{
                posts.addAll(result.get());
            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
        Collections.sort(posts);
        return posts;
    }

    public void parse(Document document){
        if(document == null) return;

        if(WebUtils.isRss(document)){
            RssParser rssParser = new RssParser();
            rssParser.parse(document);
            source = rssParser.getSource();
            posts = rssParser.getPosts();
        }
        else if(WebUtils.isAtom(document)){
            AtomParser atomParser = new AtomParser();
            atomParser.parse(document);
            source = atomParser.getSource();
            posts = atomParser.getPosts();
        }
    }

    public static Date parseDate(String dateString){
        List<DateTimeFormatter> formats = new ArrayList<>();
        formats.add(DateTimeFormatter.ofPattern("[E, ]d MMM yyyy HH:mm[:ss] Z", Locale.ENGLISH));
        formats.add(DateTimeFormatter.ofPattern("[E, ]d MMM yyyy HH:mm[:ss] zzz", Locale.ENGLISH));
        formats.add(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        formats.add(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss[.SSS]Z"));

        for(DateTimeFormatter formatter : formats){
            try{
                ZonedDateTime zonedDateTime = ZonedDateTime.parse(dateString, formatter);
                return Date.from(zonedDateTime.toInstant());
            }
            catch (DateTimeParseException ignored){}
        }

        return null;
    }

    /**
     * Finds the first image from the HTML content of an element
     *
     * @return URL of the image, null if there is none
     */
    public static String parseImage(Element content){
        Element image = content.selectFirst("img[src^=http]");
        if(image == null){
            // HTML is usually stored as text
            image = Jsoup.parse(content.text()).selectFirst("img[src^=http]");
        }
        if(image == null){
            return null;
        }
        return image.attr("src");
    }

    public static String trim(String original, int maxLength) {
        if (original == null || original.length() <= maxLength) {
            return original;
        } else {
            return original.substring(0, maxLength - 3) + "...";
        }
    }

}
