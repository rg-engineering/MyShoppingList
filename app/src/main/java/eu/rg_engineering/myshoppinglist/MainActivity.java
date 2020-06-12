package eu.rg_engineering.myshoppinglist;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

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

    private final int REQUEST_CODE_EDIT = 101;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Lookup the recyclerview in activity layout
        rvShoppingItems = (RecyclerView) findViewById(R.id.rvItems);
        btnAddItem = findViewById(R.id.addItem);

        // Initialize contacts
        items = ShoppingItem.createItemsList(20);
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
        intent.putExtra(Constants.ITEM_INTENT_OBJECT, item);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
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
            }
        }
    }
}