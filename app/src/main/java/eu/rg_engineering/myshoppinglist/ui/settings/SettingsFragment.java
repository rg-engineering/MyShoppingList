package eu.rg_engineering.myshoppinglist.ui.settings;

import android.os.Bundle;

import androidx.preference.PreferenceFragmentCompat;

import eu.rg_engineering.myshoppinglist.R;

public class SettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
    }
}