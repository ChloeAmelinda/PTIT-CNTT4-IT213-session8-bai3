# Phân Tích Các Phép Đo Khoảng Cách Trong PGVector

Bài báo cáo này phân tích và so sánh các phép đo khoảng cách vector được hỗ trợ trong PostgreSQL bằng PGVector (`pgvector`), bao gồm Cosine Similarity, L2 Distance, và Dot Product. Đồng thời, giải thích lý do tại sao Cosine Similarity thường là sự lựa chọn tối ưu nhất cho tìm kiếm ngữ nghĩa văn bản trong bài toán NLP.

---

## 1. L2 Distance (Khoảng Cách Euclidean)

**Khái niệm:** L2 Distance (còn gọi là khoảng cách Euclidean) là khoảng cách đường thẳng giữa hai điểm trong không gian đa chiều. 

**Công thức:** $d(A, B) = \sqrt{\sum_{i=1}^{n} (A_i - B_i)^2}$

**Đặc điểm:**
- Đo lường khoảng cách tuyệt đối về "độ lớn" và "vị trí" của hai vector.
- Rất nhạy cảm với sự khác biệt về chiều dài (magnitude) của vector. Nếu một tài liệu dài và một tài liệu ngắn có nội dung tương tự nhau, vector biểu diễn của chúng có thể có độ lớn khác nhau, dẫn đến khoảng cách L2 lớn.

**Ứng dụng:** Thường được sử dụng trong nhận dạng hình ảnh, hệ thống gợi ý dựa trên user-item (collaborative filtering), nơi cả hướng và độ lớn đều có ý nghĩa.

---

## 2. Inner Product / Dot Product (Tích Vô Hướng)

**Khái niệm:** Dot Product là tổng tích của các thành phần tương ứng của hai vector.

**Công thức:** $A \cdot B = \sum_{i=1}^{n} (A_i \times B_i)$

**Đặc điểm:**
- Kết quả không giới hạn trong một khoảng cụ thể (có thể âm, dương, lớn tùy ý).
- Phụ thuộc rất lớn vào độ lớn (magnitude) của hai vector. Các vector có giá trị lớn hơn sẽ sinh ra giá trị Dot Product lớn hơn, bất kể chúng có cùng hướng hay không.
- Tính toán rất nhanh và hiệu quả.

**Ứng dụng:** Nếu các vector đã được chuẩn hóa (normalized to unit length - chiều dài bằng 1), Dot Product tương đương với Cosine Similarity. Tuy nhiên, nếu chưa chuẩn hóa, nó thường được dùng trong các bài toán ưu tiên các mục tiêu có độ lớn cao (ví dụ: gợi ý bài viết phổ biến).

---

## 3. Cosine Similarity (Khoảng Cách Cosin)

**Khái niệm:** Cosine Similarity đo lường góc giữa hai vector trong không gian đa chiều. Phép đo khoảng cách Cosine (Cosine Distance) thường được tính bằng $1 - \text{Cosine Similarity}$.

**Công thức:** $\cos(\theta) = \frac{A \cdot B}{\|A\| \|B\|}$

**Đặc điểm:**
- Chỉ quan tâm đến "hướng" của vector, bỏ qua "độ lớn".
- Kết quả của Cosine Similarity luôn nằm trong khoảng $[-1, 1]$:
  - `1`: Hai vector hoàn toàn cùng hướng (tương đồng tuyệt đối).
  - `0`: Hai vector trực giao (không liên quan).
  - `-1`: Hai vector ngược hướng hoàn toàn.
- Nếu cả hai vector đều được chuẩn hóa (unit magnitude), Cosine Similarity tương đương với Dot Product.

**Ứng dụng:** Đây là phép đo phổ biến nhất trong Xử lý Ngôn ngữ Tự nhiên (NLP) và tìm kiếm thông tin (Information Retrieval).

---

## Tại sao Cosine Similarity lại phù hợp nhất cho NLP và tìm kiếm ngữ nghĩa văn bản?

Trong bài toán NLP, các đoạn văn bản (chunks) được chuyển đổi thành các vector (embeddings) thông qua các mô hình ngôn ngữ lớn (LLM). Cosine Similarity được ưu tiên sử dụng vì các lý do sau:

1. **Không Bị Ảnh Hưởng Bởi Độ Dài Tài Liệu:** Trong hệ thống RAG, câu hỏi của người dùng thường rất ngắn (ví dụ: "Làm thế nào để học Java?"), trong khi tài liệu ngữ cảnh có thể rất dài (hàng nghìn từ). Sự khác biệt về số lượng từ sẽ tạo ra các vector có độ lớn hoàn toàn khác nhau. L2 Distance sẽ cho kết quả sai lệch vì khoảng cách giữa hai vector này lớn. Ngược lại, Cosine Similarity chỉ quan tâm đến "góc" (hướng của ý nghĩa ngữ nghĩa), giúp đối sánh chính xác một câu hỏi ngắn với một đoạn văn dài chứa câu trả lời.

2. **Bản Chất Của Mô Hình Ngôn Ngữ (Embedding Models):** Hầu hết các mô hình embedding phổ biến (như OpenAI `text-embedding-ada-002` hoặc `text-embedding-3-small`, các mô hình sentence-transformers) đều được huấn luyện tối ưu hóa bằng Cosine Similarity. Hơn nữa, OpenAI mặc định xuất ra các vector đã được chuẩn hóa chiều dài bằng 1 (normalized). Do đó, phép tính Cosine hay Dot Product lúc này là một, nhưng việc sử dụng thuật toán Cosine Distance đảm bảo tính nhất quán về lý thuyết đo lường ngữ nghĩa.

3. **Ngưỡng Lọc Dễ Cấu Hình (Thresholding):** Vì giá trị Cosine Similarity nằm trong khoảng từ $[-1, 1]$ (hoặc $[0, 1]$ đối với embeddings không có giá trị âm), việc cấu hình các ngưỡng phòng thủ (như yêu cầu của đề bài: `similarityThreshold = 0.75`) rất trực quan và dễ hiểu đối với các kỹ sư hệ thống.

**Kết luận:** Với khả năng tập trung vào sự phân bổ từ ngữ và ý nghĩa (hướng vector) thay vì độ dài (độ lớn vector), Cosine Similarity là thước đo đáng tin cậy nhất để tìm kiếm tài liệu tương đồng trong các ứng dụng RAG.
