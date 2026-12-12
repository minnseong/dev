package minnseong.redis.service;

import minnseong.redis.common.cache.CacheStrategy;
import minnseong.redis.model.ItemCreateRequest;
import minnseong.redis.model.ItemUpdateRequest;
import minnseong.redis.service.response.ItemPageResponse;
import minnseong.redis.service.response.ItemResponse;

public interface ItemCacheService {

    ItemResponse read(Long itemId);

    ItemPageResponse readAll(Long page, Long pageSize);

    ItemPageResponse readAllInfiniteScroll(Long lastItemId, Long pageSize);

    ItemResponse create(ItemCreateRequest request);

    ItemResponse update(Long itemId, ItemUpdateRequest request);

    void delete(Long itemId);

    boolean supports(CacheStrategy cacheStrategy);

}
