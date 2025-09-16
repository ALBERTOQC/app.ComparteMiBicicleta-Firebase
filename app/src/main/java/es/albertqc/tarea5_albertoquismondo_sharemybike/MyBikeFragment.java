package es.albertqc.tarea5_albertoquismondo_sharemybike;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.List;

import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.Bike;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.BikesContent;
import es.albertqc.tarea5_albertoquismondo_sharemybike.pojos.User;

public class MyBikeFragment extends Fragment implements  View.OnClickListener{

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    ImageView sofaImage;
    Bitmap image;
    LocationRequest mLocationRequest;
    Location mLastLocation;
    FusedLocationProviderClient mFusedLocationClient;
    int CAMERA_PIC_REQUEST=10;
    int FINE_LOCATION_REQUEST_CODE = 101;
    EditText edLat,edLong,edAddress, edWidth, edHeight,edCity,edDescription;

    public MyBikeFragment() {
    }

    public static MyBikeFragment newInstance(String param1, String param2) {
        MyBikeFragment fragment = new MyBikeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v= inflater.inflate(R.layout.fragment_my_bike, container, false);
        TextView txtDetails=v.findViewById(R.id.txtDetails);
        Button addPhoto =  v.findViewById(R.id.btnPhoto);
        Button addBike = v.findViewById(R.id.btnAddMyBike);

        txtDetails.setText("Sofa of "+User.getInstance().getName()+" ["+User.getInstance().getEmail()+"]");
        edLat=v.findViewById(R.id.txtLatitude);
        edLong=v.findViewById(R.id.txtLongitude);
        edDescription=v.findViewById(R.id.txtDescription);
        edAddress=v.findViewById(R.id.txtLocation);

        edCity=v.findViewById(R.id.txtCity);
        sofaImage=v.findViewById(R.id.imgSofa);

        addBike.setOnClickListener(this);

        addPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, CAMERA_PIC_REQUEST);
            }
        });

        mFusedLocationClient= LocationServices.
                getFusedLocationProviderClient(getContext());

        if (getContext().checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION }, FINE_LOCATION_REQUEST_CODE);
        }
        else
        {
            LocationRequest locationRequest = LocationRequest.create();
            locationRequest.setInterval(10000);
            locationRequest.setFastestInterval(5000);
            locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
            mFusedLocationClient.requestLocationUpdates(locationRequest,mLocationCallback, Looper.getMainLooper());
            mFusedLocationClient.getLastLocation().addOnSuccessListener(getActivity(), locationOnSuccessListener);
        }
        return v;
    }

    OnSuccessListener<Location> locationOnSuccessListener = new OnSuccessListener<Location>() {
        @Override
        public void onSuccess(Location location) {
            if(location!=null) {
                edLat.setText(location.getLatitude()+"");
                edLong.setText(location.getLongitude()+"");
            }
        }
    };

    LocationCallback mLocationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(LocationResult locationResult) {
            List<Location> locationList = locationResult.getLocations();
            if (locationList.size() > 0) {
                Location location = locationList.get(locationList.size() - 1);
                mLastLocation = location;
                edLat.setText(location.getLatitude()+"");
                edLong.setText(location.getLongitude()+"");
                if (mFusedLocationClient != null) {
                    mFusedLocationClient.removeLocationUpdates(mLocationCallback);
                }
            }
        }
    };

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == CAMERA_PIC_REQUEST) {
            try
            {
                image = (Bitmap) data.getExtras().get("data");
                sofaImage.setImageBitmap(image);
            }catch(Exception e)
            {
                return;
            }
        }
    }

    @Override
    public void onClick(View v) {

        Bike b=new Bike(image, User.getInstance().getName(),edDescription.getText().toString(),
                edCity.getText().toString(),edAddress.getText().toString(),User.getInstance().getEmail());
        Double lat=Double.parseDouble(edLat.getText().toString());
        Double longitude=Double.parseDouble(edLong.getText().toString());
        b.setLatitude(lat);
        b.setLongitude(longitude);
        BikesContent.ITEMS.add(b);
        Toast.makeText(getActivity(),"Your bike has been added to the available bikes list!",Toast.LENGTH_LONG).show();
    }
}