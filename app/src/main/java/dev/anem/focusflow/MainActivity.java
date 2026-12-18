package dev.anem.focusflow;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int FOCUS_SECONDS = 25 * 60;
    private static final int COLOR_BACKGROUND = 0xFF0B1220;
    private static final int COLOR_SURFACE = 0xFF151F30;
    private static final int COLOR_MINT = 0xFF70E1C1;
    private static final int COLOR_TEXT = 0xFFF4F7FB;
    private static final int COLOR_MUTED = 0xFF97A5B8;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<CheckBox> tasks = new ArrayList<>();
    private int remainingSeconds = FOCUS_SECONDS;
    private long startedAt;
    private boolean running;
    private TextView startButton;
    private TextView progressLabel;
    private TimerDial timerDial;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }

            long elapsed = (SystemClock.elapsedRealtime() - startedAt) / 1000;
            remainingSeconds = Math.max(0, FOCUS_SECONDS - (int) elapsed);
            updateTimer();
            if (remainingSeconds == 0) {
                running = false;
                startButton.setText("Start another focus");
                return;
            }
            handler.postDelayed(this, 250);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(COLOR_BACKGROUND);
        getWindow().setNavigationBarColor(COLOR_BACKGROUND);
        setContentView(createScreen());
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }

    private View createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(COLOR_BACKGROUND);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(18), dp(24), dp(28));
        scroll.addView(content);

        TextView eyebrow = text("FOCUS FLOW", 12, COLOR_MINT, true);
        eyebrow.setLetterSpacing(0.16f);
        content.addView(eyebrow);

        TextView title = text("Make room for\nwhat matters.", 30, COLOR_TEXT, true);
        LinearLayout.LayoutParams titleParams = params(-1, -2);
        titleParams.topMargin = dp(10);
        content.addView(title, titleParams);

        TextView subtitle = text("A little focus goes a long way.", 14, COLOR_MUTED, false);
        LinearLayout.LayoutParams subtitleParams = params(-1, -2);
        subtitleParams.topMargin = dp(8);
        content.addView(subtitle, subtitleParams);

        LinearLayout timerCard = new LinearLayout(this);
        timerCard.setOrientation(LinearLayout.VERTICAL);
        timerCard.setGravity(Gravity.CENTER_HORIZONTAL);
        timerCard.setPadding(dp(20), dp(22), dp(20), dp(20));
        timerCard.setBackground(roundRect(COLOR_SURFACE, 24));
        LinearLayout.LayoutParams cardParams = params(-1, -2);
        cardParams.topMargin = dp(26);
        content.addView(timerCard, cardParams);

        timerDial = new TimerDial();
        timerCard.addView(timerDial, new LinearLayout.LayoutParams(dp(218), dp(218)));

        startButton = button("Start focus", true);
        LinearLayout.LayoutParams startParams = params(-1, dp(52));
        startParams.topMargin = dp(14);
        timerCard.addView(startButton, startParams);
        startButton.setOnClickListener(view -> toggleTimer());

        TextView resetButton = button("Reset timer", false);
        LinearLayout.LayoutParams resetParams = params(-1, dp(44));
        resetParams.topMargin = dp(6);
        timerCard.addView(resetButton, resetParams);
        resetButton.setOnClickListener(view -> resetTimer());

        LinearLayout taskHeading = new LinearLayout(this);
        taskHeading.setGravity(Gravity.CENTER_VERTICAL);
        taskHeading.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams headingParams = params(-1, -2);
        headingParams.topMargin = dp(28);
        content.addView(taskHeading, headingParams);

        TextView tasksTitle = text("Today's focus", 18, COLOR_TEXT, true);
        taskHeading.addView(tasksTitle, new LinearLayout.LayoutParams(0, -2, 1));
        progressLabel = text("0 of 3 done", 12, COLOR_MUTED, false);
        taskHeading.addView(progressLabel);

        addTask(content, "Write the first draft", "Deep work - 45 min");
        addTask(content, "Take a mindful break", "Recharge - 10 min");
        addTask(content, "Review today's wins", "Reflection - 5 min");
        return scroll;
    }

    private void addTask(LinearLayout content, String label, String detail) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(4), dp(14), dp(4));
        row.setBackground(roundRect(COLOR_SURFACE, 16));
        LinearLayout.LayoutParams rowParams = params(-1, dp(64));
        rowParams.topMargin = dp(10);
        content.addView(row, rowParams);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setButtonTintList(android.content.res.ColorStateList.valueOf(COLOR_MINT));
        tasks.add(checkBox);
        row.addView(checkBox, new LinearLayout.LayoutParams(dp(42), dp(48)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, -1, 1));
        labels.addView(text(label, 14, COLOR_TEXT, true));

        TextView detailView = text(detail, 11, COLOR_MUTED, false);
        LinearLayout.LayoutParams detailParams = params(-1, -2);
        detailParams.topMargin = dp(3);
        labels.addView(detailView, detailParams);
        checkBox.setOnCheckedChangeListener((button, checked) -> updateTaskProgress());
    }

    private void toggleTimer() {
        if (running) {
            remainingSeconds = Math.max(0, FOCUS_SECONDS - (int) ((SystemClock.elapsedRealtime() - startedAt) / 1000));
            running = false;
            handler.removeCallbacks(ticker);
        } else {
            if (remainingSeconds == 0) {
                remainingSeconds = FOCUS_SECONDS;
            }
            startedAt = SystemClock.elapsedRealtime() - (FOCUS_SECONDS - remainingSeconds) * 1000L;
            running = true;
            handler.post(ticker);
        }
        updateTimer();
    }

    private void resetTimer() {
        running = false;
        handler.removeCallbacks(ticker);
        remainingSeconds = FOCUS_SECONDS;
        updateTimer();
    }

    private void updateTimer() {
        timerDial.invalidate();
        if (startButton != null) {
            startButton.setText(running ? "Pause focus" : remainingSeconds == 0 ? "Start another focus" : "Start focus");
        }
    }

    private void updateTaskProgress() {
        int completed = 0;
        for (CheckBox task : tasks) {
            if (task.isChecked()) {
                completed++;
            }
        }
        progressLabel.setText(String.format(Locale.getDefault(), "%d of %d done", completed, tasks.size()));
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(sizeSp);
        if (bold) {
            view.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        }
        return view;
    }

    private TextView button(String label, boolean primary) {
        TextView button = text(label, 14, primary ? COLOR_BACKGROUND : COLOR_MUTED, true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(roundRect(primary ? COLOR_MINT : COLOR_SURFACE, 16));
        return button;
    }

    private android.graphics.drawable.GradientDrawable roundRect(int color, int radiusDp) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class TimerDial extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF arc = new RectF();

        TimerDial() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;
            float radius = Math.min(centerX, centerY) - dp(14);
            float stroke = dp(8);
            arc.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xFF293548);
            canvas.drawArc(arc, -90, 360, false, paint);

            float progress = (float) remainingSeconds / FOCUS_SECONDS;
            paint.setColor(COLOR_MINT);
            canvas.drawArc(arc, -90, -360 * progress, false, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setColor(COLOR_MUTED);
            paint.setTextSize(dp(11));
            canvas.drawText("FOCUS SESSION", centerX, centerY - dp(28), paint);

            paint.setColor(COLOR_TEXT);
            paint.setTextSize(dp(43));
            paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            canvas.drawText(String.format(Locale.getDefault(), "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60), centerX, centerY + dp(14), paint);

            paint.setColor(COLOR_MUTED);
            paint.setTextSize(dp(12));
            paint.setTypeface(android.graphics.Typeface.DEFAULT);
            canvas.drawText(running ? "Stay in your flow" : "Ready when you are", centerX, centerY + dp(40), paint);
        }
    }
}
