package com.pinder.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pinder.app.util.LocationPermission;
import com.pinder.app.util.Constants;
import com.pinder.app.util.PaintText;

public class RequestLocationPermissionActivity extends AppCompatActivity {
    Button requestPermission;
    TextView locationTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_location_permission);
        setObjectsById();
        setButtons();
        PaintText.paintLogo(locationTextView, "Location");
    }

    private void setObjectsById() {
        requestPermission = findViewById(R.id.button_request_permission);
        locationTextView = findViewById(R.id.text_view_location);
    }

    private void setButtons() {
        requestPermission.setOnClickListener(v -> {
            if (LocationPermission.isGranted(this)) {
                Intent intent = new Intent(RequestLocationPermissionActivity.this, MainFragmentManager.class);
                startActivity(intent);
                finish();
                return;
            }
            LocationPermission.request(this);
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        try {
            switch (requestCode) {
                case Constants.requestLocationPermission:
                    if (LocationPermission.isGranted(this)) {
                        Intent intent = new Intent(RequestLocationPermissionActivity.this, MainFragmentManager.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RequestLocationPermissionActivity.this, ":(", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    break;
                default:
                    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Opps something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }
}