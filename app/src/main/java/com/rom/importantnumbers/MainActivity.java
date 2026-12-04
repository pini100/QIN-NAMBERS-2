package com.rom.importantnumbers;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.view.KeyEvent;

import java.util.ArrayList;
import java.util.List;

/** Category list, styled like the classic Settings screen. Digit keys 1-9 jump to a category. */
public class MainActivity extends PreferenceActivity {

    private final List<Runnable> actions = new ArrayList<Runnable>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.app_name);

        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(this);
        setPreferenceScreen(screen);

        for (int i = 0; i < Data.CATEGORIES.length; i++) {
            final int index = i;
            Data.Category cat = Data.CATEGORIES[i];

            Preference p = new Preference(this);
            p.setPersistent(false);
            p.setTitle(Util.numbered(i, cat.title));
            int unverified = cat.unverifiedCount();
            String summary = cat.entries.length + " מספרים";
            if (unverified > 0) {
                summary = summary + "  \u2022  " + unverified + " לא מאומתים";
            }
            p.setSummary(summary);
            Runnable open = new Runnable() {
                @Override
                public void run() {
                    Intent intent = new Intent(MainActivity.this, CategoryActivity.class);
                    intent.putExtra(CategoryActivity.EXTRA_CATEGORY, index);
                    startActivity(intent);
                }
            };
            actions.add(open);
            final Runnable action = open;
            p.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    action.run();
                    return true;
                }
            });
            screen.addPreference(p);
        }

        Preference about = new Preference(this);
        about.setPersistent(false);
        about.setTitle("אודות");
        about.setSummary("על המספרים באפליקציה");
        about.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference preference) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("אודות")
                        .setMessage("כל המספרים שמורים באפליקציה ופועלים בלי אינטרנט.\n\n"
                                + "מספרים שסומנו \"לא מאומת\" טרם נבדקו, ויש לוודא "
                                + "אותם לפני שמסתמכים עליהם.\n\n"
                                + "המספרים עשויים להשתנות עם הזמן. אם מספר אינו עובד, "
                                + "מומלץ לבדוק באתר הגוף.\n\n"
                                + "במקרה חירום: משטרה 100, מד\"א 101, כבאות 102.")
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
                return true;
            }
        });
        screen.addPreference(about);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int idx = Util.digitIndex(keyCode);
        if (idx >= 0 && idx < actions.size()) {
            actions.get(idx).run();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
