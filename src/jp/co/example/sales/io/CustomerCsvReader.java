package jp.co.example.sales.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import jp.co.example.sales.models.Customer;

public final class CustomerCsvReader {
  private static final Charset WINDOWS_31J = Charset.forName("windows-31j");
  private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
  private static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("uuuu/M/d", Locale.ROOT)
      .withResolverStyle(ResolverStyle.STRICT);
  private static final List<String> JAPANESE_HEADER = List.of(
      "顧客ID", "氏名", "郵便番号", "住所", "生年月日", "最終購入日", "DM配信可否", "会員ステータス");
  private static final List<String> ENGLISH_HEADER = List.of(
      "customerId", "name", "postalCode", "address", "birthDate", "lastPurchaseDate",
      "dmPermission", "memberStatus");

  private CustomerCsvReader() {}

  public static List<Customer> read(Path path) throws IOException {
    List<Customer> customers = new ArrayList<>();
    int recordNumber = 1;
    try (PushbackInputStream input = new PushbackInputStream(Files.newInputStream(path), UTF8_BOM.length);
        Reader reader = new BufferedReader(new InputStreamReader(input, detectCharset(input).newDecoder()))) {
      List<String> header = readRecord(reader);
      if (!JAPANESE_HEADER.equals(header) && !ENGLISH_HEADER.equals(header)) {
        throw new IllegalArgumentException("ヘッダーは次の列順にしてください: " + String.join(",", JAPANESE_HEADER));
      }

      recordNumber++;
      List<String> fields;
      while ((fields = readRecord(reader)) != null) {
        customers.add(toCustomer(fields));
        recordNumber++;
      }
    } catch (CharacterCodingException e) {
      throw new IOException("CSVをBOM付きUTF-8またはShift_JIS（Windows-31J／CP932）で保存してください。", e);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("CSVの" + recordNumber + "番目のレコード: " + e.getMessage(), e);
    }
    return customers;
  }

  private static Charset detectCharset(PushbackInputStream input) throws IOException {
    byte[] prefix = input.readNBytes(UTF8_BOM.length);
    if (Arrays.equals(prefix, UTF8_BOM)) {
      return StandardCharsets.UTF_8;
    }
    input.unread(prefix);
    return WINDOWS_31J;
  }

  private static Customer toCustomer(List<String> fields) {
    if (fields.size() != JAPANESE_HEADER.size()) {
      throw new IllegalArgumentException("列の数は" + JAPANESE_HEADER.size() + "列にしてください。");
    }
    String customerId = fields.get(0);
    if (customerId.isBlank()) {
      throw new IllegalArgumentException("customerIdを入力してください。");
    }

    LocalDate birthDate = parseDate(fields.get(4), "生年月日");
    LocalDate lastPurchaseDate = parseDate(fields.get(5), "最終購入日");
    boolean sendPermission = switch (fields.get(6).strip().toLowerCase(Locale.ROOT)) {
      case "可能", "true" -> true;
      case "停止", "false" -> false;
      default -> throw new IllegalArgumentException("DM配信可否は可能、停止、true、falseのいずれかを指定してください。");
    };
    int memberStatus = switch (fields.get(7).strip()) {
      case "有効", "0" -> 0;
      case "休眠", "1" -> 1;
      case "退会", "9" -> 9;
      default -> throw new IllegalArgumentException("会員ステータスは有効（0）、休眠（1）、退会（9）のいずれかを指定してください。");
    };

    return new Customer(customerId, fields.get(1), fields.get(2), fields.get(3),
        birthDate, lastPurchaseDate, sendPermission, memberStatus);
  }

  private static LocalDate parseDate(String value, String column) {
    if (value.isBlank()) {
      return null;
    }
    try {
      String date = value.strip();
      DateTimeFormatter format = date.contains("/") ? SLASH_DATE : DateTimeFormatter.ISO_LOCAL_DATE;
      return LocalDate.parse(date, format);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException(column + "は実在する日付をyyyy/MM/ddまたはyyyy-MM-dd形式で指定してください。", e);
    }
  }

  private static List<String> readRecord(Reader reader) throws IOException {
    int next = reader.read();
    while (next == '\r' || next == '\n') {
      next = reader.read();
    }
    if (next == -1) {
      return null;
    }

    List<String> fields = new ArrayList<>();
    while (true) {
      StringBuilder value = new StringBuilder();
      if (next == '"') {
        next = readQuotedField(reader, value);
      } else {
        while (next != -1 && next != ',' && next != '\r' && next != '\n') {
          if (next == '"') {
            throw new IllegalArgumentException("二重引用符で囲む場合は、列の先頭から囲んでください。");
          }
          value.append((char) next);
          next = reader.read();
        }
      }
      fields.add(value.toString());

      if (next == -1 || next == '\r' || next == '\n') {
        return fields;
      }
      if (next != ',') {
        throw new IllegalArgumentException("閉じ二重引用符の後にはカンマか改行を入れてください。");
      }
      next = reader.read();
    }
  }

  private static int readQuotedField(Reader reader, StringBuilder value) throws IOException {
    int next;
    while ((next = reader.read()) != -1) {
      if (next == '"') {
        next = reader.read();
        if (next != '"') {
          return next;
        }
      }
      value.append((char) next);
    }
    throw new IllegalArgumentException("二重引用符が閉じられていません。");
  }
}
