# Phân tích cấu trúc và hướng dẫn giải nhanh Đề minh họa (Mã đề 105)

Nguồn đối chiếu: `Đề mẫu-Đề minh họa thi kết thúc học phần môn XSTK.pdf` và `Đáp án-Đề minh họa thi kết thúc học phần môn XSTK.pdf` (Bộ môn Toán, Khoa Cơ bản 1, PTIT; 30 câu / 60 phút, không sử dụng tài liệu).
Tài liệu liên quan: [Bảng công thức tra nhanh](./Cong_Thuc_Can_Nho_XSTK.md) và [Ôn tập chi tiết 7 chương](./On_Tap_Chi_Tiet_7_Chuong_XSTK.md).

## 1. Ma trận phân bổ 30 câu hỏi theo 7 chương

| Chương | Câu trong Đề 105 | Số câu | Tỷ trọng | Dạng bài cốt lõi xuất hiện |
| :--- | :--- | :---: | :---: | :--- |
| Chương 1: Biến cố và Xác suất | Câu 1 đến 8 | 8 | 26,7% | Tổ hợp không hoàn lại, biến cố đối "ít nhất 1", công thức cộng và De Morgan, hệ đầy đủ và xung khắc, nhân nối tiếp, điều kiện/Bayes 3 phép thử độc lập |
| Chương 2 và 3: BNN 1 chiều và Phân bố | Câu 9 đến 15 | 7 | 23,3% | $E(X), D(X)$ bảng rời rạc, tìm $k$ của $f(x)$, $P(a < X < b)$, Poisson $P(X > 2)$, tính $E(X)$ và $P(X < c)$ liên tục |
| Chương 4: BNN 2 chiều | Câu 16 đến 21 | 6 | 20,0% | Lý thuyết $f_X(x)$, $P(X+Y < 1)$, tìm $a/k/p$ từ tổng bảng bằng 1, tính $D(X)$ từ bảng 2 chiều, $E(X)$ liên tục 2 chiều, kiểm tra độc lập |
| Chương 5: Lý thuyết mẫu | Câu 22 đến 24 | 3 | 10,0% | Trung bình mẫu $\bar{x}$ (tần số và ghép lớp), phương sai mẫu hiệu chỉnh $s^2$ (chia $n - 1$) |
| Chương 6 và 7: Ước lượng và Kiểm định | Câu 25 đến 30 | 6 | 20,0% | Đặt cặp $H_0, H_1$ cho tỷ lệ $p$, miền bác bỏ 1 phía, 3 câu đọc ngược tâm từ KTC, tính KTC 95% cho tỷ lệ $p$ |
| Tổng cộng | Câu 1 đến 30 | 30 | 100% | Trung bình 2 phút mỗi câu |

### Chiến lược phân bổ thời gian 60 phút

1. Nhóm làm nhanh trong 5 đến 15 giây (làm trước, 13 câu): Câu 2, 4, 5, 6, 10, 12, 15, 16, 25, 26, 27, 28, 29. Xử lý xong nhóm này trong khoảng 5 đến 8 phút đầu.
2. Nhóm bấm máy Casio `STAT` (6 câu): Câu 9, 13, 22, 23, 24, 30. Nhập thẳng vào máy tính để tránh cộng tay nhầm.
3. Nhóm tích phân, bảng 2 chiều và Bayes (11 câu còn lại): Dành toàn bộ quỹ thời gian dư (khoảng 35 đến 40 phút) để giải kỹ và dò lại đáp án.

## 2. Hướng dẫn giải nhanh và đối chiếu đáp án 30 câu (Mã đề 105)

### Phần I: Chương 1 (Câu 1 đến Câu 8)

#### Câu 1
**Đề bài:** Một hộp đựng 15 quả bóng bàn trong đó có 7 quả màu trắng và 8 quả màu hồng. Rút ngẫu nhiên cùng lúc 3 quả. Xác suất để trong 3 quả lấy ra có đúng 2 quả màu hồng là:
- A. $0{,}639$ | B. $0{,}431$ | C. $0{,}369$ | D. $0{,}231$

**Đáp án: B ($0{,}431$)**
- Chọn 2 quả màu hồng từ 8 quả và 1 quả màu trắng từ 7 quả, chia cho tổng số cách rút 3 quả từ 15 quả:
  $$P = \frac{C_8^2 \cdot C_7^1}{C_{15}^3} = \frac{28 \cdot 7}{455} = \frac{196}{455} \approx 0{,}4308 \approx 0{,}431$$

#### Câu 2
**Đề bài:** Cho hai biến cố $A, B$ có $P(A) = 0{,}5$; $P(B) = 0{,}4$; $P(A \cap B) = 0{,}25$. Khẳng định nào sau đây đúng?
- A. $P(A \cup B) = 0{,}65$ | B. $P(A \cup B) = 0{,}9$ | C. $P(A \cup B) = 0{,}25$ | D. $P(A \cup B) = 0{,}85$

**Đáp án: A ($0{,}65$)**
- Áp dụng công thức cộng xác suất:
  $$P(A \cup B) = P(A) + P(B) - P(A \cap B) = 0{,}5 + 0{,}4 - 0{,}25 = 0{,}65$$

#### Câu 3
**Đề bài:** Một lô hàng gồm 6 sản phẩm loại I và 4 sản phẩm loại II. Lấy ngẫu nhiên 3 sản phẩm, xác suất để lấy được ít nhất 1 sản phẩm loại II là:
- A. $\frac{1}{6}$ | B. $\frac{8}{9}$ | C. $\frac{16}{19}$ | D. $\frac{5}{6}$

**Đáp án: D ($\frac{5}{6}$)**
- Dùng biến cố đối là không có sản phẩm loại II nào (cả 3 đều thuộc 6 sản phẩm loại I):
  $$P = 1 - \frac{C_6^3}{C_{10}^3} = 1 - \frac{20}{120} = \frac{5}{6}$$

#### Câu 4
**Đề bài:** Kiểm tra 4 sản phẩm được chọn ngẫu nhiên từ một lô hàng gồm 12 sản phẩm tốt và 8 sản phẩm xấu. Gọi $A, B, C, D$ lần lượt là biến cố có 1, 2, 3, 4 sản phẩm tốt trong 4 sản phẩm được kiểm tra. Khẳng định nào dưới đây đúng?
- A. $A, B, C, D$ là hệ đầy đủ các biến cố.
- B. $A, B, C, D$ là các biến cố không xung khắc.
- C. $A, B, C, D$ là các biến cố độc lập.
- D. $A, B, C, D$ là các biến cố xung khắc.

**Đáp án: D ($A, B, C, D$ là các biến cố xung khắc)**
- Lưu ý bẫy: Số sản phẩm tốt trong 4 sản phẩm lấy ra có thể là $0, 1, 2, 3, 4$ (vì có tới 8 sản phẩm xấu nên hoàn toàn có thể bốc trúng cả 4 xấu). Do thiếu trường hợp 0 sản phẩm tốt nên $\{A, B, C, D\}$ không phải hệ đầy đủ, mà chỉ đôi một xung khắc.

#### Câu 5
**Đề bài:** Giả sử $P(A) = 0{,}55$; $P(B) = 0{,}4$ và $P(A \cap B) = 0{,}2$. Khẳng định nào sau đây **không đúng**?
- A. $P(A \cup B) = 0{,}75$ | B. $P(\bar{B}) = 0{,}6$ | C. $P(A \mid B) = 0{,}5$ | D. $P(\bar{A} \cap \bar{B}) = 0{,}2$

**Đáp án: D ($P(\bar{A} \cap \bar{B}) = 0{,}2$ là sai)**
- Kiểm tra từng phương án:
  - $P(A \cup B) = 0{,}55 + 0{,}4 - 0{,}2 = 0{,}75$ (A đúng).
  - $P(\bar{B}) = 1 - 0{,}4 = 0{,}6$ (B đúng).
  - $P(A \mid B) = \frac{0{,}2}{0{,}4} = 0{,}5$ (C đúng).
  - Theo luật De Morgan: $P(\bar{A} \cap \bar{B}) = 1 - P(A \cup B) = 1 - 0{,}75 = 0{,}25 \ne 0{,}2$, nên D sai.

#### Câu 6
**Đề bài:** Một cuộc thi có 3 vòng. Vòng I lấy 80% thí sinh, vòng II lấy 50% thí sinh đã qua vòng I và vòng III lấy 30% đã qua vòng II. Xác suất để một thí sinh bị loại là:
- A. $0{,}12$ | B. $0{,}192$ | C. $0{,}88$ | D. $0{,}32$

**Đáp án: C ($0{,}88$)**
- Xác suất qua cả 3 vòng là $0{,}8 \cdot 0{,}5 \cdot 0{,}3 = 0{,}12$.
- Xác suất bị loại là $1 - 0{,}12 = 0{,}88$.

#### Câu 7
**Đề bài:** Một cầu thủ ném lần lượt 3 quả bóng vào rổ một cách độc lập với xác suất vào rổ tương ứng là $0{,}7$; $0{,}8$ và $0{,}9$. Biết rằng có 2 quả bóng vào rổ, xác suất để trong đó có quả bóng thứ hai là:
- A. $0{,}5437$ | B. $0{,}547$ | C. $0{,}3165$ | D. $0{,}6834$

**Đáp án: D ($0{,}6834$)**
- Gọi $p_1 = 0{,}7$, $p_2 = 0{,}8$, $p_3 = 0{,}9$. Liệt kê các trường hợp đúng 2 quả vào rổ:
  - Quả 1 và 2 vào (quả 3 trượt): $0{,}7 \cdot 0{,}8 \cdot 0{,}1 = 0{,}056$.
  - Quả 2 và 3 vào (quả 1 trượt): $0{,}3 \cdot 0{,}8 \cdot 0{,}9 = 0{,}216$.
  - Quả 1 và 3 vào (quả 2 trượt): $0{,}7 \cdot 0{,}2 \cdot 0{,}9 = 0{,}126$.
- Xác suất có quả thứ hai biết có đúng 2 quả vào rổ:
  $$P = \frac{0{,}056 + 0{,}216}{0{,}056 + 0{,}216 + 0{,}126} = \frac{0{,}272}{0{,}398} \approx 0{,}6834$$

#### Câu 8
**Đề bài:** Ba xạ thủ A, B và C cùng bắn vào một mục tiêu độc lập với nhau. Xác suất bắn trúng của xạ thủ A, B và C tương ứng là $0{,}7$; $0{,}6$ và $0{,}8$. Biết rằng có đúng 1 xạ thủ bắn trúng, xác suất để đó là xạ thủ C là:
- A. $0{,}489$ | B. $0{,}511$ | C. $0{,}298$ | D. $0{,}124$

**Đáp án: B ($0{,}511$)**
- Các trường hợp đúng 1 xạ thủ bắn trúng ($p_A = 0{,}7$, $p_B = 0{,}6$, $p_C = 0{,}8$):
  - Chỉ A trúng: $0{,}7 \cdot 0{,}4 \cdot 0{,}2 = 0{,}056$.
  - Chỉ B trúng: $0{,}3 \cdot 0{,}6 \cdot 0{,}2 = 0{,}036$.
  - Chỉ C trúng: $0{,}3 \cdot 0{,}4 \cdot 0{,}8 = 0{,}096$.
- Xác suất người bắn trúng là xạ thủ C:
  $$P = \frac{0{,}096}{0{,}056 + 0{,}036 + 0{,}096} = \frac{0{,}096}{0{,}188} \approx 0{,}5106 \approx 0{,}511$$

### Phần II: Chương 2 và Chương 3 (Câu 9 đến Câu 15)

#### Câu 9
**Đề bài:** Cho biến ngẫu nhiên $X$ có bảng phân bố xác suất như sau:

| $X$ | 0 | 1 | 2 | 3 | 4 | 5 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| $P$ | 0,1 | 0,2 | 0,25 | 0,35 | 0,08 | 0,02 |

Khẳng định nào dưới đây đúng?
- A. $E(X) = 1{,}72$ | B. $E(X) = 2$ | C. $E(X) = 2{,}17$ | D. $E(X) = 2{,}1$

**Đáp án: C ($E(X) = 2{,}17$)**
- Tính kỳ vọng:
  $$E(X) = 0(0{,}1) + 1(0{,}2) + 2(0{,}25) + 3(0{,}35) + 4(0{,}08) + 5(0{,}02) = 2{,}17$$

#### Câu 10
**Đề bài:** Cho biến ngẫu nhiên $X$ có hàm mật độ xác suất $f_X(x) = kx$ nếu $0 \le x \le 1$, và $f_X(x) = 0$ với $x$ còn lại (với $k$ là một hằng số). Khẳng định nào dưới đây đúng?
- A. $k = 2$ | B. $k = 0{,}2$ | C. $k = 1$ | D. $k = 0{,}1$

**Đáp án: A ($k = 2$)**
- Dùng điều kiện chuẩn hóa $\int_{-\infty}^{+\infty} f_X(x)\,dx = 1$:
  $$\int_0^1 kx\,dx = \left.\frac{kx^2}{2}\right|_0^1 = \frac{k}{2} = 1 \implies k = 2$$

#### Câu 11
**Đề bài:** Số cuộc gọi đến tổng đài trong khoảng thời gian 15 phút bất kỳ là một biến ngẫu nhiên $X$ có phân bố Poisson tham số $\lambda = 3$. Xác suất để có hơn hai cuộc gọi đến trong khoảng thời gian 15 phút bằng:
- A. $\frac{17}{2}e^{-3}$ | B. $5e^{-3} - 1$ | C. $1 - 5e^{-3}$ | D. $1 - \frac{17}{2}e^{-3}$

**Đáp án: D ($1 - \frac{17}{2}e^{-3}$)**
- Vì $X \sim P(3)$ nên $P(X = k) = e^{-3}\frac{3^k}{k!}$. "Hơn hai cuộc gọi" là $X > 2$ (tức $X \ge 3$), lấy biến cố đối:
  $$P(X > 2) = 1 - \left[P(X = 0) + P(X = 1) + P(X = 2)\right] = 1 - e^{-3}\!\left(1 + 3 + \frac{9}{2}\right) = 1 - \frac{17}{2}e^{-3}$$

#### Câu 12
**Đề bài:** Cho biến ngẫu nhiên rời rạc $X$ có bảng phân bố xác suất:

| $X$ | $-4$ | $2$ | $3$ | $4$ |
| :---: | :---: | :---: | :---: | :---: |
| $P$ | $0{,}3$ | $0{,}4$ | $0{,}2$ | $k$ |

Xác suất $P(1 < X < 4)$ bằng:
- A. $0{,}8$ | B. $0{,}6$ | C. $0{,}7$ | D. $0{,}9$

**Đáp án: B ($0{,}6$)**
- Mẹo 3 giây: Điều kiện $1 < X < 4$ chỉ lấy $X = 2$ và $X = 3$ (không lấy $X = 4$ nên không cần tìm $k$):
  $$P(1 < X < 4) = P(X = 2) + P(X = 3) = 0{,}4 + 0{,}2 = 0{,}6$$

#### Câu 13
**Đề bài:** Cho biến ngẫu nhiên $X$ có bảng phân bố xác suất như sau:

| $X$ | 0 | 1 | 2 | 3 | 4 | 5 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| $P$ | 0,1 | 0,3 | 0,25 | 0,25 | 0,08 | 0,02 |

Khẳng định nào dưới đây đúng?
- A. $D(X) = 1{,}82$ | B. $D(X) = 1{,}75$ | C. $D(X) = 1{,}4491$ | D. $D(X) = 4{,}88$

**Đáp án: C ($D(X) = 1{,}4491$)**
- Tính $E(X) = 0(0{,}1) + 1(0{,}3) + 2(0{,}25) + 3(0{,}25) + 4(0{,}08) + 5(0{,}02) = 1{,}97$.
- Tính $E(X^2) = 0(0{,}1) + 1(0{,}3) + 4(0{,}25) + 9(0{,}25) + 16(0{,}08) + 25(0{,}02) = 5{,}33$.
- Phương sai: $D(X) = 5{,}33 - 1{,}97^2 = 5{,}33 - 3{,}8809 = 1{,}4491$.
- Mẹo Casio: nhập bảng $X, P$ vào `1-Var Stats` (bật `FREQ`) rồi đọc $\sigma_x^2$ (với bảng phân bố xác suất có tổng $\sum P = 1$ thì đọc $\sigma_x^2$, không đọc $s_x^2$).

#### Câu 14
**Đề bài:** Cho biến ngẫu nhiên liên tục $X$ có hàm mật độ xác suất $f(x) = k(30 - x)$ khi $0 \le x \le 30$, và $f(x) = 0$ khi $x \notin [0; 30]$. Kỳ vọng $E(X)$ bằng:
- A. $15$ | B. $12$ | C. $11$ | D. $10$

**Đáp án: D ($10$)**
- Bước 1, tìm $k$: $\int_0^{30} k(30 - x)\,dx = k\left[30x - \frac{x^2}{2}\right]_0^{30} = 450k = 1 \implies k = \frac{1}{450}$.
- Bước 2, tính kỳ vọng:
  $$E(X) = \frac{1}{450}\int_0^{30} x(30 - x)\,dx = \frac{1}{450}\left[15x^2 - \frac{x^3}{3}\right]_0^{30} = \frac{4500}{450} = 10$$
- Mẹo trực giác: đồ thị $f(x)$ là tam giác vuông trên $[0; 30]$ có đỉnh góc nhọn ở 30, trọng tâm tam giác nằm tại $x = \frac{0 + 0 + 30}{3} = 10$.

#### Câu 15
**Đề bài:** Cho biến ngẫu nhiên liên tục $X$ có hàm mật độ xác suất $f(x) = \frac{3}{4}(x - 2)(4 - x)$ khi $2 \le x \le 4$, và $f(x) = 0$ khi $x \notin [2; 4]$. Xác suất $P(X < 3)$ bằng:
- A. $\frac{1}{2}$ | B. $\frac{2}{3}$ | C. $\frac{1}{4}$ | D. $\frac{1}{3}$

**Đáp án: A ($\frac{1}{2}$)**
- Mẹo 3 giây: đồ thị $f(x) = \frac{3}{4}(x - 2)(4 - x)$ trên đoạn $[2; 4]$ là parabol đối xứng hoàn toàn qua $x = 3$, nên phần diện tích bên trái $x = 3$ đúng bằng một nửa: $P(X < 3) = \frac{1}{2}$.

### Phần III: Chương 4 (Câu 16 đến Câu 21)

#### Câu 16
**Đề bài:** Cho vectơ ngẫu nhiên liên tục $(X, Y)$ có hàm mật độ xác suất $f_{X,Y}(x, y)$. Gọi $f_X(x)$ là hàm mật độ xác suất của $X$. Khẳng định nào dưới đây đúng?
- A. $f_X(x) = \int_0^{+\infty} f_{X,Y}(x, y)\,dy$
- B. $\lim_{y \to +\infty} f_{X,Y}(x, y) = f_X(x), \forall x \in \mathbb{R}$
- C. $f_X(x) = \int_{-\infty}^{+\infty} f_{X,Y}(x, y)\,dy$
- D. $f(x, y) \ge 0, \forall (x, y) \in \mathbb{R}^2$ và $\int_{-\infty}^{+\infty}\int_{-\infty}^{+\infty} f(x, y)\,dx\,dy = +\infty$

**Đáp án: C ($f_X(x) = \int_{-\infty}^{+\infty} f_{X,Y}(x, y)\,dy$)**
- Đúng theo định nghĩa hàm mật độ biên của $X$ (A sai cận dưới bằng 0; D sai vì tích phân kép phải bằng 1 chứ không phải $+\infty$).

#### Câu 17
**Đề bài:** Cho biến ngẫu nhiên rời rạc 2 chiều $(X, Y)$ có bảng phân bố xác suất:

| $X \setminus Y$ | $-1$ | $0$ | $1$ |
| :---: | :---: | :---: | :---: |
| $0$ | $0{,}04$ | $0{,}08$ | $0{,}08$ |
| $1$ | $0{,}1$ | $0{,}2$ | $0{,}2$ |
| $2$ | $0{,}06$ | $0{,}12$ | $0{,}12$ |

Xác suất $P(X + Y < 1)$ bằng:
- A. $0{,}22$ | B. $0{,}55$ | C. $0{,}56$ | D. $0{,}57$

**Đáp án: A ($0{,}22$)**
- Các cặp $(X, Y)$ thỏa mãn $X + Y < 1$ gồm $(0, -1)$, $(0, 0)$ và $(1, -1)$:
  $$P(X + Y < 1) = 0{,}04 + 0{,}08 + 0{,}1 = 0{,}22$$

#### Câu 18
**Đề bài:** Cho biến ngẫu nhiên rời rạc 2 chiều $(X, Y)$ có bảng phân bố xác suất:

| $X \setminus Y$ | $-1$ | $0$ | $1$ |
| :---: | :---: | :---: | :---: |
| $0$ | $2a$ | $0{,}08$ | $4a$ |
| $1$ | $0{,}1$ | $0{,}2$ | $0{,}2$ |
| $2$ | $0{,}06$ | $6a$ | $0{,}12$ |

Xác suất $P(X + Y = 2)$ bằng:
- A. $0{,}31$ | B. $0{,}32$ | C. $0{,}34$ | D. $0{,}33$

**Đáp án: B ($0{,}32$)**
- Tổng toàn bảng bằng 1: $12a + (0{,}08 + 0{,}1 + 0{,}2 + 0{,}2 + 0{,}06 + 0{,}12) = 12a + 0{,}76 = 1 \implies a = 0{,}02$.
- Các cặp thỏa $X + Y = 2$ là $(1, 1)$ và $(2, 0)$:
  $$P(X + Y = 2) = 0{,}2 + 6a = 0{,}2 + 0{,}12 = 0{,}32$$

#### Câu 19
**Đề bài:** Cho biến ngẫu nhiên rời rạc 2 chiều $(X, Y)$ có bảng phân bố xác suất:

| $X \setminus Y$ | $0$ | $2$ | $3$ | $5$ |
| :---: | :---: | :---: | :---: | :---: |
| $-2$ | $0{,}1$ | $0{,}15$ | $0{,}1$ | $0$ |
| $1$ | $5k$ | $3k$ | $0{,}05$ | $0{,}07$ |
| $4$ | $0$ | $2k$ | $0$ | $0{,}13$ |

Tính phương sai $D(X)$.
- A. $D(X) = 5{,}6$ | B. $D(X) = 4{,}8636$ | C. $D(X) = 3{,}1275$ | D. $D(X) = 9{,}9$

**Đáp án: B ($D(X) = 4{,}8636$)**
- Tổng toàn bảng bằng 1: $10k + 0{,}6 = 1 \implies k = 0{,}04$.
- Cộng theo từng hàng để lấy phân bố biên của $X$:
  - $P(X = -2) = 0{,}1 + 0{,}15 + 0{,}1 = 0{,}35$.
  - $P(X = 1) = 8k + 0{,}05 + 0{,}07 = 0{,}32 + 0{,}12 = 0{,}44$.
  - $P(X = 4) = 2k + 0{,}13 = 0{,}08 + 0{,}13 = 0{,}21$.
- Tính $E(X) = -2(0{,}35) + 1(0{,}44) + 4(0{,}21) = 0{,}58$ và $E(X^2) = 4(0{,}35) + 1(0{,}44) + 16(0{,}21) = 5{,}20$.
- Phương sai: $D(X) = 5{,}20 - 0{,}58^2 = 5{,}20 - 0{,}3364 = 4{,}8636$.

#### Câu 20
**Đề bài:** Cho vectơ ngẫu nhiên liên tục 2 chiều $(X, Y)$ có hàm mật độ xác suất $f(x, y) = \frac{3}{2}x^2 y$ khi $0 \le x \le 1$, $0 \le y \le 2$, và $f(x, y) = 0$ khi khác. Kỳ vọng $E(X)$ bằng:
- A. $\frac{2}{3}$ | B. $\frac{1}{2}$ | C. $\frac{3}{4}$ | D. $\frac{3}{5}$

**Đáp án: C ($\frac{3}{4}$)**
- Tìm hàm mật độ biên của $X$ trên $[0; 1]$:
  $$f_X(x) = \int_0^2 \frac{3}{2}x^2 y\,dy = \frac{3}{2}x^2 \cdot \left.\frac{y^2}{2}\right|_0^2 = 3x^2$$
- Tính kỳ vọng:
  $$E(X) = \int_0^1 x \cdot 3x^2\,dx = \left.\frac{3x^4}{4}\right|_0^1 = \frac{3}{4}$$

#### Câu 21
**Đề bài:** Cho $X, Y$ là hai biến ngẫu nhiên rời rạc có bảng phân bố xác suất đồng thời:

| $X \setminus Y$ | $1$ | $2$ | $3$ |
| :---: | :---: | :---: | :---: |
| $1$ | $0{,}2$ | $0{,}25$ | $0{,}05$ |
| $2$ | $0{,}25$ | $p$ | $0{,}1$ |

Khẳng định nào dưới đây đúng?
- A. $X, Y$ là hai biến ngẫu nhiên độc lập.
- B. $P(X < Y) = 0{,}4$.
- C. $P(X = Y) = 0{,}2$.
- D. $P(X + Y = 4) = 0{,}25$.

**Đáp án: B ($P(X < Y) = 0{,}4$)**
- Tìm $p = 1 - (0{,}2 + 0{,}25 + 0{,}05 + 0{,}25 + 0{,}1) = 0{,}15$.
- Kiểm tra B: $P(X < Y) = P(1, 2) + P(1, 3) + P(2, 3) = 0{,}25 + 0{,}05 + 0{,}1 = 0{,}4$, suy ra B đúng.
- Loại trừ các câu còn lại: $p_X(1) = 0{,}5$, $p_Y(1) = 0{,}45 \implies p_X(1)p_Y(1) = 0{,}225 \ne 0{,}2$ nên A sai; $P(X = Y) = 0{,}2 + 0{,}15 = 0{,}35$ nên C sai; $P(X + Y = 4) = 0{,}05 + 0{,}15 = 0{,}2$ nên D sai.

### Phần IV: Chương 5 (Câu 22 đến Câu 24)

#### Câu 22
**Đề bài:** Hãy tính giá trị trung bình mẫu $\bar{x}$ của mẫu cụ thể có bảng phân bố sau:

| Kích thước (cm) | 8 | 9 | 10 | 12 |
| :---: | :---: | :---: | :---: | :---: |
| Số sản phẩm | 2 | 2 | 3 | 1 |

Khẳng định nào dưới đây đúng?
- A. $\bar{x} = 9{,}5$ | B. $\bar{x} = 10{,}5$ | C. $\bar{x} = 10$ | D. $\bar{x} = 9$

**Đáp án: A ($\bar{x} = 9{,}5$)**
- Tính trực tiếp:
  $$\bar{x} = \frac{8 \cdot 2 + 9 \cdot 2 + 10 \cdot 3 + 12 \cdot 1}{2 + 2 + 3 + 1} = \frac{76}{8} = 9{,}5$$

#### Câu 23
**Đề bài:** Cho bảng phân bố ghép lớp sau:

| Khoảng | 59-62 | 62-65 | 65-68 | 68-71 | 71-74 |
| :---: | :---: | :---: | :---: | :---: | :---: |
| Tần số | 5 | 18 | 42 | 27 | 8 |

Tính giá trị trung bình mẫu $\bar{x}$. Khẳng định nào sau đây đúng?
- A. $\bar{x} = 65{,}78$ | B. $\bar{x} = 65{,}98$ | C. $\bar{x} = 67{,}08$ | D. $\bar{x} = 66{,}95$

**Đáp án: D ($\bar{x} = 66{,}95$)**
- Lấy trung điểm mỗi khoảng làm đại diện: $60{,}5;\; 63{,}5;\; 66{,}5;\; 69{,}5;\; 72{,}5$ với tổng tần số $n = 5 + 18 + 42 + 27 + 8 = 100$:
  $$\bar{x} = \frac{60{,}5(5) + 63{,}5(18) + 66{,}5(42) + 69{,}5(27) + 72{,}5(8)}{100} = \frac{6695}{100} = 66{,}95$$

#### Câu 24
**Đề bài:** Hãy tính giá trị phương sai mẫu $s^2$ của mẫu cụ thể có bảng phân bố tần số thực nghiệm sau:

| $x_i$ | 21 | 24 | 25 | 26 | 28 | 32 | 34 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| $r_i$ | 10 | 20 | 30 | 15 | 10 | 10 | 5 |

Khẳng định nào sau đây đúng?
- A. $s^2 = 11{,}09$ | B. $s^2 = 10{,}909$ | C. $s^2 = 11{,}12$ | D. $s^2 = 10{,}01$

**Đáp án: B ($s^2 = 10{,}909$)**
- Nhập bảng vào Casio `1-Var Stats` (bật cột `FREQ`) được $n = 100$, $\bar{x} = 26$, $\sum r_i(x_i - 26)^2 = 1080$.
- Theo quy ước đề thi PTIT, phương sai mẫu $s^2$ là bản hiệu chỉnh chia cho $n - 1 = 99$ (trên Casio đọc $s_x^2$):
  $$s^2 = \frac{1080}{99} \approx 10{,}9091 \approx 10{,}909$$

### Phần V: Chương 6 và Chương 7 (Câu 25 đến Câu 30)

#### Câu 25
**Đề bài:** Tỷ lệ phế phẩm do một máy tự động sản xuất là 6%. Kiểm tra ngẫu nhiên 300 sản phẩm thấy có 26 sản phẩm là phế phẩm. Từ đó có ý kiến cho rằng tỷ lệ phế phẩm do máy đó sản xuất có chiều hướng tăng lên. Khi đó cặp giả thiết thống kê là:
- A. $H_0: p = 0{,}06;\; H_1: p > 0{,}06$
- B. $H_0: p = 0{,}6;\; H_1: p > 0{,}6$
- C. $H_0: p = 0{,}06;\; H_1: p \ne 0{,}06$
- D. $H_0: p = 0{,}06;\; H_1: p > \frac{26}{300}$

**Đáp án: A ($H_0: p = 0{,}06;\; H_1: p > 0{,}06$)**
- Đổi $6\% = 0{,}06$ (loại B vì $0{,}6 = 60\%$), cụm "có chiều hướng tăng lên" chọn dấu $>$ (loại C), và không bao giờ đưa tỷ lệ mẫu $26/300$ vào $H_1$ (loại D).

#### Câu 26
**Đề bài:** Khoảng tin cậy 95% cho tỷ lệ lợn đạt tiêu chuẩn của một trại chăn nuôi là $(72{,}82\%;\; 92{,}62\%)$. Tỷ lệ lợn đạt tiêu chuẩn của mẫu nghiên cứu bằng:
- A. $82\%$ | B. $17{,}78\%$ | C. $82{,}72\%$ | D. $82{,}3\%$

**Đáp án: C ($82{,}72\%$)**
- Mẹo đọc ngược 5 giây: tỷ lệ mẫu chính là trung điểm của khoảng tin cậy đối xứng:
  $$f = \frac{72{,}82\% + 92{,}62\%}{2} = 82{,}72\%$$

#### Câu 27
**Đề bài:** Xét bài toán kiểm định cặp giả thiết, đối thiết $H_0: \mu = \mu_0;\; H_1: \mu < \mu_0$, với mức ý nghĩa $\alpha$ và phương sai đã biết. Giả thiết $H_0$ bị bác bỏ nếu:
- A. $T_{qs} < -U_{\alpha/2}$ | B. $T_{qs} > U_{\alpha/2}$ | C. $T_{qs} > U_\alpha$ | D. $T_{qs} < -U_\alpha$

**Đáp án: D ($T_{qs} < -U_\alpha$)**
- Kiểm định một phía bên trái ($H_1: \mu < \mu_0$), biết phương sai $\sigma^2$, nên bác bỏ $H_0$ khi $T_{qs} < -U_\alpha$ (giữ nguyên $\alpha$, không chia đôi).

#### Câu 28
**Đề bài:** Nghiên cứu một mẫu thu được kết quả khoảng tin cậy trung bình tổng thể là $[58;\; 68{,}24]$. Trung bình của mẫu nghiên cứu là:
- A. $58$ | B. $63{,}12$ | C. $60{,}24$ | D. $10{,}24$

**Đáp án: B ($63{,}12$)**
- Mẹo đọc ngược 5 giây: lấy trung điểm hai đầu mút của khoảng tin cậy:
  $$\bar{x} = \frac{58 + 68{,}24}{2} = 63{,}12$$

#### Câu 29
**Đề bài:** Khoảng tin cậy 95% của tỷ lệ người bị bệnh viêm phổi ở một địa phương là $\left[0{,}2 - 1{,}96\sqrt{\frac{0{,}2 \cdot 0{,}8}{6600}};\; 0{,}2 + 1{,}96\sqrt{\frac{0{,}2 \cdot 0{,}8}{6600}}\right]$. Tỷ lệ người bị bệnh viêm phổi của mẫu nghiên cứu bằng:
- A. $80\%$ | B. $5\%$ | C. $20\%$ | D. $75\%$

**Đáp án: C ($20\%$)**
- Mẹo đọc ngược 3 giây: đối chiếu với công thức $\left[f - u_{\alpha/2}\sqrt{\frac{f(1-f)}{n}};\; f + u_{\alpha/2}\sqrt{\frac{f(1-f)}{n}}\right]$ đọc thẳng $f = 0{,}2 = 20\%$.

#### Câu 30
**Đề bài:** Để ước lượng tỷ lệ sản phẩm đạt chất lượng của lô hàng, người ta lấy ngẫu nhiên 400 sản phẩm từ lô hàng ra kiểm tra và nhận được 364 sản phẩm đạt yêu cầu chất lượng. Khẳng định nào sau đây về khoảng tin cậy tỷ lệ % sản phẩm đạt chất lượng của lô hàng (ký hiệu $p$) với độ tin cậy 95% là đúng?
- A. $86{,}1\% \le p \le 91{,}5\%$ | B. $87{,}3\% \le p \le 91{,}8\%$ | C. $89{,}1\% \le p \le 94{,}6\%$ | D. $88{,}2\% \le p \le 93{,}8\%$

**Đáp án: D ($88{,}2\% \le p \le 93{,}8\%$)**
- Tỷ lệ mẫu: $n = 400$, $m = 364 \implies f = \frac{364}{400} = 0{,}91 = 91\%$.
- Độ tin cậy 95% ứng với $u_{0{,}025} = 1{,}96$ (cần thuộc lòng).
- Sai số:
  $$\varepsilon = 1{,}96\sqrt{\frac{0{,}91 \cdot 0{,}09}{400}} \approx 0{,}02805 \approx 2{,}8\%$$
- Khoảng tin cậy 95%: $(91\% - 2{,}8\%;\; 91\% + 2{,}8\%) = (88{,}2\%;\; 93{,}8\%)$.
