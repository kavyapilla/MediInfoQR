package com.example.mediinfoqr;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class MyInfoActivity extends AppCompatActivity {

    FirebaseFirestore db;
    FirebaseAuth auth;
    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(container);

        setContentView(scrollView);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadMyData();
    }

    private void loadMyData() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("medical_records")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this, "No Data Found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<String> files = (List<String>) documentSnapshot.get("files");
                    List<String> texts = (List<String>) documentSnapshot.get("textData");

                    // 🔹 Show Text Records
                    if (texts != null && !texts.isEmpty()) {
                        for (String t : texts) {
                            TextView tv = new TextView(this);
                            tv.setText("Text: " + t);
                            tv.setTextSize(18);
                            tv.setPadding(0, 20, 0, 20);
                            container.addView(tv);
                        }
                    }

                    // 🔹 Show File Links
                    if (files != null && !files.isEmpty()) {
                        for (String url : files) {

                            TextView tv = new TextView(this);
                            tv.setText("Open File");
                            tv.setTextSize(18);
                            tv.setPadding(0, 20, 0, 20);
                            tv.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));

                            tv.setOnClickListener(v -> openFileInBrowser(url));

                            container.addView(tv);
                        }
                    }

                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show());
    }

    // 🔥 SAFEST METHOD — Opens in browser (works for PDFs)
    private void openFileInBrowser(String url) {

        try {
            Uri uri = Uri.parse(url);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to open file. Please check your internet connection.",
                    Toast.LENGTH_LONG).show();
        }
    }
}