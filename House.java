public class House {
    enum Kind { CAPITAL, WOODEN }

    final Kind kind;
    double x, y;
    double targetX, targetY;
    boolean stop;

    House(Kind kind, double x, double y) {
        this.kind = kind;
        this.x = x;
        this.y = y;
    }
}
