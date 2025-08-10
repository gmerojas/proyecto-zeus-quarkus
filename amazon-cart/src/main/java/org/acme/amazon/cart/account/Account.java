package org.acme.amazon.cart.account;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Account {
    private String accountNumber;
    private String bank;
    private String bankName;
    private int order;
    private String holderName;
    private String status;
}
