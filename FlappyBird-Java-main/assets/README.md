# Assets

Thư mục này chứa toàn bộ hình ảnh của game. Mọi ảnh là pixel-art, vẽ ở độ phân giải
gốc rồi phóng to **2 lần** khi hiển thị (`AssetManager.SCALE = 2`), nên khi vẽ asset
mới hãy vẽ ở kích thước gốc rồi để code phóng to, đừng vẽ thẳng kích thước màn hình.

## Cấu trúc

```
assets/
└── images/
    ├── background/forest.png      nền rừng 928x793, vẽ phủ kín 800x600 (neo mép dưới)
    ├── fairy/
    │   ├── fairy_blue.png         sprite sheet 256x32 = 8 khung 32x32 (cánh xanh)
    │   ├── fairy_gold.png         biến thể cánh vàng
    │   └── fairy_mint.png         biến thể cánh xanh mint
    └── obstacles/
        ├── trunk.png              thân cây 32x32, lặp dọc không seam
        ├── trunk_alt.png          biến thể vân thân (đổi qua lại để đỡ lặp hình)
        ├── trunk_alt2.png
        ├── canopy_leafy.png       tán có lá 64x48 (đặt ở đầu dưới của cột)
        ├── canopy_leafy_hang.png  tán có lá, bản treo ngược (đặt ở đầu trên)
        ├── canopy_bare.png        tán trụi lá 64x48
        ├── canopy_bare_hang.png   tán trụi lá, bản treo ngược
        ├── tree_leafy.png         cả cây 64x328 (ảnh tham khảo, dùng cho menu/trang trí)
        └── tree_bare.png          cả cây trụi lá 64x328
```

Tán cây có bản thường và bản `_hang` vì nếu lật ảnh bằng code thì hướng sáng bị
ngược (sáng từ dưới lên). Bản `_hang` được vẽ lại với ánh sáng vẫn từ trên xuống.

## Bảng màu chướng ngại vật

Nền rừng rất tối (đa số #151826 → #2a2f43), nên cây phải sáng và ngả xanh lá để
tách khỏi nền:

| Vai trò | Màu |
|---|---|
| viền | `#10221A` |
| tán tối / nền | `#1E562A` / `#36863A` |
| tán trung / sáng | `#58B24C` / `#8ED86A` |
| thân tối / nền / sáng | `#343C24` / `#546038` / `#92A062` |
| gỗ trụi lá | `#8E9E64`, sáng `#C0CE88` |

## Thêm một asset mới

1. Bỏ file vào `assets/images/<nhóm>/<tên>.png`.
2. Khai báo hằng số trong `src/game/AssetManager.java` và thêm vào mảng `REQUIRED`
   (để được nạp trước và cảnh báo nếu thiếu).
3. Lấy ảnh trong code:

```java
BufferedImage img = AssetManager.image(AssetManager.CANOPY_LEAFY);      // ảnh gốc
BufferedImage big = AssetManager.scaled(AssetManager.CANOPY_LEAFY, 2);  // đã phóng to
BufferedImage[] frames = AssetManager.frames(AssetManager.FAIRY_BLUE, 32); // cắt sheet
```

`AssetManager` tự cache theo đường dẫn nên gọi nhiều lần trong `paintComponent`
không tốn gì. Khi phóng to, code dùng nearest-neighbor để ảnh không bị nhoè.

## Đường dẫn ảnh lúc chạy

`AssetManager` tìm theo thứ tự:

1. `/assets/images/...` trong classpath — tức là trong `build/classes/assets` hoặc
   trong `dist/FlappyBird.jar`. `build.xml` có target `-post-compile` copy `assets/`
   vào `build/classes/assets` mỗi lần build.
2. `assets/images/...` trên đĩa, tính từ thư mục làm việc — dùng khi chạy thẳng từ
   NetBeans (Compile on Save không chạy target copy) hoặc chạy `java -cp build/classes`.

Nếu thiếu file, game vẫn chạy: ảnh thay thế là ô caro hồng/đen và có cảnh báo ở
`stderr`.

## Tái sinh asset cây

Cây được sinh bằng script (không vẽ tay), cần Python + Pillow:

```bash
python tools/generate_obstacles.py
```

Script ghi đè các file trong `assets/images/obstacles/` và ảnh mockup
`docs/preview/obstacles_mockup.png`. Muốn đổi màu, độ rộng thân, số nhánh... thì sửa
`tools/generate_obstacles.py` rồi chạy lại.

## Xem trước giao diện

`tools/Preview.java` render `GamePanel` ra PNG (không cần mở cửa sổ):

```bash
javac -encoding UTF-8 -cp build/classes -d build/tools tools/Preview.java
java -Djava.awt.headless=true -cp "build/classes;build/tools" Preview
```

Ảnh nằm trong `docs/preview/`: màn bắt đầu, đang chơi, game over.
