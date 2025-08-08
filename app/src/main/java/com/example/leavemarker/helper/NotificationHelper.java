package com.example.leavemarker.helper;

import android.util.Log;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class NotificationHelper {
    public static void sendNotificationToUser(String userId, String title, String message) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("tokens").child(userId);
        ref.get().addOnSuccessListener(dataSnapshot -> {
            String token = dataSnapshot.getValue(String.class);
            if (token != null) {
                try {
                    JSONObject notification = new JSONObject();
                    notification.put("title", title);
                    notification.put("body", message);

                    JSONObject payload = new JSONObject();
                    payload.put("to", token);
                    payload.put("notification", notification);

                    sendFCM(payload);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private static void sendFCM(JSONObject payload) {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url("https://fcm.googleapis.com/fcm/send")
                .addHeader("Authorization", "key=YOUR_SERVER_KEY_HERE") // Replace this with your FCM server key
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(payload.toString(), MediaType.get("application/json; charset=utf-8")))
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) { e.printStackTrace(); }

            @Override
            public void onResponse(Call call, Response response) {
                Log.d("FCM", "Notification sent: " + response.code());
            }
        });
    }
}

