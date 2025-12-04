package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GroupOrderController {

    private static final Map<String, Room> roomDb = new ConcurrentHashMap<>();

    // 1. สร้างห้อง
    @PostMapping("/create-room")
    public Room createRoom(@RequestBody Map<String, String> payload) {
        String roomId = String.valueOf(new Random().nextInt(9000) + 1000);
        Room room = new Room(roomId, payload.get("hostName"));
        roomDb.put(roomId, room);
        return room;
    }

    // 2. ดูข้อมูลห้อง
    @GetMapping("/rooms/{roomId}")
    public Room getRoom(@PathVariable String roomId) {
        return roomDb.get(roomId);
    }

    // 3. สั่งของ
    @PostMapping("/rooms/{roomId}/orders")
    public Room addOrder(@PathVariable String roomId, @RequestBody OrderItem item) {
        Room room = roomDb.get(roomId);
        if (room != null && "OPEN".equals(room.status)) {
            item.orderId = UUID.randomUUID().toString();
            room.orders.add(item);
        }
        return room;
    }

    // 4. ลบออเดอร์
    @DeleteMapping("/rooms/{roomId}/orders/{orderId}")
    public Room deleteOrder(@PathVariable String roomId, @PathVariable String orderId) {
        Room room = roomDb.get(roomId);
        if (room != null && "OPEN".equals(room.status)) {
            room.orders.removeIf(order -> order.orderId.equals(orderId));
        }
        return room;
    }

    // 5. ปิดห้อง + รับค่าคำนวณบิล (ตัด PromptPay ออกแล้ว)
    @PostMapping("/rooms/{roomId}/compile")
    public Room compileOrder(@PathVariable String roomId, @RequestBody Map<String, Object> payload) {
        Room room = roomDb.get(roomId);
        if (room != null) {
            room.status = "LOCKED";
            if (payload.containsKey("deliveryFee")) {
                room.deliveryFee = Double.parseDouble(payload.get("deliveryFee").toString());
            }
            if (payload.containsKey("discount")) {
                room.discount = Double.parseDouble(payload.get("discount").toString());
            }
        }
        return room;
    }

    // --- Models ---
    static class Room {
        public String roomId;
        public String hostName;
        public String status = "OPEN";
        
        public double deliveryFee = 0;
        public double discount = 0;
        // ตัด promptPayId ออกแล้ว

        public List<OrderItem> orders = new CopyOnWriteArrayList<>();

        public Room(String roomId, String hostName) {
            this.roomId = roomId;
            this.hostName = hostName;
        }
    }

    static class OrderItem {
        public String orderId;
        public String guestName;
        public String menuName;
        public int price;
    }
}