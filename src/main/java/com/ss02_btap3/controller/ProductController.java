package com.ss02_btap3.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    static class Product {
        private String id;
        private String name;
        private double price;

        public Product(String id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }
    }

    @GetMapping("/hot")
    public List<Product> getHotProducts() {

        List<Product> products = new ArrayList<>();

        products.add(
                new Product(
                        "HP001",
                        "Áo thun 'Code is Life'",
                        199000
                )
        );

        products.add(
                new Product(
                        "HP002",
                        "Móc khóa 'Bug Free'",
                        99000
                )
        );

        return products;
    }
}

//
//Phần 1 – Phân tích logic
//
//Nguyên nhân gốc rễ không phải ở việc thêm dữ liệu vào List<Product>, mà ở kiểu dữ liệu trả về của phương thức.
//
//Bạn đang viết:
//
//public String getHotProducts()
//
//và trả về:
//
//        return products.toString();
//
//Vấn đề xảy ra ở đây:
//
//        products.toString() không tạo JSON hợp lệ
//toString() chỉ chuyển đối tượng thành chuỗi văn bản thông thường.
//Với List<Product>, Java sẽ gọi toString() của từng phần tử trong danh sách.
//
//Do lớp Product không override toString(), kết quả thường giống:
//
//        [ProductController$Product@2ab34f, ProductController$Product@7cd45a]
//
//hoặc nếu có toString():
//
//        [{id=HP001,name=Áo thun 'Code is Life',price=199.0}]
//
//Cả hai đều không phải JSON hợp lệ.
//
//Trong khi client (Frontend/Mobile) thường mong đợi:
//
//        [
//        {
//        "id":"HP001",
//        "name":"Áo thun 'Code is Life'",
//        "price":199000
//        }
//        ]
//@RestController có cơ chế tự động chuyển đổi đối tượng Java → JSON
//Spring Boot sử dụng thư viện Jackson.
//Nhưng cơ chế này chỉ hoạt động khi trả về object/list trực tiếp, ví dụ:
//List<Product>
//
//chứ không phải:
//
//String
//
//Khi trả về String, Spring xem đó là nội dung phản hồi cuối cùng và gửi nguyên chuỗi về client.