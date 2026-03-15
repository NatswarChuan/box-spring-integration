package com.example.box.config;

import com.box.sdkgen.box.ccgauth.CCGConfig;
import com.box.sdkgen.box.developertokenauth.BoxDeveloperTokenAuth;
import com.box.sdkgen.box.ccgauth.BoxCCGAuth;
import com.box.sdkgen.client.BoxClient;
import com.example.box.constant.BoxConstants;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.databind.ser.impl.SimpleBeanPropertyFilter;
import com.fasterxml.jackson.databind.ser.impl.SimpleFilterProvider;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration class for Box API clients and related beans.
 * Lớp cấu hình cho các client Box API và các bean liên quan.
 *
 * @author NatswarChuan
 */
@Configuration
public class BoxConfig {

    @Value("${box.client-id}")
    private String clientId;

    @Value("${box.client-secret}")
    private String clientSecret;

    @Value("${box.user-id}")
    private String userId;

    @Value("${box.developer-token}")
    private String developerToken;

    /**
     * Creates a BoxClient bean using Client Credentials Grant (CCG) authentication.
     * Tạo một bean BoxClient sử dụng xác thực Client Credentials Grant (CCG).
     *
     * @return BoxClient
     */
    @Bean
    public BoxClient boxClient() {
        CCGConfig config = new CCGConfig.Builder(clientId, clientSecret)
                .userId(userId)
                .build();

        BoxCCGAuth auth = new BoxCCGAuth(config);

        return new BoxClient(auth);
    }

    /**
     * Creates a primary BoxClient bean using Developer Token authentication.
     * Tạo một bean BoxClient chính sử dụng xác thực Developer Token.
     *
     * @return BoxClient
     */
    @Bean
    @Primary
    public BoxClient boxClientDeveloperToken() {
        BoxDeveloperTokenAuth auth = new BoxDeveloperTokenAuth(developerToken);
        return new BoxClient(auth);
    }

    /**
     * Configures custom Jackson filters for JSON serialization.
     * Cấu hình các bộ lọc Jackson tùy chỉnh cho việc tuần tự hóa JSON.
     *
     * @return Jackson2ObjectMapperBuilderCustomizer
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer addCustomJacksonFilters() {
        return builder -> {
            FilterProvider filters = new SimpleFilterProvider()
                    .addFilter(BoxConstants.FILTER_NULLABLE_PROPERTY, SimpleBeanPropertyFilter.serializeAllExcept());
            builder.filters(Objects.requireNonNull(filters));
        };
    }
}
