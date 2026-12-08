package com.company.inventory.stock;

import com.company.inventory.stock.domain.ActiveProductRule;
import com.company.inventory.stock.domain.InboundStrategy;
import com.company.inventory.stock.domain.OutboundStrategy;
import com.company.inventory.stock.domain.StockEffectStrategies;
import com.company.inventory.stock.domain.StockEffectStrategy;
import com.company.inventory.stock.domain.StockRule;
import com.company.inventory.stock.domain.StockRuleChain;
import com.company.inventory.stock.domain.SufficientStockRule;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * Composition root of the stock domain. The domain classes are plain Java (no Spring
 * annotations); this is the only place that wires them. To add a rule or a strategy,
 * create the class and declare one more bean here.
 */
@Configuration
public class StockConfiguration {

    @Bean
    StockEffectStrategy inboundStrategy() {
        return new InboundStrategy();
    }

    @Bean
    StockEffectStrategy outboundStrategy() {
        return new OutboundStrategy();
    }

    @Bean
    StockEffectStrategies stockEffectStrategies(List<StockEffectStrategy> strategies) {
        return new StockEffectStrategies(strategies);
    }

    @Bean
    @Order(1)
    StockRule activeProductRule() {
        return new ActiveProductRule();
    }

    @Bean
    @Order(2)
    StockRule sufficientStockRule() {
        return new SufficientStockRule();
    }

    @Bean
    StockRuleChain stockRuleChain(List<StockRule> rules) {
        return new StockRuleChain(rules);
    }
}
