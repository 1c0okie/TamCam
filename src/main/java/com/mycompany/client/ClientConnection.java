/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author Admin
 */
package com.mycompany.client;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Quản lý kết nối socket tới server và luồng đọc thông điệp.
 */
public class ClientConnection {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Thread reader;
    private volatile boolean open = false;

    /** Kết nối tới host:port và bắt đầu thread đọc, chuyển tiếp về callback. */
    public void connect(String host, int port, Consumer<String> onMessage) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        open = true;
        reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    onMessage.accept(line);
                }
            } catch (IOException ignored) {
            } finally {
                open = false;
            }
        });
        reader.setDaemon(true); // không ngăn JVM thoát
        reader.start();
    }

    /** Gửi một lệnh dạng chuỗi tới server. */
    public void send(String command) {
        if (open && out != null)
            out.println(command);
    }

    /** Đóng socket và đánh dấu trạng thái ngắt kết nối. */
    public void close() {
        try {
            if (socket != null)
                socket.close();
        } catch (IOException ignored) {
        } finally {
            open = false;
        }
    }

    /** Trạng thái đã kết nối hay chưa. */
    public boolean isConnected() {
        return open;
    }
}
