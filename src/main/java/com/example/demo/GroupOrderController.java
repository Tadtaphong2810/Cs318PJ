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
    private static final Map<String, User> userDb = new ConcurrentHashMap<>();

    // --- Auth System (Simplified: No OTP) ---

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String email = payload.get("email"); // รับอีเมลไว้เก็บข้อมูลเฉยๆ
        
        Map<String, Object> response = new HashMap<>();
        
        if (userDb.containsKey(username)) {
            response.put("success", false);
            response.put("message", "ชื่อผู้ใช้นี้มีคนใช้แล้ว");
            return response;
        }

        // สร้าง User ใหม่และบันทึกเลย (ไม่ต้องรอ Verify)
        User newUser = new User(username, password, email);
        userDb.put(username, newUser);

        response.put("success", true);
        response.put("message", "สมัครสมาชิกสำเร็จ! เข้าสู่ระบบได้เลย");
        return response;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        
        Map<String, Object> response = new HashMap<>();
        User user = userDb.get(username);
        
        // เช็คแค่รหัสผ่านอย่างเดียว ไม่ต้องเช็ค verify แล้ว
        if (user != null && user.password.equals(password)) {
            response.put("success", true);
            response.put("username", username);
        } else {
            response.put("success", false);
            response.put("message", "ชื่อหรือรหัสผ่านผิด");
        }
        return response;
    }

    // --- Room System (เหมือนเดิม) ---

    @PostMapping("/create-room")
    public Room createRoom(@RequestBody Map<String, String> payload) {
        String roomId = String.valueOf(new Random().nextInt(9000) + 1000);
        String owner = payload.get("username");
        String roomName = payload.get("roomName");
        
        Room room = new Room(roomId, roomName, owner);
        roomDb.put(roomId, room);
        return room;
    }

    @GetMapping("/rooms/{roomId}")
    public Room getRoom(@PathVariable String roomId) {
        return roomDb.get(roomId);
    }

    @PostMapping("/rooms/{roomId}/orders")
    public Room addOrder(@PathVariable String roomId, @RequestBody OrderItem item) {
        Room room = roomDb.get(roomId);
        if (room != null && "OPEN".equals(room.status)) {
            item.orderId = UUID.randomUUID().toString();
            room.orders.add(item);
        }
        return room;
    }

    @DeleteMapping("/rooms/{roomId}/orders/{orderId}")
    public Room deleteOrder(@PathVariable String roomId, @PathVariable String orderId) {
        Room room = roomDb.get(roomId);
        if (room != null && "OPEN".equals(room.status)) {
            room.orders.removeIf(order -> order.orderId.equals(orderId));
        }
        return room;
    }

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
    static class User {
        String username;
        String password;
        String email;

        public User(String username, String password, String email) {
            this.username = username;
            this.password = password;
            this.email = email;
        }
    }

    static class Room {
        public String roomId;
        public String roomName;
        public String owner;
        public String status = "OPEN";
        public double deliveryFee = 0;
        public double discount = 0;
        public List<OrderItem> orders = new CopyOnWriteArrayList<>();

        public Room(String roomId, String roomName, String owner) {
            this.roomId = roomId;
            this.roomName = roomName;
            this.owner = owner;
        }
    }

    static class OrderItem {
        public String orderId;
        public String guestName;
        public String menuName;
        public int price;
    }
}