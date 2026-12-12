package minnseong.redis.service.strategy.none;

import lombok.RequiredArgsConstructor;
import minnseong.redis.common.cache.CacheStrategy;
import minnseong.redis.common.cache.CustomCacheEvict;
import minnseong.redis.common.cache.CustomCachePut;
import minnseong.redis.common.cache.CustomCacheable;
import minnseong.redis.model.ItemCreateRequest;
import minnseong.redis.model.ItemUpdateRequest;
import minnseong.redis.service.ItemCacheService;
import minnseong.redis.service.ItemService;
import minnseong.redis.service.response.ItemPageResponse;
import minnseong.redis.service.response.ItemResponse;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemNoneCacheService implements ItemCacheService {

    private final ItemService itemService;

    @Override
    @CustomCacheable(
            cacheStrategy = CacheStrategy.NONE,
            cacheName = "item",
            key = "#itemId",
            ttlSeconds = 5
    )
    public ItemResponse read(Long itemId) {
        return itemService.read(itemId);
    }

    @Override
    @CustomCacheable(
            cacheStrategy = CacheStrategy.NONE,
            cacheName = "itemList",
            key = "#page + ':' + #pageSize",
            ttlSeconds = 5
    )
    public ItemPageResponse readAll(Long page, Long pageSize) {
        return itemService.readAll(page, pageSize);
    }

    @Override
    @CustomCacheable(
            cacheStrategy = CacheStrategy.NONE,
            cacheName = "itemListInfiniteScroll",
            key = "#lastItemId + ':' + #pageSize",
            ttlSeconds = 5
    )
    public ItemPageResponse readAllInfiniteScroll(Long lastItemId, Long pageSize) {
        return itemService.readAllInfiniteScroll(lastItemId, pageSize);
    }

    @Override
    public ItemResponse create(ItemCreateRequest request) {
        return itemService.create(request);
    }

    @Override
    @CustomCachePut(
            cacheStrategy = CacheStrategy.NONE,
            cacheName = "item",
            key = "#itemId",
            ttlSeconds = 5
    )
    public ItemResponse update(Long itemId, ItemUpdateRequest request) {
        return itemService.update(itemId, request);
    }

    @CustomCacheEvict(
            cacheStrategy = CacheStrategy.NONE,
            cacheName = "item",
            key = "#itemId"
    )
    @Override
    public void delete(Long itemId) {
        itemService.delete(itemId);
    }

    @Override
    public boolean supports(CacheStrategy cacheStrategy) {
        return CacheStrategy.NONE == cacheStrategy;
    }
}
