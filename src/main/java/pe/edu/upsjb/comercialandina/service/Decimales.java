package pe.edu.upsjb.comercialandina.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class Decimales {
  private Decimales() {}

  static BigDecimal interno(BigDecimal n) {
    return n.setScale(12, RoundingMode.HALF_UP);
  }

  static BigDecimal moneda(BigDecimal n) {
    return n.setScale(2, RoundingMode.HALF_UP);
  }

  static BigDecimal promedio(BigDecimal valor, BigDecimal stock) {
    return valor.divide(stock, 12, RoundingMode.HALF_UP);
  }
}
