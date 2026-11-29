import socket

client_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
client_socket.connect(('localhost', 9999))

while True:
    msg = input("Nhập chuỗi (nhập 'quit' để thoát): ")
    client_socket.send(msg.encode('utf-8'))
    
    if msg == "quit":
        print("Đã đóng kết nối.")
        break
        
    response = client_socket.recv(1024).decode('utf-8')
    print(f"Server phản hồi: {response}")

client_socket.close()