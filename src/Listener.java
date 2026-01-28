
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

class Listener implements KeyListener {
    Canvas canvas;

    Listener(Canvas canvas) {
        this.canvas = canvas;
    }

    public void keyTyped(KeyEvent e) {
    }

    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        System.out.println(code);
        switch (code) {
            case KeyEvent.VK_RIGHT:
                canvas.move("right");
                break;
            case KeyEvent.VK_LEFT:
                canvas.move("left");
                break;
            case KeyEvent.VK_UP:
                canvas.move("up");
                break;
            case KeyEvent.VK_DOWN:
                canvas.move("down");
                break;
        }
        canvas.repaint();
    }

    public void keyReleased(KeyEvent e) {
    }
}
