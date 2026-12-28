package com.example.ordertx.isolation;

import com.example.ordertx.DemoTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** Demo 10 - service: isolation/FlashSaleService.java */
class LostUpdateTest extends DemoTestBase {

    @Autowired FlashSaleService flashSaleService;

    @Test
    void lastItem_twoBuyersAtOnce_onlyOneOrder() throws Exception {
        productRepository.updateStock(SHOE, 1); // only one shoe left

        // both buyers must pass the stock check before either one writes
        CyclicBarrier bothChecked = new CyclicBarrier(2);
        Runnable waitForOtherBuyer = () -> {
            try {
                bothChecked.await(5, TimeUnit.SECONDS);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        List<String> results = Collections.synchronizedList(new ArrayList<>());
        List<Thread> buyers = new ArrayList<>();
        for (String name : List.of("Asha", "Ravi")) {
            Thread t = new Thread(() -> {
                try {
                    flashSaleService.buy(SHOE, 1, waitForOtherBuyer);
                    results.add(name + ": bought");
                } catch (Exception e) {
                    results.add(name + ": failed (" + e.getClass().getSimpleName() + ")");
                }
            });
            buyers.add(t);
            t.start();
        }
        for (Thread t : buyers) {
            t.join();
        }

        print(results + " stock=" + productRepository.findStock(SHOE) + " orders=" + orderRepository.count());
        assertThat(orderRepository.count())
                .as("one shoe in stock -> exactly one order (no overselling)").isEqualTo(1);
        assertThat(productRepository.findStock(SHOE)).isZero();
    }
}
