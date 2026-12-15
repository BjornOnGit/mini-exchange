package dev.minix.engine.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.minix.common.ids.AccountId;
import dev.minix.common.ids.OrderId;
import dev.minix.common.market.Side;
import org.junit.jupiter.api.Test;

class RestingOrderTest {

  private static final OrderId ORDER_ID = OrderId.parse("o-1");
  private static final AccountId ACCOUNT_ID = AccountId.parse("a-1");

  private static RestingOrder order(long remainingLots) {
    return new RestingOrder(ORDER_ID, ACCOUNT_ID, Side.BUY, 10001L, remainingLots, 7L);
  }

  @Test
  void exposesItsFields() {
    RestingOrder order = order(5L);

    assertThat(order.orderId()).isEqualTo(ORDER_ID);
    assertThat(order.accountId()).isEqualTo(ACCOUNT_ID);
    assertThat(order.side()).isEqualTo(Side.BUY);
    assertThat(order.priceTicks()).isEqualTo(10001L);
    assertThat(order.remainingLots()).isEqualTo(5L);
    assertThat(order.inSeq()).isEqualTo(7L);
  }

  @Test
  void reduceLowersTheRemainingLots() {
    RestingOrder order = order(5L);

    order.reduce(2L);

    assertThat(order.remainingLots()).isEqualTo(3L);
  }

  @Test
  void reduceCanReachZero() {
    RestingOrder order = order(5L);

    order.reduce(5L);

    assertThat(order.remainingLots()).isZero();
  }

  @Test
  void reduceBelowZeroIsRejectedAndLeavesTheOrderUnchanged() {
    RestingOrder order = order(5L);

    assertThatIllegalArgumentException().isThrownBy(() -> order.reduce(6L));
    assertThat(order.remainingLots()).isEqualTo(5L);
  }

  @Test
  void reduceByNegativeAmountIsRejected() {
    RestingOrder order = order(5L);

    assertThatIllegalArgumentException().isThrownBy(() -> order.reduce(-1L));
    assertThat(order.remainingLots()).isEqualTo(5L);
  }

  @Test
  void rejectsNonPositivePriceOrLots() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new RestingOrder(ORDER_ID, ACCOUNT_ID, Side.SELL, 0L, 1L, 0L));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new RestingOrder(ORDER_ID, ACCOUNT_ID, Side.SELL, 1L, 0L, 0L));
  }

  @Test
  void rejectsNegativeSequence() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new RestingOrder(ORDER_ID, ACCOUNT_ID, Side.SELL, 1L, 1L, -1L));
  }

  @Test
  void rejectsNullReferences() {
    assertThatNullPointerException()
        .isThrownBy(() -> new RestingOrder(null, ACCOUNT_ID, Side.SELL, 1L, 1L, 0L));
  }
}
