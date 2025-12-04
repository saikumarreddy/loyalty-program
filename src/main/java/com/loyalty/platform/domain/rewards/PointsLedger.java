package com.loyalty.platform.domain.rewards;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "points_ledger")
@CompoundIndex(name = "customer_date_idx", def = "{'customerId': 1, 'lastModifiedAt': -1}")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsLedger {

    @Id
    private String id;

    @Indexed(unique = true)
    private String customerId;

    private Double currentBalance;

    private Double lifetimeEarned;

    private Double lifetimeRedeemed;

    private Double lifetimeExpired;

    @Builder.Default
    private List<PointsTransaction> transactions = new ArrayList<>();

    @LastModifiedDate
    private LocalDateTime lastModifiedAt;

    public void addTransaction(PointsTransaction transaction) {
        if (this.transactions == null) {
            this.transactions = new ArrayList<>();
        }
        this.transactions.add(transaction);
    }
}
