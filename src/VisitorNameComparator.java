import java.util.Comparator;

/**
 * Secondary ordering for the visit history: first by name, and for visitors
 * with the same name, then by age. Independent of the age-only natural order.
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor a, Visitor b) {
        int byName = a.getName().compareToIgnoreCase(b.getName());
        if (byName != 0) {
            return byName;
        }
        return Integer.compare(a.getAge(), b.getAge());
    }
}
