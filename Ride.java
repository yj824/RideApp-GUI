import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** A quoted ride keeps its original route and price throughout dispatch. */
public final class Ride {
    private final String riderName;
    private final Address pickup;
    private final Address dropoff;
    private final boolean express;
    private final String passengerRange;
    private final BigDecimal miles;
    private final BigDecimal price;
    private String driver;

    public Ride(String riderName, Address pickup, Address dropoff, boolean express,
                String passengerRange, BigDecimal miles) {
        this.riderName = Address.required(riderName, "Rider name");
        this.pickup = Objects.requireNonNull(pickup);
        this.dropoff = Objects.requireNonNull(dropoff);
        this.express = express;
        this.passengerRange = Address.required(passengerRange, "Passenger range");
        this.miles = miles;
        this.price = quote(miles, express);
    }

    // Distance comes from the dispatcher. ZIP codes are never used as a distance proxy.
    public static BigDecimal quote(BigDecimal miles, boolean express) {
        if (miles == null || miles.signum() <= 0 || miles.compareTo(new BigDecimal("999.9")) > 0
                || miles.stripTrailingZeros().scale() > 1) {
            throw new IllegalArgumentException("Use 0.1 to 999.9 miles, in tenths of a mile.");
        }
        BigDecimal fare = new BigDecimal("5.00").add(miles.multiply(new BigDecimal("2.25")));
        if (express) fare = fare.multiply(new BigDecimal("1.10"));
        return fare.setScale(2, RoundingMode.HALF_UP);
    }

    public void setDriver(String name) {
        if (isAssigned()) throw new IllegalStateException("This ride already has a driver.");
        driver = Address.required(name, "Driver");
    }

    public boolean isAssigned() { return driver != null; }
    public String driver() { return driver; }
    public String riderName() { return riderName; }
    public Address pickup() { return pickup; }
    public Address dropoff() { return dropoff; }
    public String service() { return express ? "Express" : "Standard"; }
    public String passengerRange() { return passengerRange; }
    public BigDecimal price() { return price; }
    public BigDecimal miles() { return miles; }
}
