/**
 * Represents a rectangle with a width and height.
 */
public class Rectangle {

    private double width;
    private double height;

    /**
     * Constructs a new Rectangle with the given dimensions.
     *
     * @param width the width of the rectangle
     * @param height the height of the rectangle
     */
    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Returns the area of this rectangle.
     *
     * @return the area
     */
    public double area() {
        return width * height;
    }

    /**
     * Scales the rectangle by the given factor.
     *
     * @param factor the scaling factor
     */
    public void scale(double factor) {
        width *= factor;
        height *= factor;
    }

    /**
     * Checks whether this rectangle has a strictly larger area than another rectangle.
     *
     * @param other the other rectangle to compare against
     * @return {@code true} if this rectangle is larger than {@code other},
     *     {@code false} otherwise
     */
    public boolean isLargerThan(Rectangle other) {
        return area() > other.area();
    }
}