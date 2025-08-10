package org.acme.amazon.cart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private String status;
    private String message;
    private T data;
    private Error error;

    public ApiResponse(String status,String message, Error error){
        this.status = status;
        this.message = message;
        this.error = error;
    }

    public ApiResponse(String status,String message, T data){
        this.status = status;
        this.message = message;
        this.data = data;
    }
}
