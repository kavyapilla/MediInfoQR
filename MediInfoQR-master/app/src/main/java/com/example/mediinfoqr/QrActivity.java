package com.example.mediinfoqr;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.mediinfoqr.utils.CloudinaryUploader;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.HashMap;
import java.util.Map;

public class QrActivity extends AppCompatActivity {

    private static final int PICK_FILE = 101;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private Button uploadBtn, showQrBtn, saveTextBtn, logoutBtn;
    private ImageView qrImage;
    private EditText textInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr);

        CloudinaryUploader.init(this);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        uploadBtn = findViewById(R.id.uploadBtn);
        showQrBtn = findViewById(R.id.showQrBtn);
        saveTextBtn = findViewById(R.id.saveTextBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        qrImage = findViewById(R.id.qrImage);
        textInput = findViewById(R.id.textInput);

        uploadBtn.setOnClickListener(v -> pickFile());
        showQrBtn.setOnClickListener(v -> generateAndShowQR());
        saveTextBtn.setOnClickListener(v -> saveTextData());

        logoutBtn.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(QrActivity.this, MainActivity.class));
            finish();
        });
        Button myInfoBtn = findViewById(R.id.myInfoBtn);
        myInfoBtn.setOnClickListener(v ->
                startActivity(new Intent(QrActivity.this, MyInfoActivity.class)));

        // Show QR immediately when screen opens
        generateAndShowQR();
    }

    // ---------------- PICK FILE ----------------

    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(Intent.createChooser(intent, "Select File"), PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE && resultCode == RESULT_OK && data != null) {
            Uri fileUri = data.getData();
            uploadToCloudinary(fileUri);
        }
    }

    // ---------------- UPLOAD ----------------

    private void uploadToCloudinary(Uri uri) {

        MediaManager.get().upload(uri)
                .unsigned("mediinfo_unsigned")
                .callback(new UploadCallback() {

                    @Override public void onStart(String requestId) {}
                    @Override public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onSuccess(String requestId, Map resultData) {

                        String fileUrl = resultData.get("secure_url").toString();
                        saveFileToFirestore(fileUrl);

                        Toast.makeText(QrActivity.this,
                                "Upload Successful",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(QrActivity.this,
                                "Upload Failed",
                                Toast.LENGTH_LONG).show();
                    }

                    @Override public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

    // ---------------- SAVE FILE ----------------

    private void saveFileToFirestore(String fileUrl) {

        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("userId", uid);
        data.put("files", FieldValue.arrayUnion(fileUrl));
        data.put("createdAt", FieldValue.serverTimestamp());

        db.collection("medical_records")
                .document(uid)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "File Saved", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Firestore Error", Toast.LENGTH_LONG).show());

        generateAndShowQR(); // regenerate QR after saving
    }

    // ---------------- SAVE TEXT ----------------

    private void saveTextData() {

        String text = textInput.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this, "Enter text first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("userId", uid);
        data.put("textData", FieldValue.arrayUnion(text));
        data.put("createdAt", FieldValue.serverTimestamp());

        db.collection("medical_records")
                .document(uid)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Text Saved", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Firestore Error", Toast.LENGTH_LONG).show());

        textInput.setText("");
        generateAndShowQR();
    }

    // ---------------- GENERATE QR ----------------

    private void generateAndShowQR() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        // 🔐 Generate random token
        String token = java.util.UUID.randomUUID().toString();

        // Save new token in Firestore
        Map<String, Object> update = new HashMap<>();
        update.put("currentToken", token);

        db.collection("medical_records")
                .document(uid)
                .set(update, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(unused -> {

                    String link = "https://mediinfoqr.web.app/view.html?token=" + token;

                    try {
                        BarcodeEncoder encoder = new BarcodeEncoder();
                        Bitmap bitmap = encoder.encodeBitmap(
                                link,
                                BarcodeFormat.QR_CODE,
                                800,
                                800
                        );

                        qrImage.setImageBitmap(bitmap);

                        Toast.makeText(this,
                                "New Secure QR Generated",
                                Toast.LENGTH_SHORT).show();

                    } catch (WriterException e) {
                        e.printStackTrace();
                    }
                });
    }
}