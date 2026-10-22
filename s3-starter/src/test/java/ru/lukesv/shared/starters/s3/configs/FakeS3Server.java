package ru.lukesv.shared.starters.s3.configs;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

/**
 * Фейковый сервер S3 для тестов.
 *
 * <p>Запоминает все полученные запросы и на любой запрос отвечает {@code 200 OK} с пустым телом.
 */
final class FakeS3Server implements AutoCloseable {
  // region Fields

  private final HttpServer httpServer;

  private final List<Request> requests = new CopyOnWriteArrayList<>();

  // endregion
  // region Constructors

  FakeS3Server() throws IOException {
    httpServer = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    httpServer.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    httpServer.createContext("/", this::handle);
    httpServer.start();
  }

  // endregion
  // region Public

  @Override
  public void close() {
    httpServer.stop(0);
  }

  // endregion
  // region Package private

  String getUrl() {
    InetSocketAddress address = httpServer.getAddress();
    return "http://" + address.getAddress().getHostAddress() + ":" + address.getPort();
  }

  /** Возвращает полученные запросы в порядке поступления. */
  List<Request> getRequests() {
    return List.copyOf(requests);
  }

  // endregion
  // region Private

  private void handle(HttpExchange exchange) throws IOException {
    try (exchange) {
      requests.add(
          new Request(
              exchange.getRequestMethod(),
              exchange.getRequestURI(),
              Map.copyOf(exchange.getRequestHeaders()),
              new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
      exchange.sendResponseHeaders(200, -1);
    }
  }

  // endregion
  // region Types

  /**
   * Полученный запрос.
   *
   * @param method HTTP-метод.
   * @param uri URI запроса.
   * @param headers Заголовки запроса. Имена заголовков приведены к виду {@code X-amz-date}.
   * @param body Тело запроса в UTF-8.
   */
  record Request(String method, URI uri, Map<String, List<String>> headers, String body) {

    /** Возвращает первое значение заголовка без учёта регистра имени, или null. */
    String header(String name) {
      return headers.entrySet().stream()
          .filter(entry -> entry.getKey().equalsIgnoreCase(name))
          .map(entry -> entry.getValue().getFirst())
          .findFirst()
          .orElse(null);
    }
  }

  // endregion
}
