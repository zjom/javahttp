package dev.zjom.http;

import static java.util.Collections.unmodifiableMap;
import static java.util.Objects.requireNonNull;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class HttpHeaders {

  /**
   * Returns an HTTP headers from the given map. The given map's key represents the header name, and
   * its value the list of string header values for that header name.
   *
   * @param headerMap the map containing the header names and values
   * @param filter a filter that can be used to inspect each header-name-and-value pair in the given
   *     map to determine if it should, or should not, be added to the to the HTTP headers
   * @return an HTTP headers instance containing the given headers
   * @throws NullPointerException if any of: {@code headerMap}, a key or value in the given map, or
   *     an entry in the map's value list, is {@code null}
   * @throws IllegalArgumentException if the given {@code headerMap} contains any two keys that are
   *     equal ( without regard to case ); or if the given map contains any key whose length, after
   *     trimming whitespaces, is {@code 0}
   */
  public static HttpHeaders of(Map<String, List<String>> headerMap) {
    requireNonNull(headerMap);
    return headersOf(headerMap);
  }

  /**
   * Returns an {@link Optional} containing the first header string value of the given named (and
   * possibly multi-valued) header. If the header is not present, then the returned {@code Optional}
   * is empty.
   *
   * @param name the header name
   * @return an {@code Optional<String>} containing the first named header string value, if present
   */
  public Optional<String> firstValue(String name) {
    return allValues(name).stream().findFirst();
  }

  /**
   * Returns this HTTP headers as a string.
   *
   * @return a string describing the HTTP headers
   */
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append(super.toString()).append(" { ");
    sb.append(map());
    sb.append(" }");
    return sb.toString();
  }

  /**
   * Tests this HTTP headers instance for equality with the given object.
   *
   * <p>If the given object is not an {@code HttpHeaders} then this method returns {@code false}.
   * Two HTTP headers are equal if each of their corresponding {@linkplain #map() maps} are equal.
   *
   * <p>This method satisfies the general contract of the {@link Object#equals(Object)
   * Object.equals} method.
   *
   * @param obj the object to which this object is to be compared
   * @return {@code true} if, and only if, the given object is an {@code HttpHeaders} that is equal
   *     to this HTTP headers
   */
  public final boolean equals(Object obj) {
    if (!(obj instanceof HttpHeaders)) return false;
    HttpHeaders that = (HttpHeaders) obj;
    return this.map().equals(that.map());
  }

  /**
   * Returns an unmodifiable List of all of the header string values of the given named header.
   * Always returns a List, which may be empty if the header is not present.
   *
   * @param name the header name
   * @return a List of headers string values
   */
  public List<String> allValues(String name) {
    requireNonNull(name);
    List<String> values = map().get(name.trim().toLowerCase(Locale.ROOT));
    return values != null ? values : List.of();
  }

  /**
   * Returns an unmodifiable multi Map view of this HttpHeaders.
   *
   * @return the Map
   */
  public Map<String, List<String>> map() {
    return headers;
  }

  // --

  // Returns a new HTTP headers after performing a structural copy and filtering.
  private static HttpHeaders headersOf(Map<String, List<String>> map) {
    Map<String, List<String>> m =
        map.entrySet().stream()
            .filter(entry -> !requireNonNull(entry.getKey()).trim().isEmpty())
            .collect(
                Collectors.toMap(
                    entry -> entry.getKey().trim().toLowerCase(),
                    entry ->
                        requireNonNull(entry.getValue()).stream()
                            .filter(v -> !requireNonNull(v).trim().isEmpty())
                            .toList(),
                    (existingValue, newValue) -> {
                      throw new IllegalArgumentException("duplicate key");
                    }));

    return m.isEmpty() ? NO_HEADERS : new HttpHeaders(unmodifiableMap(m));
  }

  private static final HttpHeaders NO_HEADERS = new HttpHeaders(Map.of());

  private final Map<String, List<String>> headers;

  private HttpHeaders(Map<String, List<String>> headers) {
    this.headers = headers;
  }
}
