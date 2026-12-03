import javax.swing.*;
import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;

/** Run with java -Djava.awt.headless=true RideAppTest. No test framework required. */
public final class RideAppTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }

    private static void rejects(Runnable operation, Class<? extends RuntimeException> expected) {
        try {
            operation.run();
        } catch (RuntimeException ex) {
            if (!expected.isInstance(ex)) throw ex;
            checks++;
            return;
        }
        throw new AssertionError("Expected " + expected.getSimpleName());
    }

    private static Address address(String zip) {
        return new Address(" 21 Grove St ", "Cambridge", "MA", zip);
    }

    private static <T extends Component> T find(Container parent, Class<T> type, String text) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child) && (text == null ||
                    child instanceof JButton b && text.equals(b.getText()))) return type.cast(child);
            if (child instanceof Container container) {
                T match = find(container, type, text);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static void checkDispatch() {
        JPanel demo = new RideApp(true).view();
        JTable table = find(demo, JTable.class, null);
        JButton assign = find(demo, JButton.class, "Assign driver");
        check(table.getRowCount() == 4, "Demo rides");
        check(assign.isEnabled(), "Pending ride can be assigned");
        assign.doClick();
        check("Amina".equals(table.getValueAt(0, 4)), "Driver appears in the queue");
        check(!assign.isEnabled(), "An assigned ride cannot be reassigned");
        table.setRowSelectionInterval(2, 2);
        check(assign.isEnabled(), "Next pending ride can be assigned");
        JPanel empty = new RideApp(false).view();
        check(!find(empty, JButton.class, "Assign driver").isEnabled(), "Empty queue");
    }

    public static void main(String[] args) throws Exception {
        Address a = address("02138");
        check(a.zip().equals("02138"), "Preserve leading zero");
        check(a.street().equals("21 Grove St"), "Trim whitespace");
        for (String zip : new String[]{"", "1", "00000", "123456", "12A45", "-1234"}) {
            rejects(() -> address(zip), IllegalArgumentException.class);
        }
        check(Ride.quote(new BigDecimal("4.0"), false).toPlainString().equals("14.00"), "Standard fare");
        check(Ride.quote(new BigDecimal("4.0"), true).toPlainString().equals("15.40"), "Express fare");
        check(Ride.quote(new BigDecimal("5.3"), false).toPlainString().equals("16.93"), "Half-up rounding");
        for (String miles : new String[]{"0", "-1", "1000", "2.01"}) {
            rejects(() -> Ride.quote(new BigDecimal(miles), false), IllegalArgumentException.class);
        }
        Ride ride = new Ride("Avery", a, address("02116"), true, "1-2", BigDecimal.TEN);
        rejects(() -> ride.setDriver(" "), IllegalArgumentException.class);
        ride.setDriver("Amina");
        rejects(() -> ride.setDriver("Ben"), IllegalStateException.class);
        SwingUtilities.invokeAndWait(RideAppTest::checkDispatch);
        System.out.println(checks + " checks passed.");
    }
}
