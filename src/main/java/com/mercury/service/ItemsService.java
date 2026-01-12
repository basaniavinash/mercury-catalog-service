package com.mercury.service;

import com.mercury.model.Category;
import com.mercury.model.Item;
import com.mercury.repository.ItemsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;

@Slf4j
@Service
public class ItemsService {

    private final ItemsRepository itemRepository;
    private final CatalogItemCache itemsCache;

    public ItemsService(ItemsRepository itemsRepository, CatalogItemCache itemsCache) {
        this.itemRepository = itemsRepository;
        this.itemsCache = itemsCache;
    }

    public Item createItem(Item item) {
        Item created = itemRepository.createItem(item);
        itemsCache.put(created); // warm cache
        log.info("successfully inserted item id:{} into cache", item.getId());
        return created;
    }

    public Item getItemById(BigInteger id) {
        return itemsCache.getById(id).orElseGet(() -> {
            log.info("item id:{} not in cache fetching from db", id);
            Item db = itemRepository.getItemById(id);

            if (db == null) {
                log.info("item: {} not found", id);
                itemsCache.markMissing(id);
                return null; // better: throw NotFoundException
            }

            itemsCache.put(db);
            return db;
        });
    }

    public List<Item> getAllItems() {
        return itemRepository.getAllItems();
    }

    public List<Item> getItemsByCategory(Category category, Integer limit) {
        return itemRepository.getItemsByCategory(category, limit);
    }

    public void updateItemQty(Item item) {
        itemRepository.updateItemQty(item);

        // CRITICAL: evict cached item so reads don't return stale availableQty
        if (item != null && item.getId() != null) {
            itemsCache.evictById(item.getId());
            log.info("successfully deleted item id:{} from cache", item.getId());
        }
    }
}