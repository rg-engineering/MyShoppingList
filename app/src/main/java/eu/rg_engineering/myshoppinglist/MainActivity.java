package eu.rg_engineering.myshoppinglist;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.ArrayList;

import eu.rg_engineering.myshoppinglist.utils.MyItemTouchHelper;
import eu.rg_engineering.myshoppinglist.utils.OnEditListener;


//basis von hier
//https://guides.codepath.com/android/using-the-recyclerview
//dann drag and drop von hier
//https://www.youtube.com/watch?v=uvzP8KTz4Fg&t=613s
//add and edit from here
//https://mobiledevhub.com/2018/09/15/android-add-remove-and-edit-recyclerview-items/

public class MainActivity extends AppCompatActivity implements OnEditListener {

    ArrayList<ShoppingItem> items;
    private RecyclerView rvShoppingItems;
    private ShoppingItemsAdapter ShoppingItemsAdapter;
    private FloatingActionButton btnAddItem;
    private String filename = "ShoppingList";
    private String TAG = "Main";

    private final int REQUEST_CODE_EDIT = 101;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Lookup the recyclerview in activity layout
        rvShoppingItems = (RecyclerView) findViewById(R.id.rvItems);
        btnAddItem = findViewById(R.id.addItem);

        // Initialize contacts
        items = ShoppingItem.createItemsList(0);
        LoadData();
        // Create adapter passing in the sample user data
        ShoppingItemsAdapter = new ShoppingItemsAdapter(items,this);

        ItemTouchHelper.Callback callback = new MyItemTouchHelper(ShoppingItemsAdapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        ShoppingItemsAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rvShoppingItems);
        // Attach the adapter to the recyclerview to populate items
        rvShoppingItems.setAdapter(ShoppingItemsAdapter);
        // Set layout manager to position the items
        rvShoppingItems.setLayoutManager(new LinearLayoutManager(this));
        // That's all!

        setAddItemButtonListener();



    }

    private void setAddItemButtonListener() {
        btnAddItem.setOnClickListener(e -> {
            Intent intent = new Intent(this, EditActivity.class);
            intent.putExtra(Constants.ITEM_INTENT_EDIT, false);
            startActivityForResult(intent, REQUEST_CODE_EDIT);
        });
    }

    @Override
    public void editItem(ShoppingItem item, int index) {
        Intent intent = new Intent(this, EditActivity.class);
        intent.putExtra(Constants.ITEM_INTENT_EDIT, true);
        intent.putExtra(Constants.ITEM_INTENT_INDEX, index);
        intent.putExtra(Constants.ITEM_INTENT_OBJECT, (Parcelable) item);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        SaveData();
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
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(openFileOutput(filename, Context.MODE_PRIVATE));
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
            InputStream inputStream = openFileInput(filename);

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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == REQUEST_CODE_EDIT){
            if(resultCode == RESULT_OK){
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
}