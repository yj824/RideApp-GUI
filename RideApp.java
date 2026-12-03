import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static javax.swing.BorderFactory.*;

public final class RideApp {
    private static final Color NAVY = new Color(0x152F47);
    private static final Color TEAL = new Color(0x007666);
    private static final Color MUTED = new Color(0x50667B);
    private static final Color LINE = new Color(0xD3DFE7);
    private static final Color PAPER = new Color(0xF1F5F7);
    private static final String[] STATES = ("AL AK AZ AR CA CO CT DE DC FL GA HI ID IL IN IA KS KY LA ME MD "
            + "MA MI MN MS MO MT NE NV NH NJ NM NY NC ND OH OK OR PA RI SC SD TN TX UT VT VA WA WV WI WY").split(" ");
    private static final String[] DRIVERS = {
        "Amina", "Ben", "Carlos", "Dana", "Ethan", "Fatima", "George", "Hannah", "Ivan", "Jill"
    };

    private final JTextField rider = new JTextField();
    private final AddressForm pickup = new AddressForm("Pickup");
    private final AddressForm dropoff = new AddressForm("Drop-off");
    private final JComboBox<String> passengers = new JComboBox<>(new String[]{"1-2", "3-4", "5-7"});
    private final JCheckBox express = new JCheckBox("Express (+10%)");
    private final JSpinner miles = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 999.9, 0.1));
    private final JLabel quote = label("", 19, TEAL, true);
    private final JLabel counts = label("", 13, MUTED, false);
    private final JLabel origin = label("", 13, NAVY, false);
    private final JLabel destination = label("", 13, NAVY, false);
    private final JLabel detail = label("", 13, MUTED, false);
    private final JComboBox<String> drivers = new JComboBox<>(DRIVERS);
    private final JButton assign = button("Assign driver", TEAL);
    private final JPanel root = panel(new BorderLayout(0, 18), PAPER);
    private final List<Ride> rides = new ArrayList<>();
    private final NumberFormat usd = NumberFormat.getCurrencyInstance(Locale.US);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Rider", "Destination", "Service", "Fare", "Driver"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    public RideApp(boolean demo) {
        JPanel header = panel(new BorderLayout(), NAVY);
        header.setBorder(createEmptyBorder(16, 24, 16, 24));
        header.add(label("RideApp   /   Dispatch", 22, Color.WHITE, true), BorderLayout.WEST);
        header.add(label("LOCAL SIMULATION", 12, new Color(0x8DE1CB), true), BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);
        JPanel body = panel(new BorderLayout(18, 0), PAPER);
        body.setBorder(createEmptyBorder(0, 18, 18, 18));
        body.add(requestPanel(), BorderLayout.WEST);
        body.add(queuePanel(), BorderLayout.CENTER);
        root.add(body);
        if (demo) loadDemo();
        refreshQuote();
        refreshQueue(rides.isEmpty() ? -1 : 0);
    }

    private JPanel requestPanel() {
        JPanel form = card();
        form.setPreferredSize(new Dimension(385, 550));
        JPanel rows = panel(new GridLayout(0, 1, 0, 10), Color.WHITE);
        rows.add(label("New request", 20, NAVY, true));
        rows.add(field("Rider name", rider));
        rows.add(pickup.streetRow);
        rows.add(pickup.cityRow);
        rows.add(dropoff.streetRow);
        rows.add(dropoff.cityRow);
        JPanel options = panel(new GridLayout(1, 2, 10, 0), Color.WHITE);
        options.add(field("Passengers", passengers));
        miles.setEditor(new JSpinner.NumberEditor(miles, "0.0"));
        miles.addChangeListener(e -> refreshQuote());
        options.add(field("Miles", miles));
        rows.add(options);
        JPanel totals = panel(new BorderLayout(), Color.WHITE);
        express.setOpaque(false);
        express.setForeground(NAVY);
        express.addActionListener(e -> refreshQuote());
        totals.add(express, BorderLayout.WEST);
        totals.add(quote, BorderLayout.EAST);
        rows.add(totals);
        JPanel controls = panel(new GridLayout(1, 2, 12, 0), Color.WHITE);
        JButton reset = button("Clear form", NAVY);
        reset.addActionListener(e -> clearForm());
        JButton request = button("Add to queue", TEAL);
        request.addActionListener(e -> handleRequestRide());
        controls.add(reset);
        controls.add(request);
        rows.add(controls);
        form.add(rows);
        return form;
    }

    private JPanel queuePanel() {
        JPanel queue = card();
        JPanel title = panel(new BorderLayout(), Color.WHITE);
        title.add(label("Ride queue", 20, NAVY, true), BorderLayout.WEST);
        title.add(counts, BorderLayout.EAST);
        queue.add(title, BorderLayout.NORTH);
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(NAVY);
        table.setGridColor(LINE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0xDBF3EC));
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, "", selected, focus, row, column);
                putClientProperty("html.disable", true);
                setText(String.valueOf(value));
                setBackground(selected ? table.getSelectionBackground() : Color.WHITE);
                setBorder(createEmptyBorder(0, 6, 0, 4));
                return this;
            }
        });
        table.setSelectionForeground(NAVY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setBackground(PAPER);
        table.getTableHeader().setForeground(MUTED);
        int[] widths = {116, 148, 88, 75, 93};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getSelectionModel().addListSelectionListener(e -> refreshSelection());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(createLineBorder(LINE));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(540, 285));
        queue.add(scroll);
        JPanel selected = panel(new GridLayout(0, 1, 0, 4), Color.WHITE);
        selected.add(label("Selected ride", 16, NAVY, true));
        selected.add(origin);
        selected.add(destination);
        selected.add(detail);
        JPanel actions = panel(new GridLayout(1, 2, 12, 0), Color.WHITE);
        actions.add(drivers);
        drivers.getAccessibleContext().setAccessibleName("Driver");
        actions.add(assign);
        assign.addActionListener(e -> assignDriver());
        selected.add(actions);
        queue.add(selected, BorderLayout.SOUTH);
        return queue;
    }

    private BigDecimal distance() {
        // Normalize the binary floating-point increments from SpinnerNumberModel.
        return BigDecimal.valueOf(((Number) miles.getValue()).doubleValue())
                .setScale(1, java.math.RoundingMode.HALF_UP);
    }

    private void refreshQuote() {
        quote.setText(usd.format(Ride.quote(distance(), express.isSelected())));
    }

    private void handleRequestRide() {
        try {
            miles.commitEdit();
            String name = Address.required(rider.getText(), "Rider name");
            rides.add(new Ride(name, pickup.read(), dropoff.read(), express.isSelected(),
                    (String) passengers.getSelectedItem(), distance()));
            refreshQueue(rides.size() - 1);
            clearForm();
        } catch (java.text.ParseException e) {
            warn("Enter a distance between 0.1 and 999.9 miles.");
        } catch (IllegalArgumentException e) {
            warn(e.getMessage());
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(root, message, "Check request", JOptionPane.WARNING_MESSAGE);
    }

    private void clearForm() {
        rider.setText("");
        pickup.clear();
        dropoff.clear();
        passengers.setSelectedIndex(0);
        express.setSelected(false);
        miles.setValue(1.0);
        refreshQuote();
        rider.requestFocusInWindow();
    }

    private void assignDriver() {
        int row = table.getSelectedRow();
        if (row < 0 || rides.get(row).isAssigned()) return;
        rides.get(row).setDriver((String) drivers.getSelectedItem());
        refreshQueue(row);
    }

    private void refreshQueue(int selection) {
        model.setRowCount(0);
        int waiting = 0;
        for (Ride ride : rides) {
            if (!ride.isAssigned()) waiting++;
            model.addRow(new Object[]{ride.riderName(), ride.dropoff().city(), ride.service(),
                    usd.format(ride.price()), ride.isAssigned() ? ride.driver() : "Pending"});
        }
        counts.setText(waiting + " pending    /    " + (rides.size() - waiting) + " assigned");
        if (selection >= 0) {
            table.setRowSelectionInterval(selection, selection);
            table.scrollRectToVisible(table.getCellRect(selection, 0, true));
        }
        refreshSelection();
    }

    private void refreshSelection() {
        int index = table.getSelectedRow();
        Ride ride = index < 0 ? null : rides.get(index);
        origin.setText(ride == null ? "Select a request to see its route." : "From   " + ride.pickup());
        destination.setText(ride == null ? " " : "To        " + ride.dropoff());
        detail.setText(ride == null ? " " : ride.passengerRange() + " passengers   /   "
                + ride.miles() + " mi   /   " + ride.service() + "   /   " + usd.format(ride.price()));
        assign.setEnabled(ride != null && !ride.isAssigned());
        drivers.setEnabled(assign.isEnabled());
        if (ride != null && ride.isAssigned()) drivers.setSelectedItem(ride.driver());
    }

    private void loadDemo() {
        Address a = new Address("21 Grove St", "Cambridge", "MA", "02138");
        Address b = new Address("8 Cedar Way", "Boston", "MA", "02116");
        Address c = new Address("15 Elm Ave", "Somerville", "MA", "02143");
        rides.add(new Ride("Avery Chen", a, b, true, "1-2", new BigDecimal("4.0")));
        rides.add(new Ride("Riley Park", c, a, false, "3-4", new BigDecimal("2.6")));
        rides.get(1).setDriver("Dana");
        rides.add(new Ride("Jamie Lee", b, c, false, "1-2", new BigDecimal("5.3")));
        rides.add(new Ride("Jordan Kim", a, c, true, "5-7", new BigDecimal("2.7")));
        rides.get(3).setDriver("Carlos");
    }

    private static final class AddressForm {
        final JTextField street = new JTextField(), city = new JTextField(), zip = new JTextField();
        final JComboBox<String> state = new JComboBox<>(STATES);
        final JPanel streetRow;
        final JPanel cityRow = panel(new BorderLayout(10, 0), Color.WHITE);
        final String name;

        AddressForm(String name) {
            this.name = name;
            streetRow = field(name + " street", street);
            cityRow.add(field("City", city));
            JPanel region = panel(new GridLayout(1, 2, 10, 0), Color.WHITE);
            region.setPreferredSize(new Dimension(158, 48));
            region.add(field("State", state));
            region.add(field("ZIP", zip));
            cityRow.add(region, BorderLayout.EAST);
            clear();
        }

        Address read() {
            try {
                return new Address(street.getText(), city.getText(), (String) state.getSelectedItem(), zip.getText());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(name + ": " + ex.getMessage());
            }
        }

        void clear() {
            street.setText("");
            city.setText("");
            zip.setText("");
            state.setSelectedItem("CA");
        }
    }

    private static JPanel panel(LayoutManager layout, Color color) {
        JPanel p = new JPanel(layout);
        p.setBackground(color);
        return p;
    }

    private static JPanel card() {
        JPanel card = panel(new BorderLayout(0, 16), Color.WHITE);
        card.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(18, 20, 20, 20)));
        return card;
    }

    private static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static JPanel field(String caption, JComponent control) {
        JPanel p = panel(new BorderLayout(0, 3), Color.WHITE);
        JLabel label = label(caption, 12, MUTED, true);
        label.setLabelFor(control);
        p.add(label, BorderLayout.NORTH);
        p.add(control);
        if (control instanceof JTextField) {
            control.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(2, 6, 2, 6)));
        }
        return p;
    }

    private static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setBorder(createEmptyBorder(8, 14, 8, 14));
        return b;
    }

    JPanel view() { return root; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("RideApp | Dispatch");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new RideApp(List.of(args).contains("--demo")).view());
            frame.pack();
            frame.setMinimumSize(frame.getSize());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
