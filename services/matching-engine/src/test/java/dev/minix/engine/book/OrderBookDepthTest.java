package dev.minix.engine.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderBookDepthTest {

  private static RestingOrder order(String id, Side side, long priceTicks, long lots) {
    return new RestingOrder(OrderId.parse(id), AccountId.parse("a-1"), side, priceTicks, lots, 1L);
  }

  @Test
  void bidsAreListedHighestFirstWithAggregatedSize() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L, 3L));
    book.rest(order("o-2", Side.BUY, 102L, 1L));
    book.rest(order("o-3", Side.BUY, 101L, 4L));
    book.rest(order("o-4", Side.BUY, 100L, 2L));

    assertThat(book.depth(Side.BUY, 10))
        .containsExactly(new LevelView(102L, 1L), new LevelView(101L, 4L), new LevelView(100L, 5L));
  }

  @Test
  void asksAreListedLowestFirstWithAggregatedSize() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.SELL, 105L, 2L));
    book.rest(order("o-2", Side.SELL, 103L, 6L));
    book.rest(order("o-3", Side.SELL, 104L, 1L));
    book.rest(order("o-4", Side.SELL, 103L, 1L));

    assertThat(book.depth(Side.SELL, 10))
        .containsExactly(new LevelView(103L, 7L), new LevelView(104L, 1L), new LevelView(105L, 2L));
  }

  @Test
  void limitsTheResultToTheBestNLevels() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L, 1L));
    book.rest(order("o-2", Side.BUY, 101L, 1L));
    book.rest(order("o-3", Side.BUY, 102L, 1L));

    List<LevelView> top = book.depth(Side.BUY, 2);

    assertThat(top).containsExactly(new LevelView(102L, 1L), new LevelView(101L, 1L));
  }

  @Test
  void zeroLevelsOrAnEmptySideGivesAnEmptyList() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L, 1L));

    assertThat(book.depth(Side.BUY, 0)).isEmpty();
    assertThat(book.depth(Side.SELL, 5)).isEmpty();
  }

  @Test
  void depthReflectsCancellations() {
    OrderBook book = new OrderBook();
    book.rest(order("o-1", Side.BUY, 100L, 3L));
    book.rest(order("o-2", Side.BUY, 100L, 2L));
    book.rest(order("o-3", Side.BUY, 99L, 1L));

    book.cancel(OrderId.parse("o-1"));
    assertThat(book.depth(Side.BUY, 5))
        .containsExactly(new LevelView(100L, 2L), new LevelView(99L, 1L));

    book.cancel(OrderId.parse("o-2"));
    assertThat(book.depth(Side.BUY, 5)).containsExactly(new LevelView(99L, 1L));
  }

  @Test
  void rejectsNegativeN() {
    assertThatIllegalArgumentException().isThrownBy(() -> new OrderBook().depth(Side.BUY, -1));
  }
}
