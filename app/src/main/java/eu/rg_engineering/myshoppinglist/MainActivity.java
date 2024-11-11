package eu.rg_engineering.myshoppinglist;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


import eu.rg_engineering.myshoppinglist.ui.categories.CategoriesFragment;
import eu.rg_engineering.myshoppinglist.ui.home.HomeFragment;
import eu.rg_engineering.myshoppinglist.ui.shops.ShopsFragment;

//basis von hier
//https://guides.codepath.com/android/using-the-recyclerview
//dann drag and drop von hier
//https://www.youtube.com/watch?v=uvzP8KTz4Fg&t=613s
//add and edit from here
//https://mobiledevhub.com/2018/09/15/android-add-remove-and-edit-recyclerview-items/

public class MainActivity extends AppCompatActivity implements
        ShopsFragment.ShopFragmentListener,
        CategoriesFragment.CategoryFragmentListener ,
        ShoppingItemsAdapter.ShoppingItemsAdapterListener {

    private AppBarConfiguration mAppBarConfiguration;

    private final String TAG = "Main";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.

        //fragments wieder rein: activity_main_drawer.xml und mobile_navigation.xml
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                //R.id.nav_home, R.id.nav_categories, R.id.nav_shops, R.id.nav_settings)
        R.id.nav_home, R.id.nav_settings)
                .setDrawerLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        //show version info
        PackageInfo packageinfo = null;
        try {
            packageinfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "exception in onCreate " + e.getMessage());
        }
        String Version="unknown";
        if (packageinfo!=null) {
            Version = packageinfo.versionName;
        }
        View header = navigationView.getHeaderView(0);
        TextView text = header.findViewById(R.id.VersionView);
        text.setText(Version);


        FindHomeFragment();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }


    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        //SaveData();
    }

    private HomeFragment FindHomeFragment() {

        HomeFragment homeFragment = null;
        FragmentManager manager = getSupportFragmentManager();
        //if (manager != null) {
            Fragment mainFragment = manager.findFragmentById(R.id.nav_host_fragment);
            if (mainFragment != null) {
                FragmentManager subManager = mainFragment.getChildFragmentManager();
                //if (subManager != null) {

                    //List<Fragment> allFrag = subManager.getFragments();
                     homeFragment = (HomeFragment) subManager.findFragmentById(R.id.nav_home);
                //}
            }
        //}
        return homeFragment;
    }

    @Override
    public void messageFromShopFragment(String msg) {

        Log.d(TAG, "got message from shops " + msg);

        HomeFragment homeFragment = FindHomeFragment();

        if (homeFragment != null) {
            homeFragment.setShops(msg);
        } else {
            Log.d(TAG, "messageFromShopFragment; homefragment is null ");
        }
    }

    @Override
    public void messageFromCategoryFragment(String msg) {

        Log.d(TAG, "got message categories " + msg);

        HomeFragment homeFragment = FindHomeFragment();

        if (homeFragment != null) {
            homeFragment.setCategories(msg);
        } else {
            Log.d(TAG, "messageFromCategoryFragment; homefragment is null ");
        }
    }


    @Override
    public void messageFromShoppingItemsAdapter(String msg) {
        Log.d(TAG, "got message ShoppingItemsAdapter " + msg);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();

        //todo cancel deletion to be added

    }
}
