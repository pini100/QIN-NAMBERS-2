package com.rom.importantnumbers;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceScreen;
import android.view.KeyEvent;
import android.widget.Toast;

/** Numbers of one category. Click or digit key 1-9 opens the dialer with the number filled in. */
public class CategoryActivity extends PreferenceActivity {

    static final String EXTRA_CATEGORY = "category";

    private Data.Category category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int index = getIntent().getIntExtra(EXTRA_CATEGORY, 0);
        if (index < 0 || index >= Data.CATEGORIES.length) {
            finish();
            return;
        }
        category = Data.CATEGORIES[index];
        setTitle(category.title);

        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(this);
        setPreferenceScreen(screen);

        for (int i = 0; i < category.entries.length; i++) {
            final Data.Entry entry = category.entries[i];

            Preference p = new Preference(this);
            p.setPersistent(false);
            p.setTitle(Util.numbered(i, entry.name));

            String summary = Util.ltr(entry.number);
            if (entry.note != null) {
                summary = summary + "  \u2022  " + entry.note;
            }
            if (!entry.verified) {
                summary = summary + "  \u2022  (לא מאומת)";
            }
            p.setSummary(summary);

            p.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
                @Override
                public boolean onPreferenceClick(Preference preference) {
                    dial(entry.number);
                    return true;
                }
            });
            screen.addPreference(p);
        }
    }

    private void dial(String number) {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, number, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int idx = Util.digitIndex(keyCode);
        if (category != null && idx >= 0 && idx < category.entries.length) {
            dial(category.entries[idx].number);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
