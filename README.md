# Gift and Go File Parser

A Spring Boot application for parsing and validating pipe-delimited CSV files uploaded via REST API. The main functionality is to find the record with the highest top speed from uploaded CSV files.

## Quick Start

### Build and Run

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run tests
./gradlew test
```

The application starts on port 8080 by default.


### Validation Rules

Each CSV record is validated against the following rules:

### 1. **uuid** (position 0)
- `@NotNull` - UUID is required

### 2. **id** (position 1)
- `@NotBlank` - ID is required
- `@Pattern(regexp = "^\\d+X\\d+D\\d+$")` - ID must follow pattern: numberXnumberDnumber (e.g., 1X1D14)

### 3. **name** (position 2)
- `@NotBlank` - Name is required
- `@Size(min = 2, max = 100)` - Name must be between 2 and 100 characters
- `@Pattern(regexp = "^[A-Za-z]+\\s+[A-Za-z]+$")` - Name must contain first name and last name separated by space (e.g., Michael Jackson)

### 4. **likes** (position 3)
- `@NotBlank` - Likes is required

### 5. **transport** (position 4)
- `@NotBlank` - Transport is required

### 6. **avgSpeed** (position 5, Double)
- `@NotNull` - Average Speed is required
- `@DecimalMin(value = "0.0", inclusive = false)` - Must be greater than 0
- `@DecimalMax(value = "500.0")` - Must be less than or equal to 500

### 7. **topSpeed** (position 6, Double)
- `@NotNull` - Top Speed is required
- `@DecimalMin(value = "0.0", inclusive = false)` - Must be greater than 0
- `@DecimalMax(value = "500.0")` - Must be less than or equal to 500
- `@CsvCustomBindByPosition(converter = CleanDouble.class)` - Uses custom converter for parsing


Validation can be toggled via the `csv.validation.enabled` property in `application.properties`.

## Known Limitations and Future Improvements

### Validation Error Reporting

**Current State**: When CSV validation fails, the application throws a `ComplexValidationException` that includes all validation errors. However, the error messages could be improved by including, 
for example, the line number for invalid records in the original CSV file
