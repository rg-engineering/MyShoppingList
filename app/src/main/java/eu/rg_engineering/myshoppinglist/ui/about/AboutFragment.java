package eu.rg_engineering.myshoppinglist.ui.about;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import eu.rg_engineering.myshoppinglist.R;

public class AboutFragment extends Fragment {

    private Button btnShowDataPrivacy= null;
    private Button btnShowShowSourceCode= null;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_about, container, false);

        btnShowDataPrivacy = root.findViewById(R.id.btnDataPrivacy);
        btnShowShowSourceCode= root.findViewById(R.id.btnLink2Code);
        setButtonListener();
        return root;
    }

    private void setButtonListener() {
        btnShowDataPrivacy.setOnClickListener(e -> {
            Uri uri = Uri.parse("https://rg-engineering.eu/ingenieurbuero-fuer-software-entwicklung-elektro-projektierung-und-photovoltaik/datenschutzerklaerung/datenschutzerklaerung-app-meine-einkaufsliste/");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        });

        btnShowShowSourceCode.setOnClickListener(e -> {
            Uri uri = Uri.parse("https://github.com/rg-engineering/MyShoppingList");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        });
    }
}
