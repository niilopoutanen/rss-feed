package com.niilopoutanen.rss_feed.parser.parsers;

import com.niilopoutanen.rss_feed.parser.Parser;
import com.niilopoutanen.rss_feed.rss.Post;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class AtomParser extends ParserBase {

    protected void parseSource(Document document){
        Element channel = document.selectFirst("feed");
        if(channel == null){
            return;
        }

        Element titleElement = channel.selectFirst("title");
        if(titleElement != null){
            source.title = titleElement.text();
        }

        Element link = findLink(channel);
        if(link != null){
            source.home = link.attr("href");
        }

        Element guid = channel.selectFirst("id");
        if(guid != null && source.url == null){
            source.url = guid.text();
        }

        Element image = channel.selectFirst("logo");
        if(image != null){
            source.image = image.text();
        }

        Element icon = channel.selectFirst("icon");
        if(icon != null && source.image == null){
            source.image = icon.text();
        }
    }
    protected void parsePosts(Document document){
        Elements itemObjects = document.select("entry");
        for (Element itemElement : itemObjects) {
            Post post = new Post();
            Element titleElement = itemElement.selectFirst("title");
            if (titleElement != null) {
                post.title = titleElement.text();
            }

            Element linkElement = findLink(itemElement);
            if (linkElement != null) {
                post.link = linkElement.attr("href");
            }
            Element guid = itemElement.selectFirst("id");
            if (guid != null && post.link == null) {
                post.link = guid.text();
            }

            Element descElement = itemElement.selectFirst("description");
            if (descElement != null) {
                Element desc = Jsoup.parse(descElement.text()).body();
                post.description = desc.text();
            }
            Element summaryElement = itemElement.selectFirst("summary");
            if (summaryElement != null && post.description == null) {
                Element desc = Jsoup.parse(summaryElement.text()).body();
                post.description = desc.text();
            }
            Element contentElement = itemElement.selectFirst("content");
            if (contentElement != null && post.description == null) {
                Element desc = Jsoup.parse(contentElement.text()).body();
                post.description = desc.text();
            }

            Element mediaElement = itemElement.selectFirst("media|thumbnail");
            if (isImage(mediaElement)) {
                post.image = mediaElement.attr("url");
            }

            Element mediaImg = itemElement.selectFirst("media|content");
            if (isImage(mediaImg) && post.image == null) {
                post.image = mediaImg.attr("url");
            }

            if (contentElement != null && post.image == null) {
                post.image = Parser.parseImage(contentElement);
            }

            if (summaryElement != null && post.image == null) {
                post.image = Parser.parseImage(summaryElement);
            }

            Element pubDate = itemElement.selectFirst("published");
            if (pubDate != null) {
                post.pubDate = Parser.parseDate(pubDate.text());
            }

            Element updated = itemElement.selectFirst("updated");
            if (updated != null && post.pubDate == null) {
                post.pubDate = Parser.parseDate(updated.text());
            }

            Elements author = itemElement.select("author");
            if (!author.isEmpty()) {
                Element authorName = author.select("name").first();
                if(authorName != null){
                    post.author = authorName.text();
                }
            }

            Elements categories = itemElement.select("category");
            if (!categories.isEmpty()) {
                for (Element category : categories){
                    post.addCategory(category.attr("term"));
                }
            }


            if(post.author == null){
                post.author = source.title;
            }

            post.description = Parser.trim(post.description, 300);
            posts.add(post);
        }
    }

    private Element findLink(Element parent){
        Element link = parent.selectFirst("> link[rel=alternate]");
        if(link == null){
            link = parent.selectFirst("> link:not([rel])");
        }
        if(link == null){
            link = parent.selectFirst("> link");
        }
        return link;
    }

}
