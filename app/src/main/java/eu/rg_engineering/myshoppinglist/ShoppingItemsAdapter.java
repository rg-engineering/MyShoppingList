package eu.rg_engineering.myshoppinglist;

import android.content.Context;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import eu.rg_engineering.myshoppinglist.utils.ItemTouchHelperAdapter;
import eu.rg_engineering.myshoppinglist.utils.OnDeleteShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopitemListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopitemListener1;

// Create the basic adapter extending from RecyclerView.Adapter
// Note that we specify the custom ViewHolder which gives us access to our views
public class ShoppingItemsAdapter extends
        RecyclerView.Adapter<ShoppingItemsAdapter.ViewHolder> implements
        ItemTouchHelperAdapter,
        OnEditShopitemListener1
{

    private  String TAG = "ShoppingItemsAdapter";
    // Store a member variable for the contacts
    private List<ShoppingItem> mItems;
    private ItemTouchHelper mTouchHelper;

    private OnEditShopitemListener editListener;
    private OnDeleteShopitemListener deleteListener;

    // Pass in the contact array into the constructor
    public ShoppingItemsAdapter(List<ShoppingItem> items, OnEditShopitemListener editListener, OnDeleteShopitemListener deleteListener) {
        mItems = items;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }


    @NonNull
    @Override
    public ShoppingItemsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);

        // Inflate the custom layout
        View contactView = inflater.inflate(R.layout.shopping_item, parent, false);

        // Return a new holder instance
        ViewHolder viewHolder = new ViewHolder(contactView,this);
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



        /*
        personViewHolder.getView().setOnClickListener(e -> {
            editListener.editItem(mItems.get(position), position);
        });
        */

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
        //just inform parent class
        deleteListener.ItemDeleted();
    }


    public void setTouchHelper (ItemTouchHelper touchHelper)
    {
        this.mTouchHelper = touchHelper;
    }

    @Override
    public void editItem(int index) {
        editListener.editItem(mItems.get(index), index);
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

        private OnEditShopitemListener1 editListener;
        GestureDetector mGestureDetector;

        // We also create a constructor that accepts the entire item row
        // and does the view lookups to find each subview
        public ViewHolder(View itemView, OnEditShopitemListener1 editListener) {
            // Stores the itemView in a public final member variable that can be used
            // to access the context from any ViewHolder instance.
            super(itemView);

            nameTextView = (TextView) itemView.findViewById(R.id.item_name);
            countTextView = (TextView) itemView.findViewById(R.id.item_count);


            mGestureDetector = new GestureDetector(itemView.getContext(),this);

            this.editListener=editListener;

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
            Log.d(TAG,"onSingleTapUp position " + this.getAdapterPosition());

            editListener.editItem(getAdapterPosition());
            return true;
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
