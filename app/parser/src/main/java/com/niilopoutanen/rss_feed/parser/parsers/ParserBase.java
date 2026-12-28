package com.niilopoutanen.rss_feed.parser.parsers;

import com.niilopoutanen.rss_feed.rss.Post;
import com.niilopoutanen.rss_feed.rss.Source;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.ArrayList;
import java.util.List;

public abstract class ParserBase {
    protected final Source source = new Source();
    protected final List<Post> posts = new ArrayList<>();


    public Source getSource(){
        return this.source;
    }

    public List<Post> getPosts() {
        return posts;
    }

    public void parse(Document document){
        parseSource(document);
        parsePosts(document);
    }

    /**
     * Checks that a media element has a URL, and that it is not audio or video
     */
    protected static boolean isImage(Element element){
        if(element == null || element.attr("url").isEmpty()){
            return false;
        }

        String type = element.attr("type");
        if(!type.isEmpty()){
            return type.startsWith("image");
        }

        String medium = element.attr("medium");
        return medium.isEmpty() || medium.equals("image");
    }

    protected abstract void parseSource(Document document);
    protected abstract void parsePosts(Document document);
}
