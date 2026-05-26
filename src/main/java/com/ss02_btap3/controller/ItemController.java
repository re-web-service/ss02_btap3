package com.ss02_btap3.controller;

import com.ss02_btap3.entity.Item;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

    private List<Item> items=new ArrayList<>();

    private AtomicLong nextId=
            new AtomicLong(1);

    //GET BY ID
    @GetMapping(
            value="/{id}",
            produces={
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Item> getItemById(
            @PathVariable Long id){

        Optional<Item> item=
                items.stream()
                        .filter(i->i.getId().equals(id))
                        .findFirst();

        return item.map(
                i->new ResponseEntity<>(
                        i,
                        HttpStatus.OK
                )
        ).orElse(
                new ResponseEntity<>(
                        HttpStatus.NOT_FOUND
                )
        );
    }

    //POST
    @PostMapping(
            produces={
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Item> createItem(
            @RequestBody Item item){

        item.setId(
                nextId.getAndIncrement()
        );

        items.add(item);

        return new ResponseEntity<>(
                item,
                HttpStatus.CREATED
        );
    }

    //PUT
    @PutMapping(
            value="/{id}",
            produces={
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<Item> updateItem(
            @PathVariable Long id,
            @RequestBody Item item){

        Optional<Item> existing=
                items.stream()
                        .filter(
                                i->i.getId().equals(id)
                        )
                        .findFirst();

        if(existing.isPresent()){

            Item current=
                    existing.get();

            current.setName(
                    item.getName()
            );

            current.setPrice(
                    item.getPrice()
            );

            return new ResponseEntity<>(
                    current,
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                HttpStatus.NOT_FOUND
        );
    }

    //DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id){

        Optional<Item> existing=
                items.stream()
                        .filter(
                                i->i.getId().equals(id)
                        )
                        .findFirst();

        if(existing.isPresent()){

            items.remove(
                    existing.get()
            );

            return new ResponseEntity<>(
                    HttpStatus.NO_CONTENT
            );
        }

        return new ResponseEntity<>(
                HttpStatus.NOT_FOUND
        );
    }
}
