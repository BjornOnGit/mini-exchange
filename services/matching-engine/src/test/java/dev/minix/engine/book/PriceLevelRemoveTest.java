package dev.minix.engine.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import org.junit.jupiter.api.Test;

class PriceLevelRemoveTest {

  private static final long PRICE = 10001L;

  private static RestingOrder order(String id, long lots) {
    return new RestingOrder(OrderId.parse(id), AccountId.parse("a-1"), Side.BUY, PRICE, lots, 1L);
  }

  @Test
  void removesAnOrderFromTheMiddle() {
    PriceLevel level = new PriceLevel(PRICE);
    RestingOrder first = order("o-1", 5L);
    RestingOrder middle = order("o-2", 3L);
    RestingOrder last = order("o-3", 2L);
    level.add(first);
    level.add(middle);
    level.add(last);

    RestingOrder removed = level.remove(OrderId.parse("o-2"));

    assertThat(removed).isSameAs(middle);
    assertThat(level.totalLots()).isEqualTo(7L);
    assertThat(level.pollHead()).isSameAs(first);
    assertThat(level.pollHead()).isSameAs(last);
    assertThat(level.isEmpty()).isTrue();
  }

  @Test
  void removesHeadAndTail() {
    PriceLevel level = new PriceLevel(PRICE);
    RestingOrder head = order("o-1", 5L);
    RestingOrder tail = order("o-2", 3L);
    level.add(head);
    level.add(tail);

    assertThat(level.remove(OrderId.parse("o-2"))).isSameAs(tail);
    assertThat(level.remove(OrderId.parse("o-1"))).isSameAs(head);
    assertThat(level.isEmpty()).isTrue();
    assertThat(level.totalLots()).isZero();
  }

  @Test
  void removingAnAbsentOrderReturnsNullAndChangesNothing() {
    PriceLevel level = new PriceLevel(PRICE);
    RestingOrder first = order("o-1", 5L);
    level.add(first);

    assertThat(level.remove(OrderId.parse("missing"))).isNull();
    assertThat(level.totalLots()).isEqualTo(5L);
    assertThat(level.peek()).isSameAs(first);
  }

  @Test
  void removingFromAnEmptyLevelReturnsNull() {
    assertThat(new PriceLevel(PRICE).remove(OrderId.parse("o-1"))).isNull();
  }

  @Test
  void rejectsNullId() {
    assertThatNullPointerException().isThrownBy(() -> new PriceLevel(PRICE).remove(null));
  }
}
