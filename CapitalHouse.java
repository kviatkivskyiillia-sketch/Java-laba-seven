import javax.swing.JComponent;
import java.awt.geom.Rectangle2D;
import java.util.List;

class CapitalHouse extends BaseAI {

    private static final Rectangle2D.Double ZONE =
            new Rectangle2D.Double(0, 0, Config.W / 2.0, Config.H / 2.0);

    CapitalHouse(List<House> shared, JComponent view) {
        super("CapitalHouseAI", shared, view);
    }

    protected House.Kind kind() {
        return House.Kind.CAPITAL;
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