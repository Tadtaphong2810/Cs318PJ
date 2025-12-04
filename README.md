# 🍕 Group Order Assistant (ผู้ช่วยรวบรวมออเดอร์กลุ่ม)

ระบบ Web Application สำหรับช่วยรวบรวมรายการสั่งอาหารในกลุ่มเพื่อนหรือที่ทำงาน แก้ปัญหาความวุ่นวายในการจดออเดอร์และการคำนวณหารค่าส่ง/ส่วนลด

---

## 🛠️ Tech Stack
* **Backend:** Java (JDK 17+), Spring Boot 3
* **Frontend:** HTML5, CSS, Vanilla JavaScript (Single Page Application)
* **Database:** In-Memory (ConcurrentHashMap) - *สำหรับ Demo*
* **Tools:** Maven, Git

---

## 🚀 ขั้นตอนการติดตั้งและรันโปรแกรม (Installation)

1.  **Clone Project:**
    ```bash
    git clone [https://github.com/Tadtaphong2810/ProjectCs318.git](https://github.com/Tadtaphong2810/ProjectCs318.git)
    cd ProjectCs318
    ```

2.  **เปิดโปรเจกต์:**
    * เปิดด้วย IDE ที่รองรับ Java (เช่น IntelliJ IDEA, VS Code, Eclipse)

3.  **รันโปรแกรม (Run):**
    * ไปที่ไฟล์ `src/main/java/com/example/demo/GroupOrderApplication.java`
    * กดปุ่ม **Run**
    * รอจนกว่า Console จะขึ้นว่า `Started GroupOrderApplication in ... seconds`

4.  **ใช้งาน:**
    * เปิด Browser เข้าไปที่: `http://localhost:8080`

---

## 📝 คู่มือการใช้งาน (User Guide)

### 1. การสมัครสมาชิกและยืนยันตัวตน (Register & Verify)
เนื่องจากระบบใช้การ **จำลองส่งอีเมล (Email Simulation)** ขั้นตอนการสมัครจะเป็นดังนี้:
1.  ที่หน้าแรก กดลิงก์ **"สมัครสมาชิก"**
2.  กรอก Username, Email, และ Password ให้ครบ แล้วกด Sign Up
3.  **สำคัญ:** ระบบจะ **พิมพ์รหัส OTP 6 หลัก ออกมาที่หน้าต่าง Console** (หน้าจอดำๆ ที่รันโปรแกรม Java)
    > *ตัวอย่าง Log:* `>>> รหัสยืนยันของคุณคือ: 849201`
4.  นำรหัสนั้นมากรอกที่หน้าเว็บเพื่อยืนยันตัวตน

### 2. การสร้างห้อง (สำหรับ Host)
1.  เมื่อ Login สำเร็จ ให้กดปุ่ม **"สร้างห้องสั่งอาหาร"**
2.  ตั้งชื่อห้อง (เช่น "มื้อเที่ยงทีม A")
3.  ระบบจะพาเข้าสู่ห้อง และแสดง **Room ID (เลข 4 หลัก)**
4.  นำเลข Room ID ไปบอกเพื่อนๆ ให้เข้าร่วม

### 3. การเข้าร่วมและสั่งอาหาร (สำหรับ Guest)
1.  ผู้เข้าร่วมต้อง Login เข้าระบบก่อน
2.  กรอก **เลขห้อง 4 หลัก** ในช่อง "เข้าร่วมห้อง" แล้วกด Join
3.  กรอกชื่อเมนูและราคา แล้วกด **"ส่งออเดอร์"**
4.  *Note:* สามารถลบออเดอร์ของตัวเองได้โดยกดปุ่ม ❌ (เฉพาะตอนที่ห้องยังเปิดอยู่)

### 4. การปิดห้องและสรุปยอด (สำหรับ Host เท่านั้น)
1.  เมื่อทุกคนสั่งครบแล้ว Host จะเห็นเมนู **"จัดการบิล"** ด้านล่าง
2.  กรอก **ค่าส่ง (Delivery Fee)** และ **ส่วนลด (Discount)** (ถ้ามี)
3.  กดปุ่ม **"ปิดห้อง & สรุปยอด"**
4.  ระบบจะเปลี่ยนสถานะห้องเป็น **LOCKED** (สั่งเพิ่มไม่ได้แล้ว)
5.  หน้าจอจะแสดง **ยอดสุทธิ (Grand Total)** และยอดที่แต่ละคนต้องจ่ายจริง (หลังหารค่าส่ง/ส่วนลดแล้ว)

---

## 🏗️ ขั้นตอนการพัฒนา (Development Process)

โปรเจกต์นี้ถูกพัฒนาขึ้นตามลำดับขั้นดังนี้:

1.  **Requirement Analysis:** วิเคราะห์ปัญหาของ "เจ้าภาพ" ที่ต้องรวบรวมออเดอร์และคิดเงินที่ยุ่งยาก
2.  **API Design:** ออกแบบ RESTful API ด้วย Spring Boot
    * `POST /register`, `/login` (ระบบสมาชิก)
    * `POST /create-room`, `/orders` (ระบบสั่งของ)
    * `POST /compile` (ระบบคำนวณเงิน)
3.  **Frontend Implementation:** สร้างหน้าเว็บด้วย HTML/JS โดยใช้ `fetch` ในการยิง API ไปหา Backend และอัปเดตหน้าจอแบบ Real-time (Polling)
4.  **Logic Implementation:**
    * เพิ่ม Logic การหารค่าส่งและส่วนลดเฉลี่ยตามจำนวนคน
    * เพิ่ม Logic การป้องกันสิทธิ์ (Host vs Guest)
    * เพิ่มระบบจำลอง Email Verification

---

## 👥 สมาชิกผู้จัดทำ
1.  ทัตพงษ์ ปาลกะวงศ์ ณ อยุธยา 1670702131 เลขที่ 14
