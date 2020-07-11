package eu.rg_engineering.myshoppinglist.ui.categories;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProviders;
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

import eu.rg_engineering.myshoppinglist.CategoriesAdapter;
import eu.rg_engineering.myshoppinglist.Category;
import eu.rg_engineering.myshoppinglist.Constants;
import eu.rg_engineering.myshoppinglist.EditCategoryActivity;
import eu.rg_engineering.myshoppinglist.EditShopitemActivity;
import eu.rg_engineering.myshoppinglist.R;
import eu.rg_engineering.myshoppinglist.Shop;
import eu.rg_engineering.myshoppinglist.ui.shops.ShopsFragment;
import eu.rg_engineering.myshoppinglist.utils.MyItemTouchHelper;
import eu.rg_engineering.myshoppinglist.utils.OnDeleteCategoryListener;
import eu.rg_engineering.myshoppinglist.utils.OnEditCategoryListener;

public class CategoriesFragment extends Fragment implements
        OnEditCategoryListener,
        OnDeleteCategoryListener {

    private CategoriesViewModel categoriesViewModel;
    ArrayList<Category> categories;
    private RecyclerView rvCategories;
    private CategoriesAdapter CategoriesAdapter;
    private FloatingActionButton btnAddCategorie;
    private String TAG = "CategoriesFragment";
    private String filename = "Categories";

    private final int REQUEST_CODE_EDIT = 101;

    CategoriesFragment.CategoryFragmentListener mCommunication;
    public CategoriesFragment() {}// Required empty public constructor

    //Interface for communication
    public interface CategoryFragmentListener {
        void messageFromCategoryFragment(String msg);
    }
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mCommunication = (CategoriesFragment.CategoryFragmentListener) context;
    }
    @Override
    public void onDetach() {
        super.onDetach();
        mCommunication = null;
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        categoriesViewModel =
                ViewModelProviders.of(this).get(CategoriesViewModel.class);
        View root = inflater.inflate(R.layout.fragment_categories, container, false);

        rvCategories = (RecyclerView) root.findViewById(R.id.rvCategories);
        btnAddCategorie = root.findViewById(R.id.addCategorie);

// Initialize items
        categories = Category.createCategories(0);
        LoadData();
        // Create adapter passing in the sample user data
        CategoriesAdapter = new CategoriesAdapter(categories,this, this);

        ItemTouchHelper.Callback callback = new MyItemTouchHelper(CategoriesAdapter);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
        CategoriesAdapter.setTouchHelper(itemTouchHelper);
        itemTouchHelper.attachToRecyclerView(rvCategories);
        // Attach the adapter to the recyclerview to populate items
        rvCategories.setAdapter(CategoriesAdapter);
        // Set layout manager to position the items
        rvCategories.setLayoutManager(new LinearLayoutManager(getActivity()));
        // That's all!


        setAddCategoryButtonListener();
        return root;
    }

    private void setAddCategoryButtonListener() {
        btnAddCategorie.setOnClickListener(e -> {
            Intent intent = new Intent(getActivity(), EditCategoryActivity.class);
            intent.putExtra(Constants.CATEGORY_INTENT_EDIT, false);
            try {
                startActivityForResult(intent, REQUEST_CODE_EDIT);
            } catch (android.content.ActivityNotFoundException ex) {
                // Toast.makeText(MainActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
                Log.e(TAG,"error " + ex.toString());
            }
        });
    }

    @Override
    public void editCategory(Category category, int index) {
        Intent intent = new Intent(getActivity(), EditCategoryActivity.class);
        intent.putExtra(Constants.CATEGORY_INTENT_EDIT, true);
        intent.putExtra(Constants.CATEGORY_INTENT_INDEX, index);
        intent.putExtra(Constants.CATEGORY_INTENT_OBJECT, (Parcelable) category);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }


    private void SaveData() {
        String Contents = "";
        try {

            //File oriFile = new File(getFilesDir(), filename);

            //OutputStream outStream = new FileOutputStream(oriFile);

            for (Category category:categories) {
                Contents += category.Serialize();
            }

            writeToFile(Contents,filename);

        }
        catch (Exception ex){
            Log.d(TAG,"exception in read file " + ex.toString());
        }
        SendData2Shoppinglist();
    }

    private void LoadData() {

        readFromFile(filename);

        SendData2Shoppinglist();
    }


    private void SendData2Shoppinglist()
    {
        Log.d(TAG, "sending data ");

        String msg ="";
        for (Category category:categories) {
            msg += category.getName();
            msg += ";";
        }

        mCommunication.messageFromCategoryFragment(msg);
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

                    Category category = new Category(receiveString);
                    categories.add(category);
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
                boolean isEdit = data.getBooleanExtra(Constants.CATEGORY_INTENT_EDIT, false);
                Category category = data.getParcelableExtra(Constants.CATEGORY_INTENT_OBJECT);
                if(isEdit){
                    int index = data.getIntExtra(Constants.CATEGORY_INTENT_INDEX, -1);
                    if(index == -1){
                        return;
                    }
                    categories.set(index, category);
                    CategoriesAdapter.notifyDataSetChanged();
                }else{
                    categories.add(category);
                    CategoriesAdapter.notifyDataSetChanged();
                }
                SaveData();
            }
        }
    }

    //save nach delete item
    @Override
    public void CategoryDeleted() {
        SaveData();
    }
}