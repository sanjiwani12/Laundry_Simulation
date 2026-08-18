# Smart Laundry Facility Simulation
CT074-3-2 Concurrent Programming

## Files
- Config.java            - All tunable constants (counts, timings, failure rates)
- Logger.java             - Thread-safe console + GUI logger
- LaundryStats.java       - Thread-safe statistics collector (atomics + one lock)
- SlotPool.java           - Numbered resource pool (Semaphore + slot bookkeeping)
- Customer.java           - Customer thread: wash -> dry -> pay lifecycle
- ResourceIcon.java       - Abstract base for any drawable busy/free icon
- MachineIcon.java        - Washer/dryer icon with an animated spinning drum when busy
- KioskIcon.java          - Payment kiosk icon (register/screen on a stand)
- PersonIcon.java         - Simple person silhouette used in the payment queue
- QueueStrip.java         - Row of PersonIcons showing who is waiting to pay
- LaundryGUI.java         - Swing live dashboard assembling all the icons + log panel
- LaundrySimulation.java  - Main entry point, wires everything together

## How to compile
    javac *.java

## How to run
Normal simulation, with the live GUI dashboard:
    java LaundrySimulation

Console-only (no GUI window):
    java LaundrySimulation nogui

Bonus congested scenario (both kiosks start broken, owner is called in
once 30 customers are stuck waiting to pay):
    java LaundrySimulation congested

Combine both flags if needed:
    java LaundrySimulation congested nogui

## Notes
- The simulation runs until all 50 customers have been served.
- Final statistics (customers served, average time, max concurrent
  washers/dryers, and — in congested mode — peak queue length and
  whether the owner was called) print at the end.
- The GUI window draws realistic icons instead of plain squares:
    - Washers/Dryers: a circular drum with a status LED (green = free,
      red = busy). While busy, three dots orbit inside the drum to
      simulate spinning clothes.
    - Kiosks: a small register/screen on a stand, with a green/red LED
      and an orange "processing" glyph while a payment is in progress.
    - Payment queue: customers currently waiting to pay are shown as a
      row of person silhouettes, which grows/shrinks live.
  This was tested and screenshotted running under Xvfb to confirm it
  renders correctly with no exceptions.
