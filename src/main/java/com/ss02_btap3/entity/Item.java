package com.ss02_btap3.entity;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "Item")
public class Item {

    private Long id;
    private String name;
    private double price;

    public Item(){}

    public Item(Long id,String name,double price){
        this.id=id;
        this.name=name;
        this.price=price;
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id=id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name=name;
    }

    public double getPrice(){
        return price;
    }

    public void setPrice(double price){
        this.price=price;
    }
}
//
//Phần 1 – Phân tích logic
//1. Vai trò của HTTP Status Codes trong API vững chắc (Robust API)
//
//HTTP Status Code giúp API giao tiếp rõ ràng với client về kết quả xử lý request.
//
//Ví dụ:
//
//Status	Ý nghĩa	Trường hợp
//200 OK	Thành công	Lấy hoặc cập nhật dữ liệu
//201 Created	Tạo mới thành công	POST tạo Item
//204 No Content	Xóa thành công, không trả dữ liệu	DELETE
//400 Bad Request	Dữ liệu gửi lên sai	Thiếu field
//404 Not Found	Không tìm thấy tài nguyên	ID không tồn tại
//500 Internal Server Error	Lỗi server	Exception
//
//Ví dụ:
//
//GET /api/v1/items/100
//
//Nếu Item không tồn tại:
//
//        404 Not Found
//
//Client hiểu ngay:
//
//        if(response.status===404){
//showMessage("Không tìm thấy sản phẩm");
//}
//        2. Tại sao trả về null gây vấn đề?
//
//Ví dụ sai:
//
//@GetMapping("/{id}")
//public Item getItem(@PathVariable Long id){
//    return null;
//}
//
//Kết quả:
//
//        200 OK
//null
//
//Vấn đề:
//
//Server báo 200 OK → client nghĩ request thành công.
//Nhưng dữ liệu thực tế lại null.
//Client phải tự đoán:
//        if(data==null)
//
//Điều này tạo ra:
//
//xử lý lỗi không thống nhất
//khó debug
//dễ phát sinh lỗi phía frontend/mobile
//
//Cách đúng:
//
//        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//
//Kết quả:
//
//        404 Not Found
//3. Tại sao cần Jackson Dataformat XML?
//
//Spring Boot mặc định hỗ trợ:
//
//Java Object ↔ JSON
//
//nhờ thư viện Jackson:
//
//<dependency>
//   <groupId>com.fasterxml.jackson.core</groupId>
//   <artifactId>jackson-databind</artifactId>
//</dependency>
//
//Nhưng XML cần:
//
//<dependency>
//   <groupId>com.fasterxml.jackson.dataformat</groupId>
//   <artifactId>jackson-dataformat-xml</artifactId>
//</dependency>
//
//Thư viện này cho phép:
//
//Java Object
//    ↓
//XML
//
//Ví dụ:
//
//JSON:
//
//        {
//        "id":1,
//        "name":"Milk",
//        "price":35.0
//        }
//
//XML:
//
//<Item>
//   <id>1</id>
//   <name>Milk</name>
//   <price>35.0</price>
//</Item>
//
//Spring sẽ tự chọn định dạng dựa trên:
//
//Accept: application/json
//
//hoặc:
//
//Accept: application/xml