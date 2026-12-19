package fisei.uta.edu.ec.cannongame;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CannonView extends SurfaceView implements SurfaceHolder.Callback {

    public static final int CANNON_SOUND_ID = 0;
    public static final int BLOCKER_SOUND_ID = 1;
    public static final int TARGET_SOUND_ID = 2;

    public static final int TARGET_PIECES = 7;

    public static final double MISS_PENALTY = 2.0;
    public static final double HIT_REWARD = 3.0;

    private CannonThread cannonThread;
    private Cannon cannon;
    private Blocker blocker;
    private ArrayList<Target> targets;

    private int screenWidth;
    private int screenHeight;
    private boolean gameOver;
    private double timeLeft;
    private int shotsFired;
    private double totalElapsedTime;

    private Paint textPaint;
    private Paint backgroundPaint;
    private boolean isDarkMode;

    private SoundPool soundPool;
    private Map<Integer, Integer> soundMap;

    public CannonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);

        textPaint = new Paint();
        textPaint.setTextSize(40);

        backgroundPaint = new Paint();
        updateThemeColors();

        initSounds(context);
    }

    private void initSounds(Context context) {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        soundMap = new HashMap<>();

        // Enlazados con los nombres reales de tu carpeta raw:
        soundMap.put(CANNON_SOUND_ID, soundPool.load(context, R.raw.cannon_fire, 1));
        soundMap.put(BLOCKER_SOUND_ID, soundPool.load(context, R.raw.blocker_hit, 1));
        soundMap.put(TARGET_SOUND_ID, soundPool.load(context, R.raw.target_hit, 1));
    }

    public void playSound(int soundId) {
        if (soundPool != null && soundMap.containsKey(soundId)) {
            Integer soundResource = soundMap.get(soundId);
            if (soundResource != null) {
                soundPool.play(soundResource, 1.0f, 1.0f, 1, 0, 1.0f);
            }
        }
    }

    private void updateThemeColors() {
        int nightModeFlags = getContext().getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
            isDarkMode = true;
            backgroundPaint.setColor(Color.LTGRAY);
            textPaint.setColor(Color.BLACK);
        } else {
            isDarkMode = false;
            backgroundPaint.setColor(Color.WHITE);
            textPaint.setColor(Color.BLACK);
        }
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateThemeColors();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;
        newGame();
    }

    public void newGame() {
        targets = new ArrayList<>();
        gameOver = false;
        timeLeft = 10.0;
        shotsFired = 0;
        totalElapsedTime = 0;

        int cannonRadius = screenHeight / 20;
        int cannonBarrelLength = screenWidth / 12;
        cannon = new Cannon(this, cannonRadius, cannonBarrelLength);

        // BARRERA NEGRA (BLOCKER)
        int blockerWidth = screenWidth / 40;
        int blockerHeight = screenHeight / 8;
        int blockerX = screenWidth * 5 / 10;
        int blockerY = (screenHeight - blockerHeight) / 2;
        int blockerSpeed = screenHeight / 2;

        blocker = new Blocker(this, Color.BLACK, BLOCKER_SOUND_ID, blockerX, blockerY, blockerWidth, blockerHeight, blockerSpeed);

        // OBJETIVOS DE COLORES (TARGETS)
        int targetWidth = screenWidth / 40;
        int targetHeight = screenHeight / 8;
        int initialTargetSpeed = screenHeight / 4;

        int startX = screenWidth * 6 / 10;
        int stepX = screenWidth / 25;

        for (int i = 0; i < TARGET_PIECES; i++) {
            int color = (i % 2 == 0) ? Color.BLUE : Color.YELLOW;
            int currentSpeed = (i % 2 == 0) ? initialTargetSpeed : -initialTargetSpeed;

            int targetX = startX + (i * stepX);
            int targetY = (int) (screenHeight * (0.05 + (i * 0.12)));

            targets.add(new Target(this, color, TARGET_SOUND_ID, targetX, targetY, targetWidth, targetHeight, currentSpeed));
        }

        // REINICIO DEL HILO SI FUE DETENIDO
        if (cannonThread == null || !cannonThread.isAlive()) {
            cannonThread = new CannonThread(getHolder());
            cannonThread.setRunning(true);
            cannonThread.start();
        } else {
            cannonThread.setRunning(true);
        }
    }

    private void updatePositions(double elapsedTimeMS) {
        if (gameOver) return;

        double interval = elapsedTimeMS / 1000.0;

        Cannonball cannonball = (cannon != null) ? cannon.getCannonball() : null;

        if (cannonball != null && cannonball.isOnScreen()) {
            cannonball.update(interval);
        }

        if (blocker != null) {
            blocker.update(interval);
        }

        for (Target target : targets) {
            target.update(interval);
        }

        if (cannonball != null && cannonball.isOnScreen()) {
            if (cannonball.intersects(blocker)) {
                cannonball.reverseVelocityX();

                while (cannonball.intersects(blocker)) {
                    cannonball.update(0.005);
                }

                timeLeft -= MISS_PENALTY;
                playSound(BLOCKER_SOUND_ID);
            } else {
                for (int i = 0; i < targets.size(); i++) {
                    if (cannonball.intersects(targets.get(i))) {
                        targets.remove(i);
                        cannon.removeCannonball();

                        timeLeft += HIT_REWARD;
                        playSound(TARGET_SOUND_ID);

                        if (targets.isEmpty()) {
                            gameOver = true;
                            stopGame();
                            showGameOverDialog(true);
                        }
                        break;
                    }
                }
            }
        }

        timeLeft -= interval;
        if (timeLeft <= 0 && !gameOver) {
            timeLeft = 0;
            gameOver = true;
            stopGame();
            showGameOverDialog(false);
        }
    }

    private void showGameOverDialog(final boolean isWin) {
        if (getContext() instanceof Activity) {
            ((Activity) getContext()).runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // Cargar títulos de victoria/derrota desde los recursos traducidos
                    String title = isWin ? getResources().getString(R.string.win)
                            : getResources().getString(R.string.lose);

                    // Formatear mensaje con número de disparos y tiempo total
                    String message = getResources().getString(R.string.results_format, shotsFired, totalElapsedTime);

                    new AlertDialog.Builder(getContext())
                            .setTitle(title)
                            .setMessage(message)
                            .setCancelable(false)
                            .setPositiveButton(R.string.reset_game, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    newGame();
                                }
                            })
                            .show();
                }
            });
        }
    }

    public void drawGame(Canvas canvas) {
        if (canvas != null) {
            canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), backgroundPaint);

            // Obtener texto traducido de tiempo restante e inyectarle la variable
            String timeText = getResources().getString(R.string.time_remaining_format, timeLeft);
            canvas.drawText(timeText, 30, 50, textPaint);

            // Dibujar número de disparos
            canvas.drawText("Shots: " + shotsFired, 30, 100, textPaint);

            if (cannon != null) {
                cannon.draw(canvas, isDarkMode);

                Cannonball cannonball = cannon.getCannonball();
                if (cannonball != null && cannonball.isOnScreen()) {
                    cannonball.draw(canvas);
                }
            }

            if (blocker != null) {
                blocker.draw(canvas);
            }

            for (Target target : targets) {
                target.draw(canvas);
            }
        }
    }

    public void stopGame() {
        if (cannonThread != null) {
            cannonThread.setRunning(false);
        }
    }

    public void releaseResources() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameOver) return true;

        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN) {
            fireCannonball(event);
        }
        return true;
    }

    private void fireCannonball(MotionEvent event) {
        Cannonball cannonball = (cannon != null) ? cannon.getCannonball() : null;
        if (cannonball == null || !cannonball.isOnScreen()) {
            shotsFired++;
            if (cannon != null) {
                cannon.align((int) event.getX(), (int) event.getY());
                cannon.fireCannonball();
            }
            playSound(CANNON_SOUND_ID);
        }
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        if (cannonThread == null || !cannonThread.isAlive()) {
            cannonThread = new CannonThread(holder);
            cannonThread.setRunning(true);
            cannonThread.start();
        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        if (cannonThread != null) {
            cannonThread.setRunning(false);
            while (retry) {
                try {
                    cannonThread.join();
                    retry = false;
                } catch (InterruptedException e) {
                    // Reintentar
                }
            }
        }
    }

    private class CannonThread extends Thread {
        private SurfaceHolder surfaceHolder;
        private boolean threadIsRunning = true;

        public CannonThread(SurfaceHolder holder) {
            surfaceHolder = holder;
        }

        public void setRunning(boolean running) {
            threadIsRunning = running;
        }

        @Override
        public void run() {
            Canvas canvas = null;
            long previousFrameTime = System.currentTimeMillis();

            while (threadIsRunning) {
                try {
                    canvas = surfaceHolder.lockCanvas();
                    if (canvas != null) {
                        synchronized (surfaceHolder) {
                            long currentTime = System.currentTimeMillis();
                            double elapsedTimeMS = currentTime - previousFrameTime;

                            if (!gameOver) {
                                totalElapsedTime += elapsedTimeMS / 1000.0;
                                updatePositions(elapsedTimeMS);
                            }

                            drawGame(canvas);
                            previousFrameTime = currentTime;
                        }
                    }
                } finally {
                    if (canvas != null) {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    }
                }
            }
        }
    }
}