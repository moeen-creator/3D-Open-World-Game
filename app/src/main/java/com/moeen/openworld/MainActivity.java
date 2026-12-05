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
    private int settingsReturnScreen = 2;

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
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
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

    private void showArtwork(int which, String asset) {
        base(which);
        ImageView art = new ImageView(this);
        art.setScaleType(ImageView.ScaleType.FIT_XY);
        try (java.io.InputStream in = getAssets().open("ui/" + asset)) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) throw new java.io.IOException("Image decode failed");
            art.setImageBitmap(bitmap);
        } catch (Exception e) {
            content.setBackgroundColor(BG);
            Toast.makeText(this, "Could not load " + asset, Toast.LENGTH_LONG).show();
        }
        root.addView(art, 0, new FrameLayout.LayoutParams(-1, -1));
    }

    private void hotspot(float left, float top, float right, float bottom, Runnable action) {
        View touch = new View(this);
        touch.setBackgroundColor(Color.TRANSPARENT);
        touch.setClickable(true);
        touch.setOnClickListener(v -> action.run());
        root.addView(touch);
        touch.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.setAlpha(0.75f);
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.setAlpha(1f);
                if (event.getX() >= 0 && event.getY() >= 0
                        && event.getX() <= v.getWidth() && event.getY() <= v.getHeight()) {
                    action.run();
                }
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.setAlpha(1f);
                return true;
            }
            return true;
        });
        root.post(() -> {
            int w = root.getWidth();
            int h = root.getHeight();
            FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                Math.max(1, (int)(w * (right - left))),
                Math.max(1, (int)(h * (bottom - top)))
            );
            p.leftMargin = (int)(w * left);
            p.topMargin = (int)(h * top);
            touch.setLayoutParams(p);
        });
    }

    private void applyArtworkEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            getWindow().setNavigationBarContrastEnforced(false);
            getWindow().setStatusBarContrastEnforced(false);
        }

        root.setFitsSystemWindows(false);
        root.setClipToPadding(false);
        root.setClipChildren(false);
    }

    private void showLoading() {
        handler.removeCallbacksAndMessages(null);

        showArtwork(0, "loading.jpg");
        applyArtworkEdgeToEdge();

        final int[] value = {0};

        View loadingOverlay = new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);

                float w = getWidth();
                float h = getHeight();

                float startX = w * 0.14f;
                float endX = w * 0.86f;
                float y = h * 0.91f;
                float currentX = startX
                        + (endX - startX) * value[0] / 100f;

                paint.setStyle(Paint.Style.FILL);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.create(
                        Typeface.DEFAULT, Typeface.BOLD));

                paint.setColor(Color.WHITE);
                paint.setTextSize(dp(11));
                paint.setAlpha(225);
                canvas.drawText(
                        "LOADING WORLD...",
                        w / 2f, y - dp(43), paint);

                paint.setTextSize(dp(19));
                paint.setAlpha(255);
                paint.setShadowLayer(dp(8), 0, 0, CYAN);
                canvas.drawText(
                        value[0] + "%",
                        w / 2f, y - dp(17), paint);
                paint.clearShadowLayer();

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(5));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(0xff29415f);
                canvas.drawLine(startX, y, endX, y, paint);

                if (value[0] > 0) {
                    paint.setColor(CYAN);
                    paint.setShadowLayer(dp(9), 0, 0, CYAN);
                    canvas.drawLine(
                            startX, y, currentX, y, paint);
                    paint.clearShadowLayer();
                }

                paint.setStyle(Paint.Style.FILL);
            }
        };

        loadingOverlay.setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        root.addView(loadingOverlay,
                new FrameLayout.LayoutParams(-1, -1));

        final Runnable[] updater = new Runnable[1];

        updater[0] = () -> {
            value[0] = Math.min(100, value[0] + 1);
            loadingOverlay.invalidate();

            if (value[0] < 100) {
                handler.postDelayed(updater[0], 30);
            } else {
                handler.postDelayed(this::showHome, 400);
            }
        };

        handler.post(updater[0]);
    }

    private void showHome() {
        showArtwork(2, "home.jpg");
        applyArtworkEdgeToEdge();
        hotspot(0.02f, 0.02f, 0.15f, 0.17f, () -> {
            settingsReturnScreen = 2;
            showSettings();
        });
        hotspot(0.85f, 0.02f, 0.99f, 0.17f, this::showGameplay);
        hotspot(0.49f, 0.54f, 0.98f, 0.79f, this::showGameplay);
        hotspot(0.57f, 0.79f, 0.92f, 0.98f, () -> {
            settingsReturnScreen = 2;
            showSettings();
        });
    }

    private void showSettings() {
        showArtwork(3, "settings.jpg");

        hotspot(0.00f, 0.02f, 0.10f, 0.18f, () -> {
            if (settingsReturnScreen == 4) showGameplay();
            else showHome();
        });

        hotspot(0.02f, 0.18f, 0.58f, 0.34f, () -> {
            audioOn = !audioOn;
            Toast.makeText(this, "Audio " + (audioOn ? "ON" : "OFF"),
                Toast.LENGTH_SHORT).show();
        });

        hotspot(0.02f, 0.34f, 0.58f, 0.49f, () -> {
            graphics = graphics.equals("High") ? "Ultra" : "High";
            Toast.makeText(this, "Graphics: " + graphics,
                Toast.LENGTH_SHORT).show();
        });

        hotspot(0.02f, 0.49f, 0.58f, 0.65f, this::showControlInfo);

        hotspot(0.02f, 0.65f, 0.58f, 0.81f, () -> {
            final String[] languages = {"English", "Urdu"};
            new android.app.AlertDialog.Builder(this)
                .setTitle("Select Language")
                .setItems(languages, (dialog, which) ->
                    Toast.makeText(this, languages[which] + " selected",
                        Toast.LENGTH_SHORT).show())
                .show();
        });

        hotspot(0.02f, 0.81f, 0.58f, 0.97f, this::showHome);
    }

    private void showControlInfo() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Controls")
            .setMessage("Touch controls are shown in the gameplay HUD. Game actions will be connected later.")
            .setPositiveButton("OK", (d, w) -> {})
            .show();
    }



    private void showGameplay() {
        base(4);
        root.addView(new Scene(this, 4), 0,
                new FrameLayout.LayoutParams(-1, -1));

        content.post(() -> {
            float density = getResources().getDisplayMetrics().density;
            int width = content.getWidth();
            int height = content.getHeight();
            int hd = (int)(height / density);

            int mapSize = dp(Math.max(120, Math.min(190, hd * .26f)));
            int joystickSize = dp(Math.max(170, Math.min(245, hd * .38f)));
            int runSize = dp(Math.max(90, Math.min(116, hd * .16f)));
            int jumpSize = dp(Math.max(86, Math.min(108, hd * .15f)));
            int punchSize = dp(Math.max(100, Math.min(128, hd * .18f)));
            int aimSize = dp(Math.max(86, Math.min(108, hd * .15f)));

            // Large detailed circular mini-map.
            MiniMap mini = new MiniMap();
            FrameLayout.LayoutParams mp =
                    new FrameLayout.LayoutParams(mapSize, mapSize,
                            Gravity.TOP | Gravity.LEFT);
            mp.setMargins(dp(16), dp(16), 0, 0);
            content.addView(mini, mp);

            // Health and pause HUD.
            LinearLayout top = row();
            TextView health = text("♥  ▰▰▰▰▰", 17,
                    Color.WHITE, true);
            health.setBackground(shape(0xdd071b43, 0xff238cff, 24));
            health.setPadding(dp(12), dp(10), dp(12), dp(10));
            top.addView(health);

            TextView pause = text("Ⅱ", 25, Color.WHITE, true);
            pause.setBackground(shape(0xdd06244c, 0xff49c6ff, 100));
            pause.setOnClickListener(v -> showPause());
            LinearLayout.LayoutParams pp =
                    new LinearLayout.LayoutParams(dp(54), dp(54));
            pp.leftMargin = dp(10);
            top.addView(pause, pp);

            FrameLayout.LayoutParams tp =
                    new FrameLayout.LayoutParams(-2, -2,
                            Gravity.TOP | Gravity.RIGHT);
            tp.setMargins(0, dp(16), dp(16), 0);
            content.addView(top, tp);

            // Large left-side joystick.
            FrameLayout joystick = new FrameLayout(this);
            joystick.setBackground(shape(0x99051d49, 0xff49bfff, 100));
            joystick.setElevation(dp(7));

            TextView up = text("⌃", 21, 0xffb8dcff, true);
            joystick.addView(up, new FrameLayout.LayoutParams(
                    -1, dp(34), Gravity.TOP));

            TextView left = text("‹", 27, 0xffb8dcff, true);
            joystick.addView(left, new FrameLayout.LayoutParams(
                    dp(38), -1, Gravity.LEFT));

            TextView right = text("›", 27, 0xffb8dcff, true);
            joystick.addView(right, new FrameLayout.LayoutParams(
                    dp(38), -1, Gravity.RIGHT));

            TextView down = text("⌄", 21, 0xffb8dcff, true);
            joystick.addView(down, new FrameLayout.LayoutParams(
                    -1, dp(34), Gravity.BOTTOM));

            TextView stick = text("", 20, Color.WHITE, true);
            stick.setBackground(shape(0xff0878e8, CYAN, 100));
            stick.setElevation(dp(5));
            joystick.addView(stick, new FrameLayout.LayoutParams(
                    dp(66), dp(66), Gravity.CENTER));

            FrameLayout.LayoutParams jp =
                    new FrameLayout.LayoutParams(joystickSize,
                            joystickSize, Gravity.BOTTOM | Gravity.LEFT);
            jp.setMargins(dp(18), 0, 0, dp(22));
            content.addView(joystick, jp);

            // Reference layout: RUN and JUMP on right;
            // PUNCH and AIM along the lower-right area.
            int runTop = (int)(height * .35f);
            int jumpTop = (int)(height * .53f);

            TextView run = (TextView) actionCircle("🏃", "RUN", runSize);
            FrameLayout.LayoutParams rp =
                    new FrameLayout.LayoutParams(runSize, runSize,
                            Gravity.TOP | Gravity.RIGHT);
            rp.setMargins(0, runTop, dp(18), 0);
            content.addView(run, rp);

            TextView jump = (TextView) actionCircle("🏃‍♂️", "JUMP", jumpSize);
            FrameLayout.LayoutParams jmp =
                    new FrameLayout.LayoutParams(jumpSize, jumpSize,
                            Gravity.TOP | Gravity.RIGHT);
            jmp.setMargins(0, jumpTop, dp(18), 0);
            content.addView(jump, jmp);

            TextView punch = (TextView) actionCircle("✊", "PUNCH", punchSize);
            FrameLayout.LayoutParams fp =
                    new FrameLayout.LayoutParams(punchSize, punchSize,
                            Gravity.BOTTOM | Gravity.RIGHT);
            fp.setMargins(0, 0, (int)(width * .15f), dp(22));
            content.addView(punch, fp);

            TextView aim = (TextView) actionCircle("⊕", "AIM", aimSize);
            FrameLayout.LayoutParams aimP =
                    new FrameLayout.LayoutParams(aimSize, aimSize,
                            Gravity.BOTTOM | Gravity.RIGHT);
            aimP.setMargins(0, 0, dp(16), dp(22));
            content.addView(aim, aimP);
        });
    }




    private View actionCircle(String glyph, String label, int diameter) {
        TextView button = text(glyph, 32, Color.WHITE, true);
        button.setContentDescription(label);
        button.setBackground(shape(0xdd062c5b, 0xff49c6ff, 100));
        button.setElevation(dp(9));
        return button;
    }


    private void showPause() {
        new android.app.AlertDialog.Builder(this).setTitle("GAME PAUSED")
            .setItems(new String[]{"Resume","Settings","Back to Home"},(d,w)->{
                if(w==1) { settingsReturnScreen = 4; showSettings(); } else if(w==2) showHome();
            }).show();
    }
    private void addSpace(LinearLayout l,int h) {
        View v = new View(this); l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));
    }


    private class MiniMap extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        MiniMap() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h / 2f;
            float radius = Math.min(w, h) * .46f;

            int save = canvas.save();
            Path clip = new Path();
            clip.addCircle(cx, cy, radius, Path.Direction.CW);
            canvas.clipPath(clip);

            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(0, 0, w, h,
                    0xff426b43, 0xff183f55, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
            p.setShader(null);

            // Terrain patches and water.
            p.setColor(0xff66844c);
            canvas.drawOval(w*.04f, h*.12f, w*.42f, h*.48f, p);
            canvas.drawOval(w*.58f, h*.48f, w*.98f, h*.88f, p);
            p.setColor(0xff287c9b);
            Path water = new Path();
            water.moveTo(w*.66f, 0);
            water.cubicTo(w*.42f, h*.25f, w*.82f, h*.42f, w*.55f, h);
            water.lineTo(w*.78f, h);
            water.cubicTo(w*.98f, h*.55f, w*.55f, h*.3f, w, h*.12f);
            water.close();
            canvas.drawPath(water, p);

            // Roads.
            p.setColor(0xffd0c49b);
            p.setStrokeWidth(w*.055f);
            p.setStyle(Paint.Style.STROKE);
            Path road = new Path();
            road.moveTo(-w*.1f, h*.72f);
            road.cubicTo(w*.25f, h*.48f, w*.55f, h*.7f, w*1.1f, h*.25f);
            canvas.drawPath(road, p);

            p.setColor(0xffe8e1bd);
            p.setStrokeWidth(w*.012f);
            canvas.drawPath(road, p);
            p.setStyle(Paint.Style.FILL);

            // Player direction marker.
            Path arrow = new Path();
            arrow.moveTo(cx, cy-radius*.35f);
            arrow.lineTo(cx-radius*.14f, cy+radius*.18f);
            arrow.lineTo(cx, cy+radius*.08f);
            arrow.lineTo(cx+radius*.14f, cy+radius*.18f);
            arrow.close();
            p.setColor(0xff00e5ff);
            p.setShadowLayer(dp(5), 0, 0, 0xff00dfff);
            canvas.drawPath(arrow, p);
            p.clearShadowLayer();

            canvas.restoreToCount(save);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setColor(0xff49c6ff);
            canvas.drawCircle(cx, cy, radius, p);
            p.setStyle(Paint.Style.FILL);

            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(dp(13));
            p.setColor(Color.WHITE);
            canvas.drawText("N", cx, dp(17), p);
        }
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
            // Dark overlay for text legibility.
            if(type==1 || type==3) {
                p.setColor(0x66020a20); c.drawRect(0,0,w,h,p);
            }
        }
    }
}
