INSERT INTO problem (id, title, subject, difficulty, description, sample_input, sample_output, starter_python, starter_java) VALUES
(1, 'Tổng hai số (A + B)', 'DSA', 'EASY',
 'Cho hai số nguyên a và b trên cùng một dòng. Hãy tính và in ra tổng a + b.',
 '1 2', '3',
 'a, b = map(int, input().split())\nprint(a + b)',
 'import java.util.*;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    System.out.println(sc.nextLong() + sc.nextLong());\n  }\n}'),
(2, 'Tổng dãy n số nguyên', 'DSA', 'EASY',
 'Dòng đầu chứa số nguyên n (1 <= n <= 10^5). Dòng thứ hai chứa n số nguyên. Tính tổng các phần tử.',
 '3\n1 2 3', '6',
 'n = int(input())\narr = list(map(int, input().split()))\nprint(sum(arr))',
 'import java.util.*;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    int n = sc.nextInt(); long s = 0;\n    for (int i = 0; i < n; i++) s += sc.nextLong();\n    System.out.println(s);\n  }\n}'),
(3, 'Phần tử lớn nhất', 'DSA', 'EASY',
 'Cho số nguyên n và mảng gồm n số nguyên. Tìm và in ra giá trị lớn nhất trong mảng.',
 '4\n3 9 2 5', '9',
 'n = int(input())\narr = list(map(int, input().split()))\nprint(max(arr))',
 'import java.util.*;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    int n = sc.nextInt(); long mx = Long.MIN_VALUE;\n    for (int i = 0; i < n; i++) mx = Math.max(mx, sc.nextLong());\n    System.out.println(mx);\n  }\n}'),
(4, 'Kiểm tra số nguyên tố', 'DSA', 'MEDIUM',
 'Cho số nguyên dương n (1 <= n <= 10^9). In ra YES nếu n là số nguyên tố, ngược lại in NO.',
 '17', 'YES',
 'n = int(input())\nif n < 2:\n    print("NO")\nelse:\n    ok = True\n    i = 2\n    while i * i <= n:\n        if n % i == 0:\n            ok = False\n            break\n        i += 1\n    print("YES" if ok else "NO")',
 'import java.util.*;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    long n = sc.nextLong();\n    if (n < 2) { System.out.println("NO"); return; }\n    for (long i = 2; i * i <= n; i++) if (n % i == 0) { System.out.println("NO"); return; }\n    System.out.println("YES");\n  }\n}'),
(5, 'Đếm từ trong chuỗi', 'NETWORK_PROG', 'EASY',
 'Cho một dòng văn bản gồm các từ cách nhau bởi khoảng trắng. Đếm số lượng từ hợp lệ.',
 'PTIT Arena Network Battle', '4',
 'print(len(input().split()))',
 'import java.util.*;\npublic class Main {\n  public static void main(String[] args) {\n    Scanner sc = new Scanner(System.in);\n    String line = sc.nextLine().trim();\n    System.out.println(line.isEmpty() ? 0 : line.split("\\s+").length);\n  }\n}');

INSERT INTO problem_test_case (problem_id, input_data, expected_output, is_sample) VALUES
(1, '1 2\n', '3', TRUE),
(1, '-5 10\n', '5', FALSE),
(1, '1000000000 2000000000\n', '3000000000', FALSE),
(2, '3\n1 2 3\n', '6', TRUE),
(2, '5\n10 -2 4 8 0\n', '20', FALSE),
(2, '1\n42\n', '42', FALSE),
(3, '4\n3 9 2 5\n', '9', TRUE),
(3, '3\n-10 -3 -7\n', '-3', FALSE),
(3, '5\n1 1 1 1 1\n', '1', FALSE),
(4, '17\n', 'YES', TRUE),
(4, '1\n', 'NO', FALSE),
(4, '999999937\n', 'YES', FALSE),
(5, 'PTIT Arena Network Battle\n', '4', TRUE),
(5, '  hello   world  \n', '2', FALSE);

-- Quiz: Cấu trúc dữ liệu & Giải thuật (DSA)
INSERT INTO quiz_question (subject, question, option_a, option_b, option_c, option_d, correct_option) VALUES
('DSA', 'Độ phức tạp thời gian trung bình của QuickSort là bao nhiêu?', 'O(n)', 'O(n log n)', 'O(n^2)', 'O(log n)', 'B'),
('DSA', 'Cấu trúc dữ liệu nào hoạt động theo nguyên tắc LIFO?', 'Queue', 'Stack', 'Linked List', 'Binary Heap', 'B'),
('DSA', 'Tìm kiếm nhị phân (Binary Search) yêu cầu mảng đầu vào phải như thế nào?', 'Đã được sắp xếp', 'Không có phần tử âm', 'Số phần tử là lũy thừa của 2', 'Các phần tử khác nhau đôi một', 'A'),
('DSA', 'Độ phức tạp không gian của thuật toán MergeSort trên mảng n phần tử là?', 'O(1)', 'O(log n)', 'O(n)', 'O(n log n)', 'C'),
('DSA', 'Thuật toán Dijkstra dùng để tìm đường đi ngắn nhất khi nào?', 'Đồ thị có trọng số âm', 'Đồ thị không có trọng số âm', 'Chỉ dùng cho cây nhị phân', 'Đồ thị vô hướng không trọng số', 'B'),

-- Quiz: Mạng máy tính (COMPUTER_NETWORK)
('COMPUTER_NETWORK', 'Mô hình OSI có bao nhiêu tầng?', '4', '5', '7', '6', 'C'),
('COMPUTER_NETWORK', 'Giao thức HTTP mặc định sử dụng cổng (port) nào?', '21', '22', '80', '443', 'C'),
('COMPUTER_NETWORK', 'Giao thức nào ở tầng Transport đảm bảo truyền dữ liệu tin cậy, có thứ tự?', 'UDP', 'TCP', 'IP', 'ICMP', 'B'),
('COMPUTER_NETWORK', 'Địa chỉ IPv4 có độ dài bao nhiêu bit?', '16 bit', '32 bit', '64 bit', '128 bit', 'B'),
('COMPUTER_NETWORK', 'Giao thức DNS dùng để làm gì?', 'Cấp phát IP động', 'Phân giải tên miền sang địa chỉ IP', 'Mã hóa gói tin', 'Định tuyến giữa các AS', 'B'),

-- Quiz: Cơ sở dữ liệu (DATABASE)
('DATABASE', 'Lệnh SQL nào dùng để lấy dữ liệu từ bảng?', 'UPDATE', 'INSERT', 'SELECT', 'DELETE', 'C'),
('DATABASE', 'Trong ACID, chữ I đại diện cho tính chất nào?', 'Integrity', 'Isolation', 'Index', 'Idempotency', 'B'),
('DATABASE', 'Khóa ngoại (Foreign Key) dùng để đảm bảo tính chất gì?', 'Toàn vẹn tham chiếu', 'Tốc độ truy vấn O(1)', 'Mã hóa dữ liệu', 'Phân mảnh ngang', 'A'),
('DATABASE', 'Dạng chuẩn 3NF yêu cầu không có phụ thuộc hàm nào?', 'Phụ thuộc bộ phận', 'Phụ thuộc bắc cầu vào khóa chính', 'Phụ thuộc đa trị', 'Phụ thuộc nối', 'B'),
('DATABASE', 'Cấu trúc dữ liệu phổ biến nhất cho Index trong MySQL InnoDB là gì?', 'Hash Table', 'B+ Tree', 'Trie', 'Skip List', 'B'),

-- Quiz: Lập trình mạng (NETWORK_PROG)
('NETWORK_PROG', 'Trong Socket TCP, hàm nào phía Server dùng để chờ kết nối từ Client?', 'connect()', 'accept()', 'sendto()', 'fork()', 'B'),
('NETWORK_PROG', 'Lớp nào trong Java đại diện cho một kết nối TCP phía Client?', 'DatagramSocket', 'Socket', 'ServerSocket', 'InetAddress', 'B'),
('NETWORK_PROG', 'Định dạng dữ liệu phổ biến nhất trong RESTful API hiện đại là?', 'XML', 'JSON', 'CSV', 'YAML', 'B'),
('NETWORK_PROG', 'HTTP status code 429 có ý nghĩa gì?', 'Not Found', 'Unauthorized', 'Too Many Requests', 'Bad Gateway', 'C'),
('NETWORK_PROG', 'Cơ chế nào cho phép server đẩy dữ liệu một chiều thời gian thực qua HTTP?', 'Server-Sent Events (SSE)', 'SMTP', 'FTP', 'ARP', 'A');
