package com.trading.riskapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trade Risk API")
                        .version("1.0.0")
                        .description("Equity Derivatives Position Management and Risk Exposure API. "
                                + "Supports position tracking, trade booking, PnL calculation, "
                                + "Greeks aggregation, VaR estimation, and margin reporting.")
                        .contact(new Contact()
                                .name("Yernur Aidarbek")
                                .url("https://github.com/yaidarbek")));
    }
}
