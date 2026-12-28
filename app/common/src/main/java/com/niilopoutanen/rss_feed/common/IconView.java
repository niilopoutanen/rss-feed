package com.niilopoutanen.rss_feed.common;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.media.Image;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.res.ResourcesCompat;

import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

public class IconView extends CardView {
    private ImageView icon;
    private TextView name;
    public IconView(Context context) {
        super(context);
        init();
    }

    public IconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public IconView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init(){
        setCardBackgroundColor(getContext().getColor(R.color.surface));
        setClipChildren(true);

        setElevation(0);

        icon = new ImageView(getContext());
        FrameLayout.LayoutParams iconParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        icon.setLayoutParams(iconParams);
        addView(icon);

        name = new TextView(getContext());
        name.setTextSize(30);
        FrameLayout.LayoutParams textParams = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.gravity = Gravity.CENTER;
        name.setLayoutParams(textParams);
        name.setTextColor(PreferencesManager.getAccentColor(getContext()));
        name.setTypeface(ResourcesCompat.getFont(getContext(), R.font.inter_black));
        addView(name);
    }



    public void setResource(Drawable drawable){
        if(drawable == null) return;
        if(icon == null) return;
        icon.setBackground(drawable);

        onResourceSet();
    }
    public void setResource(String url){
        if(icon == null) return;
        clearResource();

        if(url == null || url.isEmpty()) return;
        Picasso.get().load(url).into(icon, new Callback() {
            @Override
            public void onSuccess() {
                onResourceSet();
            }

            @Override
            public void onError(Exception e) {}
        });
    }
    public void setName(String nameStr){
        if(name == null) return;
        if(nameStr == null || nameStr.isEmpty()){
            name.setText("");
            return;
        }

        name.setText(nameStr.substring(0,1));
    }

    private void onResourceSet(){
        if(name != null){
            name.setVisibility(View.GONE);
        }
        setCardBackgroundColor(getContext().getColor(android.R.color.transparent));
    }
    private void clearResource(){
        Picasso.get().cancelRequest(icon);
        icon.setImageDrawable(null);
        if(name != null){
            name.setVisibility(View.VISIBLE);
        }
        setCardBackgroundColor(getContext().getColor(R.color.surface));
    }
    private static double calculateShapeRadius(int width){
        double radiusPercentage = 25;
        return width * (radiusPercentage / 100.0);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        setRadius((float) calculateShapeRadius(w));
    }
}
