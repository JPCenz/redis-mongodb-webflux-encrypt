package com.jpcenz.mongoredislogin.client.exchangerate;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TipoCambioProxy {
    private String fecha;
    private double compra;
    private double venta;

}
