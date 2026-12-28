package com.niilopoutanen.rss_feed.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentTransaction;

import com.niilopoutanen.rss_feed.common.PreferencesManager;
import com.niilopoutanen.rss_feed.common.R;
import com.niilopoutanen.rss_feed.common.models.Preferences;
import com.niilopoutanen.rss_feed.fragments.FeedFragment;
import com.niilopoutanen.rss_feed.rss.Source;

/**
 * Used when viewing a single feed source only.
 */
public class FeedActivity extends AppCompatActivity {

    private Preferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            int sourceId = bundle.getInt("source_id");
            Source source = (Source)bundle.getSerializable("source");
            preferences = (Preferences) bundle.getSerializable("preferences");
            if (preferences == null) {
                preferences = PreferencesManager.loadPreferences(this);
            }
            FeedFragment feedFragment = FeedFragment.newInstance(sourceId, source);

            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.feedactivity_container, feedFragment);
            transaction.commit();
        }

        PreferencesManager.setSavedTheme(this, preferences);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_feed);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.feedactivity_container), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(insets.left, 0, insets.right, 0);
            return windowInsets.inset(insets.left, 0, insets.right, 0);
        });
    }
}