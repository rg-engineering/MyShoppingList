package eu.rg_engineering.myshoppinglist.ui.home;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProviders;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

import eu.rg_engineering.myshoppinglist.Constants;
import eu.rg_engineering.myshoppinglist.EditShopitemActivity;
import eu.rg_engineering.myshoppinglist.R;
import eu.rg_engineering.myshoppinglist.ShoppingItem;
import eu.rg_engineering.myshoppinglist.ShoppingItemsAdapter;
import eu.rg_engineering.myshoppinglist.utils.MyItemTouchHelper;
import eu.rg_engineering.myshoppinglist.utils.OnDeleteShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopitemListener;


public class HomeFragment extends Fragment implements
        OnEditShopitemListener,
        OnDeleteShopitemListener {

    //todo save in google cloud and locally
    //todo freigabe version google cloud für andere
    //todo open keyboard geht noch nicht
    //todo email client wird nicht automatisch geöffnet

    //todo standard werte für Kategorie und shops
    //todo in item verlinkung auf kategorie und shop
    //todo filtern der liste nach shops und kategorie
    private HomeViewModel homeViewModel;
    ArrayList<ShoppingItem> items;
    private RecyclerView rvShoppingItems;
    private ShoppingItemsAdapter ShoppingItemsAdapter;
    private FloatingActionButton btnAddItem;
    private FloatingActionButton btnShare;
    private String filename = "ShoppingList";
    private String TAG = "HomeFragment";

    private final int REQUEST_CODE_EDIT = 101;


    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        homeViewModel =
                ViewModelProviders.of(this).get(HomeViewModel.class);
        View root = inflater.inflate(R.layout.fragment_home, container, false);



        // Lookup the recyclerview in activity layout
        rvShoppingItems = (RecyclerView) root.findViewById(R.id.rvItems);
        btnAddItem = root.findViewById(R.id.addItem);
        btnShare = root.findViewById(R.id.share);

        // Initialize items
        items = ShoppingItem.createItemsList(0);
        LoadData();
        // Create adapter passing in the sample user data
        ShoppingItemsAdapter = new ShoppingItemsAdapter(items,this, this);

        ItemTouchHelper.Callback callback = new MyItemTouchHelper(ShoppingItemsAdapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        ShoppingItemsAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rvShoppingItems);
        // Attach the adapter to the recyclerview to populate items
        rvShoppingItems.setAdapter(ShoppingItemsAdapter);
        // Set layout manager to position the items
        rvShoppingItems.setLayoutManager(new LinearLayoutManager(getActivity()));
        // That's all!

        setAddItemButtonListener();
        setShareButtonListener();



        return root;
    }

    /*
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        SaveData();
    }
*/
    private void setAddItemButtonListener() {
        btnAddItem.setOnClickListener(e -> {
            Intent intent = new Intent(getActivity(), EditShopitemActivity.class);
            intent.putExtra(Constants.ITEM_INTENT_EDIT, false);
            try {
                startActivityForResult(intent, REQUEST_CODE_EDIT);
            } catch (android.content.ActivityNotFoundException ex) {
                // Toast.makeText(MainActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
                Log.e(TAG,"error " + ex.toString());
            }
        });
    }

    //liste per email versenden
    //https://www.tutorialspoint.com/android/android_sending_email.htm
    private void SendEmail() {

        Log.i(TAG, "Send shopping list by email");

        String[] CC = {""};
        Intent emailIntent = new Intent(Intent.ACTION_SEND);

        //emailIntent.setData(Uri.parse("mailto:"));
        //emailIntent.setType("text/plain");

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(getActivity());
        String email_receiver = sharedPreferences.getString("emailTo", "");


        if (email_receiver.length() > 0) {
            String email_content = getResources().getString(R.string.email_start) + System.getProperty("line.separator");

            for (ShoppingItem item : items) {
                email_content += item.Serialize();
            }

            emailIntent.setData(Uri.parse("mailto:"));
            emailIntent.setType("text/plain");
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{email_receiver});
            emailIntent.putExtra(Intent.EXTRA_CC, CC);
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "shoppinglist");
            emailIntent.putExtra(Intent.EXTRA_TEXT, email_content);

            //need this to prompts email client only
            //emailIntent.setType("message/rfc822");

            try {
                startActivity(Intent.createChooser(emailIntent, "Send mail..."));

            } catch (android.content.ActivityNotFoundException ex) {
                // Toast.makeText(MainActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
                Log.e(TAG,"There is no email client installed. " + ex.toString());
            }
        }
    }


    //liste per whatsapp verschicken
    //https://faq.whatsapp.com/android/im-an-android-developer-how-can-i-integrate-whatsapp-with-my-app
    private void SendShare(String type) {

        Log.i(TAG, "Share shopping list");

        String[] CC = {""};
        Intent shareIntent = new Intent(Intent.ACTION_SEND);

        String share_content = getResources().getString(R.string.whatsapp_start)  + System.getProperty("line.separator");

        for (ShoppingItem item : items) {
            share_content += item.Serialize();
        }

        shareIntent.putExtra(Intent.EXTRA_TEXT, share_content);
        shareIntent.setType("text/plain");

        if (type.compareTo("whatsapp")==0) {
            shareIntent.setPackage("com.whatsapp");
        }
        try {
            startActivity(Intent.createChooser(shareIntent, "share shoppinglist..."));

        } catch (android.content.ActivityNotFoundException ex) {
            // Toast.makeText(MainActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
            Log.e(TAG,"error. " + ex.toString());
        }
    }

    private void setShareButtonListener() {
        btnShare.setOnClickListener(e -> {

            SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(getActivity());
            String shareApp = sharedPreferences.getString("share", "");

            if (shareApp.compareTo("whatsapp")==0) {
                SendShare(shareApp);
            }
            else if (shareApp.compareTo("email")==0) {
                SendEmail();
            }
            else {
                SendShare("always_ask");
            }


        });
    }

    @Override
    public void editItem(ShoppingItem item, int index) {
        Intent intent = new Intent(getActivity(), EditShopitemActivity.class);
        intent.putExtra(Constants.ITEM_INTENT_EDIT, true);
        intent.putExtra(Constants.ITEM_INTENT_INDEX, index);
        intent.putExtra(Constants.ITEM_INTENT_OBJECT, (Parcelable) item);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }


    private void SaveData() {
        String Contents = "";
        try {

            //File oriFile = new File(getFilesDir(), filename);

            //OutputStream outStream = new FileOutputStream(oriFile);

            for (ShoppingItem item:items) {
                Contents += item.Serialize();
            }

            writeToFile(Contents,filename);

        }
        catch (Exception ex){
            Log.d(TAG,"exception in read file " + ex.toString());
        }
    }

    private void LoadData() {
        readFromFile(filename);
    }

    private void writeToFile(String data,String filename) {
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(getActivity().openFileOutput(filename, Context.MODE_PRIVATE));
            outputStreamWriter.write(data);
            outputStreamWriter.close();
        }
        catch (IOException e) {
            Log.e("Exception", "File write failed: " + e.toString());
        }


    }

    private String readFromFile(String filename) {

        String ret = "";

        try {
            InputStream inputStream = getActivity().openFileInput(filename);

            if ( inputStream != null ) {
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String receiveString = "";
                //StringBuilder stringBuilder = new StringBuilder();

                while ( (receiveString = bufferedReader.readLine()) != null ) {
                    //stringBuilder.append("\n").append(receiveString);

                    ShoppingItem item = new ShoppingItem(receiveString);
                    items.add(item);
                }

                inputStream.close();
                //ret = stringBuilder.toString();
            }
        }
        catch (FileNotFoundException e) {
            Log.e(TAG, "File not found: " + e.toString());
        } catch (IOException e) {
            Log.e(TAG, "Can not read file: " + e.toString());
        }



        return ret;
    }





    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_CODE_EDIT){
            if(resultCode == Activity.RESULT_OK){
                if(data == null){
                    return;
                }
                boolean isEdit = data.getBooleanExtra(Constants.ITEM_INTENT_EDIT, false);
                ShoppingItem item = data.getParcelableExtra(Constants.ITEM_INTENT_OBJECT);
                if(isEdit){
                    int index = data.getIntExtra(Constants.ITEM_INTENT_INDEX, -1);
                    if(index == -1){
                        return;
                    }
                    items.set(index, item);
                    ShoppingItemsAdapter.notifyDataSetChanged();
                }else{
                    items.add(item);
                    ShoppingItemsAdapter.notifyDataSetChanged();
                }
                SaveData();
            }
        }
    }


    //save nach delete item
    @Override
    public void ItemDeleted() {
        SaveData();
    }
}