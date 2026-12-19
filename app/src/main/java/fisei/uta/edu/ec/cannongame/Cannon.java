package fisei.uta.edu.ec.cannongame;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;

public class Cannon {

    private CannonView view;
    private int baseRadius;
    private int barrelLength;
    private Paint paint;
    private Point barrelEnd;
    private double barrelAngle;
    private Cannonball cannonball;

    public Cannon(CannonView view, int baseRadius, int barrelLength) {
        this.view = view;
        this.baseRadius = baseRadius;
        this.barrelLength = barrelLength;

        paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.FILL);

        barrelEnd = new Point();

        align(view.getScreenWidth() / 2, view.getScreenHeight() / 2);
    }

    public void align(int touchX, int touchY) {
        int baseX = 0;
        int baseY = view.getScreenHeight() / 2;

        double dx = touchX - baseX;
        double dy = touchY - baseY;

        barrelAngle = Math.atan2(dy, dx);

        barrelEnd.x = baseX + (int) (barrelLength * Math.cos(barrelAngle));
        barrelEnd.y = baseY + (int) (barrelLength * Math.sin(barrelAngle));
    }

    public void fireCannonball() {
        if (cannonball != null && cannonball.isOnScreen()) {
            return;
        }

        // Velocidad nivelada: 0.6f ofrece un recorrido fluido sin ser exagerado
        float speed = view.getScreenWidth() * 0.6f;

        float velocityX = (float) (speed * Math.cos(barrelAngle));
        float velocityY = (float) (speed * Math.sin(barrelAngle));

        cannonball = new Cannonball(
                view,
                Color.BLACK,
                barrelEnd.x,
                barrelEnd.y,
                12,
                velocityX,
                velocityY
        );

        cannonball.playSound();
    }

    public void draw(Canvas canvas, boolean isDarkMode) {
        int baseX = 0;
        int baseY = view.getScreenHeight() / 2;

        if (isDarkMode) {
            paint.setColor(Color.WHITE);
        } else {
            paint.setColor(Color.BLACK);
        }

        paint.setStrokeWidth(baseRadius * 1.2f);
        paint.setStrokeCap(Paint.Cap.BUTT);

        canvas.drawLine(baseX, baseY, barrelEnd.x, barrelEnd.y, paint);
        canvas.drawCircle(baseX, baseY, baseRadius, paint);
    }

    public Cannonball getCannonball() {
        return cannonball;
    }

    public void removeCannonball() {
        cannonball = null;
    }
}