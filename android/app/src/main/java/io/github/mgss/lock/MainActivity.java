package io.github.mgss.lock;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (Settings.canDrawOverlays(this)) {
            launch();
        } else if (saved == null) {
            startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())), 1);
        }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 1) return;
        if (Settings.canDrawOverlays(this)) launch();
        else {
            Toast.makeText(this, "请允许显示悬浮窗", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    private void launch() {
        startForegroundService(new Intent(this, FloatingService.class).setAction("bubble"));
        finish();
    }
}
