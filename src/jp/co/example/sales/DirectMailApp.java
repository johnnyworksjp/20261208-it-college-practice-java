package jp.co.example.sales;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import jp.co.example.sales.io.CustomerCsvReader;
import jp.co.example.sales.logic.TargetSelector;
import jp.co.example.sales.models.Customer;

public class DirectMailApp {
  public static void main(String[] args) {
    if (args.length > 1) {
      System.err.println("Usage: run.cmd [customer_list.csv]");
      System.exit(2);
      return;
    }

    List<Customer> customers;
    try {
      String csvPath = args.length == 0 ? "data/customer_list.csv" : args[0];
      customers = CustomerCsvReader.read(Path.of(csvPath));
    } catch (IOException | IllegalArgumentException e) {
      System.err.println("顧客CSVを読み込めませんでした: " + e.getMessage());
      System.exit(1);
      return;
    }

    List<String> targetIds = TargetSelector.selectTargets(customers);
    System.out.println("customerId");
    for (String id : targetIds) {
      System.out.println(escapeCsvField(id));
    }
  }

  private static String escapeCsvField(String value) {
    if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
      return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
  }
}
