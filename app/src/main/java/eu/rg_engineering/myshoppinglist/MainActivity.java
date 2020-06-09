package eu.rg_engineering.myshoppinglist;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import java.util.ArrayList;

import eu.rg_engineering.myshoppinglist.utils.MyItemTouchHelper;


//basis von hier
//https://guides.codepath.com/android/using-the-recyclerview
//dann drag and drop von hier
//https://www.youtube.com/watch?v=uvzP8KTz4Fg&t=613s

public class MainActivity extends AppCompatActivity {

    ArrayList<ShoppingItem> items;
    private RecyclerView rvShoppingItems;
    private ShoppingItemsAdapter ShoppingItemsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Lookup the recyclerview in activity layout
        rvShoppingItems = (RecyclerView) findViewById(R.id.rvItems);

        // Initialize contacts
        items = ShoppingItem.createItemsList(20);
        // Create adapter passing in the sample user data
        ShoppingItemsAdapter = new ShoppingItemsAdapter(items);

        ItemTouchHelper.Callback callback = new MyItemTouchHelper(ShoppingItemsAdapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        ShoppingItemsAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rvShoppingItems);
        // Attach the adapter to the recyclerview to populate items
        rvShoppingItems.setAdapter(ShoppingItemsAdapter);
        // Set layout manager to position the items
        rvShoppingItems.setLayoutManager(new LinearLayoutManager(this));
        // That's all!



    }
}