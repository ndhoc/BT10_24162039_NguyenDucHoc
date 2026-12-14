package com.nguyenduchoc.bt10.config;

import com.nguyenduchoc.bt10.catalog.ShopCatalog;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
class StorefrontConfig {
    @Bean
    ShopCatalog shopCatalog(JsonMapper json) { return new ShopCatalog(json); }
}
