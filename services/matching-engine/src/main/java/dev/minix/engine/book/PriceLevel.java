package dev.minix.engine.book;

import dev.minix.common.ids.OrderId;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Objects;

/** All resting orders at one price, in time priority: first in, first out. */
public final class PriceLevel {

  private final long priceTicks;
  private final ArrayDeque<RestingOrder> orders = new ArrayDeque<>();
  private long totalLots;

  public PriceLevel(long priceTicks) {
    if (priceTicks <= 0) {
      throw new IllegalArgumentException("priceTicks must be positive: " + priceTicks);
    }
    this.priceTicks = priceTicks;
  }

  public long priceTicks() {
    return priceTicks;
  }

  /** Adds an order at the tail of the queue. It must be priced at this level. */
  public void add(RestingOrder order) {
    Objects.requireNonNull(order, "order");
    if (order.priceTicks() != priceTicks) {
      throw new IllegalArgumentException(
          "order price " + order.priceTicks() + " does not match level price " + priceTicks);
    }
    orders.addLast(order);
    totalLots += order.remainingLots();
  }

  /** Returns the oldest order without removing it, or {@code null} if the level is empty. */
  public RestingOrder peek() {
    return orders.peekFirst();
  }

  /** Removes and returns the oldest order, or {@code null} if the level is empty. */
  public RestingOrder pollHead() {
    RestingOrder head = orders.pollFirst();
    if (head != null) {
      totalLots -= head.remainingLots();
    }
    return head;
  }

  /** Removes the order with this id and returns it, or {@code null} if it is not in the level. */
  public RestingOrder remove(OrderId orderId) {
    Objects.requireNonNull(orderId, "orderId");
    Iterator<RestingOrder> iterator = orders.iterator();
    while (iterator.hasNext()) {
      RestingOrder order = iterator.next();
      if (order.orderId().equals(orderId)) {
        iterator.remove();
        totalLots -= order.remainingLots();
        return order;
      }
    }
    return null;
  }

  public long totalLots() {
    return totalLots;
  }

  public boolean isEmpty() {
    return orders.isEmpty();
  }
}
