package com.shahjahansadik.earthquake.activity;

import static android.view.View.GONE;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.material.appbar.MaterialToolbar;

import com.shahjahansadik.earthquake.MainActivity;
import com.shahjahansadik.earthquake.R;


import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Map_Activity extends AppCompatActivity implements OnMapReadyCallback {

    MaterialToolbar material_toolbar;

    TextView btnZoomIn, btnZoomOut,tv_magnitude,tv_time,tv_depth,tv_distance,tv_title,btnNormal,btnSatellite,btnHybrid;
    private GoogleMap mMap;
    private static final int LOCATION_REQUEST_CODE = 100;
    FusedLocationProviderClient fusedLocationProviderClient;



    public static String ID;
    public static double LAT;
    public static double LNG ;
    public static double DEP ;



    double do_dep = Math.floor(DEP * 10) / 10.00;

    String API_URL = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson";
    double roundMag;
    String place;

    String  detail;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        btnNormal = findViewById(R.id.btnNormal);
        btnSatellite = findViewById(R.id.btnSatellite);
        btnHybrid = findViewById(R.id.btnHybrid);

        btnZoomIn = findViewById(R.id.btnZoomIn);
        btnZoomOut = findViewById(R.id.btnZoomOut);
        tv_magnitude = findViewById(R.id.tv_magnitude);
        tv_time = findViewById(R.id.tv_time);
        tv_depth = findViewById(R.id.tv_depth);
        tv_distance = findViewById(R.id.tv_distance);
        tv_title = findViewById(R.id.tv_title);

        material_toolbar = findViewById(R.id.material_toolbar);



        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);

        mapFragment.getMapAsync(this);


        loadEarthquakeData(ID);


        //>>>>>>>>>>>>>>>>>>>>>>>>>




        btnZoomIn.setOnClickListener(v -> {
            if (mMap != null) {
                mMap.animateCamera(CameraUpdateFactory.zoomIn());
            }
        });

        btnZoomOut.setOnClickListener(v -> {
            if (mMap != null) {
                mMap.animateCamera(CameraUpdateFactory.zoomOut());
            }
        });


        material_toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();


                if (id == R.id.website_load){


                    Detail_Activity.URL = detail;
                    Intent intent = new Intent(Map_Activity.this, Detail_Activity.class);
                    startActivity(intent);


                }







                return false;
            }
        });
        //>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>

    }





    // Google Map Ready
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        checkLocationPermission();


        // Button click listeners
        btnNormal.setOnClickListener(v -> mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL));
        btnSatellite.setOnClickListener(v -> mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE));
        btnHybrid.setOnClickListener(v -> mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID));

        // Optional: Current location enabled
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }
    }


    // Permission Checking
    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_REQUEST_CODE);

        } else {
            enableUserLocation();
            getCurrentLocation();
        }
    }


    // Enable My Location Blue Dot
    private void enableUserLocation() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }
    }


    // Get Current GPS Location
    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {

                if (location != null) {
                    //double lat = location.getLatitude();
                    //double lng = location.getLongitude();

                    LatLng myLocation = new LatLng(LAT, LNG);

                    // Satellite view চালু
                    mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);


                    // সব তথ্য একত্রে
                    String markerTitle = "ভূমিকম্প - " + roundMag;
                    String markerDetails = "Place: " + place;

                    mMap.addMarker(new MarkerOptions()
                            .position(myLocation)
                            .title(markerTitle)
                            .snippet(markerDetails));

                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 10));
                } else {
                    Toast.makeText(this, "Location Null!", Toast.LENGTH_SHORT).show();
                }

            });

        }
    }


    // Permission Result
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        if (requestCode == LOCATION_REQUEST_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                enableUserLocation();
                getCurrentLocation();

            } else {

                Toast.makeText(this, "Location Permission Required!", Toast.LENGTH_SHORT).show();

                // Permanently Denied হলে Settings এ পাঠাবে
                if (!ActivityCompat.shouldShowRequestPermissionRationale(
                        this, Manifest.permission.ACCESS_FINE_LOCATION)) {

                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                }
            }
        }

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }///>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>





    private void loadEarthquakeData(String searchId) {

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    try {
                        JSONArray features = response.getJSONArray("features");

                        boolean found = false;

                        for (int i = 0; i < features.length(); i++) {
                            JSONObject feature = features.getJSONObject(i);
                            String id = feature.getString("id");

                            if (id.equals(searchId)) {  // id মিলেছে
                                JSONObject prop = feature.getJSONObject("properties");
                                double mag = prop.getDouble("mag");
                                place = prop.getString("place");
                                String  title = prop.getString("title");
                                detail = prop.getString("url");
                                long time = prop.getLong("time");
                                double gap = prop.getDouble("gap");
                                int tsunami = prop.getInt("tsunami");

                                JSONObject geometry = feature.getJSONObject("geometry");
                                JSONArray coordinates = geometry.getJSONArray("coordinates");
                                double longitude = coordinates.getDouble(0);
                                double latitude = coordinates.getDouble(1);
                                double depth = coordinates.getDouble(2); // km

                                roundMag = Math.floor(mag * 10) / 10.0;

                                Date dateObj = new Date(time);
                                String dateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(dateObj);




                                tv_title.setText(title);
                                tv_magnitude.setText("🌋 ভূমিকম্পের মাত্রা : " + roundMag);
                                tv_time.setText("⏱ ঘটনার সময় : " + dateTime);
                                tv_depth.setText("📍 গভীরতা : " + depth + " কিমি");
                                tv_distance.setText(
                                        "📏 দূরত্ব : " + gap + " কিমি\n" +
                                                "🌊 সুনামি : " + tsunami
                                );





                                // আপনার ডেটা ব্যবহার করুন, যেমন:
                                Log.d("EARTHQUAKE", "ID: " + id + " Mag: " + roundMag + " Place: " + place + " Depth: " + depth);

                                // Optional: Model class-এ যুক্ত করুন
                                // quakeList.add(new Earth_quake_model_class(roundMag, place, dateTime, longitude, latitude, depth));

                                found = true;
                                break; // খুঁজে পেলাম, আর লুপ চালাতে হবে না
                            }
                        }

                        if (!found) {
                            Toast.makeText(this, "No earthquake found with ID: " + searchId, Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Data parse error!", Toast.LENGTH_SHORT).show();
                    }
                },
                volleyError -> Toast.makeText(this, "Network error!", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }







}//>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>