package com.shahjahansadik.earthquake;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Show_Main_page extends AppCompatActivity {

    EditText editTextUrl;
    Button buttonSave, buttonOpen,art_quick;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_show_main_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextUrl = findViewById(R.id.editTextUrl);
        buttonSave = findViewById(R.id.buttonSave);
        buttonOpen = findViewById(R.id.buttonOpen);
        art_quick= findViewById(R.id.art_quick);

        art_quick.setOnClickListener(v -> {

            Intent intent = new Intent(Show_Main_page.this, MainActivity.class);
            startActivity(intent);

        });


        SharedPreferences sharedPreferences = getSharedPreferences("MyWebsite", MODE_PRIVATE);

        // আগের save করা URL show করবে
        String oldUrl = sharedPreferences.getString("url", "");
        editTextUrl.setText(oldUrl);

        // Save Button
        buttonSave.setOnClickListener(v -> {

            String url = editTextUrl.getText().toString().trim();

            if (!url.isEmpty()) {

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("url", url);
                editor.apply();

                Toast.makeText(this, "URL Saved", Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(this, "Enter URL", Toast.LENGTH_SHORT).show();
            }

        });

        // Open Website Activity
        buttonOpen.setOnClickListener(v -> {

            Intent intent = new Intent(Show_Main_page.this, WebsiteActivity.class);
            startActivity(intent);

        });

    }
}