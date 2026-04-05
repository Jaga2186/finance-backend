package com.finance.backend.dto.response;

import com.finance.backend.entity.enums.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTotal {

    private Category category;
    private BigDecimal totalAmount;
    private long count;
}
