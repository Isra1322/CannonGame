package fisei.uta.edu.ec.cannongame;

import android.graphics.Canvas;
import android.graphics.Rect;

public class Cannonball extends GameElement {
    private float velocityX;
    private float velocityY;
    private boolean onScreen;
    private CannonView cannonView;

    public Cannonball(CannonView view, int color, int x, int y, int radius, float velocityX, float velocityY) {
        super(view, color, CannonView.CANNON_SOUND_ID, x, y, radius * 2, radius * 2, 0);
        this.cannonView = view;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        onScreen = true;
    }

    public void update(double interval) {
        int moveX = (int) (velocityX * interval);
        int moveY = (int) (velocityY * interval);

        shape.offset(moveX, moveY);

        if (shape.left < 0 || shape.left > cannonView.getScreenWidth() ||
                shape.top < 0 || shape.top > cannonView.getScreenHeight()) {
            onScreen = false;
        }
    }

    public boolean isOnScreen() {
        return onScreen;
    }

    public void reverseVelocityX() {
        velocityX *= -1;
    }

    public boolean intersects(GameElement element) {
        return Rect.intersects(shape, element.shape);
    }

    @Override
    public void draw(Canvas canvas) {
        // En lugar de llamar a super.draw(canvas), dibujamos el círculo con los datos del shape
        canvas.drawCircle(shape.exactCenterX(), shape.exactCenterY(), shape.width() / 2.0f, paint);
    }
}