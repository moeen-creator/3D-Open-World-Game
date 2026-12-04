package com.moeen.openworld;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.res.ColorStateList;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(3, 8, 27);
    private static final int PANEL = Color.rgb(5, 22, 57);
    private static final int CYAN = Color.rgb(0, 213, 255);
    private static final int BLUE = Color.rgb(0, 112, 255);
    private static final int PURPLE = Color.rgb(132, 35, 255);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FrameLayout root;
    private FrameLayout content;
    private int screen = 0;
    private boolean audioOn = true;
    private String graphics = "High";
    private int loading = 0;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            getWindow().setNavigationBarContrastEnforced(false);
            getWindow().setStatusBarContrastEnforced(false);
        }
        showLoading();
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER); return l;
    }
    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    private void base(int which) {
        screen = which;
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        content = new FrameLayout(this);
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            content.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        root.requestApplyInsets();
    }
    private void center(LinearLayout panel) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        p.setMargins(dp(22), dp(8), dp(22), dp(8));
        content.addView(panel, p);
    }
    private TextView button(String label, int color, Runnable action) {
        TextView b = text(label, 19, Color.WHITE, true);
        b.setPadding(dp(18), dp(13), dp(18), dp(13));
        b.setBackground(shape(color, CYAN, 24));
        b.setElevation(dp(8));
        b.setOnClickListener(v -> action.run());
        return b;
    }
    private void title(LinearLayout box, String a, String b) {
        TextView t = text(a, 34, Color.WHITE, true);
        t.setShadowLayer(dp(12), 0, 0, BLUE);
        box.addView(t);
        TextView sub = text(b, 17, CYAN, true);
        box.addView(sub);
    }
    private void showLoading() {
        base(0);
        Scene scene = new Scene(this, 0);
        root.addView(scene, 0, new FrameLayout.LayoutParams(-1,-1));
        LinearLayout content = column();
        title(content, "3D OPEN WORLD", "ADVENTURE");
        addSpace(content, 26);
        TextView spinner = text("◉", 58, CYAN, true);
        content.addView(spinner);
        TextView status = text("LOADING GAME...", 17, Color.WHITE, true);
        content.addView(status);
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setProgress(0);
        bar.setProgressTintList(ColorStateList.valueOf(CYAN));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xff16365c));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(270), dp(9));
        bp.topMargin = dp(12); content.addView(bar, bp);
        TextView percent = text("0%", 19, Color.WHITE, true);
        content.addView(percent);
        center(content);
        loading = 0;
        final int[] tick = {0};
        Runnable updater = new Runnable() {
            @Override public void run() {
                tick[0]++;
                loading = Math.min(100, tick[0]);
                bar.setProgress(loading);
                percent.setText(loading + "%");
                status.setText(loading < 100 ? "LOADING GAME RESOURCES..." : "WORLD READY");
                if (loading < 100) handler.postDelayed(this, 150);
                else handler.postDelayed(() -> showWelcome(), 250);
            }
        };
        handler.postDelayed(updater, 150);
    }
    private void showWelcome() {
        base(1);
        root.addView(new Scene(this, 1), 0, new FrameLayout.LayoutParams(-1,-1));
        LinearLayout c = column();
        title(c, "3D OPEN WORLD", "ADVENTURE");
        addSpace(c, 12);
        c.addView(text("WELCOME TO", 21, Color.WHITE, true));
        c.addView(text("OUR 3D WORLD", 30, CYAN, true));
        c.addView(text("Explore  •  Survive  •  Enjoy", 17, Color.WHITE, false));
        addSpace(c, 28);
        TextView go = button("LET'S GO   ❯", PURPLE, this::showHome);
        c.addView(go, new LinearLayout.LayoutParams(dp(245), -2));
        addSpace(c, 18);
        c.addView(text("●   ○   ○", 17, CYAN, true));
        center(c);
    }
    private void showHome() {
        base(2);
        root.addView(new Scene(this, 2), 0, new FrameLayout.LayoutParams(-1,-1));
        LinearLayout c = column();
        title(c, "3D OPEN WORLD", "ADVENTURE");
        addSpace(c, 22);
        TextView start = button("▶   START", 0xff007bdc, this::showGameplay);
        c.addView(start, new LinearLayout.LayoutParams(dp(270), -2));
        addSpace(c, 15);
        TextView settings = button("⚙   SETTINGS", PANEL, this::showSettings);
        c.addView(settings, new LinearLayout.LayoutParams(dp(220), -2));
        FrameLayout.LayoutParams gear = new FrameLayout.LayoutParams(dp(54),dp(54),Gravity.TOP|Gravity.END);
        gear.setMargins(0,dp(14),dp(18),0);
        TextView g = text("⚙",27,Color.WHITE,true); g.setBackground(shape(0xcc061b48,CYAN,30));
        g.setOnClickListener(v -> showSettings()); content.addView(g,gear);
        center(c);
    }
    private void showSettings() {
        base(3);
        root.addView(new Scene(this, 3), 0, new FrameLayout.LayoutParams(-1,-1));
        LinearLayout c = column();
        LinearLayout header = row();
        TextView back = text("‹",42,Color.WHITE,true);
        back.setOnClickListener(v -> showHome());
        header.addView(back,new LinearLayout.LayoutParams(dp(55),dp(55)));
        TextView heading = text("SETTINGS",26,Color.WHITE,true);
        header.addView(heading,new LinearLayout.LayoutParams(0,dp(55),1));
        c.addView(header);
        addSpace(c,18);
        settingRow(c,"◖))","Audio",audioOn?"ON":"OFF",() -> { audioOn=!audioOn; showSettings(); });
        settingRow(c,"▣","Graphics",graphics,() -> { graphics=graphics.equals("High")?"Ultra":"High"; showSettings(); });
        settingRow(c,"🎮","Controls","Touch",() -> showControlInfo());
        settingRow(c,"◎","Language","English",() -> {});
        addSpace(c,20);
        TextView home = button("⌂   BACK TO HOME",0xff073a76,this::showHome);
        c.addView(home,new LinearLayout.LayoutParams(dp(250),-2));
        center(c);
    }
    private void settingRow(LinearLayout parent, String icon, String label, String value, Runnable click) {
        LinearLayout r = row();
        r.setPadding(dp(14),dp(10),dp(14),dp(10));
        r.setBackground(shape(0xee061b46,BLUE,17));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,dp(62));
        p.setMargins(0,dp(5),0,dp(5));
        TextView i = text(icon,25,CYAN,true); r.addView(i,new LinearLayout.LayoutParams(dp(44),-1));
        TextView name = text(label,17,Color.WHITE,true); name.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);
        r.addView(name,new LinearLayout.LayoutParams(0,-1,1));
        TextView val = text(value+"  ›",16,CYAN,true); r.addView(val);
        r.setOnClickListener(v -> click.run()); parent.addView(r,p);
    }
    private void showControlInfo() {
        new android.app.AlertDialog.Builder(this).setTitle("Controls")
            .setMessage("Touch controls are shown in the gameplay HUD. Game actions will be connected later.")
            .setPositiveButton("OK", (d,w)->{}).show();
    }
    private void showGameplay() {
        base(4);
        root.addView(new Scene(this, 4), 0, new FrameLayout.LayoutParams(-1,-1));
        // Top HUD: mini-map and health.
        LinearLayout top = row();
        TextView mini = text("N\n◉",17,Color.WHITE,true);
        mini.setBackground(shape(0xdd06305a,CYAN,100));
        top.addView(mini,new LinearLayout.LayoutParams(dp(76),dp(76)));
        View spacer = new View(this); top.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
        TextView health = text("♥  ━━━━━━━━━  100%",16,Color.WHITE,true);
        health.setBackground(shape(0xcc071c43,CYAN,18)); health.setPadding(dp(12),dp(10),dp(12),dp(10));
        top.addView(health);
        TextView pause = text("Ⅱ",25,Color.WHITE,true);
        pause.setBackground(shape(0xdd06244c,CYAN,40));
        pause.setOnClickListener(v -> showPause());
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(dp(54),dp(54)); pp.leftMargin=dp(12);
        top.addView(pause,pp);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-1,dp(85),Gravity.TOP);
        tp.setMargins(dp(16),dp(10),dp(16),0); content.addView(top,tp);
        // Bottom-left virtual joystick.
        TextView joystick = text("✥",38,CYAN,true);
        joystick.setBackground(shape(0x88051d49,0xff48bfff,100));
        FrameLayout.LayoutParams jp = new FrameLayout.LayoutParams(dp(118),dp(118),Gravity.BOTTOM|Gravity.LEFT);
        jp.setMargins(dp(22),0,0,dp(20)); content.addView(joystick,jp);
        // Right action controls.
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER);
        actions.addView(actionCircle("➤","RUN"));
        actions.addView(actionCircle("✊","HIT"));
        actions.addView(actionCircle("◎","AIM"));
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(dp(82),-2,Gravity.RIGHT|Gravity.BOTTOM);
        ap.setMargins(0,0,dp(20),dp(12)); content.addView(actions,ap);
        TextView hint = text("GAMEPLAY HUD PREVIEW  •  CONTROLS WILL BE ACTIVATED LATER",11,Color.WHITE,true);
        hint.setBackground(shape(0xaa061b46,CYAN,14));
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2,dp(34),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        hp.bottomMargin=dp(12); content.addView(hint,hp);
    }
    private View actionCircle(String glyph,String label) {
        LinearLayout b = column();
        TextView t = text(glyph,25,Color.WHITE,true);
        t.setBackground(shape(0xdd06336c,CYAN,40));
        b.addView(t,new LinearLayout.LayoutParams(dp(58),dp(58)));
        b.addView(text(label,10,Color.WHITE,true));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(5);
        b.setLayoutParams(p); return b;
    }
    private void showPause() {
        new android.app.AlertDialog.Builder(this).setTitle("GAME PAUSED")
            .setItems(new String[]{"Resume","Settings","Back to Home"},(d,w)->{
                if(w==1) showSettings(); else if(w==2) showHome();
            }).show();
    }
    private void addSpace(LinearLayout l,int h) {
        View v = new View(this); l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));
    }

    // Stylized landscape backdrop placeholder; actual 3D map/buildings are intentionally deferred.
    private static class Scene extends View {
        private final Paint p = new Paint(3);
        private final int type;
        Scene(Activity a,int type){ super(a); this.type=type; setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
        private int px(float v){ return (int)(v * getResources().getDisplayMetrics().density + .5f); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            p.setShader(new LinearGradient(0,0,0,h,0xff03143d,0xff02091e,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            // Horizon glow.
            p.setShader(new RadialGradient(w*.5f,h*.58f,w*.75f,new int[]{0xff145a9a,0xff08244e,0xff02091e},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            // Mountain silhouettes.
            Path mountain=new Path(); mountain.moveTo(0,h*.62f);
            mountain.lineTo(w*.13f,h*.36f); mountain.lineTo(w*.22f,h*.53f);
            mountain.lineTo(w*.39f,h*.25f); mountain.lineTo(w*.52f,h*.52f);
            mountain.lineTo(w*.68f,h*.31f); mountain.lineTo(w*.83f,h*.54f);
            mountain.lineTo(w*.94f,h*.39f); mountain.lineTo(w,h*.57f);
            mountain.lineTo(w,h); mountain.lineTo(0,h); mountain.close();
            p.setColor(0xff071d42); c.drawPath(mountain,p);
            // Lake / ground glow.
            p.setShader(new LinearGradient(0,h*.58f,0,h,0xff0c4d79,0xff04122f,Shader.TileMode.CLAMP));
            c.drawRect(0,h*.58f,w,h,p); p.setShader(null);
            // City silhouette on home/game screens.
            if(type==2 || type==4 || type==0) {
                p.setColor(0xff071a39);
                for(int i=0;i<18;i++){
                    float x=i*w/18f, bw=w/28f, bh=(.08f+((i*37)%10)/100f)*h;
                    c.drawRect(x,h*.68f-bh,x+bw,h*.68f,p);
                    p.setColor(0xff12bfff);
                    for(int j=0;j<3;j++) c.drawRect(x+px(2),h*.68f-bh+px(8+j*9),x+px(5),h*.68f-bh+px(12+j*9),p);
                    p.setColor(0xff071a39);
                }
            }
            // Light streaks.
            p.setColor(0x5527cfff); p.setStrokeWidth(px(2));
            for(int i=0;i<7;i++) c.drawLine(w*.08f,h*(.72f+i*.025f),w*.92f,h*(.72f+i*.025f),p);
            // Decorative glow ring.
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(px(2)); p.setColor(0x9935dfff);
            c.drawCircle(w*.5f,h*.56f,Math.min(w,h)*.19f,p); p.setStyle(Paint.Style.FILL);
            // Dark overlay for text legibility.
            if(type==1 || type==3) {
                p.setColor(0x66020a20); c.drawRect(0,0,w,h,p);
            }
        }
    }
}
