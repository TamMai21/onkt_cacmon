package entity;

import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ToString
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Product {
    String productID;
    String productName;
    String unit;
    double unitPrice;
    int unitsInStock;
    Supplier supplier;
}
