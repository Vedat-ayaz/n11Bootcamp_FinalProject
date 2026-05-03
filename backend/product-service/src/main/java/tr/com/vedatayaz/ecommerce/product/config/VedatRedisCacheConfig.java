package tr.com.vedatayaz.ecommerce.product.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;

/**
 * Vedat: cache key prefix'leri ve TTL'leri burada.
 * - vedat:cache:products:list:* -> 5 dakika
 * - vedat:cache:products:detail:* -> 10 dakika
 * - vedat:cache:categories:* -> 30 dakika
 */
@Configuration
public class VedatRedisCacheConfig {

    public static final String CACHE_PRODUCT_LIST   = "vedatProductList";
    public static final String CACHE_PRODUCT_DETAIL = "vedatProductDetail";
    public static final String CACHE_CATEGORY_TREE  = "vedatCategoryTreeV6";

    @Bean
    public RedisCacheManager vedatCacheManager(RedisConnectionFactory cf) {
        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.activateDefaultTyping(
                BasicPolymorphicTypeValidator.builder().allowIfBaseType(Object.class).build(),
                ObjectMapper.DefaultTyping.EVERYTHING,
                JsonTypeInfo.As.PROPERTY
        );
        var serializer = new GenericJackson2JsonRedisSerializer(om);

        RedisCacheConfiguration baz = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
                .computePrefixWith(name -> "vedat:cache:" + name + ":")
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> configs = Map.of(
                CACHE_PRODUCT_LIST,   baz.entryTtl(Duration.ofMinutes(5)),
                CACHE_PRODUCT_DETAIL, baz.entryTtl(Duration.ofMinutes(10)),
                CACHE_CATEGORY_TREE,  baz.entryTtl(Duration.ofMinutes(30))
        );

        return RedisCacheManager.builder(cf)
                .cacheDefaults(baz.entryTtl(Duration.ofMinutes(5)))
                .withInitialCacheConfigurations(configs)
                .build();
    }
}
