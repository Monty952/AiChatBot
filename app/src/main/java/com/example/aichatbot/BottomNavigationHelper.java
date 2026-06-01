package com.example.aichatbot;

import android.app.Activity;
import android.content.Intent;
import android.widget.TextView;

public class BottomNavigationHelper {
   /* public static void setup(Activity activity, Class<?> activeActivity) {
        TextView chatBottomItem = activity.findViewById(R.id.chatBottomItem);
        TextView messagesBottomItem = activity.findViewById(R.id.messagesBottomItem);
        TextView profileBottomItem = activity.findViewById(R.id.profileBottomItem);
        TextView settingsBottomItem = activity.findViewById(R.id.settingsBottomItem);

        chatBottomItem.setOnClickListener(v -> openActivity(activity, activeActivity, MainActivity.class));
        messagesBottomItem.setOnClickListener(v -> openActivity(activity, activeActivity, MessagesActivity.class));
        profileBottomItem.setOnClickListener(v -> openActivity(activity, activeActivity, ProfileActivity.class));
        settingsBottomItem.setOnClickListener(v -> openActivity(activity, activeActivity, SettingsActivity.class));

        markActive(chatBottomItem, activeActivity == MainActivity.class);
        markActive(messagesBottomItem, activeActivity == MessagesActivity.class);
        markActive(profileBottomItem, activeActivity == ProfileActivity.class);
        markActive(settingsBottomItem, activeActivity == SettingsActivity.class);
    }

    private static void openActivity(Activity activity, Class<?> activeActivity, Class<?> targetActivity) {
        if (activeActivity == targetActivity) {
            return;
        }

        Intent intent = new Intent(activity, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    private static void markActive(TextView item, boolean active) {
        item.setTextColor(item.getResources().getColor(active ? R.color.chat_green : android.R.color.darker_gray));
    }*/
}
