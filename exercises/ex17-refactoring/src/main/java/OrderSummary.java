import java.util.Locale;

/**
 * Exercise (Chapter 13: Refactoring Techniques) — cleaning up a long method.
 *
 * <p>This exercise works differently from most of the others: <strong>the code
 * below is already correct and {@code OrderSummaryTest} already passes.</strong>
 * Your job is not to make a red test go green — it is to improve the
 * <em>structure</em> of {@link #summarize(String, String[], double[])} without
 * changing what it does. When you are finished, every test in
 * {@code OrderSummaryTest} must <strong>still pass</strong>. That is the whole
 * point of refactoring: behaviour is preserved, design improves.
 *
 * <p>Refactorings to apply:
 *
 * <ul>
 *   <li><em>Extract Method</em> (13.2) — the report-building block at the end is
 *       a separate job and belongs in its own method; so is the per-item line
 *       formatting.
 *   <li><em>Split Loop</em> (13.5) — one loop currently does two unrelated jobs
 *       (totalling prices and counting premium items). Split it into two loops,
 *       each doing one thing, then consider extracting each into its own method.
 *   <li><em>Slide Statements</em> (13.6) — several accumulator variables are
 *       declared far above the code that uses them. Slide each declaration down
 *       next to its first use so related code sits together.
 *   <li><em>Replace magic numbers with named constants</em> — {@code 0.13},
 *       {@code 200.0}, {@code 0.10} and {@code 100.0} appear as bare literals.
 *       Give each one a {@code private static final} constant with a name that
 *       explains it.
 * </ul>
 *
 * <p>You do not have to do this by hand: IntelliJ's automated Extract Method
 * (Ctrl+Alt+M on Windows/Linux, ⌥⌘M on macOS) will do most of the work — select
 * the statements, invoke it, and name the new method. "Introduce Constant"
 * (Ctrl+Alt+C / ⌥⌘C) handles the magic numbers.
 *
 * <p>Work in small steps and <strong>re-run the tests after every step</strong>.
 * If a step turns the tests red, undo it and try a smaller one. Edit only this
 * file — {@code OrderSummaryTest} is off limits.
 *
 * <p>Relevant reading: 13.2 Extract Method, 13.5 Split Loop, 13.6 Slide
 * Statements.
 */
public class OrderSummary {

  private static final double TAX_RATE = 0.13;
  private static final double DISCOUNT_THRESHOLD = 200.0;
  private static final double DISCOUNT_RATE = 0.10;
  private static final double PREMIUM_ITEM_THRESHOLD = 100.0;

  private OrderSummary() {
    // Prevent instantiation of this utility class.
  }

  /**
   * Holds the calculated values needed to build the order report.
   */
  private static class OrderTotals {
    private final int premiumCount;
    private final double subtotal;
    private final double discount;
    private final double tax;
    private final double total;

    private OrderTotals(
            int premiumCount, double subtotal, double discount, double tax, double total) {
      this.premiumCount = premiumCount;
      this.subtotal = subtotal;
      this.discount = discount;
      this.tax = tax;
      this.total = total;
    }
  }

  /**
   * Builds a human-readable, multi-line summary of an order.
   *
   * <p>An order gets a 10% discount when its subtotal is more than $200, and tax
   * is then charged on the discounted amount. An item costing $100 or more counts
   * as a "premium" item.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @return the formatted summary, with lines separated by {@code \n}
   */
  public static String summarize(String customer, String[] itemNames, double[] itemPrices) {
    double subtotal = calculateSubtotal(itemPrices);
    int premiumCount = countPremiumItems(itemPrices);

    double discount = 0.0;
    if (subtotal > DISCOUNT_THRESHOLD) {
      discount = subtotal * DISCOUNT_RATE;
    }

    double taxable = subtotal - discount;
    double tax = taxable * TAX_RATE;
    double total = taxable + tax;

    OrderTotals orderTotals =
            new OrderTotals(premiumCount, subtotal, discount, tax, total);

    return buildReport(customer, itemNames, itemPrices, orderTotals);
  }

  /**
   * Calculates the subtotal of all item prices.
   *
   * @param itemPrices the prices of the items
   * @return the subtotal
   */
  private static double calculateSubtotal(double[] itemPrices) {
    double subtotal = 0.0;

    for (int i = 0; i < itemPrices.length; i++) {
      subtotal += itemPrices[i];
    }

    return subtotal;
  }

  /**
   * Counts the number of premium items.
   *
   * @param itemPrices the prices of the items
   * @return the number of premium items
   */
  private static int countPremiumItems(double[] itemPrices) {
    int premiumCount = 0;

    for (int i = 0; i < itemPrices.length; i++) {
      if (itemPrices[i] >= PREMIUM_ITEM_THRESHOLD) {
        premiumCount++;
      }
    }

    return premiumCount;
  }

  /**
   * Formats one item and its price as a report line.
   *
   * @param itemName the item's name
   * @param itemPrice the item's price
   * @return the formatted item line
   */
  private static String formatItemLine(String itemName, double itemPrice) {
    return String.format(Locale.US, "%s: $%.2f", itemName, itemPrice) + "\n";
  }

  /**
   * Builds the complete order summary report.
   *
   * @param customer the customer's name
   * @param itemNames the names of the items
   * @param itemPrices the prices of the items
   * @param orderTotals the calculated order totals
   * @return the formatted order summary
   */
  private static String buildReport(
          String customer,
          String[] itemNames,
          double[] itemPrices,
          OrderTotals orderTotals) {

    StringBuilder report = new StringBuilder();
    report.append("Order summary for ").append(customer).append("\n");
    report.append("----------------------\n");

    for (int i = 0; i < itemNames.length; i++) {
      report.append(formatItemLine(itemNames[i], itemPrices[i]));
    }

    report.append(String.format(Locale.US, "Items: %d", itemNames.length)).append("\n");
    report.append(
            String.format(Locale.US, "Premium items: %d", orderTotals.premiumCount)).append("\n");
    report.append(
            String.format(Locale.US, "Subtotal: $%.2f", orderTotals.subtotal)).append("\n");
    report.append(
            String.format(Locale.US, "Discount: $%.2f", orderTotals.discount)).append("\n");
    report.append(
            String.format(Locale.US, "Tax: $%.2f", orderTotals.tax)).append("\n");
    report.append(
            String.format(Locale.US, "Total: $%.2f", orderTotals.total));

    return report.toString();
  }
}