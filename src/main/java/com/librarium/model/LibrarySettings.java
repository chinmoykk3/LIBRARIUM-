package com.librarium.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Entity
@Table(name = "settings")
public class LibrarySettings {

    @Id
    private Long id = 1L;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String libraryName = "Librarium";

    @Column(length = 150)
    private String libraryEmail = "contact@librarium.local";

    @Column(length = 40)
    private String libraryPhone = "+91 98765 43210";

    @Column(length = 300)
    private String libraryAddress = "Central Knowledge Wing, Academic Campus";

    @Min(1)
    @Column(nullable = false)
    private Integer borrowDays = 7;

    @Min(0)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal finePerDay = BigDecimal.valueOf(5);

    @Min(1)
    @Column(nullable = false)
    private Integer maxBooksPerMember = 3;

    @Column(nullable = false, length = 10)
    private String currencySymbol = "₹";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibraryName() { return libraryName; }
    public void setLibraryName(String libraryName) { this.libraryName = libraryName; }

    public String getLibraryEmail() { return libraryEmail; }
    public void setLibraryEmail(String libraryEmail) { this.libraryEmail = libraryEmail; }

    public String getLibraryPhone() { return libraryPhone; }
    public void setLibraryPhone(String libraryPhone) { this.libraryPhone = libraryPhone; }

    public String getLibraryAddress() { return libraryAddress; }
    public void setLibraryAddress(String libraryAddress) { this.libraryAddress = libraryAddress; }

    public Integer getBorrowDays() { return borrowDays; }
    public void setBorrowDays(Integer borrowDays) { this.borrowDays = borrowDays; }

    public BigDecimal getFinePerDay() { return finePerDay; }
    public void setFinePerDay(BigDecimal finePerDay) { this.finePerDay = finePerDay; }

    public Integer getMaxBooksPerMember() { return maxBooksPerMember; }
    public void setMaxBooksPerMember(Integer maxBooksPerMember) { this.maxBooksPerMember = maxBooksPerMember; }

    public String getCurrencySymbol() { return currencySymbol; }
    public void setCurrencySymbol(String currencySymbol) { this.currencySymbol = currencySymbol; }
}
