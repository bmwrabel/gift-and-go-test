package com.example.gift_and_go_file_parser.model;

import com.opencsv.bean.CsvBindByPosition;
import com.opencsv.bean.CsvCustomBindByPosition;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EntryFile {

    @CsvBindByPosition(position = 0)
    @NotNull(message = "UUID is required")
    private String uuid;

    @CsvBindByPosition(position = 1)
    @NotBlank(message = "ID is required")
    @Pattern(regexp = "^\\d+X\\d+D\\d+$", message = "ID must follow pattern: numberXnumberDnumber (e.g., 1X1D14)")
    private String id;

    @CsvBindByPosition(position = 2)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[A-Za-z]+\\s+[A-Za-z]+$", message = "Name must contain first name and last name separated by space (e.g., Michael Jackson)")
    private String name;

    @CsvBindByPosition(position = 3)
    @NotBlank(message = "Likes is required")
    private String likes;

    @CsvBindByPosition(position = 4)
    @NotBlank(message = "Transport is required")
    private String transport;

    @CsvBindByPosition(position = 5)
    @NotNull(message = "Average Speed is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Average Speed must be greater than 0")
    @DecimalMax(value = "500.0", message = "Average Speed must be less than or equal to 500")
    private Double avgSpeed;

    @CsvCustomBindByPosition(position = 6, converter = CleanDouble.class)
    @NotNull(message = "Top Speed is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Top Speed must be greater than 0")
    @DecimalMax(value = "500.0", message = "Top Speed must be less than or equal to 500")
    private Double topSpeed;
}