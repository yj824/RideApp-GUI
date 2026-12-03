/** A US address. ZIP codes are identifiers and can start with zero. */
public record Address(String street, String city, String state, String zip) {
    public Address {
        street = required(street, "Street");
        city = required(city, "City");
        state = required(state, "State");
        zip = required(zip, "ZIP code");
        if (!zip.matches("[0-9]{5}") || zip.equals("00000")) {
            throw new IllegalArgumentException("Enter a five-digit ZIP code other than 00000.");
        }
    }

    static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.strip();
    }

    @Override public String toString() {
        return street + ", " + city + ", " + state + " " + zip;
    }
}
