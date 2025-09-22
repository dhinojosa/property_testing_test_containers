package com.evolutionnext.jqwik.basic;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Disabled;
import org.assertj.core.api.Assertions;

public class BasicTest {
    @Property
    @Disabled("This test is temporarily disabled")
    public void testAddition(@ForAll int i, @ForAll int j) {
        System.out.printf("i: %d, j: %d%n", i, j);
        Assertions.assertThat(i + j).isGreaterThanOrEqualTo(i).isGreaterThanOrEqualTo(j);
    }
}
