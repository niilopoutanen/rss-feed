package com.niilopoutanen.rss_feed.fragments.components.feed;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;

import com.niilopoutanen.rss_feed.activities.ArticleActivity;
import com.niilopoutanen.rss_feed.common.PreferencesManager;
import com.niilopoutanen.rss_feed.common.R;
import com.niilopoutanen.rss_feed.common.models.Preferences;
import com.niilopoutanen.rss_feed.rss.Post;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.RequestCreator;

public class FeedCard extends FeedItem{
    public FeedCard(Context context) {
        super(context);
    }

    @Override
    public int getLayoutResource() {
        return R.layout.feedcard;
    }

    @Override
    public void onClick(Object data) {
        if(data instanceof Post){
            Post clicked = (Post) data;
            if(clicked.link == null){
                Toast.makeText(context, R.string.error_post_no_url, Toast.LENGTH_LONG).show();
                return;
            }
            if(preferences.s_articlesinbrowser){
                Intent browserIntent = new Intent(Intent.ACTION_VIEW);
                browserIntent.setData(Uri.parse(clicked.link));
                try{
                    context.startActivity(browserIntent);
                }
                catch (ActivityNotFoundException e){
                    Toast.makeText(context, R.string.error_open_link, Toast.LENGTH_LONG).show();
                }
            }
            else{
                Intent articleIntent = new Intent(context, ArticleActivity.class);
                articleIntent.putExtra("post", clicked);
                context.startActivity(articleIntent);
            }
        }
    }

    @Override
    public void bind(Object data) {
        if(data instanceof Post){
            Post post = (Post)data;
            TextView title = getContent().findViewById(R.id.feedcard_title);
            TextView description = getContent().findViewById(R.id.feedcard_description);
            TextView author = getContent().findViewById(R.id.feedcard_author);
            TextView date = getContent().findViewById(R.id.feedcard_date);
            ImageView image = getContent().findViewById(R.id.feedcard_image);

            if (post.title != null && !post.title.isEmpty() && preferences.s_feedcard_titlevisible) {
                title.setText(post.title);
                title.setVisibility(View.VISIBLE);
                if(preferences.s_feedcard_full_titlevisible){
                    title.setMaxLines(Integer.MAX_VALUE);
                }
            } else {
                title.setVisibility(View.GONE);
            }

            if (post.description != null && !post.description.isEmpty() && preferences.s_feedcard_descvisible) {
                description.setText(post.description);
                description.setVisibility(View.VISIBLE);
            } else {
                description.setVisibility(View.GONE);
            }

            if (post.pubDate != null && preferences.s_feedcard_datevisible) {
                date.setText(PreferencesManager.formatDate(post.pubDate, preferences.s_feedcard_datestyle, context));
                date.setVisibility(View.VISIBLE);
            } else {
                date.setVisibility(View.GONE);
            }

            if (post.author != null && !post.author.isEmpty() && preferences.s_feedcard_authorvisible) {
                author.setText(post.author);
                author.setVisibility(View.VISIBLE);
            } else {
                author.setVisibility(View.GONE);
            }

            if (post.image != null && !post.image.isEmpty() && preferences.s_feedcardstyle != Preferences.FeedCardStyle.NONE) {
                image.setVisibility(View.VISIBLE);
                getContent().findViewById(R.id.feedcard_image_container).setVisibility(View.VISIBLE);
                int imageWidth = PreferencesManager.getImageWidth(PreferencesManager.FEED_IMAGE_LARGE_FULLSCREEN, context);
                if (preferences.s_feedcardstyle == Preferences.FeedCardStyle.SMALL) {
                    imageWidth = PreferencesManager.getImageWidth(PreferencesManager.FEED_IMAGE_SMALL, context) * 2;
                }
                RequestCreator requestCreator = Picasso.get().load(post.image)
                        .resize(imageWidth, 0)
                        .onlyScaleDown();
                if (!preferences.s_imagecache) {
                    requestCreator.networkPolicy(NetworkPolicy.NO_STORE);
                }
                requestCreator.into(image);
            } else {
                image.setVisibility(View.GONE);
                getContent().findViewById(R.id.feedcard_image_container).setVisibility(View.GONE);
            }

            if(preferences.s_feedcardstyle == Preferences.FeedCardStyle.SMALL){
                setHorizontalStyle();
            }
        }
    }


    private void setHorizontalStyle(){
        ImageView image = getContent().findViewById(R.id.feedcard_image);
        int imageSize = PreferencesManager.dpToPx(100, context);
        image.setLayoutParams(new FrameLayout.LayoutParams(imageSize, ViewGroup.LayoutParams.MATCH_PARENT));
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        CardView imageContainer = getContent().findViewById(R.id.feedcard_image_container);
        LinearLayout.MarginLayoutParams cardParams = (LinearLayout.MarginLayoutParams) imageContainer.getLayoutParams();
        cardParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        cardParams.height = ViewGroup.LayoutParams.MATCH_PARENT;

        cardParams.setMargins(0,0,PreferencesManager.dpToPx(10, context),0);
        imageContainer.setLayoutParams(cardParams);

        LinearLayout container = getContent().findViewById(R.id.feedcard_container);
        container.setOrientation(LinearLayout.HORIZONTAL);

        if(!preferences.s_feedcard_full_titlevisible){
            TextView title = getContent().findViewById(R.id.feedcard_title);
            title.setMaxLines(2);
        }
    }
}
