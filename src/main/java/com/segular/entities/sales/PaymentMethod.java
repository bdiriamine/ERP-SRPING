package com.segular.entities.sales;

import com.segular.entities.core.User;
import com.segular.entities.sales.Interfaces.PaymentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.YearMonth;

@Entity
@Table(name = "payment_methods")
@Data // ✅ يولد Getter + Setter + toString + equals + hashCode
@Builder // ✅ يسمح باستخدام نمط Builder
@NoArgsConstructor // ✅ يولد Constructor بدون معاملات
@AllArgsConstructor // ✅ يولد Constructor بكل الحقول
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TYPE of payment method
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Type de paiement obligatoire")
    private PaymentType type;

    // PAYMENT INSTRUMENT details
    @Size(max = 20, message = "Numéro de carte trop long")
    private String cardNumber;

    @Size(max = 100, message = "Nom du titulaire trop long")
    private String cardHolderName;

    private YearMonth expiryDate;

    @Email(message = "Email PayPal invalide")
    private String paypalEmail;

    @Size(max = 50, message = "Numéro de compte bancaire trop long")
    private String bankAccount;

    // CONFIGURATION
    @Column(name = "is_default")
    private boolean isDefault = false;

    @Column(name = "is_active")
    private boolean isActive = true;

    // RELATIONSHIP - Who owns this payment method
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}