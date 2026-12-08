import javax.swing.JComponent;
import java.awt.geom.Rectangle2D;
import java.util.List;

class WoodenHouseAI extends BaseAI {

    private static final Rectangle2D.Double ZONE =
            new Rectangle2D.Double(Config.W / 2.0, Config.H / 2.0, Config.W / 2.0, Config.H / 2.0);

    WoodenHouseAI(List<House> shared, JComponent view) {
        super("WoodenHouseAI", shared, view);
    }

    protected House.Kind kind() {
        return House.Kind.WOODEN;
    }

    protected Rectangle2D.Double targetZone() {
        return ZONE;
    }

    protected void move(House h, double dt) {
        if (!h.stop) {
            moveToTarget(h, dt);
        }
    }
}