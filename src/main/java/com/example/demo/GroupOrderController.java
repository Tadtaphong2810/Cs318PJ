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

    // --- Auth System (Email Verification) ---

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String email = payload.get("email"); // รับอีเมลเพิ่ม
        
        Map<String, Object> response = new HashMap<>();
        
        if (userDb.containsKey(username)) {
            response.put("success", false);
            response.put("message", "ชื่อผู้ใช้นี้มีคนใช้แล้ว");
            return response;
        }

        // สร้างรหัส OTP 6 หลัก
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        
        // *** จำลองการส่งอีเมล (ดูรหัสที่ Console ฝั่ง Java นะครับ) ***
        System.out.println(">>> [EMAIL SIMULATION] ถึง: " + email);
        System.out.println(">>> รหัสยืนยันของคุณคือ: " + otp);
        System.out.println(">>> --------------------------------");

        // บันทึก User แต่ยังไม่ Verify
        User newUser = new User(username, password, email, otp);
        userDb.put(username, newUser);

        response.put("success", true);
        response.put("message", "กรุณาเช็ครหัสยืนยันที่ Console Server");
        return response;
    }

    // [New API] ยืนยันรหัส OTP
    @PostMapping("/verify")
    public Map<String, Object> verifyEmail(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String code = payload.get("code");
        
        Map<String, Object> response = new HashMap<>();
        User user = userDb.get(username);

        if (user != null && user.verificationCode.equals(code)) {
            user.isVerified = true; // ยืนยันสำเร็จ!
            response.put("success", true);
            response.put("message", "ยืนยันสำเร็จ เข้าสู่ระบบได้เลย");
        } else {
            response.put("success", false);
            response.put("message", "รหัสยืนยันไม่ถูกต้อง");
        }
        return response;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        
        Map<String, Object> response = new HashMap<>();
        User user = userDb.get(username);
        
        if (user != null && user.password.equals(password)) {
            if (!user.isVerified) {
                response.put("success", false);
                response.put("message", "กรุณายืนยันอีเมลก่อนใช้งาน");
                response.put("needVerify", true); // บอกหน้าเว็บว่าต้องเด้งหน้า Verify
            } else {
                response.put("success", true);
                response.put("username", username);
            }
        } else {
            response.put("success", false);
            response.put("message", "ชื่อหรือรหัสผ่านผิด");
        }
        return response;
    }

    // --- Room System ---

    @PostMapping("/create-room")
    public Room createRoom(@RequestBody Map<String, String> payload) {
        String roomId = String.valueOf(new Random().nextInt(9000) + 1000);
        String owner = payload.get("username");
        String roomName = payload.get("roomName"); // รับชื่อห้อง
        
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
        String verificationCode;
        boolean isVerified = false;

        public User(String username, String password, String email, String verificationCode) {
            this.username = username;
            this.password = password;
            this.email = email;
            this.verificationCode = verificationCode;
        }
    }

    static class Room {
        public String roomId;
        public String roomName; // ชื่อห้อง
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