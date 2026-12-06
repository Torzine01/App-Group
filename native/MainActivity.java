package com.khani.group;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
  private final Handler handler = new Handler(Looper.getMainLooper());
  private final Runnable closer = new Runnable() {
    @Override
    public void run() { finishAndRemoveTask(); }
  };

  @Override
  public void onCreate(Bundle savedInstanceState) {
    registerPlugin(BackupPlugin.class);
    super.onCreate(savedInstanceState);
  }

  @Override
  public void onStart() {
    super.onStart();
    handler.removeCallbacks(closer);
  }

  @Override
  public void onStop() {
    super.onStop();
    SharedPreferences p = getSharedPreferences("CapacitorStorage", MODE_PRIVATE);
    long min = 1;
    try { min = Long.parseLong(p.getString("lockMin", "1")); } catch (Exception e) { min = 1; }
    if (min < 1) min = 1;
    handler.postDelayed(closer, min * 60000L);
  }
}
