package com.scaler.backendcapstoneproject.dtos;

import lombok.Getter;
import java.io.Serial;
import java.io.Serializable;
import lombok.Setter;

@Getter
@Setter
public class CategoryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
}
