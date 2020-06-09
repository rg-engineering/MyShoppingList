package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import eu.rg_engineering.myshoppinglist.utils.ItemTouchHelperAdapter;

// Create the basic adapter extending from RecyclerView.Adapter
// Note that we specify the custom ViewHolder which gives us access to our views
public class ShoppingItemsAdapter extends
        RecyclerView.Adapter<ShoppingItemsAdapter.ViewHolder> implements
        ItemTouchHelperAdapter
    {

        private  String TAG = "ShoppingItemsAdapter";
    // Store a member variable for the contacts
    private List<ShoppingItem> mItems;
    private ItemTouchHelper mTouchHelper;

    // Pass in the contact array into the constructor
    public ShoppingItemsAdapter(List<ShoppingItem> items) {
        mItems = items;
    }

    @NonNull
    @Override
    public ShoppingItemsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);

        // Inflate the custom layout
        View contactView = inflater.inflate(R.layout.shopping_item, parent, false);

        // Return a new holder instance
        ViewHolder viewHolder = new ViewHolder(contactView);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int position) {
// Get the data model based on position
        ShoppingItem item = mItems.get(position);

        // Set item views based on your views and data model
        TextView nametextView = viewHolder.nameTextView;
        nametextView.setText(item.getName());
        TextView counttextView = viewHolder.countTextView;
        counttextView.setText(String.valueOf(item.getCount()));
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

        @Override
        public void onItemMoved(int fromPosition, int toPosition) {
            ShoppingItem item = mItems.get(fromPosition);
            mItems.remove(item);

            mItems.add(toPosition,item);

            notifyItemMoved(fromPosition,toPosition);
        }

        @Override
        public void onItemSwiped(int position) {
            mItems.remove(position);
            notifyItemRemoved(position);
        }


        public void setTouchHelper (ItemTouchHelper touchHelper)
        {
            this.mTouchHelper = touchHelper;
        }

        // Provide a direct reference to each of the views within a data item
    // Used to cache the views within the item layout for fast access
    public class ViewHolder extends RecyclerView.ViewHolder implements
                View.OnTouchListener,

                GestureDetector.OnGestureListener
        {
        // Your holder should contain a member variable
        // for any view that will be set as you render a row
        public TextView nameTextView;
        public TextView countTextView;

        GestureDetector mGestureDetector;

        // We also create a constructor that accepts the entire item row
        // and does the view lookups to find each subview
        public ViewHolder(View itemView) {
            // Stores the itemView in a public final member variable that can be used
            // to access the context from any ViewHolder instance.
            super(itemView);

            nameTextView = (TextView) itemView.findViewById(R.id.item_name);
            countTextView = (TextView) itemView.findViewById(R.id.item_count);

            mGestureDetector = new GestureDetector(itemView.getContext(),this);


            itemView.setOnTouchListener(this);
        }

            @Override
            public boolean onDown(MotionEvent e) {
                return false;
            }

            @Override
            public void onShowPress(MotionEvent e) {

            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {

                Log.d(TAG,"onSingleTapUp");
                //todo hier fehlt etwas, alternativ ClickEvent
                return false;
            }

            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                return false;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                mTouchHelper.startDrag(this);
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                return false;
            }



            @Override
            public boolean onTouch(View v, MotionEvent event) {
            mGestureDetector.onTouchEvent(event);
                return true;
            }
        }

}
