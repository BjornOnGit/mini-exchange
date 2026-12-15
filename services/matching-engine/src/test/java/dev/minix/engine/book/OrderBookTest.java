package dev.minix.engine.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import org.junit.jupiter.api.Test;

class OrderBookTest {

  private static long seq = 0;

  private static RestingOrder order(Side side, long priceTicks) {
    seq++;
    return new RestingOrder(
        OrderId.parse("o-" + seq), AccountId.parse("a-1"), side, priceTicks, 1L, seq);
  }

  @Test
  void emptyBookHasNoBestPrices() {
    OrderBook book = new OrderBook();

    assertThat(book.bestBid()).isEmpty();
    assertThat(book.bestAsk()).isEmpty();
  }

  @Test
  void bestBidIsTheHighestBuyPrice() {
    OrderBook book = new OrderBook();
    book.rest(order(Side.BUY, 100L));
    book.rest(order(Side.BUY, 102L));
    book.rest(order(Side.BUY, 101L));

    assertThat(book.bestBid()).hasValue(102L);
  }

  @Test
  void bestAskIsTheLowestSellPrice() {
    OrderBook book = new OrderBook();
    book.rest(order(Side.SELL, 105L));
    book.rest(order(Side.SELL, 103L));
    book.rest(order(Side.SELL, 104L));

    assertThat(book.bestAsk()).hasValue(103L);
  }

  @Test
  void bestPricesUpdateAsBetterOrdersArrive() {
    OrderBook book = new OrderBook();
    book.rest(order(Side.BUY, 100L));
    assertThat(book.bestBid()).hasValue(100L);
    book.rest(order(Side.BUY, 101L));
    assertThat(book.bestBid()).hasValue(101L);
    book.rest(order(Side.BUY, 99L));
    assertThat(book.bestBid()).hasValue(101L);

    book.rest(order(Side.SELL, 110L));
    assertThat(book.bestAsk()).hasValue(110L);
    book.rest(order(Side.SELL, 108L));
    assertThat(book.bestAsk()).hasValue(108L);
    book.rest(order(Side.SELL, 112L));
    assertThat(book.bestAsk()).hasValue(108L);
  }

  @Test
  void sidesAreIndependent() {
    OrderBook book = new OrderBook();
    book.rest(order(Side.BUY, 100L));

    assertThat(book.bestBid()).hasValue(100L);
    assertThat(book.bestAsk()).isEmpty();
  }

  @Test
  void ordersAtTheSamePriceShareOneLevel() {
    OrderBook book = new OrderBook();
    book.rest(order(Side.BUY, 100L));
    book.rest(order(Side.BUY, 100L));

    assertThat(book.bestBid()).hasValue(100L);
  }

  @Test
  void rejectsNullOrder() {
    assertThatNullPointerException().isThrownBy(() -> new OrderBook().rest(null));
  }
}
