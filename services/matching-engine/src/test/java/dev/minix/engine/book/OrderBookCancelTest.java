package dev.minix.engine.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import org.junit.jupiter.api.Test;

class OrderBookCancelTest {

  private static RestingOrder order(String id, Side side, long priceTicks) {
    return new RestingOrder(OrderId.parse(id), AccountId.parse("a-1"), side, priceTicks, 1L, 1L);
  }

  @Test
  void cancelRemovesTheOrder() {
    OrderBook book = new OrderBook();
    RestingOrder resting = order("o-1", Side.BUY, 100L);
    book.rest(resting);

    assertThat(book.cancel(OrderId.parse("o-1"))).containsSame(resting);
    assertThat(book.cancel(OrderId.parse("o-1"))).isEmpty();
  }

  @Test
  void cancelRemovesTheEmptyLevel() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L));
    book.rest(order("o-2", Side.BUY, 99L));

    book.cancel(OrderId.parse("o-1"));
    assertThat(book.bestBid()).hasValue(99L);

    book.cancel(OrderId.parse("o-2"));
    assertThat(book.bestBid()).isEmpty();
  }

  @Test
  void cancelKeepsTheLevelWhileOtherOrdersRemain() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.SELL, 105L));
    book.rest(order("o-2", Side.SELL, 105L));

    book.cancel(OrderId.parse("o-1"));

    assertThat(book.bestAsk()).hasValue(105L);
    assertThat(book.cancel(OrderId.parse("o-2"))).isPresent();
    assertThat(book.bestAsk()).isEmpty();
  }

  @Test
  void cancelOfAnUnknownIdReturnsEmpty() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L));

    assertThat(book.cancel(OrderId.parse("missing"))).isEmpty();
    assertThat(book.bestBid()).hasValue(100L);
  }

  @Test
  void aCancelledIdCanRestAgain() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L));
    book.cancel(OrderId.parse("o-1"));

    book.rest(order("o-1", Side.BUY, 101L));

    assertThat(book.bestBid()).hasValue(101L);
  }

  @Test
  void restingTheSameIdTwiceIsRejected() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L));

    assertThatIllegalArgumentException().isThrownBy(() -> book.rest(order("o-1", Side.BUY, 101L)));
    assertThat(book.bestBid()).hasValue(100L);
  }

  @Test
  void rejectsNullId() {
    assertThatNullPointerException().isThrownBy(() -> new OrderBook().cancel(null));
  }
}
