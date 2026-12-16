# Ôn tập chi tiết 7 chương Xác suất thống kê (BAS1226)

Khóa học: `BAS1226 - Xác suất thống kê` (PTIT, GV: TS. Trần Việt Anh).
Tài liệu đi kèm: [Bảng công thức tra nhanh](./Cong_Thuc_Can_Nho_XSTK.md) và [Phân tích, lời giải Đề mẫu 105](./Phan_Tich_Va_Loi_Giai_De_Mau_105.md).

## Mục lục

- [Chương 1: Biến cố ngẫu nhiên và xác suất](#chương-1-biến-cố-ngẫu-nhiên-và-xác-suất)
- [Chương 2: Biến ngẫu nhiên và quy luật phân bố xác suất](#chương-2-biến-ngẫu-nhiên-và-quy-luật-phân-bố-xác-suất)
- [Chương 3: Một số phân bố xác suất quan trọng](#chương-3-một-số-phân-bố-xác-suất-quan-trọng)
- [Chương 4: Biến ngẫu nhiên hai chiều](#chương-4-biến-ngẫu-nhiên-hai-chiều)
- [Chương 5: Cơ sở lý thuyết mẫu](#chương-5-cơ-sở-lý-thuyết-mẫu)
- [Chương 6: Ước lượng các tham số của biến ngẫu nhiên](#chương-6-ước-lượng-các-tham-số-của-biến-ngẫu-nhiên)
- [Chương 7: Kiểm định giả thiết thống kê](#chương-7-kiểm-định-giả-thiết-thống-kê)

## Chương 1: Biến cố ngẫu nhiên và xác suất

Bài giảng LMS gồm phép thử và biến cố, mối quan hệ giữa các biến cố, xác suất của biến cố và các công thức tính xác suất. Trong Đề mẫu 105, chương này chiếm 8 trên 30 câu (khoảng 26,7%).

### 1.1. Kiến thức cần nắm rõ

Không gian mẫu $\Omega$ là tập hợp tất cả kết quả có thể xảy ra của một phép thử, còn biến cố $A \subset \Omega$ là nhóm kết quả mà ta đang quan tâm.

Hai khái niệm rất dễ nhầm khi làm trắc nghiệm là xung khắc và độc lập:
- Hai biến cố xung khắc nghĩa là chúng không thể xảy ra cùng lúc ($A \cap B = \emptyset$), nên $P(AB) = 0$.
- Hai biến cố độc lập nghĩa là việc xảy ra biến cố này không làm thay đổi khả năng xảy ra biến cố kia, biểu diễn bằng $P(AB) = P(A)P(B)$.
- Nếu $P(A) > 0$ và $P(B) > 0$, hai biến cố đã xung khắc thì không thể độc lập (vì $P(AB) = 0$ còn $P(A)P(B) > 0$).

Một nhóm biến cố $\{H_1, H_2, \dots, H_n\}$ được gọi là hệ đầy đủ khi thỏa đồng thời hai điều kiện: đôi một xung khắc ($H_i \cap H_j = \emptyset$ với $i \ne j$) và hợp lại phủ kín toàn bộ không gian mẫu ($\bigcup_{i=1}^n H_i = \Omega$, tức $\sum P(H_i) = 1$). Đề thi hay gài bẫy bằng cách bỏ sót một trường hợp, chẳng hạn kiểm tra 4 sản phẩm nhưng chỉ gọi tên các biến cố có 1, 2, 3, 4 sản phẩm tốt. Vì thiếu trường hợp 0 sản phẩm tốt nên 4 biến cố đó chỉ xung khắc chứ chưa tạo thành hệ đầy đủ.

### 1.2. Bốn dạng bài hay gặp

1. Xác suất cổ điển và biến cố đối: Khi chọn không hoàn lại $n$ sản phẩm từ một lô có $M$ sản phẩm loại I và $N - M$ sản phẩm loại II, xác suất lấy được đúng $k$ sản phẩm loại I là:
   $$P = \frac{C_M^k C_{N-M}^{n-k}}{C_N^n}$$
   Nếu đề hỏi có "ít nhất 1" sản phẩm loại nào đó, cách nhanh nhất là lấy 1 trừ đi xác suất của trường hợp ngược lại (không lấy được sản phẩm nào loại đó).
2. Quy tắc cộng, De Morgan và xác suất có điều kiện: Dùng trực tiếp ba công thức $P(A \cup B) = P(A) + P(B) - P(AB)$, $P(\bar{A} \cap \bar{B}) = 1 - P(A \cup B)$ và $P(A \mid B) = \dfrac{P(AB)}{P(B)}$.
3. Quy tắc nhân nối tiếp và phép thử độc lập: Với bài thi nhiều vòng liên tiếp, xác suất vượt qua cả 3 vòng là $P(V_1)P(V_2 \mid V_1)P(V_3 \mid V_1 V_2)$, còn xác suất bị loại là 1 trừ đi số đó. Với bài có nhiều xạ thủ bắn hoặc cầu thủ ném bóng độc lập (xác suất trúng $p_1, p_2, p_3$), anh tách thành từng kịch bản cụ thể rồi cộng lại, ví dụ đúng 1 người trúng gồm ba kịch bản $A\bar{B}\bar{C}$, $\bar{A}B\bar{C}$ và $\bar{A}\bar{B}C$.
4. Công thức xác suất đầy đủ và công thức Bayes: Dùng khi một kết quả $A$ có thể sinh ra từ nhiều nguồn (nhiều tổ, nhiều máy hoặc nhiều hộp) $H_1, \dots, H_n$. Anh lập danh sách xác suất từng nguồn $P(H_i)$ và xác suất xảy ra $A$ theo từng nguồn $P(A \mid H_i)$. Khi đó:
   $$P(A) = \sum_{i=1}^n P(H_i)P(A \mid H_i), \qquad P(H_k \mid A) = \frac{P(H_k)P(A \mid H_k)}{P(A)}$$
   Hiểu nôm na, Bayes lấy phần đóng góp của nguyên nhân $H_k$ chia cho tổng mọi khả năng tạo ra kết quả $A$.

### 1.3. Ví dụ minh họa

Ví dụ 1.1 (Cổ điển và biến cố đối): Một lô hàng có 10 sản phẩm gồm 7 tốt và 3 xấu. Lấy ngẫu nhiên 3 sản phẩm.
- Xác suất lấy được đúng 2 sản phẩm tốt (kèm 1 sản phẩm xấu):
  $$P = \frac{C_7^2 \cdot C_3^1}{C_{10}^3} = \frac{21 \cdot 3}{120} = \frac{21}{40} = 0{,}525$$
- Xác suất lấy được ít nhất 1 sản phẩm xấu (lấy 1 trừ đi trường hợp cả 3 đều tốt):
  $$P = 1 - \frac{C_7^3}{C_{10}^3} = 1 - \frac{35}{120} = \frac{17}{24} \approx 0{,}7083$$

Ví dụ 1.2 (Xác suất đầy đủ và Bayes): Một nhà máy có 3 tổ chiếm 40%, 35%, 25% tổng sản lượng, với tỷ lệ sản phẩm loại I tương ứng là 90%, 85%, 80%. Lấy ngẫu nhiên 1 sản phẩm.
- Gọi $H_1, H_2, H_3$ là biến cố sản phẩm do tổ 1, 2, 3 làm ra ($P(H_1) = 0{,}4$, $P(H_2) = 0{,}35$, $P(H_3) = 0{,}25$) và $A$ là biến cố sản phẩm đạt loại I.
- Xác suất lấy được sản phẩm loại I theo công thức đầy đủ:
  $$P(A) = 0{,}4 \cdot 0{,}9 + 0{,}35 \cdot 0{,}85 + 0{,}25 \cdot 0{,}8 = 0{,}36 + 0{,}2975 + 0{,}20 = 0{,}8575$$
- Biết sản phẩm lấy ra là loại I, xác suất nó thuộc tổ 2 theo công thức Bayes:
  $$P(H_2 \mid A) = \frac{0{,}35 \cdot 0{,}85}{0{,}8575} = \frac{0{,}2975}{0{,}8575} \approx 0{,}3469$$

Ví dụ 1.3 (Điều kiện kiểu bắn bia, ném bóng độc lập): Hai người A và B cùng bắn độc lập vào bia, xác suất trúng của A là 0,6 và của B là 0,8. Biết rằng có đúng 1 người bắn trúng, tính xác suất người đó là B.
- Đúng 1 người trúng có hai khả năng: chỉ A trúng ($0{,}6 \cdot 0{,}2 = 0{,}12$) hoặc chỉ B trúng ($0{,}4 \cdot 0{,}8 = 0{,}32$).
- Tổng xác suất để đúng 1 người trúng là $0{,}12 + 0{,}32 = 0{,}44$.
- Xác suất người bắn trúng là B:
  $$P = \frac{0{,}32}{0{,}44} = \frac{8}{11} \approx 0{,}7273$$

## Chương 2: Biến ngẫu nhiên và quy luật phân bố xác suất

Bài giảng LMS gồm định nghĩa và phân loại biến ngẫu nhiên, biến ngẫu nhiên rời rạc và biến ngẫu nhiên liên tục.

### 2.1. Cách hiểu nhanh

Biến ngẫu nhiên là cách gắn một con số cụ thể vào mỗi kết quả của phép thử (ví dụ số sản phẩm lỗi, chiều cao hay thời gian chờ).

Hàm phân bố xác suất $F_X(x) = P(X \le x)$ nhận giá trị trong đoạn $[0, 1]$, luôn không giảm khi $x$ tăng, có $F_X(-\infty) = 0$, $F_X(+\infty) = 1$, và cho phép tính xác suất trên đoạn bằng $P(a < X \le b) = F_X(b) - F_X(a)$.

Hai loại biến ngẫu nhiên có cách xử lý khác nhau ở điểm sau:
- Biến ngẫu nhiên rời rạc nhận từng giá trị đếm được $x_k$ kèm xác suất $p_k$ (cho dưới dạng bảng), với $p_k \ge 0$ và $\sum p_k = 1$. Khi tính xác suất dạng $P(a < X < b)$, anh cần nhìn kỹ dấu `<` hay `≤` để không cộng thừa đầu mút.
- Biến ngẫu nhiên liên tục nhận mọi giá trị trên một khoảng số thực và được cho bằng hàm mật độ $f_X(x) \ge 0$ có $\int_{-\infty}^{+\infty} f_X(x)\,dx = 1$. Với loại này, xác suất tại đúng một điểm đơn lẻ luôn bằng 0 ($P(X = c) = 0$), nên $P(a < X < b)$ và $P(a \le X \le b)$ đều bằng $\int_a^b f_X(x)\,dx$.

Hai đặc trưng số quan trọng nhất là kỳ vọng và phương sai:
- Kỳ vọng $E(X)$ là giá trị trung bình lý thuyết (tâm của phân bố).
- Phương sai $D(X) = E(X^2) - [E(X)]^2 \ge 0$ cho biết các giá trị tản mát xa hay gần kỳ vọng; độ lệch chuẩn là $\sigma(X) = \sqrt{D(X)}$.
- Khi biến đổi tuyến tính $aX + b$, ta có $E(aX + b) = aE(X) + b$ và $D(aX + b) = a^2 D(X)$. Lý do khá trực quan: cộng thêm hằng số $b$ chỉ dịch cả tập giá trị sang trái hoặc phải nên độ phân tán giữ nguyên, còn nhân $a$ làm độ lệch tăng $|a|$ lần nên phương sai nhân $a^2$.

### 2.2. Ví dụ minh họa

Ví dụ 2.1 (Biến ngẫu nhiên rời rạc): Cho bảng phân bố xác suất của $X$:

| $X$ | $0$ | $1$ | $2$ | $3$ |
| :---: | :---: | :---: | :---: | :---: |
| $P$ | $0{,}1$ | $0{,}3$ | $0{,}4$ | $k$ |

- Tìm $k$ từ tổng xác suất bằng 1: $0{,}1 + 0{,}3 + 0{,}4 + k = 1$, suy ra $k = 0{,}2$.
- Kỳ vọng: $E(X) = 0(0{,}1) + 1(0{,}3) + 2(0{,}4) + 3(0{,}2) = 1{,}7$.
- Mômen bậc 2: $E(X^2) = 0^2(0{,}1) + 1^2(0{,}3) + 2^2(0{,}4) + 3^2(0{,}2) = 0{,}3 + 1{,}6 + 1{,}8 = 3{,}7$.
- Phương sai và độ lệch chuẩn: $D(X) = 3{,}7 - 1{,}7^2 = 3{,}7 - 2{,}89 = 0{,}81$, suy ra $\sigma(X) = 0{,}9$.
- Áp dụng biến đổi tuyến tính: $E(2X - 1) = 2(1{,}7) - 1 = 2{,}4$ và $D(2X - 1) = 2^2 \cdot 0{,}81 = 3{,}24$.

Ví dụ 2.2 (Biến ngẫu nhiên liên tục): Cho hàm mật độ $f(x) = k(2 - x)$ trên đoạn $[0; 2]$ và $f(x) = 0$ ở ngoài đoạn này.
- Tìm hằng số $k$ từ điều kiện tổng diện tích bằng 1:
  $$\int_0^2 k(2 - x)\,dx = k\left[2x - \frac{x^2}{2}\right]_0^2 = 2k = 1 \implies k = \frac{1}{2}$$
- Xác suất trên đoạn $(0{,}5;\; 1{,}5)$:
  $$P(0{,}5 < X < 1{,}5) = \frac{1}{2}\int_{0{,}5}^{1{,}5} (2 - x)\,dx = \frac{1}{2}\left[2x - \frac{x^2}{2}\right]_{0{,}5}^{1{,}5} = \frac{1}{2}(1{,}875 - 0{,}875) = 0{,}5$$
- Kỳ vọng và phương sai:
  $$E(X) = \frac{1}{2}\int_0^2 (2x - x^2)\,dx = \frac{1}{2}\left[x^2 - \frac{x^3}{3}\right]_0^2 = \frac{1}{2}\left(4 - \frac{8}{3}\right) = \frac{2}{3}$$
  $$E(X^2) = \frac{1}{2}\int_0^2 (2x^2 - x^3)\,dx = \frac{1}{2}\left[\frac{2x^3}{3} - \frac{x^4}{4}\right]_0^2 = \frac{1}{2}\left(\frac{16}{3} - 4\right) = \frac{2}{3}$$
  $$D(X) = \frac{2}{3} - \left(\frac{2}{3}\right)^2 = \frac{2}{9}$$

## Chương 3: Một số phân bố xác suất quan trọng

Bài giảng LMS gồm Nhị thức, Poisson, Đều, Chuẩn, Mũ, Khi bình phương và Student. Bảng so sánh công thức đầy đủ của cả 7 phân bố nằm ở [Bảng công thức nhanh, Chương 3](./Cong_Thuc_Can_Nho_XSTK.md#3-chương-3--bảng-tổng-hợp-7-phân-bố-xác-suất).

### 3.1. Cách đọc đề và nhận diện nhanh phân bố

1. Nhị thức $B(n, p)$: Dùng khi lặp lại $n$ phép thử độc lập, mỗi lần chỉ có hai kết quả (đạt hoặc hỏng, trúng hoặc trượt) với xác suất thành công $p$, và đề hỏi số lần thành công $X$. Muốn tìm mode $m$ (số lần có khả năng xảy ra cao nhất), anh tính $(n + 1)p$: nếu ra số nguyên thì có hai mode là $(n + 1)p - 1$ và $(n + 1)p$; nếu ra số lẻ thì lấy phần nguyên $\lfloor (n + 1)p \rfloor$.
2. Poisson $P(\lambda)$: Dùng khi đếm số sự kiện xảy ra trong một khoảng thời gian hoặc không gian cố định (số cuộc gọi trong 15 phút, số lỗi trên một trang giấy) với trung bình $\lambda$, hoặc dùng để xấp xỉ $B(n, p)$ khi $n$ lớn và $p$ rất nhỏ ($\lambda = np$). Khi gặp câu hỏi $P(X > k)$ hoặc $P(X \ge k)$ như Câu 11 Đề mẫu 105, anh lấy 1 trừ đi phần ngược lại $P(X \le k)$ vì phía lớn hơn kéo dài đến vô cùng.
3. Đều $U(a, b)$: Dùng khi mọi giá trị trong đoạn $[a, b]$ có khả năng xuất hiện ngang nhau (chọn ngẫu nhiên một điểm trên đoạn, thời gian chờ xe buýt).
4. Chuẩn $N(\mu, \sigma^2)$: Dùng cho các đại lượng đo đạc tự nhiên như chiều cao, cân nặng, điểm thi hay sai số đo với trung bình $\mu$ và độ lệch chuẩn $\sigma$. Giáo trình PTIT dùng hàm Laplace $\Phi_0(x) = \frac{1}{\sqrt{2\pi}}\int_0^x e^{-t^2/2}\,dt$ (có $\Phi_0(0) = 0$ và tính lẻ $\Phi_0(-x) = -\Phi_0(x)$). Nếu đề phát bảng hàm phân bố chuẩn tắc $\Phi(x) = P(Z \le x)$ thì nhớ đổi bằng $\Phi(x) = 0{,}5 + \Phi_0(x)$.
5. Mũ $E(\lambda)$: Thường mô tả thời gian chờ giữa hai biến cố Poisson hoặc tuổi thọ linh kiện điện tử. Đặc điểm riêng của nó là tính không nhớ: $P(X > t + s \mid X > s) = P(X > t) = e^{-\lambda t}$ (linh kiện đã chạy tốt được $s$ giờ thì xác suất chạy thêm được $t$ giờ nữa vẫn y như máy mới).
6. Khi bình phương $\chi^2(n)$ và Student $t(n)$: Tổng bình phương của $n$ biến chuẩn tắc độc lập $\sum_{i=1}^n Z_i^2$ tuân theo $\chi^2(n)$ (chỉ nhận giá trị dương, lệch phải, dùng cho phương sai mẫu). Tỷ số $T = \dfrac{Z}{\sqrt{V/n}}$ với $Z \sim N(0, 1)$ và $V \sim \chi^2(n)$ độc lập tuân theo $t(n)$ (đối xứng qua 0, dùng trong ước lượng và kiểm định khi chưa biết $\sigma$ và cỡ mẫu nhỏ $n < 30$).

### 3.2. Ví dụ minh họa

Ví dụ 3.1 (Nhị thức và mode): Tỷ lệ sản phẩm đạt chuẩn là $p = 0{,}8$. Kiểm tra độc lập $n = 10$ sản phẩm, gọi $X$ là số sản phẩm đạt chuẩn thì $X \sim B(10;\; 0{,}8)$.
- Xác suất có đúng 8 sản phẩm đạt chuẩn:
  $$P(X = 8) = C_{10}^8 (0{,}8)^8 (0{,}2)^2 = 45 \cdot 0{,}16777216 \cdot 0{,}04 \approx 0{,}3020$$
- Kỳ vọng và phương sai: $E(X) = 10 \cdot 0{,}8 = 8$; $D(X) = 10 \cdot 0{,}8 \cdot 0{,}2 = 1{,}6$.
- Mode $m$: Tính $(n + 1)p = 11 \cdot 0{,}8 = 8{,}8$, suy ra $7{,}8 \le m \le 8{,}8$, vậy $m = 8$.

Ví dụ 3.2 (Xấp xỉ Poisson): Tỷ lệ phế phẩm là $p = 0{,}005$, kiểm tra $n = 400$ sản phẩm. Vì $n$ lớn và $p$ nhỏ nên xấp xỉ $X \sim P(\lambda)$ với $\lambda = np = 2$.
- Xác suất có ít nhất 2 phế phẩm:
  $$P(X \ge 2) = 1 - P(X = 0) - P(X = 1) = 1 - e^{-2}(1 + 2) = 1 - 3e^{-2} \approx 0{,}5940$$

Ví dụ 3.3 (Phân bố chuẩn và hàm Laplace $\Phi_0$): Chiều cao $X \sim N(165;\; 5^2)$ (tức $\mu = 165$, $\sigma = 5$). Cho sẵn $\Phi_0(1) = 0{,}3413$ và $\Phi_0(2) = 0{,}4772$.
- Tính $P(160 < X < 175)$:
  $$P(160 < X < 175) = \Phi_0\!\left(\frac{175 - 165}{5}\right) - \Phi_0\!\left(\frac{160 - 165}{5}\right) = \Phi_0(2) - \Phi_0(-1) = \Phi_0(2) + \Phi_0(1) = 0{,}8185$$
- Tính $P(X > 170)$:
  $$P(X > 170) = 0{,}5 - \Phi_0\!\left(\frac{170 - 165}{5}\right) = 0{,}5 - \Phi_0(1) = 0{,}5 - 0{,}3413 = 0{,}1587$$

Ví dụ 3.4 (Phân bố mũ và tính không nhớ): Thời gian sống $X \sim E(\lambda = 0{,}2)$ tính bằng giờ.
- Thời gian sống trung bình là $E(X) = \frac{1}{0{,}2} = 5$ giờ, và $P(X > 5) = e^{-0{,}2 \cdot 5} = e^{-1} \approx 0{,}3679$.
- Do tính không nhớ, xác suất thiết bị chạy quá 8 giờ khi biết nó đã chạy được 3 giờ là $P(X > 8 \mid X > 3) = P(X > 5) = e^{-1} \approx 0{,}3679$.

## Chương 4: Biến ngẫu nhiên hai chiều

Bài giảng LMS gồm khái niệm biến ngẫu nhiên nhiều chiều, hai chiều rời rạc, hiệp phương sai và hệ số tương quan, hai chiều liên tục. Chương này chiếm 6 trên 30 câu (20%) trong Đề mẫu 105 nhưng quy trình giải lặp lại rất đều nên dễ ăn điểm.

### 4.1. Quy trình xử lý bảng rời rạc 2 chiều

Đề sẽ cho một bảng hai chiều có hàng là $X$, cột là $Y$, mỗi ô là xác suất đồng thời $p_{ij} = P(X = x_i, Y = y_j)$. Gặp bảng này anh làm theo đúng 5 thao tác:
1. Tìm ẩn số ($a, k, p$): Cộng toàn bộ các ô trong bảng rồi đặt bằng 1.
2. Tính xác suất dạng $P(X + Y < c)$, $P(X < Y)$ hay $P(X + Y = c)$: Soi từng ô $(x_i, y_j)$, ô nào thỏa điều kiện thì khoanh lại rồi cộng các xác suất tương ứng.
3. Rút gọn về bảng 1 chiều (phân bố biên): Cộng ngang từng hàng để ra bảng riêng của $X$ ($p_X(x_i) = \sum_j p_{ij}$), cộng dọc từng cột để ra bảng riêng của $Y$ ($p_Y(y_j) = \sum_i p_{ij}$). Có bảng riêng rồi thì tính $E(X), D(X), E(Y), D(Y)$ giống hệt Chương 2.
4. Kiểm tra độc lập: Lấy đại một ô bất kỳ rồi nhân tổng hàng với tổng cột của ô đó ($p_X(x_i)p_Y(y_j)$). Chỉ cần một ô lệch với số $p_{ij}$ ghi trong bảng là kết luận ngay hai biến không độc lập; nếu đúng với mọi ô thì mới độc lập.
5. Tính hiệp phương sai và hệ số tương quan: Tính $E(XY) = \sum_i \sum_j x_i y_j p_{ij}$ (ô nào có $x_i = 0$ hoặc $y_j = 0$ bỏ qua ngay cho nhanh), sau đó tính $\text{cov}(X,Y) = E(XY) - E(X)E(Y)$ và $\rho_{XY} = \dfrac{\text{cov}(X,Y)}{\sigma_X \sigma_Y} \in [-1, 1]$. Lưu ý $\text{cov}(X,Y)$ có thể âm, dương hoặc bằng 0.

### 4.2. Quy trình xử lý biến ngẫu nhiên 2 chiều liên tục

Với hàm mật độ $f_{X,Y}(x, y)$ xác định trên miền $D$:
- Tìm hằng số $k$ từ tích phân kép $\iint_D f_{X,Y}(x, y)\,dx\,dy = 1$.
- Muốn tìm hàm mật độ biên của $X$, anh tích phân theo biến còn lại $y$: $f_X(x) = \int_{-\infty}^{+\infty} f_{X,Y}(x, y)\,dy$. Tương tự, muốn tìm $f_Y(y)$ thì tích phân theo $x$.
- Mẹo nhìn nhanh trên miền hình chữ nhật $[a, b] \times [c, d]$: Nếu $f(x, y)$ viết tách được thành tích $C \cdot g(x) \cdot h(y)$ (như Câu 20 Đề mẫu 105) thì $X$ và $Y$ độc lập, đồng thời $f_X(x)$ tỷ lệ thẳng với $g(x)$.

### 4.3. Ví dụ minh họa

Ví dụ 4.1 (Hai chiều rời rạc): Cho bảng phân bố đồng thời dưới đây (hàng cuối và cột cuối là tổng hàng, tổng cột đã cộng sẵn):

| $X \setminus Y$ | $1$ | $2$ | $p_X(x_i)$ |
| :---: | :---: | :---: | :---: |
| $0$ | $0{,}2$ | $0{,}3$ | $0{,}5$ |
| $1$ | $0{,}4$ | $0{,}1$ | $0{,}5$ |
| $p_Y(y_j)$ | $0{,}6$ | $0{,}4$ | $1$ |

- Xác suất có điều kiện: $P(Y = 2 \mid X = 1) = \dfrac{p(1, 2)}{p_X(1)} = \dfrac{0{,}1}{0{,}5} = 0{,}2$.
- Kiểm tra độc lập tại ô $(0, 1)$: Trong ô là $0{,}2$, còn tích hai biên là $p_X(0)p_Y(1) = 0{,}5 \cdot 0{,}6 = 0{,}3$. Vì $0{,}2 \ne 0{,}3$ nên $X$ và $Y$ không độc lập.
- Kỳ vọng và phương sai từng biến:
  - $E(X) = 0(0{,}5) + 1(0{,}5) = 0{,}5$; $D(X) = 0{,}5 - 0{,}5^2 = 0{,}25$.
  - $E(Y) = 1(0{,}6) + 2(0{,}4) = 1{,}4$; $E(Y^2) = 1(0{,}6) + 4(0{,}4) = 2{,}2$, suy ra $D(Y) = 2{,}2 - 1{,}4^2 = 0{,}24$.
- Hiệp phương sai và hệ số tương quan:
  - Các ô có $x_i = 0$ bằng 0 hết, chỉ còn hai ô hàng $X = 1$: $E(XY) = 1 \cdot 1 \cdot 0{,}4 + 1 \cdot 2 \cdot 0{,}1 = 0{,}6$.
  - $\text{cov}(X, Y) = 0{,}6 - 0{,}5 \cdot 1{,}4 = -0{,}1$ (ví dụ rõ cho trường hợp hiệp phương sai âm).
  - $\rho_{XY} = \dfrac{-0{,}1}{\sqrt{0{,}25 \cdot 0{,}24}} \approx -0{,}4082$.
- Phương sai tổ hợp tuyến tính: $D(2X - Y) = 4D(X) + D(Y) - 4\,\text{cov}(X, Y) = 4(0{,}25) + 0{,}24 - 4(-0{,}1) = 1{,}64$.

Ví dụ 4.2 (Hai chiều liên tục): Cho $f(x, y) = k(x + y)$ trên hình vuông $[0, 1] \times [0, 1]$ và bằng 0 ở ngoài miền đó.
- Tìm $k$:
  $$\int_0^1 \int_0^1 k(x + y)\,dy\,dx = k\int_0^1 \left(x + \frac{1}{2}\right)dx = k\left(\frac{1}{2} + \frac{1}{2}\right) = k = 1$$
- Hàm mật độ biên của $X$ trên $[0, 1]$:
  $$f_X(x) = \int_0^1 (x + y)\,dy = x + \frac{1}{2}$$
- Kỳ vọng của $X$:
  $$E(X) = \int_0^1 x\left(x + \frac{1}{2}\right)dx = \left[\frac{x^3}{3} + \frac{x^2}{4}\right]_0^1 = \frac{7}{12} \approx 0{,}5833$$

## Chương 5: Cơ sở lý thuyết mẫu

Bài giảng LMS gồm lý do phải lấy mẫu, thống kê và đặc trưng của mẫu ngẫu nhiên, định lý giới hạn trung tâm. Chương này chiếm 3 trên 30 câu (10%) trong Đề mẫu 105.

### 5.1. Kiến thức cần nhớ và bẫy phương sai mẫu

Từ chương này trở đi, ta lấy một mẫu nhỏ kích thước $n$ từ tổng thể để đo đạc và suy đoán về tổng thể đó.

Mẫu ngẫu nhiên $(X_1, X_2, \dots, X_n)$ gồm $n$ biến ngẫu nhiên độc lập có cùng phân bố với biến gốc $X$. Các hàm lập từ mẫu (không chứa tham số chưa biết) như $\bar{X}, S^2, f$ gọi là thống kê mẫu, bản thân chúng vẫn là biến ngẫu nhiên. Khi thay bộ số đo cụ thể $(x_1, \dots, x_n)$ vào, ta thu được các con số cụ thể $\bar{x}, s^2$.

Có hai công thức phương sai mẫu cần phân biệt rạch ròi:
- Phương sai mẫu chưa hiệu chỉnh (bị chệch): $\hat{s}^2 = \frac{1}{n}\sum n_i(x_i - \bar{x})^2$.
- Phương sai mẫu hiệu chỉnh (không chệch): $s^2 = \frac{1}{n - 1}\sum n_i(x_i - \bar{x})^2 = \frac{n}{n - 1}\hat{s}^2$.

Trong đề thi PTIT (đối chiếu trực tiếp qua Câu 24 Đề mẫu 105), khi đề ghi ngắn gọn "phương sai mẫu $s^2$" thì đó là bản hiệu chỉnh chia cho $n - 1$.

Cách bấm nhanh bằng Casio 570VN hoặc 580VN X cho bảng tần số và bảng ghép lớp:
1. Bật cột tần số `FREQ`: bấm `SHIFT`, `SETUP`, chọn `STAT`, rồi chọn `Frequency: ON`.
2. Vào `MENU`, chọn `6 (Statistics)`, chọn `1 (1-Variable)`.
3. Nhập giá trị vào cột `x` và tần số $n_i$ vào cột `FREQ`. Nếu là bảng ghép lớp dạng khoảng $[a_i; b_i]$, lấy trung điểm $c_i = \frac{a_i + b_i}{2}$ để nhập vào cột `x`.
4. Bấm `OPTN`, chọn `2 (1-Variable Calc)` rồi đọc $\bar{x}$ (trung bình mẫu), $s_x^2$ (phương sai mẫu hiệu chỉnh $s^2$) và $s_x$ (độ lệch chuẩn mẫu $s$). Chỉ đọc $\sigma_x^2$ khi đề yêu cầu rõ "chưa hiệu chỉnh" hoặc khi nhập bảng phân bố xác suất ở Chương 2.

### 5.2. Phân bố thống kê mẫu và Định lý giới hạn trung tâm (CLT)

Khi tổng thể $X \sim N(\mu, \sigma^2)$, các thống kê mẫu có phân bố chính xác như sau:
$$\bar{X} \sim N\!\left(\mu, \frac{\sigma^2}{n}\right), \qquad U = \frac{\bar{X} - \mu}{\sigma/\sqrt{n}} \sim N(0, 1), \qquad T = \frac{\bar{X} - \mu}{S/\sqrt{n}} \sim t(n - 1), \qquad \chi^2 = \frac{(n - 1)S^2}{\sigma^2} \sim \chi^2(n - 1)$$

Nếu tổng thể gốc chưa biết phân bố gì nhưng cỡ mẫu đủ lớn ($n \ge 30$), Định lý giới hạn trung tâm (CLT) cho phép xấp xỉ $\bar{X} \approx N\!\left(\mu, \frac{\sigma^2}{n}\right)$.

### 5.3. Ví dụ minh họa

Ví dụ 5.1 (Tính $\bar{x}, \hat{s}^2, s^2, s$): Cho bảng tần số:

| $x_i$ | $10$ | $12$ | $14$ | $16$ |
| :---: | :---: | :---: | :---: | :---: |
| $n_i$ | $2$ | $4$ | $3$ | $1$ |

- Cỡ mẫu: $n = 2 + 4 + 3 + 1 = 10$.
- Trung bình mẫu: $\bar{x} = \dfrac{10 \cdot 2 + 12 \cdot 4 + 14 \cdot 3 + 16 \cdot 1}{10} = \dfrac{126}{10} = 12{,}6$.
- Tổng bình phương độ lệch: $\sum n_i(x_i - \bar{x})^2 = 2(-2{,}6)^2 + 4(-0{,}6)^2 + 3(1{,}4)^2 + 1(3{,}4)^2 = 13{,}52 + 1{,}44 + 5{,}88 + 11{,}56 = 32{,}4$.
- Phương sai mẫu chưa hiệu chỉnh: $\hat{s}^2 = \dfrac{32{,}4}{10} = 3{,}24$.
- Phương sai mẫu hiệu chỉnh: $s^2 = \dfrac{32{,}4}{9} = 3{,}6$, suy ra $s = \sqrt{3{,}6} \approx 1{,}8974$.

Ví dụ 5.2 (Định lý giới hạn trung tâm): Trọng lượng mỗi gói hàng có $\mu = 500$ g, $\sigma = 20$ g. Lấy mẫu $n = 64$ gói.
- Theo CLT, trung bình mẫu $\bar{X}$ xấp xỉ phân bố chuẩn với độ lệch chuẩn $\frac{20}{\sqrt{64}} = 2{,}5$, tức $\bar{X} \approx N(500;\; 2{,}5^2)$.
- Tính xác suất trung bình mẫu nằm trong $(495;\; 505)$:
  $$P(495 < \bar{X} < 505) = \Phi_0\!\left(\frac{505 - 500}{2{,}5}\right) - \Phi_0\!\left(\frac{495 - 500}{2{,}5}\right) = 2\Phi_0(2) = 2(0{,}4772) = 0{,}9544$$

## Chương 6: Ước lượng các tham số của biến ngẫu nhiên

Bài giảng LMS gồm phương pháp ước lượng khoảng tin cậy cho kỳ vọng và cho tỷ lệ.

### 6.1. Lý thuyết ước lượng điểm

Cho $\hat{\theta}$ là ước lượng điểm của tham số tổng thể $\theta$. Ba tiêu chuẩn hay hỏi lý thuyết trắc nghiệm là:
- Không chệch: $E(\hat{\theta}) = \theta$. Ba thống kê $\bar{X}$, $S^2$ (chia $n - 1$) và $f$ đều không chệch; riêng $\hat{S}^2$ (chia $n$) bị chệch.
- Vững: Khi cỡ mẫu $n \to \infty$, ước lượng $\hat{\theta}$ hội tụ theo xác suất về đúng $\theta$.
- Hiệu quả: Trong các ước lượng không chệch của $\theta$, $\hat{\theta}$ có phương sai $D(\hat{\theta})$ nhỏ nhất.

### 6.2. Cách làm bài Khoảng tin cậy (KTC)

Khoảng tin cậy đối xứng luôn có dạng lấy giá trị đo được ở mẫu cộng trừ một biên sai số $\varepsilon$: $(\hat{\theta} - \varepsilon;\; \hat{\theta} + \varepsilon)$. Quy trình giải gồm 3 bước:
1. Xác định đề hỏi ước lượng kỳ vọng $\mu$ hay tỷ lệ $p$, độ tin cậy $\gamma = 1 - \alpha$ để suy ra $\alpha$, và kiểu khoảng (hai phía đối xứng dùng $\alpha/2$; một phía tối đa hoặc tối thiểu dùng $\alpha$).
2. Chọn công thức phù hợp trong [Bảng quyết định Chương 6](./Cong_Thuc_Can_Nho_XSTK.md#6-chương-6--bảng-quyết-định-khoảng-tin-cậy--cỡ-mẫu):
   - Ước lượng kỳ vọng $\mu$: nếu biết $\sigma$ thì $\varepsilon = u_{\alpha/2}\frac{\sigma}{\sqrt{n}}$; nếu chưa biết $\sigma$ và $n \ge 30$ thì $\varepsilon = u_{\alpha/2}\frac{s}{\sqrt{n}}$; nếu chưa biết $\sigma$, $n < 30$ và tổng thể chuẩn thì $\varepsilon = t_{\alpha/2}^{(n-1)}\frac{s}{\sqrt{n}}$.
   - Ước lượng tỷ lệ $p$: $f \pm u_{\alpha/2}\sqrt{\frac{f(1-f)}{n}}$.
3. Với dạng đọc ngược (ra tới 3 câu trong Đề mẫu 105): khi đề cho sẵn khoảng tin cậy đối xứng $(a; b)$, giá trị trung bình mẫu $\bar{x}$ (hoặc tỷ lệ mẫu $f$) chính là trung điểm $\frac{a + b}{2}$, còn sai số là $\varepsilon = \frac{b - a}{2}$.

### 6.3. Ví dụ minh họa

Ví dụ 6.1 (Khoảng tin cậy kỳ vọng khi $n \ge 30$ và khi $n < 30$): Biết $\bar{x} = 52{,}4$, $s = 4{,}8$, độ tin cậy $\gamma = 95\%$ ($\alpha = 0{,}05$).
- Nếu $n = 64 \ge 30$ (chưa biết $\sigma$, dùng phân bố chuẩn với $u_{0{,}025} = 1{,}96$):
  $$\varepsilon = 1{,}96 \cdot \frac{4{,}8}{\sqrt{64}} = 1{,}176 \implies \mu \in (51{,}224;\; 53{,}576)$$
- Nếu $n = 16 < 30$ (tổng thể chuẩn, chưa biết $\sigma$, dùng Student với $t_{0{,}025}^{(15)} = 2{,}131$):
  $$\varepsilon = 2{,}131 \cdot \frac{4{,}8}{\sqrt{16}} = 2{,}5572 \implies \mu \in (49{,}8428;\; 54{,}9572)$$

Ví dụ 6.2 (Khoảng tin cậy tỷ lệ và tìm cỡ mẫu tối thiểu): Khảo sát $n = 200$ sinh viên thấy 150 bạn dùng laptop ($f = 150/200 = 0{,}75$). Độ tin cậy $\gamma = 95\%$ ($u_{0{,}025} = 1{,}96$).
- Khoảng tin cậy 95% cho tỷ lệ $p$:
  $$\varepsilon = 1{,}96\sqrt{\frac{0{,}75 \cdot 0{,}25}{200}} \approx 0{,}0600 \implies p \in (0{,}6900;\; 0{,}8100)$$
  Đổi ra phần trăm là từ $69{,}0\%$ đến $81{,}0\%$.
- Để sai số không vượt quá $\varepsilon_0 = 0{,}03$ ở độ tin cậy 95% (kết quả cỡ mẫu luôn làm tròn lên số nguyên):
  - Nếu dùng kết quả mẫu cũ $f = 0{,}75$: $n \ge \dfrac{1{,}96^2 \cdot 0{,}75 \cdot 0{,}25}{0{,}03^2} = 800{,}33$, chọn $n_{\min} = 801$ sinh viên.
  - Nếu chưa có số liệu $f$ ban đầu, thay bằng chặn trên $f(1 - f) \le 0{,}25$: $n \ge \dfrac{1{,}96^2 \cdot 0{,}25}{0{,}03^2} = 1067{,}11$, chọn $n_{\min} = 1068$ sinh viên.

Ví dụ 6.3 (Đánh bắt và thả lại để ước lượng kích thước quần thể $N$): Đánh dấu $M = 200$ con cá rồi thả lại hồ. Sau đó bắt ngẫu nhiên $n = 250$ con thấy $m = 50$ con có dấu. Ước lượng số cá $N$ trong hồ với độ tin cậy 95%.
- Tỷ lệ cá có dấu trong mẫu là $f = \frac{50}{250} = 0{,}2$. Sai số là $\varepsilon = 1{,}96\sqrt{\frac{0{,}2 \cdot 0{,}8}{250}} \approx 0{,}0496$.
- Khoảng tin cậy cho tỷ lệ $p = \frac{M}{N}$ là $(p_1;\; p_2) = (0{,}1504;\; 0{,}2496)$.
- Nghịch đảo để suy ra $N$ (nhớ đảo chiều bất đẳng thức):
  $$\frac{200}{0{,}2496} < N < \frac{200}{0{,}1504} \iff 801{,}3 < N < 1329{,}8$$
  Như vậy hồ có khoảng từ 802 đến 1329 con cá.

## Chương 7: Kiểm định giả thiết thống kê

Bài giảng LMS gồm khái niệm chung và kiểm định giả thuyết cho một biến ngẫu nhiên phân bố chuẩn.

### 7.1. Sai lầm loại I, loại II và p-value

Kiểm định giả thiết giống như phán xét một lời khẳng định ban đầu $H_0$ dựa trên số liệu mẫu. Khi ra quyết định có thể mắc hai kiểu sai lầm:

| Quyết định \ Thực tế | $H_0$ đúng | $H_0$ sai |
| :--- | :--- | :--- |
| Chấp nhận $H_0$ | Quyết định đúng ($1 - \alpha$) | Sai lầm loại II (xác suất $\beta$) |
| Bác bỏ $H_0$ | Sai lầm loại I (xác suất $\alpha$, mức ý nghĩa) | Quyết định đúng ($1 - \beta$, lực kiểm định) |

Hiểu đơn giản, sai lầm loại I là bác bỏ oan khi $H_0$ đang đúng, còn sai lầm loại II là bỏ lọt khi $H_0$ sai.

Giá trị `p-value` là mức ý nghĩa nhỏ nhất mà tại đó ta có thể bác bỏ $H_0$. Khi làm bài chỉ cần nhớ: nếu `p-value` $< \alpha$ thì bác bỏ $H_0$; nếu `p-value` $\ge \alpha$ thì chưa đủ cơ sở bác bỏ $H_0$.

### 7.2. Quy trình 4 bước giải bài toán kiểm định

1. Đặt cặp giả thiết $H_0$ và $H_1$: Giả thiết $H_0$ luôn chứa dấu `=` với con số chuẩn ban đầu ($\mu_0$ hoặc $p_0$), không bao giờ đưa giá trị mẫu ($\bar{x}$ hay $f$) vào giả thiết. Với $H_1$, dựa theo từ khóa đề bài: "khác" hoặc "thay đổi" chọn $\ne$; "tăng", "lớn hơn", "cao hơn" chọn $>$; "giảm", "nhỏ hơn", "thấp hơn" chọn $<$.
2. Tính giá trị thống kê quan sát $T_{qs}$ (hoặc $U_{qs}$) theo đúng công thức tại [Bảng quyết định Chương 7](./Cong_Thuc_Can_Nho_XSTK.md#7-chương-7--bảng-quyết-định-kiểm-định-giả-thiết).
3. Xác định miền bác bỏ $W_\alpha$:
   - Kiểm định hai phía ($\ne$) dùng phân vị $\alpha/2$: bác bỏ khi $|T_{qs}| > c_{\alpha/2}$.
   - Kiểm định một phía bên phải ($>$) dùng phân vị $\alpha$: bác bỏ khi $T_{qs} > c_\alpha$.
   - Kiểm định một phía bên trái ($<$) dùng phân vị $\alpha$: bác bỏ khi $T_{qs} < -c_\alpha$.
4. Đối chiếu và kết luận: Nếu $T_{qs}$ rơi vào miền bác bỏ $W_\alpha$ thì bác bỏ $H_0$, chấp nhận $H_1$ (nghi ngờ nêu trong đề có cơ sở).

### 7.3. Ví dụ minh họa

Ví dụ 7.1 (Kiểm định kỳ vọng một phía bên trái): Trọng lượng quy định là $\mu_0 = 500$ g. Kiểm tra $n = 36$ gói thu được $\bar{x} = 493$ g và $s = 18$ g. Với mức ý nghĩa $\alpha = 0{,}05$, trọng lượng trung bình có bị giảm không?
- Đặt giả thiết: $H_0: \mu = 500$ và $H_1: \mu < 500$ (một phía bên trái).
- Chưa biết $\sigma$ nhưng $n = 36 \ge 30$ nên tính:
  $$U_{qs} = \frac{493 - 500}{18}\sqrt{36} = -\frac{7}{3} \approx -2{,}3333$$
- Miền bác bỏ một phía trái ở $\alpha = 0{,}05$: $W_{0{,}05} = (-\infty;\; -u_{0{,}05}) = (-\infty;\; -1{,}645)$.
- Vì $-2{,}3333 < -1{,}645$ ($U_{qs} \in W_\alpha$), ta bác bỏ $H_0$. Kết luận trọng lượng trung bình đã giảm so với quy định.

Ví dụ 7.2 (Kiểm định tỷ lệ một phía bên phải): Tỷ lệ phế phẩm chuẩn là $p_0 = 0{,}05$. Kiểm tra $n = 400$ sản phẩm thấy $m = 30$ phế phẩm ($f = 0{,}075$). Với $\alpha = 0{,}05$, tỷ lệ phế phẩm có tăng không?
- Đặt giả thiết: $H_0: p = 0{,}05$ và $H_1: p > 0{,}05$ (một phía bên phải).
- Tính thống kê kiểm định (lưu ý ở mẫu số dùng $p_0 = 0{,}05$, không dùng $f$):
  $$U_{qs} = \frac{0{,}075 - 0{,}05}{\sqrt{0{,}05 \cdot 0{,}95}}\sqrt{400} = \frac{0{,}025 \cdot 20}{\sqrt{0{,}0475}} \approx 2{,}2942$$
- Miền bác bỏ một phía phải: $W_{0{,}05} = (u_{0{,}05};\; +\infty) = (1{,}645;\; +\infty)$.
- Vì $2{,}2942 > 1{,}645$, ta bác bỏ $H_0$. Kết luận tỷ lệ phế phẩm có chiều hướng tăng lên.

Ví dụ 7.3 (Mở rộng PTIT, so sánh hai kỳ vọng cỡ mẫu lớn): Máy A có $n_1 = 50, \bar{x}_1 = 102, s_1 = 4$ và máy B có $n_2 = 50, \bar{x}_2 = 100, s_2 = 5$. Với $\alpha = 0{,}05$, kiểm định xem trung bình hai máy có khác nhau không?
- Đặt giả thiết: $H_0: \mu_1 = \mu_2$ và $H_1: \mu_1 \ne \mu_2$ (hai phía).
- Tính thống kê kiểm định:
  $$U_{qs} = \frac{102 - 100}{\sqrt{\frac{4^2}{50} + \frac{5^2}{50}}} = \frac{2}{\sqrt{0{,}82}} \approx 2{,}2086$$
- Vì $|U_{qs}| = 2{,}2086 > u_{0{,}025} = 1{,}96$, ta bác bỏ $H_0$. Kết luận trung bình của hai máy có sự khác biệt ở mức ý nghĩa 5%.
