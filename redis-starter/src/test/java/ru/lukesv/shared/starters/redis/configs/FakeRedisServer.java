package ru.lukesv.shared.starters.redis.configs;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Фейковый сервер redis для тестов.
 *
 * <p>Запоминает все полученные команды и отвечает на них минимально допустимым образом: {@code
 * HELLO} — пустым RESP3 map, {@code PING} — {@code PONG}, остальные команды — {@code OK}.
 */
final class FakeRedisServer implements AutoCloseable {
  // region Fields

  private final ServerSocket serverSocket;

  private final List<List<String>> commands = new CopyOnWriteArrayList<>();

  // endregion
  // region Constructors

  FakeRedisServer() throws IOException {
    serverSocket = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
    Thread.ofVirtual().start(this::acceptConnections);
  }

  // endregion
  // region Methods

  String getHost() {
    return serverSocket.getInetAddress().getHostAddress();
  }

  int getPort() {
    return serverSocket.getLocalPort();
  }

  /** Возвращает полученные команды в порядке поступления. */
  List<List<String>> getCommands() {
    return List.copyOf(commands);
  }

  @Override
  public void close() throws IOException {
    serverSocket.close();
  }

  private void acceptConnections() {
    while (!serverSocket.isClosed()) {
      try {
        Socket socket = serverSocket.accept();
        Thread.ofVirtual().start(() -> handleConnection(socket));
      } catch (IOException e) {
        return;
      }
    }
  }

  private void handleConnection(Socket socket) {
    try (socket) {
      InputStream in = new BufferedInputStream(socket.getInputStream());
      OutputStream out = socket.getOutputStream();
      while (true) {
        List<String> command = readCommand(in);
        if (command == null) {
          return;
        }
        commands.add(command);
        out.write(reply(command).getBytes(StandardCharsets.UTF_8));
        out.flush();
      }
    } catch (IOException e) {
      // Клиент закрыл соединение.
    }
  }

  private static String reply(List<String> command) {
    return switch (command.getFirst().toUpperCase(Locale.ROOT)) {
      case "HELLO" -> "%0\r\n";
      case "PING" -> "+PONG\r\n";
      default -> "+OK\r\n";
    };
  }

  /** Читает команду в формате RESP array of bulk strings, или возвращает null при EOF. */
  private static List<String> readCommand(InputStream in) throws IOException {
    String header = readLine(in);
    if (header == null) {
      return null;
    }
    int size = Integer.parseInt(header.substring(1));
    List<String> command = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      int length = Integer.parseInt(readLine(in).substring(1));
      command.add(new String(in.readNBytes(length), StandardCharsets.UTF_8));
      readLine(in);
    }
    return command;
  }

  private static String readLine(InputStream in) throws IOException {
    StringBuilder line = new StringBuilder();
    int current;
    while ((current = in.read()) != -1) {
      if (current == '\r') {
        in.read();
        return line.toString();
      }
      line.append((char) current);
    }
    return null;
  }

  // endregion
}
