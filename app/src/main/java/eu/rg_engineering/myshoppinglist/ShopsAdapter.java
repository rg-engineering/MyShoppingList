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
import eu.rg_engineering.myshoppinglist.utils.OnDeleteShopListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditShopListener1;

public class ShopsAdapter extends
        RecyclerView.Adapter<ShopsAdapter.ViewHolder> implements
        ItemTouchHelperAdapter,
        OnEditShopListener1 {

    private  String TAG = "ShopsAdapter";
    // Store a member variable for the contacts
    private List<Shop> mShops;
    private ItemTouchHelper mTouchHelper;

    private OnEditShopListener editShopListener;
    private OnDeleteShopListener deleteShopListener;

    // Pass in the contact array into the constructor
    public ShopsAdapter(List<Shop> shops, OnEditShopListener editShopListener, OnDeleteShopListener deleteShopListener) {
        mShops = shops;
        this.editShopListener = editShopListener;
        this.deleteShopListener = deleteShopListener;
    }


    @NonNull
    @Override
    public ShopsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);

        // Inflate the custom layout
        View contactView = inflater.inflate(R.layout.shop, parent, false);

        // Return a new holder instance
        ShopsAdapter.ViewHolder viewHolder = new ShopsAdapter.ViewHolder(contactView,this);
        return viewHolder;
    }



    @Override
    public void onBindViewHolder(@NonNull ShopsAdapter.ViewHolder viewHolder, int position) {
// Get the data model based on position
        Shop shop = mShops.get(position);

        // Set item views based on your views and data model
        TextView nametextView = viewHolder.nameTextView;
        nametextView.setText(shop.getName());



        /*
        personViewHolder.getView().setOnClickListener(e -> {
            editListener.editItem(mItems.get(position), position);
        });
        */

    }

    @Override
    public int getItemCount() {
        return mShops.size();
    }

    @Override
    public void onItemMoved(int fromPosition, int toPosition) {
        Shop shop = mShops.get(fromPosition);
        mShops.remove(shop);

        mShops.add(toPosition,shop);

        notifyItemMoved(fromPosition,toPosition);
    }

    @Override
    public void onItemSwiped(int position) {
        mShops.remove(position);
        notifyItemRemoved(position);
        //just inform parent class
        deleteShopListener.ShopDeleted();
    }


    public void setTouchHelper (ItemTouchHelper touchHelper)
    {
        this.mTouchHelper = touchHelper;
    }

    @Override
    public void editShop(int index) {
        editShopListener.editShop(mShops.get(index), index);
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


        private OnEditShopListener1 editListener;
        GestureDetector mGestureDetector;

        // We also create a constructor that accepts the entire item row
        // and does the view lookups to find each subview
        public ViewHolder(View itemView, OnEditShopListener1 editListener) {
            // Stores the itemView in a public final member variable that can be used
            // to access the context from any ViewHolder instance.
            super(itemView);

            nameTextView = (TextView) itemView.findViewById(R.id.shop_name);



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

            editListener.editShop(getAdapterPosition());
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
