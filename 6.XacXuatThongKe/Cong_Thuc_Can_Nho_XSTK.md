# BẢNG CÔNG THỨC CẦN NHỚ — XÁC SUẤT THỐNG KÊ (BAS1226)

> **Môn học:** Xác suất thống kê (`BAS1226`, PTIT — GV: TS. Trần Việt Anh)
> **Hình thức thi cuối kỳ (theo Đề minh họa 105):** 30 câu trắc nghiệm / 60 phút — **KHÔNG được sử dụng tài liệu**.
> **Tài liệu liên quan:** [Ôn tập chi tiết 7 chương](./On_Tap_Chi_Tiet_7_Chuong_XSTK.md) · [Phân tích & Lời giải Đề mẫu 105](./Phan_Tich_Va_Loi_Giai_De_Mau_105.md)

---

## Mục lục tra nhanh
- [0. Bảng giá trị tới hạn bắt buộc thuộc](#0-bảng-giá-trị-tới-hạn-bắt-buộc-thuộc)
- [1. Chương 1 — Biến cố & Công thức xác suất](#1-chương-1--biến-cố--công-thức-xác-suất)
- [2. Chương 2 — Biến ngẫu nhiên 1 chiều](#2-chương-2--biến-ngẫu-nhiên-1-chiều)
- [3. Chương 3 — Bảng tổng hợp 7 phân bố xác suất & Quy ước $\Phi_0$ vs $\Phi$](#3-chương-3--bảng-tổng-hợp-7-phân-bố-xác-suất)
- [4. Chương 4 — Biến ngẫu nhiên 2 chiều](#4-chương-4--biến-ngẫu-nhiên-2-chiều)
- [5. Chương 5 — Thống kê mẫu & Định lý giới hạn trung tâm](#5-chương-5--thống-kê-mẫu--định-lý-giới-hạn-trung-tâm)
- [6. Chương 6 — Bảng quyết định Khoảng tin cậy & Cỡ mẫu](#6-chương-6--bảng-quyết-định-khoảng-tin-cậy--cỡ-mẫu)
- [7. Chương 7 — Bảng quyết định Kiểm định giả thiết](#7-chương-7--bảng-quyết-định-kiểm-định-giả-thiết)
- [8. Bẫy hay gặp & Mẹo ăn điểm nhanh trong phòng thi](#8-bẫy-hay-gặp--mẹo-ăn-điểm-nhanh-trong-phòng-thi)

---

## 0. Bảng giá trị tới hạn bắt buộc thuộc

Do thi **không mang tài liệu** và đề thường không cho sẵn $u_{\alpha/2}$ (ví dụ Câu 30 Đề mẫu 105 chỉ ghi độ tin cậy 95%), cần thuộc lòng bảng sau:

| Độ tin cậy $\gamma = 1 - \alpha$ | Mức ý nghĩa $\alpha$ | Hai phía $u_{\alpha/2}$ (tra $\Phi_0(u_{\alpha/2}) = \frac{1-\alpha}{2}$) | Một phía $u_\alpha$ (tra $\Phi_0(u_\alpha) = 0{,}5 - \alpha$) |
| :---: | :---: | :---: | :---: |
| **90%** | $0{,}10$ | **$1{,}645$** *(chính xác $1{,}6449$)* | **$1{,}282$** *(chính xác $1{,}2816$)* |
| **95%** *(hay ra nhất)* | $0{,}05$ | **$1{,}96$** *(chính xác $1{,}9600$)* | **$1{,}645$** *(chính xác $1{,}6449$)* |
| **98%** | $0{,}02$ | **$2{,}326$** *(hay dùng $2{,}33$)* | **$2{,}054$** |
| **99%** | $0{,}01$ | **$2{,}576$** *(hay dùng $2{,}58$)* | **$2{,}326$** *(hay dùng $2{,}33$)* |

**Quy tắc $1\sigma - 2\sigma - 3\sigma$ của phân bố chuẩn $N(\mu, \sigma^2)$:**
- $\Phi_0(1) \approx 0{,}3413 \Rightarrow P(|X-\mu| < \sigma) \approx 68{,}26\%$
- $\Phi_0(2) \approx 0{,}4772 \Rightarrow P(|X-\mu| < 2\sigma) \approx 95{,}44\%$
- $\Phi_0(3) \approx 0{,}4987 \Rightarrow P(|X-\mu| < 3\sigma) \approx 99{,}74\%$

---

## 1. Chương 1 — Biến cố & Công thức xác suất

### 1.1. Đếm & Xác suất cổ điển
- **Hoán vị:** $P_n = n!$
- **Chỉnh hợp** (có thứ tự): $A_n^k = \dfrac{n!}{(n-k)!}$
- **Tổ hợp** (không thứ tự): $C_n^k = \dfrac{n!}{k!(n-k)!}$
- **Xác suất cổ điển:** $P(A) = \dfrac{m}{n} = \dfrac{|A|}{|\Omega|}$
- **Chọn không hoàn lại (siêu bội):** Có $N$ sản phẩm gồm $M$ loại I và $N-M$ loại II, lấy ngẫu nhiên $n$ sản phẩm, xác suất có đúng $k$ loại I:
  $$P = \frac{C_M^k \cdot C_{N-M}^{n-k}}{C_N^n}$$

### 1.2. Quan hệ biến cố & Luật De Morgan
- **Biến cố đối:** $P(\bar{A}) = 1 - P(A)$ *(dùng mạnh cho dạng "ít nhất 1": lấy $1$ trừ đi xác suất không có phần tử nào thỏa mãn)*.
- **Xung khắc** (không đồng thời xảy ra): $A \cap B = \emptyset \Rightarrow P(A \cap B) = 0$.
- **Hệ đầy đủ** $\{H_1, \dots, H_n\}$: đôi một xung khắc ($H_i H_j = \emptyset, i \ne j$) **VÀ** $\bigcup_{i=1}^n H_i = \Omega \Rightarrow \sum_{i=1}^n P(H_i) = 1$.
- **Độc lập:** $P(A \cap B) = P(A)\cdot P(B) \iff P(A \mid B) = P(A)$.
- **Luật De Morgan:**
  $$P(\bar{A} \cap \bar{B}) = P(\overline{A \cup B}) = 1 - P(A \cup B), \qquad P(\bar{A} \cup \bar{B}) = P(\overline{A \cap B}) = 1 - P(A \cap B)$$
- **Hiệu hai biến cố:** $P(A \setminus B) = P(A \cap \bar{B}) = P(A) - P(A \cap B)$.

### 1.3. Quy tắc cộng, nhân, đầy đủ, Bayes
| Công thức | Biểu thức | Điều kiện / Ghi chú |
| :--- | :--- | :--- |
| **Cộng 2 biến cố** | $P(A \cup B) = P(A) + P(B) - P(AB)$ | Nếu xung khắc: $P(A \cup B) = P(A) + P(B)$ |
| **Cộng 3 biến cố** | $P(A \cup B \cup C) = P(A)+P(B)+P(C) - P(AB) - P(BC) - P(CA) + P(ABC)$ | — |
| **Xác suất có điều kiện** | $P(A \mid B) = \frac{P(AB)}{P(B)}$ | Với $P(B) > 0$ |
| **Nhân tổng quát** | $P(AB) = P(A)P(B \mid A) = P(B)P(A \mid B)$ | Nhiều bước: $P(A_1 A_2 A_3) = P(A_1)P(A_2 \mid A_1)P(A_3 \mid A_1 A_2)$ |
| **Xác suất đầy đủ** | $P(A) = \sum_{i=1}^n P(H_i)\,P(A \mid H_i)$ | $\{H_1,\dots,H_n\}$ là hệ đầy đủ |
| **Công thức Bayes** | $P(H_k \mid A) = \frac{P(H_k)\,P(A \mid H_k)}{\sum_{i=1}^n P(H_i)\,P(A \mid H_i)}$ | Tìm xác suất "nguyên nhân $H_k$ khi đã biết kết quả $A$" |

---

## 2. Chương 2 — Biến ngẫu nhiên 1 chiều

### 2.1. Hàm phân bố xác suất $F_X(x) = P(X \le x)$
- $0 \le F_X(x) \le 1$; là hàm không giảm ($x_1 < x_2 \Rightarrow F_X(x_1) \le F_X(x_2)$).
- $\lim_{x \to -\infty} F_X(x) = 0$; $\lim_{x \to +\infty} F_X(x) = 1$.
- $P(a < X \le b) = F_X(b) - F_X(a)$. *(Với BNN liên tục, dấu $<$ hay $\le$ không làm thay đổi xác suất vì $P(X=c)=0$)*.

### 2.2. So sánh BNN Rời rạc và Liên tục
| Đặc trưng | BNN Rời rạc ($x_k, p_k$) | BNN Liên tục ($f_X(x)$) |
| :--- | :--- | :--- |
| **Điều kiện chuẩn hóa** | $p_k \ge 0,\; \displaystyle\sum_k p_k = 1$ | $f_X(x) \ge 0,\; \displaystyle\int_{-\infty}^{+\infty} f_X(x)\,dx = 1$ |
| **Hàm phân bố $F_X(x)$** | $F_X(x) = \displaystyle\sum_{x_k \le x} p_k$ | $F_X(x) = \displaystyle\int_{-\infty}^{x} f_X(t)\,dt \;\Longleftrightarrow\; f_X(x) = F'_X(x)$ |
| **Xác suất trên miền** | $P(a < X < b) = \displaystyle\sum_{a < x_k < b} p_k$ *(chú ý dấu ngoặc!)* | $P(a < X < b) = \displaystyle\int_a^b f_X(x)\,dx = F_X(b) - F_X(a)$ |
| **Kỳ vọng $E(X)$** | $E(X) = \displaystyle\sum_k x_k p_k$ | $E(X) = \displaystyle\int_{-\infty}^{+\infty} x\,f_X(x)\,dx$ |
| **Mômen bậc 2 $E(X^2)$** | $E(X^2) = \displaystyle\sum_k x_k^2 p_k$ | $E(X^2) = \displaystyle\int_{-\infty}^{+\infty} x^2 f_X(x)\,dx$ |
| **Phương sai $D(X)$** | $D(X) = E(X^2) - [E(X)]^2 \ge 0$ | $D(X) = E(X^2) - [E(X)]^2 \ge 0$ |
| **Độ lệch chuẩn $\sigma(X)$** | $\sigma(X) = \sqrt{D(X)}$ | $\sigma(X) = \sqrt{D(X)}$ |

### 2.3. Tính chất biến đổi tuyến tính (hay hỏi trắc nghiệm!)
$$E(aX + b) = aE(X) + b, \qquad D(aX + b) = a^2 D(X), \qquad \sigma(aX + b) = |a|\sigma(X)$$
$$E(X \pm Y) = E(X) \pm E(Y)$$
Nếu $X, Y$ độc lập:
$$E(XY) = E(X)E(Y), \qquad D(X \pm Y) = D(X) + D(Y)$$

---

## 3. Chương 3 — Bảng tổng hợp 7 phân bố xác suất

### 3.1. Bảng so sánh nhanh các phân bố
| Phân bố & Ký hiệu | Miền giá trị | PMF $P(X=k)$ / PDF $f(x)$ | Kỳ vọng $E(X)$ | Phương sai $D(X)$ | Ghi chú / Mode / Điều kiện |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **Nhị thức**<br>$X \sim B(n, p)$ | $k \in \{0,1,\dots,n\}$ | $C_n^k p^k (1-p)^{n-k}$ | $np$ | $npq$<br>$(q=1-p)$ | $n$ phép thử Bernoulli độc lập.<br>**Mode $m$:** $(n+1)p - 1 \le m \le (n+1)p$ |
| **Poisson**<br>$X \sim P(\lambda)$ | $k = 0,1,2,\dots$ | $e^{-\lambda}\frac{\lambda^k}{k!}$ | $\lambda$ | $\lambda$ | Đếm số sự kiện trong khoảng thời gian/không gian.<br>**Xấp xỉ $B(n,p)$:** $n$ lớn, $p$ nhỏ ($\lambda = np$) |
| **Đều**<br>$X \sim U(a, b)$ | $x \in [a, b]$ | $f(x) = \frac{1}{b-a}$ | $\frac{a+b}{2}$ | $\frac{(b-a)^2}{12}$ | $P(c < X < d) = \frac{d-c}{b-a}$ với $[c,d] \subset [a,b]$ |
| **Chuẩn**<br>$X \sim N(\mu, \sigma^2)$ | $x \in \mathbb{R}$ | $\frac{1}{\sigma\sqrt{2\pi}} e^{-\frac{(x-\mu)^2}{2\sigma^2}}$ | $\mu$ | $\sigma^2$ | Chuẩn hóa $Z = \frac{X-\mu}{\sigma} \sim N(0,1)$.<br>Đối xứng: $P(X < \mu) = P(X > \mu) = 0{,}5$ |
| **Mũ**<br>$X \sim E(\lambda)$ | $x \ge 0$ | $f(x) = \lambda e^{-\lambda x}$ | $\frac{1}{\lambda}$ | $\frac{1}{\lambda^2}$ | $F(x)=1-e^{-\lambda x}$; $P(X > t)=e^{-\lambda t}$.<br>**Không nhớ:** $P(X > t+s \mid X > s)=P(X > t)$ |
| **Khi bình phương**<br>$\chi^2(n)$ | $x > 0$ | $X = \sum_{i=1}^n Z_i^2$,<br>$Z_i \stackrel{iid}{\sim} N(0,1)$ | $n$ | $2n$ | Bậc tự do $n$; lệch phải; dùng cho phương sai mẫu $\frac{(n-1)S^2}{\sigma^2} \sim \chi^2(n-1)$ |
| **Student**<br>$t(n)$ | $x \in \mathbb{R}$ | $T = \frac{Z}{\sqrt{V/n}}$,<br>$Z \sim N(0,1), V \sim \chi^2(n)$ độc lập | $0$ $(n > 1)$ | $\frac{n}{n-2}$ $(n > 2)$ | Đối xứng quanh $0$; đuôi dày hơn $N(0,1)$; $n \ge 30 \Rightarrow t(n) \approx N(0,1)$ |

### 3.2. Quy ước PTIT: Hàm Laplace $\Phi_0(x)$ vs Hàm phân bố chuẩn tắc $\Phi(x)$
> **BẪY SỐ 1 KHI TRA BẢNG:** Phải nhìn rõ bảng đề cho bắt đầu từ $0$ ($\Phi_0(0)=0$) hay từ $-\infty$ ($\Phi(0)=0{,}5$)!

| Công thức | Dùng hàm Laplace $\Phi_0(x) = \frac{1}{\sqrt{2\pi}}\int_0^x e^{-t^2/2}dt$ *(chuẩn giáo trình PTIT)* | Dùng hàm phân bố chuẩn tắc $\Phi(x) = P(Z \le x)$ |
| :--- | :--- | :--- |
| **Liên hệ** | $\Phi_0(0) = 0$, $\Phi_0(+\infty) = 0{,}5$, **hàm lẻ:** $\Phi_0(-x) = -\Phi_0(x)$ | $\Phi(x) = 0{,}5 + \Phi_0(x)$, $\Phi(-x) = 1 - \Phi(x)$ |
| **$P(a < X < b)$** | $\Phi_0\!\left(\frac{b-\mu}{\sigma}\right) - \Phi_0\!\left(\frac{a-\mu}{\sigma}\right)$ | $\Phi\!\left(\frac{b-\mu}{\sigma}\right) - \Phi\!\left(\frac{a-\mu}{\sigma}\right)$ |
| **$P(X < b)$** | $0{,}5 + \Phi_0\!\left(\frac{b-\mu}{\sigma}\right)$ | $\Phi\!\left(\frac{b-\mu}{\sigma}\right)$ |
| **$P(X > a)$** | $0{,}5 - \Phi_0\!\left(\frac{a-\mu}{\sigma}\right)$ | $1 - \Phi\!\left(\frac{a-\mu}{\sigma}\right)$ |
| **$P(\lvert X - \mu \rvert < \varepsilon)$** | $2\Phi_0\!\left(\frac{\varepsilon}{\sigma}\right)$ | $2\Phi\!\left(\frac{\varepsilon}{\sigma}\right) - 1$ |

### 3.3. Định lý xấp xỉ Nhị thức $B(n,p)$ sang Chuẩn (Moivre–Laplace)
Khi $n$ lớn và $p$ không quá gần $0$ hoặc $1$ (thực hành: $np \ge 5$ và $nq \ge 5$):
- **Địa phương:** $P(X = k) \approx \dfrac{1}{\sqrt{npq}}\,\varphi\!\left(\dfrac{k - np}{\sqrt{npq}}\right)$, với $\varphi(x) = \dfrac{1}{\sqrt{2\pi}} e^{-x^2/2}$.
- **Tích phân:** $P(k_1 \le X \le k_2) \approx \Phi_0\!\left(\dfrac{k_2 - np}{\sqrt{npq}}\right) - \Phi_0\!\left(\dfrac{k_1 - np}{\sqrt{npq}}\right)$.

---

## 4. Chương 4 — Biến ngẫu nhiên 2 chiều

| Đại lượng | BNN 2 chiều rời rạc $p_{ij} = P(X=x_i, Y=y_j)$ | BNN 2 chiều liên tục $f_{X,Y}(x,y)$ |
| :--- | :--- | :--- |
| **Chuẩn hóa** | $\displaystyle\sum_i \sum_j p_{ij} = 1$ | $\displaystyle\int_{-\infty}^{+\infty}\int_{-\infty}^{+\infty} f_{X,Y}(x,y)\,dx\,dy = 1$ |
| **Phân bố biên** | $p_X(x_i) = \displaystyle\sum_j p_{ij}$ *(cộng hàng)*<br>$p_Y(y_j) = \displaystyle\sum_i p_{ij}$ *(cộng cột)* | $f_X(x) = \displaystyle\int_{-\infty}^{+\infty} f_{X,Y}(x,y)\,dy$<br>$f_Y(y) = \displaystyle\int_{-\infty}^{+\infty} f_{X,Y}(x,y)\,dx$ |
| **Có điều kiện** | $P(Y=y_j \mid X=x_i) = \frac{p_{ij}}{p_X(x_i)}$ | $f_{Y \mid X}(y \mid x) = \frac{f_{X,Y}(x,y)}{f_X(x)}$ |
| **Điều kiện độc lập** | $p_{ij} = p_X(x_i)\,p_Y(y_j),\; \forall i,j$ | $f_{X,Y}(x,y) = f_X(x)\,f_Y(y),\; \forall x,y$ |
| **$E(XY)$** | $\displaystyle\sum_i \sum_j x_i y_j\, p_{ij}$ | $\displaystyle\iint_{\mathbb{R}^2} xy\, f_{X,Y}(x,y)\,dx\,dy$ |

### Hiệp phương sai & Hệ số tương quan
- **Hiệp phương sai:** $\text{cov}(X,Y) = E(XY) - E(X)E(Y)$ *(có thể âm, dương hoặc bằng $0$ — **KHÔNG** phải luôn $\ge 0$!)*.
- **Hệ số tương quan:** $\rho_{XY} = \dfrac{\text{cov}(X,Y)}{\sigma_X \sigma_Y} \in [-1;\; 1]$.
- **Quan hệ độc lập vs không tương quan:** Nếu $X, Y$ độc lập thì $\text{cov}(X,Y) = 0 \iff \rho_{XY} = 0$ *(chiều ngược lại không đúng trong trường hợp tổng quát)*.
- **Phương sai tổ hợp tuyến tính:**
  $$D(aX + bY) = a^2 D(X) + b^2 D(Y) + 2ab\,\text{cov}(X,Y)$$

---

## 5. Chương 5 — Thống kê mẫu & Định lý giới hạn trung tâm

### 5.1. Công thức tính đặc trưng mẫu từ bảng số liệu
Cho mẫu kích thước $n = \sum n_i$ (nếu là **bảng ghép lớp** $[a_i; b_i]$, thay $x_i$ bằng **giá trị đại diện/tâm khoảng** $c_i = \frac{a_i + b_i}{2}$):

| Đặc trưng | Công thức | Ghi chú cực quan trọng (chuẩn PTIT & Casio) |
| :--- | :--- | :--- |
| **Trung bình mẫu** | $\bar{x} = \frac{1}{n}\sum_{i=1}^k n_i x_i$ | Trên Casio 570/580: ký hiệu $\bar{x}$ |
| **Phương sai mẫu chưa hiệu chỉnh** | $\hat{s}^2 = \frac{1}{n}\sum_{i=1}^k n_i (x_i - \bar{x})^2 = \overline{x^2} - (\bar{x})^2$ | Trên Casio: ký hiệu $\sigma_x^2$ (chệch!) |
| **Phương sai mẫu hiệu chỉnh** | $s^2 = \frac{1}{n-1}\sum_{i=1}^k n_i (x_i - \bar{x})^2 = \frac{n}{n-1}\hat{s}^2$ | **Đề thi PTIT gọi tắt là "phương sai mẫu $s^2$"** (xác nhận qua Câu 24 Đề mẫu 105!). Trên Casio: ký hiệu $s_x^2$ |
| **Độ lệch chuẩn mẫu hiệu chỉnh** | $s = \sqrt{s^2}$ | Trên Casio: ký hiệu $s_x$ |
| **Tần suất mẫu** | $f = \frac{m}{n}$ | $m$: số phần tử có tính chất $A$ trong mẫu |

### 5.2. Phân bố của các thống kê mẫu & Định lý giới hạn trung tâm (CLT)
Khi tổng thể $X \sim N(\mu, \sigma^2)$ và $(X_1,\dots,X_n)$ là mẫu ngẫu nhiên kích thước $n$:
1. **Trung bình mẫu:** $\bar{X} \sim N\!\left(\mu,\; \dfrac{\sigma^2}{n}\right) \implies U = \dfrac{\bar{X} - \mu}{\sigma / \sqrt{n}} \sim N(0, 1)$.
2. **Thống kê Student:** $T = \dfrac{\bar{X} - \mu}{S / \sqrt{n}} = \dfrac{\bar{X} - \mu}{S}\sqrt{n} \sim t(n-1)$.
3. **Thống kê Khi bình phương:** $\chi^2 = \dfrac{(n-1)S^2}{\sigma^2} \sim \chi^2(n-1)$.
4. **Định lý giới hạn trung tâm (CLT):** Dù $X$ có phân bố bất kỳ (có $\mu, \sigma^2$ hữu hạn), khi $n$ đủ lớn ($n \ge 30$):
   $$\bar{X} \approx N\!\left(\mu,\; \frac{\sigma^2}{n}\right), \qquad \frac{\bar{X} - \mu}{S/\sqrt{n}} \approx N(0, 1), \qquad \frac{f - p}{\sqrt{p(1-p)/n}} \approx N(0,1)$$

---

## 6. Chương 6 — Bảng quyết định Khoảng tin cậy & Cỡ mẫu

### 6.1. Ước lượng điểm chuẩn cần nhớ
- $\bar{X}$ là ước lượng **không chệch, vững, hiệu quả** của kỳ vọng $\mu$.
- $S^2$ (chia $n-1$) là ước lượng **không chệch** của $\sigma^2$; còn $\hat{S}^2$ (chia $n$) là ước lượng **chệch** vì $E(\hat{S}^2) = \frac{n-1}{n}\sigma^2$.
- $f = m/n$ là ước lượng **không chệch, vững** của tỷ lệ $p$.

### 6.2. Bảng công thức Khoảng tin cậy đối xứng (độ tin cậy $\gamma = 1 - \alpha$)
| Đối tượng & Trường hợp | Điều kiện nhận diện | Khoảng tin cậy đối xứng $(\hat{\theta} - \varepsilon;\; \hat{\theta} + \varepsilon)$ | Độ chính xác (sai số) $\varepsilon$ |
| :--- | :--- | :--- | :--- |
| **Kỳ vọng $\mu$ — TH1** | **Biết $\sigma$** *(tổng thể chuẩn hoặc $n \ge 30$)* | $\bar{x} \pm u_{\alpha/2}\frac{\sigma}{\sqrt{n}}$ | $\varepsilon = u_{\alpha/2}\frac{\sigma}{\sqrt{n}}$ |
| **Kỳ vọng $\mu$ — TH2** | **Chưa biết $\sigma$, cỡ mẫu lớn $n \ge 30$** | $\bar{x} \pm u_{\alpha/2}\frac{s}{\sqrt{n}}$ | $\varepsilon = u_{\alpha/2}\frac{s}{\sqrt{n}}$ |
| **Kỳ vọng $\mu$ — TH3** | **Chưa biết $\sigma$, $n < 30$, tổng thể chuẩn** | $\bar{x} \pm t_{\alpha/2}^{(n-1)}\frac{s}{\sqrt{n}}$ | $\varepsilon = t_{\alpha/2}^{(n-1)}\frac{s}{\sqrt{n}}$ |
| **Tỷ lệ $p$** | $n$ đủ lớn ($nf \ge 5, n(1-f) \ge 5$) | $f \pm u_{\alpha/2}\sqrt{\frac{f(1-f)}{n}}$ | $\varepsilon = u_{\alpha/2}\sqrt{\frac{f(1-f)}{n}}$ |

### 6.3. Khoảng tin cậy một phía (tối đa / tối thiểu)
Thay $u_{\alpha/2} \to u_\alpha$ và $t_{\alpha/2}^{(n-1)} \to t_\alpha^{(n-1)}$, ký hiệu $\varepsilon_1$ là sai số 1 phía tương ứng:
- **Ước lượng tối đa** (tìm cận trên $\theta < \dots$): $\left(-\infty;\; \hat{\theta} + \varepsilon_1\right)$ *(với tỷ lệ $p$: $(0;\; f + \varepsilon_1)$)*.
- **Ước lượng tối thiểu** (tìm cận dưới $\theta > \dots$): $\left(\hat{\theta} - \varepsilon_1;\; +\infty\right)$ *(với tỷ lệ $p$: $(f - \varepsilon_1;\; 1)$)*.

### 6.4. Ba bài toán đặc biệt rất hay ra thi
1. **Đọc ngược tâm & sai số từ KTC đối xứng $(a; b)$** *(ra 3 câu trong Đề mẫu 105!)*:
   - Tâm mẫu ($\bar{x}$ hoặc $f$): $\dfrac{a + b}{2}$
   - Sai số (độ chính xác): $\varepsilon = \dfrac{b - a}{2}$
   - Độ dài khoảng tin cậy: $L = b - a = 2\varepsilon$
2. **Tìm cỡ mẫu tối thiểu $n$** để sai số không vượt quá $\varepsilon_0$ *(luôn **làm tròn LÊN** số nguyên $\lceil \cdot \rceil$)*:
   - Cho kỳ vọng $\mu$: $n \ge \left(\dfrac{u_{\alpha/2}\cdot \sigma}{\varepsilon_0}\right)^2$ *(chưa biết $\sigma$ thay bằng $s$)*.
   - Cho tỷ lệ $p$: $n \ge \dfrac{u_{\alpha/2}^2\, f(1-f)}{\varepsilon_0^2}$. Nếu **chưa biết $f$**, dùng chặn trên $f(1-f) \le 0{,}25 \Rightarrow n \ge \dfrac{u_{\alpha/2}^2}{4\varepsilon_0^2}$.
3. **Ước lượng kích thước quần thể $N$ (đánh bắt – thả lại):**
   - Đánh dấu $M$ cá thể, thả lại; bắt lại $n$ cá thể thấy $m$ cá thể có dấu ($f = m/n$).
   - Lập KTC $(p_1;\; p_2)$ cho $p = M/N \implies$ KTC cho kích thước tổng thể $N$ *(nhớ **đảo chiều**)*:
     $$\frac{M}{p_2} < N < \frac{M}{p_1}$$

---

## 7. Chương 7 — Bảng quyết định Kiểm định giả thiết

### 7.1. Nguyên tắc đặt giả thiết & kết luận
- $H_0$ luôn chứa dấu bằng ($=$) với **tham số tổng thể** ($\mu = \mu_0$ hoặc $p = p_0$), **TUYỆT ĐỐI KHÔNG** chứa giá trị mẫu ($\bar{x}, f$).
- $H_1$ phản ánh nghi ngờ / điều cần chứng minh ("khác" $\to \ne$; "tăng / lớn hơn" $\to >$; "giảm / nhỏ hơn" $\to <$).
- **Sai lầm loại I** ($\alpha$): Bác bỏ $H_0$ khi $H_0$ đúng. **Sai lầm loại II** ($\beta$): Chấp nhận $H_0$ khi $H_0$ sai.
- **Quy tắc bác bỏ:**
  - Theo miền bác bỏ: $T_{qs} \in W_\alpha \implies$ **Bác bỏ $H_0$, chấp nhận $H_1$**. Ngược lại: Chưa đủ cơ sở bác bỏ $H_0$.
  - Theo $p$-value: $p\text{-value} < \alpha \implies$ **Bác bỏ $H_0$**.

### 7.2. Bảng chọn tiêu chuẩn kiểm định $T_{qs}$ & Miền bác bỏ $W_\alpha$
| Bài toán kiểm định | Điều kiện | Công thức thống kê kiểm định $T_{qs}$ | $H_1: \theta \ne \theta_0$<br>*(2 phía)* | $H_1: \theta > \theta_0$<br>*(phải)* | $H_1: \theta < \theta_0$<br>*(trái)* |
| :--- | :--- | :--- | :---: | :---: | :---: |
| **1 kỳ vọng**<br>$H_0: \mu = \mu_0$ | **TH1:** Biết $\sigma$ | $U_{qs} = \frac{\bar{x} - \mu_0}{\sigma}\sqrt{n}$ | $\lvert U_{qs}\rvert > u_{\alpha/2}$ | $U_{qs} > u_\alpha$ | $U_{qs} < -u_\alpha$ |
| **1 kỳ vọng**<br>$H_0: \mu = \mu_0$ | **TH2:** Chưa biết $\sigma$, $n \ge 30$ | $U_{qs} = \frac{\bar{x} - \mu_0}{s}\sqrt{n}$ | $\lvert U_{qs}\rvert > u_{\alpha/2}$ | $U_{qs} > u_\alpha$ | $U_{qs} < -u_\alpha$ |
| **1 kỳ vọng**<br>$H_0: \mu = \mu_0$ | **TH3:** Chưa biết $\sigma$, $n < 30$, chuẩn | $T_{qs} = \frac{\bar{x} - \mu_0}{s}\sqrt{n}$ | $\lvert T_{qs}\rvert > t_{\alpha/2}^{(n-1)}$ | $T_{qs} > t_\alpha^{(n-1)}$ | $T_{qs} < -t_\alpha^{(n-1)}$ |
| **1 tỷ lệ**<br>$H_0: p = p_0$ | $np_0 \ge 5, n(1-p_0) \ge 5$ | $U_{qs} = \frac{f - p_0}{\sqrt{p_0(1-p_0)}}\sqrt{n}$ | $\lvert U_{qs}\rvert > u_{\alpha/2}$ | $U_{qs} > u_\alpha$ | $U_{qs} < -u_\alpha$ |
| **2 kỳ vọng** *(mở rộng PTIT)*<br>$H_0: \mu_1 = \mu_2$ | Biết $\sigma_1, \sigma_2$ (hoặc $n_1, n_2 \ge 30$ thay $s_1, s_2$) | $U_{qs} = \frac{\bar{x}_1 - \bar{x}_2}{\sqrt{\frac{\sigma_1^2}{n_1} + \frac{\sigma_2^2}{n_2}}}$ | $\lvert U_{qs}\rvert > u_{\alpha/2}$ | $U_{qs} > u_\alpha$ | $U_{qs} < -u_\alpha$ |
| **2 tỷ lệ** *(mở rộng PTIT)*<br>$H_0: p_1 = p_2$ | $n_1, n_2$ lớn; $\bar{f} = \frac{m_1+m_2}{n_1+n_2}$ | $U_{qs} = \frac{f_1 - f_2}{\sqrt{\bar{f}(1-\bar{f})\left(\frac{1}{n_1} + \frac{1}{n_2}\right)}}$ | $\lvert U_{qs}\rvert > u_{\alpha/2}$ | $U_{qs} > u_\alpha$ | $U_{qs} < -u_\alpha$ |

> **Lưu ý mẫu số kiểm định tỷ lệ:** Trong **Khoảng tin cậy** dùng $f(1-f)$, nhưng trong **Kiểm định 1 tỷ lệ** dùng **$p_0(1-p_0)$**!

---

## 8. Bẫy hay gặp & Mẹo ăn điểm nhanh trong phòng thi

1. **Bẫy Hệ đầy đủ vs Xung khắc (Câu 4 Đề mẫu 105):** Kiểm tra 4 sản phẩm, gọi $A,B,C,D$ là có $1,2,3,4$ sản phẩm tốt $\implies$ **THIẾU** biến cố "0 sản phẩm tốt" nên **KHÔNG** phải hệ đầy đủ, chỉ là các biến cố **xung khắc**.
2. **Bẫy De Morgan (Câu 5 Đề mẫu 105):** $P(\bar{A} \cap \bar{B}) = 1 - P(A \cup B)$, KHÔNG phải $P(AB)$ hay $(1-P(A))(1-P(B))$ (chỉ nhân được khi $A, B$ độc lập!).
3. **Bẫy dấu $<$ và $\le$ ở BNN rời rạc (Câu 12 Đề mẫu 105):** $P(1 < X < 4)$ KHÔNG lấy $X=1$ và KHÔNG lấy $X=4$. Nếu ô chứa ẩn $k$ nằm ở $X=4$, không cần tốn thời gian tìm $k$!
4. **Mẹo đối xứng cho BNN liên tục (Câu 15 Đề mẫu 105):** Nếu $f(x)$ đối xứng qua $x_0$ trên $[a,b]$ (ví dụ $(x-2)(4-x)$ đối xứng qua $3$) thì $E(X)=3$ và $P(X < 3) = \frac{1}{2}$ ngay lập tức, không cần tích phân!
5. **Bẫy quên tìm $k$ trước khi tính $E(X)$ (Câu 14 Đề mẫu 105):** Luôn kiểm tra $\int f(x)dx = 1$ (nhớ đúng độ dài miền $[a,b]$!) để tìm $k$ trước.
6. **Bẫy $\Phi_0$ vs $\Phi$:** Nếu bảng có $\Phi_0(0)=0$ thì $P(X < b) = 0{,}5 + \Phi_0(z)$, $P(X > a) = 0{,}5 - \Phi_0(z)$. Quên cộng/trừ $0{,}5$ là mất điểm oan.
7. **Bẫy dấu của $\text{cov}(X,Y)$:** Hiệp phương sai có thể **âm, dương hoặc 0**. Không bao giờ chọn khẳng định "$\text{cov}(X,Y) \ge 0$ luôn đúng".
8. **Bẫy chia $n-1$ vs chia $n$ (Câu 24 Đề mẫu 105):** Đề PTIT hỏi "phương sai mẫu $s^2$" $\implies$ **chia cho $n-1$** (trên Casio bấm lấy $s_x^2$, KHÔNG lấy $\sigma_x^2$).
9. **Bẫy bảng ghép lớp (Câu 23 Đề mẫu 105):** Phải nhập **tâm khoảng** $c_i = \frac{a_i+b_i}{2}$ vào cột $x$ của Casio (chế độ `STAT` bật `Frequency: ON`).
10. **Mẹo "đọc ngược" KTC trong 5 giây (Câu 26, 28, 29 Đề mẫu 105):** Cho KTC đối xứng $(a; b)$ hỏi $\bar{x}$ hoặc $f \implies$ bấm ngay $\frac{a+b}{2}$. Cho dạng $[f - \varepsilon;\; f + \varepsilon]$ thì đọc thẳng số $f$ đứng trước dấu $\pm$.
11. **Bẫy Kiểm định 1 phía vs 2 phía (Câu 27 Đề mẫu 105):** Đối thiết $H_1: \mu < \mu_0$ hay $\mu > \mu_0$ dùng **$u_\alpha$ / $t_\alpha$**, KHÔNG dùng $u_{\alpha/2}$!
12. **Bẫy đặt $H_1$ với số mẫu & phần trăm (Câu 25 Đề mẫu 105):** $6\% = 0{,}06$ (tránh chọn nhầm $0{,}6$), và $H_1$ phải so sánh với $p_0 = 0{,}06$, KHÔNG so sánh với $26/300$.
13. **Bẫy làm tròn cỡ mẫu $n$:** Tìm cỡ mẫu tối thiểu $n$ luôn **làm tròn LÊN** (ví dụ $800{,}33 \to 801$).
