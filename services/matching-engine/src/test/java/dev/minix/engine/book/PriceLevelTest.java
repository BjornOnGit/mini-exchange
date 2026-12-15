package dev.minix.engine.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import org.junit.jupiter.api.Test;

class PriceLevelTest {

  private static final long PRICE = 10001L;

  private static RestingOrder order(String id, long lots) {
    return new RestingOrder(OrderId.parse(id), AccountId.parse("a-1"), Side.BUY, PRICE, lots, 1L);
  }

  @Test
  void startsEmpty() {
    PriceLevel level = new PriceLevel(PRICE);

    assertThat(level.isEmpty()).isTrue();
    assertThat(level.totalLots()).isZero();
    assertThat(level.peek()).isNull();
    assertThat(level.pollHead()).isNull();
  }

  @Test
  void retainsFirstInFirstOutOrder() {
    PriceLevel level = new PriceLevel(PRICE);
    RestingOrder first = order("o-1", 5L);
    RestingOrder second = order("o-2", 3L);
    RestingOrder third = order("o-3", 2L);
    level.add(first);
    level.add(second);
    level.add(third);

    assertThat(level.pollHead()).isSameAs(first);
    assertThat(level.pollHead()).isSameAs(second);
    assertThat(level.pollHead()).isSameAs(third);
    assertThat(level.isEmpty()).isTrue();
  }

  @Test
  void peekReturnsTheHeadWithoutRemovingIt() {
    PriceLevel level = new PriceLevel(PRICE);
    RestingOrder first = order("o-1", 5L);
    level.add(first);
    level.add(order("o-2", 3L));

    assertThat(level.peek()).isSameAs(first);
    assertThat(level.peek()).isSameAs(first);
    assertThat(level.totalLots()).isEqualTo(8L);
  }

  @Test
  void totalLotsTracksAddsAndPolls() {
    PriceLevel level = new PriceLevel(PRICE);

    level.add(order("o-1", 5L));
    assertThat(level.totalLots()).isEqualTo(5L);
    level.add(order("o-2", 3L));
    assertThat(level.totalLots()).isEqualTo(8L);
    level.add(order("o-3", 2L));
    assertThat(level.totalLots()).isEqualTo(10L);

    level.pollHead();
    assertThat(level.totalLots()).isEqualTo(5L);
    level.pollHead();
    assertThat(level.totalLots()).isEqualTo(2L);
    level.pollHead();
    assertThat(level.totalLots()).isZero();
  }

  @Test
  void rejectsOrderAtADifferentPrice() {
    PriceLevel level = new PriceLevel(PRICE);
    RestingOrder other =
        new RestingOrder(OrderId.parse("o-9"), AccountId.parse("a-1"), Side.BUY, 10002L, 1L, 1L);

    assertThatIllegalArgumentException().isThrownBy(() -> level.add(other));
    assertThat(level.isEmpty()).isTrue();
  }

  @Test
  void rejectsNullOrder() {
    assertThatNullPointerException().isThrownBy(() -> new PriceLevel(PRICE).add(null));
  }

  @Test
  void rejectsNonPositivePrice() {
    assertThatIllegalArgumentException().isThrownBy(() -> new PriceLevel(0L));
  }
}
