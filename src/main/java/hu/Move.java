
package hu;

@FunctionalInterface
public interface Move {

    boolean canMove(GameObject object, Direction direction);
}
