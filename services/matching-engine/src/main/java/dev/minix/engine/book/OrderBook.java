package dev.minix.engine.book;

import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.TreeMap;

/** The two sides of a book: bids from highest price down, asks from lowest price up. */
public final class OrderBook {

  private final TreeMap<Long, PriceLevel> bids = new TreeMap<>(Comparator.reverseOrder());
  private final TreeMap<Long, PriceLevel> asks = new TreeMap<>();
  private final Map<OrderId, RestingOrder> index = new HashMap<>();

  /** Places an order at the tail of the queue for its side and price. */
  public void rest(RestingOrder order) {
    Objects.requireNonNull(order, "order");
    if (index.containsKey(order.orderId())) {
      throw new IllegalArgumentException("order already resting: " + order.orderId());
    }
    sideOf(order.side()).computeIfAbsent(order.priceTicks(), PriceLevel::new).add(order);
    index.put(order.orderId(), order);
  }

  /** Removes a resting order, dropping its price level if it becomes empty. */
  public Optional<RestingOrder> cancel(OrderId orderId) {
    Objects.requireNonNull(orderId, "orderId");
    RestingOrder order = index.remove(orderId);
    if (order == null) {
      return Optional.empty();
    }
    TreeMap<Long, PriceLevel> side = sideOf(order.side());
    PriceLevel level = side.get(order.priceTicks());
    level.remove(orderId);
    if (level.isEmpty()) {
      side.remove(order.priceTicks());
    }
    return Optional.of(order);
  }

  public OptionalLong bestBid() {
    return bids.isEmpty() ? OptionalLong.empty() : OptionalLong.of(bids.firstKey());
  }

  public OptionalLong bestAsk() {
    return asks.isEmpty() ? OptionalLong.empty() : OptionalLong.of(asks.firstKey());
  }

  /** The best {@code n} price levels of a side, best first, with their aggregated sizes. */
  public List<LevelView> depth(Side side, int n) {
    Objects.requireNonNull(side, "side");
    if (n < 0) {
      throw new IllegalArgumentException("n must not be negative: " + n);
    }
    List<LevelView> view = new ArrayList<>();
    for (PriceLevel level : sideOf(side).values()) {
      if (view.size() == n) {
        break;
      }
      view.add(new LevelView(level.priceTicks(), level.totalLots()));
    }
    return view;
  }

  private TreeMap<Long, PriceLevel> sideOf(Side side) {
    return side == Side.BUY ? bids : asks;
  }
}
