package com.mercury.service;

import com.mercury.model.Category;
import com.mercury.model.Item;
import com.mercury.repository.ItemsRepository;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.List;

@Service
public class ItemsService {
    private final ItemsRepository itemRepository;

    ItemsService(ItemsRepository itemsRepository){
        this.itemRepository = itemsRepository;
    }

    public Item createItem(Item item){
        return itemRepository.createItem(item);
    }

    public Item getItemById(BigInteger id){
        return itemRepository.getItemById(id);
    }

    public List<Item> getAllItems(){
        return itemRepository.getAllItems();
    }

    public List<Item> getItemsByCategory(Category category, Integer limit){
        return itemRepository.getItemsByCategory(category, limit);
    }
}
