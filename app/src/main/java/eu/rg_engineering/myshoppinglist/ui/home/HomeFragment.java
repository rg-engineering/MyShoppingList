package eu.rg_engineering.myshoppinglist.ui.home;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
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
import java.util.Arrays;

import eu.rg_engineering.myshoppinglist.Constants;
import eu.rg_engineering.myshoppinglist.EditShopitemActivity;
import eu.rg_engineering.myshoppinglist.R;
import eu.rg_engineering.myshoppinglist.ShoppingItem;
import eu.rg_engineering.myshoppinglist.ShoppingItemsAdapter;
import eu.rg_engineering.myshoppinglist.utils.MyItemTouchHelper;
import eu.rg_engineering.myshoppinglist.utils.OnChangeShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnDeleteShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopitemListener;


public class HomeFragment extends Fragment implements
        OnEditShopitemListener,
        OnDeleteShopitemListener,
        OnChangeShopitemListener {

    //todo save in google cloud and locally
    //todo freigabe version google cloud für andere
    //todo open keyboard geht noch nicht
    //todo email client wird nicht automatisch geöffnet

    //todo text für email einstellbar

    //todo Icons überarbeiten

    //todo mehrere Listen (Namen einstellbar, Button "Liste hinzufügen" -> wie bei todo


    ArrayList<ShoppingItem> items;

    ArrayList<ShoppingItem> itemsClosed;

    private RecyclerView rvShoppingItemsClosed= null;
    private ShoppingItemsAdapter ShoppingItemsAdapter= null;
    private ShoppingItemsAdapter ShoppingItemsClosedAdapter= null;
    private FloatingActionButton btnAddItem= null;
    private FloatingActionButton btnShare= null;
    private Button btnEnableClosed = null;
    private ImageButton btnDeleteAllClosed=null;
    private Spinner spinnerShop= null;
    private Spinner spinnerCategories= null;

    private SearchView searchView= null;
    private final String TAG = "HomeFragment";

    private final String filename = "ShoppingList";
    private final int REQUEST_CODE_EDIT = 101;


    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {

        inflater.inflate(R.menu.main_menu, menu);
        MenuItem item;
        item = menu.findItem(R.id.action_item_search);

        if (item != null) {
            searchView = (SearchView) item.getActionView();
        }

        if (searchView!=null) {
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {

                    Log.d(TAG, "filter text changed " + newText);

                    ShoppingItemsAdapter.setFilterIdx(0);
                    ShoppingItemsAdapter.getFilter().filter(newText);
                    return false;
                }
            });
        }

        super.onCreateOptionsMenu(menu, inflater);
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        //HomeViewModel homeViewModel = ViewModelProviders.of(this).get(HomeViewModel.class);
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        try {
            // Lookup the recyclerview in activity layout
            RecyclerView rvShoppingItems = root.findViewById(R.id.rvItems);

            ScrollView scrollviewHome = root.findViewById(R.id.scrollviewHome);
            RelativeLayout layoutHome = root.findViewById(R.id.layoutHome);

            rvShoppingItemsClosed = root.findViewById(R.id.rvItemsClosed);
            btnAddItem = root.findViewById(R.id.addItem);
            btnShare = root.findViewById(R.id.share);
            btnEnableClosed = root.findViewById(R.id.enable_rvdone);
            btnDeleteAllClosed = root.findViewById(R.id.BtnDeleteAllClosed);

            spinnerShop = root.findViewById(R.id.filter_shops);
            spinnerCategories = root.findViewById(R.id.filter_categorie);

            // Initialize items
            items = ShoppingItem.createItemsList(0);
            itemsClosed = ShoppingItem.createItemsList(0);
            LoadData();

            // Create adapter passing in the sample user data
            ShoppingItemsAdapter = new ShoppingItemsAdapter(items, this, this, this);
            ShoppingItemsClosedAdapter = new ShoppingItemsAdapter(itemsClosed, null, this, this);

            ItemTouchHelper.Callback callback = new MyItemTouchHelper(ShoppingItemsAdapter);
            ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
            ShoppingItemsAdapter.setTouchHelper(itemTouchHelper);
            itemTouchHelper.attachToRecyclerView(rvShoppingItems);
            // Attach the adapter to the recyclerview to populate items
            rvShoppingItems.setAdapter(ShoppingItemsAdapter);
            rvShoppingItemsClosed.setAdapter(ShoppingItemsClosedAdapter);
            // Set layout manager to position the items
            rvShoppingItems.setLayoutManager(new LinearLayoutManager(getActivity()));
            rvShoppingItemsClosed.setLayoutManager(new LinearLayoutManager(getActivity()));
            // That's all!

            SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireActivity());
            String backGroundColor = sharedPreferences.getString("BackgroundColor", "");
            String listbackGroundColor = sharedPreferences.getString("ListBackgroundColor", "");
            String backGroundImage = sharedPreferences.getString("BackgroundImage", "");
            boolean useBackGroundColor = sharedPreferences.getBoolean("useBackgroundColor", false);

            Log.d(TAG, "set listbackground color to " + listbackGroundColor + " and background color to " + backGroundColor);

            //hier kann background gesetzt werden
            if (useBackGroundColor) {
                layoutHome.setBackgroundColor(Color.parseColor("#444444"));
                if (!listbackGroundColor.isEmpty()) {
                    scrollviewHome.setBackgroundColor(Color.parseColor(listbackGroundColor));
                }
                if (!backGroundColor.isEmpty()) {
                    rvShoppingItems.setBackgroundColor(Color.parseColor(backGroundColor));
                    rvShoppingItemsClosed.setBackgroundColor(Color.parseColor(backGroundColor));
                }
            }

            //if (useBackGroundColor && backGroundColor.length() > 1) {
                //rvShoppingItems.setBackgroundColor(Color.parseColor(backGroundColor));
                //rvShoppingItemsClosed.setBackgroundColor(Color.parseColor(backGroundColor));
            //}

            //Log.d(TAG, "set background color to " + backGroundColor);
            //if (useBackGroundColor && listbackGroundColor.length() > 1) {
                //todo
            //} else
            //if (!useBackGroundColor && backGroundImage.length() > 1) {

                /*
                try {
                    InputStream inputStream = requireActivity().getContentResolver().openInputStream(Uri.parse(backGroundImage));
                    Drawable myPic = Drawable.createFromStream(inputStream, backGroundImage);

                    //todo: nicht liste sondern allgemein
                    rvShoppingItems.setBackground(myPic);
                    rvShoppingItemsClosed.setBackground(myPic);
                } catch (FileNotFoundException e) {
                    Log.e(TAG, "image not found " + backGroundImage);
                }
                */

            //}

            setAddItemButtonListener();
            setShareButtonListener();
            setShowClosedButtonListener();

            setHasOptionsMenu(true);

            FillSpinners();
        } catch (Exception ex) {
            Log.e(TAG, "exception in onCreateView " + ex);
        }
        return root;

        //return inflater.inflate(R.layout.fragment_home, container, false);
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
                Log.e(TAG,"error " + ex);
            }
        });
    }

    private void FillSpinners() {

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireActivity());
        String shops = sharedPreferences.getString("shops", "");
        String categories = sharedPreferences.getString("categories", "");

        String[] aShops = shops.split(",");
        String[] aCategories = categories.split(",");

        ArrayList<String> listShops = new ArrayList<>();
        //todo 'alle' übersetzen
        listShops.add("alle");
        for (String shop:aShops){
            listShops.add(shop);
        }

        ArrayList<String> listCategories = new ArrayList<>();
        //todo 'alle' übersetzen
        listCategories.add("alle");
        listCategories.addAll(Arrays.asList(aCategories));

        ArrayAdapter<String> adapterShops = new ArrayAdapter<>(requireActivity(), android.R.layout.simple_spinner_item, listShops);
        adapterShops.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerShop.setAdapter(adapterShops);
        spinnerShop.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "spinnerShop item selected " + position);

                ShoppingItemsAdapter.setFilterIdx(3);
                ShoppingItemsAdapter.setFilterShop(position > 0 ? listShops.get(position) : "");
                ShoppingItemsAdapter.getFilter().filter("");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.d(TAG, "spinnerShop nothing selected ");
            }
        });


        ArrayAdapter<String> adapterCategories = new ArrayAdapter<>(requireActivity(), android.R.layout.simple_spinner_item, listCategories);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategories.setAdapter(adapterCategories);
        spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d(TAG, "spinnerCategories item selected " + position);


                ShoppingItemsAdapter.setFilterIdx(3);
                ShoppingItemsAdapter.setFilterCategories(position > 0 ? listCategories.get(position) : "");
                ShoppingItemsAdapter.getFilter().filter("");

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e(TAG, "spinnerCategories nothing selected ");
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

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireActivity());
        String email_receiver = sharedPreferences.getString("emailTo", "");


        if (!email_receiver.isEmpty()) {
            String email_content = getResources().getString(R.string.email_start) + System.lineSeparator();

            email_content += ShoppingItemsAdapter.GetSerializedData();

            email_content += AddDisclaimer();
            /*
            for (ShoppingItem item : items) {
                email_content += item.Serialize();
            }
            */
            emailIntent.setType("text/plain");
            emailIntent.setData(Uri.parse("mailto:"));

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
                Log.e(TAG,"There is no email client installed. " + ex);
            }
        }
    }


    //liste per whatsapp verschicken
    //https://faq.whatsapp.com/android/im-an-android-developer-how-can-i-integrate-whatsapp-with-my-app
    private void SendShare(String type) {

        Log.i(TAG, "Share shopping list");

        Intent shareIntent = new Intent(Intent.ACTION_SEND);

        String share_content = getResources().getString(R.string.whatsapp_start)  + System.lineSeparator();

        share_content += ShoppingItemsAdapter.GetSerializedData();

        share_content += AddDisclaimer();
        /*
        for (ShoppingItem item : items) {
            share_content += item.Serialize();
        }
        */
        shareIntent.putExtra(Intent.EXTRA_TEXT, share_content);
        shareIntent.setType("text/plain");

        if (type.compareTo("whatsapp")==0) {
            shareIntent.setPackage("com.whatsapp");
        }
        try {
            startActivity(Intent.createChooser(shareIntent, "share shoppinglist..."));

        } catch (android.content.ActivityNotFoundException ex) {
            // Toast.makeText(MainActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
            Log.e(TAG,"error. " + ex);
        }
    }


    private String AddDisclaimer() {

        return System.lineSeparator() + "sent by myShoppingList by rg-engineering" + System.lineSeparator();
    }

    private void setShareButtonListener() {
        btnShare.setOnClickListener(e -> {

            SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireActivity());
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

    private void setShowClosedButtonListener() {
        btnEnableClosed.setOnClickListener(e -> {

            Log.d(TAG, "show closed items ");

            if (rvShoppingItemsClosed.getVisibility() != View.INVISIBLE) {
                rvShoppingItemsClosed.setVisibility(View.INVISIBLE);

                btnEnableClosed.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_collapse, 0, 0, 0);
                btnEnableClosed.setText(R.string.enableclosed);
            } else {
                rvShoppingItemsClosed.setVisibility(View.VISIBLE);
                btnEnableClosed.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_expand, 0, 0, 0);
                btnEnableClosed.setText(R.string.disableclosed);
            }

        });

        btnDeleteAllClosed.setOnClickListener(e -> {

                    Log.d(TAG, "delete al closed items ");
                    if (itemsClosed.size() > 0) {

                        itemsClosed.clear();
                        ShoppingItemsClosedAdapter.UpdateData();
                        ShoppingItemsClosedAdapter.notifyDataSetChanged();
                    }

                }

        );
    }


    @Override
    public void editItem(ShoppingItem item, int index) {
        Intent intent = new Intent(getActivity(), EditShopitemActivity.class);
        intent.putExtra(Constants.ITEM_INTENT_EDIT, true);
        intent.putExtra(Constants.ITEM_INTENT_INDEX, index);
        intent.putExtra(Constants.ITEM_INTENT_OBJECT, item);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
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
                    if (item!=null){
                        ShoppingItemsAdapter.ChangeItem(index, item);
                    }
                }else {
                    //items.add(item);
                    if (item != null) {
                        ShoppingItemsAdapter.AddItem(item);
                    }
                }
                ShoppingItemsAdapter.notifyDataSetChanged();

                ShoppingItemsAdapter.getFilter().filter("");

                SaveData();
            }
        }
    }


    //save nach delete item
    @Override
    public void ItemDeleted() {
        SaveData();
        //ShoppingItemsAdapter.SaveData();
    }

    public void setShops(String msg){
        Log.d(TAG, "got message new shops " + msg);
    }

    public void setCategories(String msg){
        Log.d(TAG, "got message new categories " + msg);

    }

    public void setItem2Delete(int position){
        Log.d(TAG, "got message setItem2Delete " + position);
        ShoppingItemsAdapter.RemoveItemOnPosAfterConfirmation(position);
    }

    public void setNothing2Delete() {
        Log.d(TAG, "got message setNothing2Delete " );
        ShoppingItemsAdapter.Nothing2Delete();
    }


    public void LoadData() {

        Log.d(TAG,"load data ");

        readFromFile(filename);

        Log.d(TAG,"data loaded,  " + items.size() + " items and " + itemsClosed.size() + " closed items");
    }

    public void SaveData() {
        Log.d(TAG,"save date ");
        StringBuilder Contents = new StringBuilder();
        try {

            //File oriFile = new File(getFilesDir(), filename);

            //OutputStream outStream = new FileOutputStream(oriFile);

            for (int i =0; i< items.size(); i++) {
                Contents.append(items.get(i).Serialize(true));
            }

            for (int i =0; i< itemsClosed.size(); i++) {
                Contents.append(itemsClosed.get(i).Serialize(true));
            }
            writeToFile(Contents.toString(),filename);

        }
        catch (Exception ex){
            Log.e(TAG,"exception in save file " + ex);
        }
    }


    private void writeToFile(String data,String filename) {
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(requireActivity().openFileOutput(filename, Context.MODE_PRIVATE));
            outputStreamWriter.write(data);
            outputStreamWriter.close();
        }
        catch (IOException e) {
            Log.e("Exception", "File write failed: " + e);
        }


    }

    private String readFromFile(String filename) {

        String ret = "";

        try {
            InputStream inputStream = requireActivity().openFileInput(filename);

            if ( inputStream != null ) {
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String receiveString;
                //StringBuilder stringBuilder = new StringBuilder();

                while ( (receiveString = bufferedReader.readLine()) != null ) {
                    //stringBuilder.append("\n").append(receiveString);

                    ShoppingItem item = new ShoppingItem(receiveString);

                    if (item.getIsClosed()){
                        itemsClosed.add(item);
                    }
                    else {
                        items.add(item);
                    }
                }

                inputStream.close();
                //ret = stringBuilder.toString();
            }
        }
        catch (FileNotFoundException e) {
            Log.e(TAG, "File not found: " + e);
        } catch (IOException e) {
            Log.e(TAG, "Can not read file: " + e);
        }


        return ret;
    }


    @Override
    public void itemClosed(int pos, boolean newValue) {
        Log.d(TAG, "item closed on " + pos);
        SaveData();

        if (pos>-1) {
            ShoppingItem item = null;
            if (newValue) {
                if (pos < items.size()) {
                    item = items.get(pos);
                }
            } else {
                if (pos < itemsClosed.size()) {
                    item = itemsClosed.get(pos);
                }
            }

            if (item != null) {
                if (item.getIsClosed()) {
                    Log.d(TAG, "move from items to itemsClosed " + item.getName() + " size before " + items.size() + " / " + itemsClosed.size());
                    itemsClosed.add(item);
                    items.remove(item);
                    Log.d(TAG, "move from items to itemsClosed " + item.getName() + " size after " + items.size() + " / " + itemsClosed.size());
                } else {
                    Log.d(TAG, "move from itemsClosed to items " + item.getName() + " size before " + items.size() + " / " + itemsClosed.size());
                    items.add(item);
                    itemsClosed.remove(item);
                    Log.d(TAG, "move from items to itemsClosed " + item.getName() + " size after " + items.size() + " / " + itemsClosed.size());
                }
            } else {
                Log.e(TAG, "item on " + pos + "is null");
            }
        }

        ShoppingItemsAdapter.UpdateData();
        ShoppingItemsClosedAdapter.UpdateData();

        ShoppingItemsAdapter.notifyDataSetChanged();
        ShoppingItemsClosedAdapter.notifyDataSetChanged();

        //filter wieder setzen
        ShoppingItemsAdapter.getFilter().filter("");
    }
}