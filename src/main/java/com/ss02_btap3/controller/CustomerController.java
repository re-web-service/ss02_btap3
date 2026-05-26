package com.ss02_btap3.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Customer {

        private Long id;
        private String name;
        private String email;

        public Customer() {}

        public Customer(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // API tạo mới khách hàng
    @PostMapping
    public ResponseEntity<Customer> createCustomer(
            @RequestBody Customer customer) {

        customer.setId(nextId.getAndIncrement());

        customers.add(customer);

        return new ResponseEntity<>(
                customer,
                HttpStatus.CREATED
        );
    }

    // API cập nhật khách hàng
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable Long id,
            @RequestBody Customer customer) {

        Optional<Customer> existingCustomer =
                customers.stream()
                        .filter(c -> c.getId().equals(id))
                        .findFirst();

        if(existingCustomer.isPresent()) {

            Customer c = existingCustomer.get();

            c.setName(customer.getName());
            c.setEmail(customer.getEmail());

            return new ResponseEntity<>(
                    c,
                    HttpStatus.OK
            );
        }

        return new ResponseEntity<>(
                HttpStatus.NOT_FOUND
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(
            @PathVariable Long id) {

        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c,HttpStatus.OK))
                .orElse(
                        new ResponseEntity<>(
                                HttpStatus.NOT_FOUND
                        )
                );
    }
}

//Phần 1 – Phân tích logic
//1. Sự khác biệt giữa HTTP POST và HTTP PUT
//Tiêu chí	POST	PUT
//Mục đích	Tạo tài nguyên mới	Cập nhật/thay thế tài nguyên đã tồn tại
//URL	Thường gửi đến collection (/customers)	Thường gửi đến tài nguyên cụ thể (/customers/{id})
//Idempotent	Không	Có
//Gửi nhiều lần cùng dữ liệu	Có thể tạo nhiều bản ghi	Kết quả vẫn như một lần
//
//Idempotent nghĩa là:
//
//Gửi cùng một request nhiều lần sẽ tạo ra cùng một trạng thái cuối cùng của hệ thống.
//
//Ví dụ:
//
//POST
//
//POST /api/customers
//
//Gửi 3 lần:
//
//        {
//        "name":"An",
//        "email":"an@gmail.com"
//        }
//
//Có thể tạo:
//
//ID=1
//ID=2
//ID=3
//
//        → bị trùng dữ liệu.
//
//PUT
//
//PUT /api/customers/1
//
//Gửi 3 lần:
//
//        {
//        "name":"An",
//        "email":"new@gmail.com"
//        }
//
//Kết quả cuối cùng vẫn:
//
//ID=1
//name=An
//        email=new@gmail.com
//
//→ không sinh thêm bản ghi mới.
//
//        2. Tại sao dùng POST cho cả tạo mới và cập nhật dễ gây trùng dữ liệu?
//
//Trong đoạn code:
//
//        if (existingCustomer.isPresent()) {
//        ...
//        } else {
//        customers.add(customer);
//    return new ResponseEntity<>(customer, HttpStatus.CREATED);
//        }
//
//Lỗi nằm ở phần:
//
//        customers.add(customer);
//
//Khi client gửi cập nhật:
//
//        {
//        "id":5,
//        "name":"An",
//        "email":"new@gmail.com"
//        }
//
//Nếu hệ thống không tìm thấy id=5:
//
//        existingCustomer.isPresent() == false
//
//thì chương trình lại:
//
//        customers.add(customer);
//
//→ tạo khách hàng mới thay vì báo lỗi.
//
//Ngoài ra khi người dùng bấm nút cập nhật nhiều lần:
//
//POST không idempotent
//nhiều request có thể được gửi
//dữ liệu dễ bị tạo lặp
//
//Đây là nguyên nhân gây trùng dữ liệu.