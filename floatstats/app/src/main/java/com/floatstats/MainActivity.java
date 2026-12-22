package com.floatstats;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        PackageManager pm = getPackageManager();
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(36, 28, 36, 28);
        list.setBackgroundColor(Color.rgb(12,14,20));
        TextView title = new TextView(this);
        title.setText("FLOATSTATS — escolha um app para abrir");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        list.addView(title);
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        java.util.List<ResolveInfo> apps = pm.queryIntentActivities(q, 0);
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));
        for (ResolveInfo r : apps) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            Button btn = new Button(this);
            btn.setText(r.loadLabel(pm));
            btn.setOnClickListener(v -> {
                if (!Settings.canDrawOverlays(this)) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                    Toast.makeText(this, "Permita a sobreposição e toque no app novamente.", Toast.LENGTH_LONG).show();
                    return;
                }
                startForegroundService(new Intent(this, OverlayService.class).putExtra("pkg", pkg));
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) startActivity(launch);
            });
            list.addView(btn);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        setContentView(scroll);
    }
}
