### Phần 1 - Phân tích logic & Phát hiện bug

Dựa trên quy tắc nghiệp vụ và mã nguồn hiện tại, chúng ta có 3 lỗi logic nghiêm trọng khiến hệ thống tính sai phí:

#### 1. Lỗi tính phí cân nặng với số lẻ (`Math.floor`)
* **Quy tắc:** Mỗi kg tiếp theo (hoặc phân số của kg) tính thêm 10.000 VND. Điều này nghĩa là phần dư ra dù chỉ một chút cũng phải làm tròn lên.
    * *Ví dụ:* 1.5 kg thì 0.5 kg dư ra tính là 1 kg tiếp theo $\rightarrow$ tổng cộng 1 kg đầu + 1 kg tiếp theo = 60.000 VND.
* **Mã nguồn hiện tại:** Sử dụng `Math.floor(weightKg - 1)`.
    * Với `weightKg = 1.5`: `Math.floor(1.5 - 1) = Math.floor(0.5) = 0.0`.
    * Phí tính ra: 50.000 + 0 * 10.000 = 50.000 VND (Sai, mất hẳn phần phí của 0.5 kg lẻ).
* **Giải pháp:** Phải sử dụng `Math.ceil()` để làm tròn lên cho phần cân nặng vượt mức.

#### 2. Lỗi áp dụng sai công thức tính phí khoảng cách
* **Quy tắc:** Khoảng cách từ 10km đến dưới 50km tính thêm 5.000 VND/km.
* **Mã nguồn hiện tại:** `distanceFee = distanceKm * 5000;`.
* **Vấn đề:** Đoạn code này đang nhân toàn bộ khoảng cách với đơn giá, thay vì chỉ tính cho phần khoảng cách thuộc khung đó. Bug lớn nhất là tính trùng hoặc tính sai mốc biên.
    * *Ví dụ:* Tại mốc biên hụt `distanceKm = 49`, phí là 49 * 5000 = 245.000 VND. Khi lên `distanceKm = 50`, phí lại thành 50 * 4000 = 200.000 VND (Khoảng cách xa hơn nhưng phí lại rẻ hơn đột biến - đây là lỗi logic thiết kế).
* **Đính chính:** Thông thường, phí khoảng cách được tính trên mỗi km vượt mốc hoặc nhân toàn bộ hệ số dựa trên phân đoạn. Nhìn vào code hiện tại, hệ thống định nhân toàn bộ `distanceKm` với đơn giá của khung đó, nhưng điều kiện biên bị hổng.

#### 3. Lỗi logic tại các điểm biên khoảng cách (10km và 50km)
* **Mốc 10km:** Quy tắc bảo "Dưới 10km không tính phí", tức là $\ge 10\text{km}$ bắt đầu tính phí. Code hiện tại `if (distanceKm < 10)` là đúng.
* **Mốc 50km:** Quy tắc bảo "Từ 10km đến dưới 50km tính 5.000", "Từ 50km trở lên tính 4.000". Code hiện tại `else if (distanceKm < 50)` đã bắt đúng mốc dưới 50, và `else` (tức là $\ge 50$) tính 4.000.
* **Vấn đề:** Tuy nhiên, việc nhân trực tiếp toàn bộ `distanceKm` khiến dòng doanh thu bị gãy khúc tại mốc 50km như đã phân tích ở trên.