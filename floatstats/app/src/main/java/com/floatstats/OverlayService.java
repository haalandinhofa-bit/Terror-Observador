package com.floatstats;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.media.AudioManager;
import java.util.Locale;

public class OverlayService extends Service {
    private WindowManager wm;
    private TextView hud, handle, crosshair;
    private LinearLayout panel;
    private Handler handler = new Handler(Looper.getMainLooper());
    private int colorIndex = 0;
    private final int[] colors = {0xFF29B6F6,0xFFFF5252,0xFF00E676,0xFFB388FF,0xFFFFC400,0xFFFFFFFF};
    private String selectedPackage = "";
    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            if (hud == null) return;
            ActivityManager.MemoryInfo mem = new ActivityManager.MemoryInfo();
            ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mem);
            Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int level = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            float temp = battery == null ? 0 : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
            hud.setText(String.format(Locale.getDefault(),
                "FloatStats  •  RAM livre: %d MB  •  Bateria: %d%%  •  Temp. bateria: %.1f°C",
                mem.availMem / 1048576, level, temp));
            handler.postDelayed(this, 1500);
        }
    };

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) selectedPackage = intent.getStringExtra("pkg");
        if (hud == null) createOverlay();
        return START_NOT_STICKY;
    }

    private WindowManager.LayoutParams layout(int width, int gravity, int extraFlags) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(width, -2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | extraFlags, PixelFormat.TRANSLUCENT);
        p.gravity = gravity;
        return p;
    }

    private void createOverlay() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("floatstats", "FloatStats", NotificationManager.IMPORTANCE_LOW));
        startForeground(7, new Notification.Builder(this, "floatstats")
            .setContentTitle("FloatStats ativo")
            .setContentText("Painel flutuante em execução")
            .setSmallIcon(android.R.drawable.ic_menu_info_details).build());

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        hud = new TextView(this);
        hud.setTextColor(colors[colorIndex]);
        hud.setTextSize(12);
        hud.setPadding(14,10,14,10);
        hud.setBackgroundColor(0xCC10131C);
        WindowManager.LayoutParams hp = layout(-2, Gravity.TOP | Gravity.START, 0);
        hp.x = 8; hp.y = 90;
        hud.setOnTouchListener(new View.OnTouchListener() {
            float dx,dy;
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction()==MotionEvent.ACTION_DOWN) { dx=hp.x-e.getRawX(); dy=hp.y-e.getRawY(); return true; }
                if (e.getAction()==MotionEvent.ACTION_MOVE) { hp.x=(int)(e.getRawX()+dx); hp.y=(int)(e.getRawY()+dy); wm.updateViewLayout(hud,hp); return true; }
                return true;
            }
        });
        wm.addView(hud,hp);

        crosshair = new TextView(this);
        crosshair.setText("+");
        crosshair.setTextSize(30);
        crosshair.setTextColor(colors[colorIndex]);
        wm.addView(crosshair, layout(-2,Gravity.CENTER,WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE));

        handle = new TextView(this);
        handle.setText(" ⚡ ");
        handle.setTextSize(25);
        handle.setTextColor(colors[colorIndex]);
        handle.setBackgroundColor(0xDD10131C);
        handle.setOnClickListener(v -> togglePanel());
        wm.addView(handle,layout(-2,Gravity.START|Gravity.CENTER_VERTICAL,0));
        handler.post(refresh);
    }

    private void addButton(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(colors[colorIndex]);
        b.setOnClickListener(v -> action.run());
        panel.addView(b);
    }

    private void togglePanel() {
        if (panel != null) { wm.removeView((View)panel.getParent()); panel=null; return; }
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(12,12,12,12);
        panel.setBackgroundColor(0xEE10131C);
        addButton("FECHAR PAINEL", () -> { wm.removeView((View)panel.getParent()); panel=null; });
        addButton("HUD: mostrar/ocultar", () -> hud.setVisibility(hud.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        addButton("MIRA: mostrar/ocultar", () -> crosshair.setVisibility(crosshair.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        addButton("MUDAR COR", () -> {
            colorIndex=(colorIndex+1)%colors.length;
            hud.setTextColor(colors[colorIndex]); crosshair.setTextColor(colors[colorIndex]); handle.setTextColor(colors[colorIndex]);
            wm.removeView((View)panel.getParent()); panel=null; togglePanel();
        });
        AudioManager audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        SeekBar volume=new SeekBar(this);
        volume.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        volume.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int v,boolean user){if(user)audio.setStreamVolume(AudioManager.STREAM_MUSIC,v,0);}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });
        TextView vl=new TextView(this); vl.setText("Volume"); vl.setTextColor(Color.WHITE); panel.addView(vl); panel.addView(volume);
        SeekBar brightness=new SeekBar(this); brightness.setMax(255);
        brightness.setProgress(Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,128));
        brightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int v,boolean user){
                if(user && Settings.System.canWrite(OverlayService.this)) Settings.System.putInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,Math.max(1,v));
            }
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });
        TextView bl=new TextView(this); bl.setText("Brilho (autorize alteração nas configurações)"); bl.setTextColor(Color.WHITE); panel.addView(bl); panel.addView(brightness);
        addButton("ABRIR CONFIGURAÇÃO DE BRILHO", () -> startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, android.net.Uri.parse("package:"+getPackageName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
        addButton("DESLIGAR FLOATSTATS", this::stopSelf);
        ScrollView scroll=new ScrollView(this); scroll.addView(panel);
        WindowManager.LayoutParams p=layout(620,Gravity.END,0); p.height=-1;
        wm.addView(scroll,p);
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(refresh);
        if (wm!=null) {
            if(panel!=null && panel.getParent()!=null) wm.removeView((View)panel.getParent());
            if(crosshair!=null && crosshair.isAttachedToWindow()) wm.removeView(crosshair);
            if(handle!=null && handle.isAttachedToWindow()) wm.removeView(handle);
            if(hud!=null && hud.isAttachedToWindow()) wm.removeView(hud);
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
