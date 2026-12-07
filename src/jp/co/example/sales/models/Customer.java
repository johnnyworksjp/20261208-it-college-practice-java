package jp.co.example.sales.models;

import java.time.LocalDate;

/**
 * 顧客情報
 */
public class Customer {
  /** 顧客ID */
  private final String customerId;
  /** 氏名 */
  private final String name;
  /** 郵便番号 */
  private final String postalCode;
  /** 住所 */
  private final String address;
  /** 生年月日 */
  private final LocalDate birthDate;
  /** 最終購入日 */
  private final LocalDate lastPurchaseDate;
  /** 配信可否設定 (true: 可能, false: 停止) */
  private final boolean sendPermission;
  /** 会員ステータス (0: 有効, 1: 休眠中, 9: 退会) */
  private final int memberStatus;

  public Customer(String customerId, String name, String postalCode, String address,
                  LocalDate birthDate, LocalDate lastPurchaseDate,
                  boolean sendPermission, int memberStatus) {
    this.customerId = customerId;
    this.name = name;
    this.postalCode = postalCode;
    this.address = address;
    this.birthDate = birthDate;
    this.lastPurchaseDate = lastPurchaseDate;
    this.sendPermission = sendPermission;
    this.memberStatus = memberStatus;
  }

  public String getCustomerId() { return customerId; }
  public String getName() { return name; }
  public String getPostalCode() { return postalCode; }
  public String getAddress() { return address; }
  public LocalDate getBirthDate() { return birthDate; }
  public LocalDate getLastPurchaseDate() { return lastPurchaseDate; }
  public boolean getSendPermission() { return sendPermission; }
  public int getMemberStatus() { return memberStatus; }
}
