package dev.minix.engine.book;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import java.util.Objects;

/** A limit order resting in the book. Only the remaining quantity changes, via {@link #reduce}. */
public final class RestingOrder {

  private final OrderId orderId;
  private final AccountId accountId;
  private final Side side;
  private final long priceTicks;
  private final long inSeq;
  private long remainingLots;

  public RestingOrder(
      OrderId orderId,
      AccountId accountId,
      Side side,
      long priceTicks,
      long remainingLots,
      long inSeq) {
    this.orderId = Objects.requireNonNull(orderId, "orderId");
    this.accountId = Objects.requireNonNull(accountId, "accountId");
    this.side = Objects.requireNonNull(side, "side");
    if (priceTicks <= 0) {
      throw new IllegalArgumentException("priceTicks must be positive: " + priceTicks);
    }
    if (remainingLots <= 0) {
      throw new IllegalArgumentException("remainingLots must be positive: " + remainingLots);
    }
    if (inSeq < 0) {
      throw new IllegalArgumentException("inSeq must not be negative: " + inSeq);
    }
    this.priceTicks = priceTicks;
    this.remainingLots = remainingLots;
    this.inSeq = inSeq;
  }

  public OrderId orderId() {
    return orderId;
  }

  public AccountId accountId() {
    return accountId;
  }

  public Side side() {
    return side;
  }

  public long priceTicks() {
    return priceTicks;
  }

  public long remainingLots() {
    return remainingLots;
  }

  public long inSeq() {
    return inSeq;
  }

  /** Reduces the remaining quantity by {@code lots}; it can reach zero but never go below. */
  public void reduce(long lots) {
    if (lots < 0) {
      throw new IllegalArgumentException("lots must not be negative: " + lots);
    }
    if (lots > remainingLots) {
      throw new IllegalArgumentException(
          "cannot reduce " + lots + " lots; only " + remainingLots + " remaining");
    }
    remainingLots -= lots;
  }
}
