package com.example.lab7;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class EchoServer {
    private static final int PORT = 12345;

    public static void main(String[] args) {
        System.out.println("Сервер запущен на порту " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Подключился клиент: " + clientSocket.getInetAddress());
                    handleClient(clientSocket);
                } catch (IOException e) {
                    System.err.println("Ошибка при обработке клиента: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка в работе сервера: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8)
                );
                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8),
                        true
                )
        ) {
            String inputLine;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

            while ((inputLine = in.readLine()) != null) {
                System.out.println("Получено от клиента: " + inputLine);

                String timePrefix = "[" + LocalTime.now().format(formatter) + "] ";
                String response = timePrefix + inputLine;

                out.println(response);
                System.out.println("Отправлен эхо-ответ: " + response);

                if ("bye".equalsIgnoreCase(inputLine.trim())) {
                    System.out.println("Получена команда завершения сессии.");
                    break;
                }
            }
            System.out.println("Клиент отключился: " + clientSocket.getInetAddress());
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при работе с клиентом: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                /* ignore */
            }
        }
    }
}