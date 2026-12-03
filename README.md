# RideApp GUI

A Java Swing desktop app for simulating ride dispatch. Enter a request, review its fare, and assign a driver without leaving the queue. The demo opens with four sample rides so you can try the workflow immediately.

![RideApp showing a new request form, four rides, and route details for the selected ride](dispatch.png)

## Run the demo

Use a JDK 17 or newer and a desktop environment. All dependencies are part of the JDK.

```sh
javac -d out Address.java Ride.java RideApp.java RideAppTest.java
java -cp out RideApp --demo
```

Select Avery Chen's pending ride, choose a driver, and click **Assign driver**. The pending count drops from two to one. Select the same ride again to see that its driver is locked.

To start with an empty queue, run `java -cp out RideApp`.

## Request a ride

1. Enter the rider's name and both addresses. ZIP codes retain leading zeros and must contain five digits. The form rejects `00000` and does not check postal coverage.
2. Choose a passenger range and enter an estimated distance in tenths of a mile. Toggle **Express** to preview the surcharge.
3. Click **Add to queue**. The form clears, and the new row shows the quoted price. Select a row to inspect the full route or assign a driver.

## How fares work

The simulation charges **$5.00 plus $2.25 per mile**. Express adds 10% to the subtotal. A four-mile ride costs $14.00 for standard service or $15.40 for express. The passenger range is recorded for dispatch and does not change the fare.

The dispatcher supplies mileage. The app has no routing service, live driver availability, payment processing, or permanent storage. Closing the window clears the session.

## Implementation and tests

- [Address.java](Address.java) stores immutable address fields and validates ZIP codes.
- [Ride.java](Ride.java) calculates fares with `BigDecimal`, rounds once to the nearest cent, and prevents a second driver assignment.
- [RideApp.java](RideApp.java) connects the request form, queue table, counters, and selected ride details on the Swing event thread.
- [RideAppTest.java](RideAppTest.java) checks address handling, fare calculations, assignment rules, and queue behavior without opening a window.

After compiling, run the checks from the repository root.

```sh
java -Djava.awt.headless=true -cp out RideAppTest
```

Expected output: `23 checks passed.`
