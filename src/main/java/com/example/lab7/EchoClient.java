package com.example.lab7;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

public class EchoClient {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {
        try (
                Socket socket = new Socket(HOST, PORT);
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
                );
                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                        true
                );
                BufferedReader stdin = new BufferedReader(
                        new InputStreamReader(System.in, StandardCharsets.UTF_8)
                )
        ) {

            System.out.println("Подключено к серверу. Вводите строки (Ctrl+D или 'bye' для выхода):");
            String userInput;

            while ((userInput = stdin.readLine()) != null) {
                out.println(userInput);

                String response = in.readLine();
                if (response == null) {
                    System.out.println("Сервер разорвал соединение.");
                    break;
                }

                System.out.println("Ответ сервера: " + response);

                if ("bye".equalsIgnoreCase(userInput.trim())) {
                    System.out.println("Сессия завершена по команде bye.");
                    break;
                }
            }
        } catch (UnknownHostException e) {
            System.err.println("Неизвестный хост: " + HOST);
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }
}
