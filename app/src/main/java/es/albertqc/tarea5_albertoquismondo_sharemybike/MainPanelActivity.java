package es.albertqc.tarea5_albertoquismondo_sharemybike;

import android.os.Bundle;
import android.view.Menu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;

import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.Bike;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.BikesContent;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.User;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.UserBooking;


public class MainPanelActivity extends AppCompatActivity implements MyItemRecyclerViewAdapter.OnBikeBookingListener{

    private AppBarConfiguration mAppBarConfiguration;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main_panel);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);


        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_calendar,R.id.nav_gallery, R.id.nav_slideshow)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main_panel);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_panel, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main_panel);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    public boolean onBikeBookingSelection(int pos) {
        Bike c=BikesContent.ITEMS.get(pos);
        User myUser=User.getInstance();
        UserBooking ub = new UserBooking(myUser.getUid(),myUser.getEmail(),c.getEmail(),c.getCity(),BikesContent.selectedDate);
        ub.addToDatabase();
        Toast.makeText(this,"Booking request for Date "+BikesContent.selectedDate+ " sent",Toast.LENGTH_LONG).show();
        return true;
    }
}