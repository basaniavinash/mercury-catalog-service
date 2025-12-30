package com.mercury.controller;

import com.mercury.model.Item;
import com.mercury.service.ItemsService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/items")
public class ItemsController {

    private final ItemsService itemService;

    ItemsController(ItemsService itemsService){
        this.itemService = itemsService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Item> getAllItems(){
        return itemService.getAllItems();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Item getItem(@PathVariable BigInteger id){
        return itemService.getItemById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Item createItem(@RequestBody Item item){
        return itemService.createItem(item);
    }
}
