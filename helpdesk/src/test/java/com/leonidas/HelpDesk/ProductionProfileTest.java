package com.leonidas.HelpDesk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("prod")
@SpringBootTest(properties = {
        "app.admin.enabled=true",
        "JWT_SECRET=${random.value}${random.value}",
        "MONGODB_URI=mongodb://127.0.0.1:27992/helpdesk_prod_test_${random.uuid}"
})
class ProductionProfileTest {
    @Test
    void bootstrapIsAbsentEvenWhenEnabled(@Autowired ApplicationContext context) {
        assertThat(context.getEnvironment().getActiveProfiles()).containsExactly("prod");
        assertThat(context.containsBean("init")).isFalse();
    }
}
