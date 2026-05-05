package com.shahjahansadik.earthquake;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.messaging.FirebaseMessaging;
import com.shahjahansadik.earthquake.adapter.Quake_Adapter;
import com.shahjahansadik.earthquake.model.Earth_quake_model_class;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {



    MaterialButton mbutton_all,mbutton_smoll,mbutton_big,tv_button;

    TextView txtLocation;
    SwipeRefreshLayout swipeRefreshLayout;
    RecyclerView recyclerView;

    Quake_Adapter quake_adapter;
    List<Earth_quake_model_class> quakeList = new ArrayList<>();

    Handler handler = new Handler();
    String API_URL = "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom);
            return insets;
        });

        txtLocation = findViewById(R.id.txtLocation);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recycler_View);


        mbutton_all = findViewById(R.id.mbutton_all);
        mbutton_smoll = findViewById(R.id.mbutton_smoll);
        mbutton_big = findViewById(R.id.mbutton_big);



        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        Log.e("FCM", "Token Failed");
                        return;
                    }

                    String token = task.getResult();
                    Log.d("FCM_TOKEN", token);
                });


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }


















        //createNotificationChannel();
       // loadEarthquakeData();
        loadEarthquakeData();


        swipeRefreshLayout.setOnRefreshListener(() -> {
            swipeRefreshLayout.setRefreshing(false);
           // loadEarthquakeData();
            loadEarthquakeData();
        });

        /*// 🔥 Auto Refresh every 1 minute
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //loadEarthquakeData();
                loadSmallEarthquakeData();

                Toast.makeText(MainActivity.this, "good", Toast.LENGTH_SHORT).show();
                handler.postDelayed(this, 60000);
            }
        }, 5000);*/






        mbutton_smoll.setOnClickListener(v -> {
            loadSmallEarthquakeData();
        });
        mbutton_all.setOnClickListener(v -> {
            loadEarthquakeData();
        });

        mbutton_big.setOnClickListener(v -> {
            loadbigEarthquakeData();
        });




















    }

    //===========================================
    private void loadEarthquakeData() {
        txtLocation.setText("Loading...");

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    try {
                        JSONArray features = response.getJSONArray("features");

                        quakeList.clear();

                        // SharedPreferences for storing last ID
                        SharedPreferences sp = getSharedPreferences("eq", MODE_PRIVATE);
                        String lastID = sp.getString("last_id", "none");
                        String newestID = lastID; // এখানে নতুন ID রাখা হবে

                        for (int i = 0; i < features.length(); i++) {

                            JSONObject feature = features.getJSONObject(i);
                            JSONObject prop = feature.getJSONObject("properties");


                            double mag = prop.getDouble("mag");
                            String place = prop.getString("place");
                            long time = prop.getLong("time");
                            String id = feature.getString("id");


                            // geometry থেকে Coordinates
                            JSONObject geometry = feature.getJSONObject("geometry");
                            JSONArray coordinates = geometry.getJSONArray("coordinates");

                            double longitude = coordinates.getDouble(0); // X
                            double latitude = coordinates.getDouble(1);  // Y
                            double depth = coordinates.getDouble(2);     // Z



                            // round magnitude 5.58 → 5.5
                            double roundMag = Math.floor(mag * 10) / 10.0;


                            Date dateObj = new Date(time);
                            String dateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(dateObj);

                           // quakeList.add(new Earth_quake_model_class(roundMag, place, dateTime));


                           // list_item(id,roundMag,place,dateTime,longitude,latitude,depth);


                            list_item(id, roundMag, place, dateTime, longitude, latitude, depth);

                            boolean isBangladesh =
                                    latitude >= 20.5 && latitude <= 26.7 &&
                                            longitude >= 88.0 && longitude <= 92.7;

                            if (isBangladesh) {
                                // Bangladesh earthquake
                               // list_item(id, roundMag, "Bangladesh", dateTime, longitude, latitude, depth);

                                //sendNotification("BD Earthquake!", "M " + roundMag + " | Bangladesh");
                            }













                            // 🔥 NEW EARTHQUAKE CHECK
                            // ---------------------------
                           /* if (!dateTime.equals(lastID)) {
                                // New ID পাওয়া গেছে
                                newestID = dateTime;

                                // 🔥 Send Notification
                                sendNotification(
                                        "Earthquake Alert!",
                                        "M " + roundMag + " | " + place
                                );
                            }*/







                        }

                        // Save newest earthquake ID
                        sp.edit().putString("last_id", newestID).apply();

                        quake_adapter.notifyDataSetChanged();
                        txtLocation.setVisibility(GONE);

                    } catch (Exception e) {
                        txtLocation.setText("Data parse error!");
                    }
                },
                error -> txtLocation.setText("Error loading data!")
        );

        queue.add(request);
    }

    //===========================================


    //>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
    private void loadSmallEarthquakeData() {
        txtLocation.setText("Loading...");

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    try {
                        JSONArray features = response.getJSONArray("features");

                        quakeList.clear();

                        SharedPreferences sp = getSharedPreferences("eq", MODE_PRIVATE);
                        String lastID = sp.getString("last_id", "none");
                        String newID = lastID;

                        for (int i = 0; i < features.length(); i++) {

                            JSONObject feature = features.getJSONObject(i);
                            JSONObject prop = feature.getJSONObject("properties");


                            double mag = prop.getDouble("mag");
                            String place = prop.getString("place");
                            long time = prop.getLong("time");
                            String id = feature.getString("id");


                            // geometry থেকে Coordinates
                            JSONObject geometry = feature.getJSONObject("geometry");
                            JSONArray coordinates = geometry.getJSONArray("coordinates");

                            double longitude = coordinates.getDouble(0); // X
                            double latitude = coordinates.getDouble(1);  // Y
                            double depth = coordinates.getDouble(2);     // Z



                            // round magnitude 5.58 → 5.5
                            double roundMag = Math.floor(mag * 10) / 10.0;


                            Date dateObj = new Date(time);
                            String dateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(dateObj);

                            // quakeList.add(new Earth_quake_model_class(roundMag, place, dateTime));



                            if (mag<4.0){
                                list_item(id,roundMag,place,dateTime,longitude,latitude,depth);
                            }














                        }

                        sp.edit().putString("last_id", newID).apply();

                        quake_adapter.notifyDataSetChanged();
                        txtLocation.setVisibility(GONE);

                    } catch (Exception e) {
                        txtLocation.setText("Data parse error!");
                    }
                },
                error -> txtLocation.setText("Error loading data!")
        );

        queue.add(request);
    }
    //>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>







    //>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
    private void loadbigEarthquakeData() {
        txtLocation.setText("Loading...");

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    try {
                        JSONArray features = response.getJSONArray("features");

                        quakeList.clear();

                        SharedPreferences sp = getSharedPreferences("eq", MODE_PRIVATE);
                        String lastID = sp.getString("last_id", "none");
                        String newID = lastID;

                        for (int i = 0; i < features.length(); i++) {

                            JSONObject feature = features.getJSONObject(i);
                            JSONObject prop = feature.getJSONObject("properties");


                            double mag = prop.getDouble("mag");
                            String place = prop.getString("place");
                            long time = prop.getLong("time");
                            String id = feature.getString("id");


                            // geometry থেকে Coordinates
                            JSONObject geometry = feature.getJSONObject("geometry");
                            JSONArray coordinates = geometry.getJSONArray("coordinates");

                            double longitude = coordinates.getDouble(0); // X
                            double latitude = coordinates.getDouble(1);  // Y
                            double depth = coordinates.getDouble(2);     // Z



                            // round magnitude 5.58 → 5.5
                            double roundMag = Math.floor(mag * 10) / 10.0;


                            Date dateObj = new Date(time);
                            String dateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(dateObj);

                            // quakeList.add(new Earth_quake_model_class(roundMag, place, dateTime));


                            if (mag>=4.0){
                                list_item(id,roundMag,place,dateTime,longitude,latitude,depth);
                            }














                        }

                        sp.edit().putString("last_id", newID).apply();

                        quake_adapter.notifyDataSetChanged();
                        txtLocation.setVisibility(GONE);

                    } catch (Exception e) {
                        txtLocation.setText("Data parse error!");
                    }
                },
                error -> txtLocation.setText("Error loading data!")
        );

        queue.add(request);
    }
    //>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>



















    //===========================================
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel("quake_alert", "Earthquake Alerts",
                            NotificationManager.IMPORTANCE_HIGH);

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void sendNotification(String title, String msg) {

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, "quake_alert")
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setContentTitle(title)
                        .setContentText(msg)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat nm = NotificationManagerCompat.from(this);

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // unique notification id based on message
        nm.notify(msg.hashCode(), builder.build());
    }






    private void list_item(String id,double roundMag,String place,String dateTime ,double d_longitude,double d_latitude,double d_depth){

        quakeList.add(new Earth_quake_model_class(id,roundMag, place, dateTime,d_longitude,d_latitude,d_depth));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        quake_adapter = new Quake_Adapter(MainActivity.this, quakeList);
        recyclerView.setAdapter(quake_adapter);
    }
}
