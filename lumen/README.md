# scrcpy 5.0.1 — bản sửa cho Lumen Keys (nhánh `lumen`)

Chỉ sửa `scrcpy-server` (chạy trên điện thoại); `scrcpy.exe` giữ nguyên bản 5.0.1.

- `server/.../control/LumenText.java`, `Controller.java`:
  - Chữ không phải ASCII (UniKey đã ghép: ã ệ ư đ…) gửi thành "phím chữ Lumen" (KEYCODE_UNKNOWN, scan code `0x4C000000 | code point`) khi IME là Lumen Keys; IME khác giữ cách cũ.
  - Thiết bị uhid `scrcpy-session` (Consumer Control, không phải bàn phím chữ) suốt phiên, để Keys biết đang điều khiển từ máy tính.
- Build: `bash lumen/build-server.sh` → `F:/Project/lumen-app/keys/scrcpy-build/scrcpy-server`.

## Dùng
Gói dùng hằng ngày: `C:\Users\LENOVO\Downloads\scrcpy-win64-v5.0.1-lumen\scrcpy-lumen.cmd` (scrcpy 5.0.1 + server này; lối tắt "scrcpy 5.0.1 (Lumen)" ở Desktop và Start menu).

Chạy tay: scrcpy 5.0.1 với `--prefer-text` (không cần `-K`), trỏ tới server đã sửa. Không có `--prefer-text`, scrcpy bỏ chữ cái UniKey gửi dạng Unicode khi đang ghép từ:

```powershell
$env:SCRCPY_SERVER_PATH = 'C:\Users\LENOVO\Downloads\scrcpy-win64-v5.0.1-lumen\scrcpy-server'; scrcpy --prefer-text
```

Trong Keys: Cài đặt › Nâng cao › "Điều khiển từ máy tính" (bật mặc định). UniKey trên máy tính để bật như bình thường.
