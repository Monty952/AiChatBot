package com.example.aichatbot;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "chat_state";
    private static final String KEY_MESSAGES = "messages";
    private static final String BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayList<Message> messages = new ArrayList<>();

    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private EditText messageInput;
    private FrameLayout adContainerView;
    private AdView adView;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MobileAds.initialize(this);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        adContainerView = findViewById(R.id.adContainerView);
        ImageButton sendButton = findViewById(R.id.sendButton);

        chatAdapter = new ChatAdapter(messages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(false);
        chatRecyclerView.setLayoutManager(layoutManager);
        chatRecyclerView.setAdapter(chatAdapter);

        loadMessages();
        if (messages.isEmpty()) {
//            messages.add(new Message("Translate \"hello\" to Spanish", true));
//            messages.add(new Message("...", false));
            saveMessages();
        }
        chatAdapter.notifyDataSetChanged();
        scrollToLatest();

        sendButton.setOnClickListener(v -> sendMessage());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        loadAdaptiveBanner();
        setupBottomNav();    // bottom navigation


    }

    private void setupBottomNav() {
        bottomNavigation = findViewById(R.id.bottomNavigation);

        bottomNavigation.setSelectedItemId(R.id.nav_chat);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_chat) {
                return true;

            } else if (id == R.id.nav_messages) {
                startActivity(new Intent(this, MessagesActivity.class));
                return true;

            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;

            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }

            return false;
        });
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }

        messageInput.setText("");
        addMessage(new Message(text, true));
        streamAiResponse(makeDemoReply(text));
//        addMessage(new Message("...", false));

    }

    private String makeDemoReply(String question) {
        if (question.toLowerCase().contains("translate")) {
            return "Hola";
        }
        return "This is a sample AI response. Connect your AI API here to generate real answers.";
    }

    private void streamAiResponse(String fullResponse) {
        Message aiMessage = new Message("", false);
        addMessage(aiMessage);

        final int[] index = {0};
        Runnable writer = new Runnable() {
            @Override
            public void run() {
                if (index[0] >= fullResponse.length()) {
                    saveMessages();
                    return;
                }

                index[0]++;
                aiMessage.setText(fullResponse.substring(0, index[0]));
                int position = messages.indexOf(aiMessage);
                chatAdapter.notifyItemChanged(position);
                scrollToLatest();
                handler.postDelayed(this, 28);
            }
        };
        handler.post(writer);
    }

    private void addMessage(Message message) {
        messages.add(message);
        chatAdapter.notifyItemInserted(messages.size() - 1);
        scrollToLatest();
        saveMessages();
    }

    private void scrollToLatest() {
        if (!messages.isEmpty()) {
            chatRecyclerView.smoothScrollToPosition(messages.size() - 1);
        }
    }

    private void loadAdaptiveBanner() {
        adContainerView.post(() -> {
            if (adView != null) {
                adView.destroy();
            }

            adView = new AdView(this);
            adView.setAdUnitId(BANNER_AD_UNIT_ID);

            int adWidth = getAdWidth();
            AdSize adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth);
            adView.setAdSize(adSize);
            adContainerView.removeAllViews();
            adContainerView.addView(adView);
            adView.loadAd(new AdRequest.Builder().build());
        });
    }

    private int getAdWidth() {
        int widthPixels = adContainerView.getWidth();
        if (widthPixels == 0) {
            widthPixels = getResources().getDisplayMetrics().widthPixels;
        }
        float density = getResources().getDisplayMetrics().density;
        return Math.max(320, (int) (widthPixels / density));
    }

    private void saveMessages() {
        JSONArray array = new JSONArray();
        try {
            for (Message message : messages) {
                JSONObject item = new JSONObject();
                item.put("text", message.getText());
                item.put("user", message.isUser());
                array.put(item);
            }
        } catch (Exception ignored) {
        }

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_MESSAGES, array.toString())
                .apply();
    }

    private void loadMessages() {
        String saved = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getString(KEY_MESSAGES, "[]");

        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                messages.add(new Message(item.getString("text"), item.getBoolean("user")));
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onPause() {
        saveMessages();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_chat);
        }
    }

    @Override
    protected void onDestroy() {
        if (adView != null) {
            adView.destroy();
        }
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }


  /*  RecyclerView recyclerView;
    EditText messageInput;
    TextView typingText;
    ChatAdapter adapter;
    ArrayList<Message> messages = new ArrayList<>();
    FrameLayout adContainerView;
    AdView adView;

    private static final String BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MobileAds.initialize(this);
        recyclerView = findViewById(R.id.chatRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        typingText = findViewById(R.id.typingText);
        adContainerView = findViewById(R.id.ad_view_container);

        adapter = new ChatAdapter(messages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadSavedMessages();
        findViewById(R.id.sendButton).setOnClickListener(v -> sendMessage());
        loadBanner();
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        addMessage(text, true);
        messageInput.setText("");

        typingText.setVisibility(View.VISIBLE);

        new Handler().postDelayed(() -> {
            typingText.setVisibility(View.GONE);
            addMessage("This is a sample AI response. Connect your AI API here.", false);
        },1000);

    }

    private void addMessage(String text, boolean isUser ) {
        messages.add(new Message(text, isUser));
        adapter.notifyItemInserted(messages.size() - 1);
        recyclerView.scrollToPosition(messages.size() - 1);
        saveMessages();
    }

    private void saveMessages() {
        JSONArray array = new JSONArray();
        try {
            for (Message message : messages) {
                JSONObject obj = new JSONObject();
                obj.put("text", message.text);
                obj.put("isUser", message.isUser);
                array.put(obj);
            }
        } catch (Exception ignored) {}

        getSharedPreferences("chat", MODE_PRIVATE)
                .edit()
                .putString("messages", array.toString())
                .apply();
    }

    private void loadSavedMessages() {
        String json = getSharedPreferences("chat", MODE_PRIVATE)
                .getString("messages", "[]");

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                messages.add(new Message(obj.getString("text"), obj.getBoolean("isUser")));
            }
            adapter.notifyDataSetChanged();
        } catch (Exception ignored) {}
    }

    private void loadBanner() {

        adView = new AdView(this);
        adView.setAdUnitId(BANNER_AD_UNIT_ID);

        int widthPixels = getResources().getDisplayMetrics().widthPixels;
        float density = getResources().getDisplayMetrics().density;
        int adWidth = (int) (widthPixels / density);

        adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth));

        adContainerView.removeAllViews();
        adContainerView.addView(adView);

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    @Override
    protected void onDestroy() {
        if (adView != null) adView.destroy();
        super.onDestroy();
    }*/

}