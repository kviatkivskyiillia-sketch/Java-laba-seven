import javax.swing.JComponent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

abstract class BaseAI extends Thread {

    private final List<House> shared;
    private final List<House> own = new ArrayList<>();
    private final JComponent view;

    private final Object pauseLock = new Object();
    private boolean paused = false;
    private volatile boolean running = true;

    protected final Random rnd = new Random();

    BaseAI(String name, List<House> shared, JComponent view) {
        super(name);
        this.shared = shared;
        this.view = view;
        setDaemon(true);
    }

    protected abstract House.Kind kind();

    protected abstract Rectangle2D.Double targetZone();

    protected abstract void move(House h, double dt);

    protected House spawn() {
        double half = Config.HOUSE_SIZE / 2.0;
        House h = new House(kind(),
                half + rnd.nextDouble() * (Config.W - Config.HOUSE_SIZE),
                half + rnd.nextDouble() * (Config.H - Config.HOUSE_SIZE));
        Rectangle2D.Double zone = targetZone();
        if (zone.contains(h.x, h.y)) {
            h.targetX = h.x;
            h.targetY = h.y;
            h.stop = true;
        } else {
            h.targetX = zone.x + half + rnd.nextDouble() * (zone.width - Config.HOUSE_SIZE);
            h.targetY = zone.y + half + rnd.nextDouble() * (zone.height - Config.HOUSE_SIZE);
        }
        return h;
    }

    protected void moveToTarget(House h, double dt) {
        double dx = h.targetX - h.x;
        double dy = h.targetY - h.y;
        double dist = Math.hypot(dx, dy);
        double step = Config.V * dt;
        if (dist <= step) {
            h.x = h.targetX;
            h.y = h.targetY;
            h.stop = true;
        } else {
            h.x += dx / dist * step;
            h.y += dy / dist * step;
        }
    }

    public void run() {
        long last = System.nanoTime();
        double spawnTimer = Config.SPAWN_SEC;
        try {
            while (running) {
                waitIfPaused();

                long now = System.nanoTime();
                double dt = Math.min((now - last) / 1e9, 0.1);
                last = now;
                spawnTimer += dt;

                synchronized (shared) {
                    if (spawnTimer >= Config.SPAWN_SEC && own.size() < Config.MAX_PER_TYPE) {
                        spawnTimer = 0;
                        House h = spawn();
                        own.add(h);
                        shared.add(h);
                    }
                    for (House h : own) {
                        move(h, dt);
                    }
                }

                view.repaint();
                Thread.sleep(Config.FRAME_MS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void waitIfPaused() throws InterruptedException {
        synchronized (pauseLock) {
            while (paused && running) {
                pauseLock.wait();
            }
        }
    }

    public void pauseAI() {
        synchronized (pauseLock) {
            paused = true;
        }
    }

    public void resumeAI() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll();
        }
    }

    public void stopAI() {
        running = false;
        resumeAI();
        interrupt();
    }
}