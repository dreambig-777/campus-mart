package com.campusmart.campus_mart.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campusmart.campus_mart.dto.TransactionRequest;
import com.campusmart.campus_mart.dto.TransactionResponse;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.Transaction;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.TransactionRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;

    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
            transaction.getId(),
            transaction.getListing().getId(),
            transaction.getListing().getTitle(),
            transaction.getBuyer().getId(),
            transaction.getBuyer().getName(),
            transaction.getSeller().getId(),
            transaction.getSeller().getName(),
            transaction.getAmount(),
            transaction.getStatus(),
            transaction.getPaymentMethod(),
            transaction.getCreatedAt()
        );
    }

    @PostMapping("/{buyerId}")
    @SuppressWarnings("null")
    public ResponseEntity<TransactionResponse> createTransaction(
            @PathVariable Long buyerId,
            @RequestBody TransactionRequest request) {
        try {
            User buyer = userRepository.findById(buyerId).orElse(null);
            Listing listing = listingRepository.findById(request.listingId()).orElse(null);

            if (buyer == null || listing == null) {
                return ResponseEntity.badRequest().build();
            }

            User seller = listing.getUser();

            Transaction transaction = new Transaction();
            transaction.setBuyer(buyer);
            transaction.setSeller(seller);
            transaction.setListing(listing);
            transaction.setAmount(listing.getPrice() != null ? listing.getPrice() : 0.0);
            transaction.setStatus("PENDING");
            transaction.setPaymentMethod(request.paymentMethod());
            transaction.setCreatedAt(LocalDateTime.now());

            Transaction savedTransaction = transactionRepository.save(transaction);

            return ResponseEntity.ok(mapToResponse(savedTransaction));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/buyer/{buyerId}")
    @SuppressWarnings("null")
    public ResponseEntity<List<TransactionResponse>> getBuyerTransactions(@PathVariable Long buyerId) {
        try {
            User buyer = userRepository.findById(buyerId).orElse(null);
            if (buyer == null) return ResponseEntity.notFound().build();

            List<Transaction> transactions = transactionRepository.findByBuyer(buyer);
            List<TransactionResponse> responses = transactions.stream()
                .map(this::mapToResponse)
                .toList();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/seller/{sellerId}")
    @SuppressWarnings("null")
    public ResponseEntity<List<TransactionResponse>> getSellerTransactions(@PathVariable Long sellerId) {
        try {
            User seller = userRepository.findById(sellerId).orElse(null);
            if (seller == null) return ResponseEntity.notFound().build();

            List<Transaction> transactions = transactionRepository.findBySeller(seller);
            List<TransactionResponse> responses = transactions.stream()
                .map(this::mapToResponse)
                .toList();
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{id}/confirm")
    @SuppressWarnings("null")
    public ResponseEntity<TransactionResponse> confirmTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionRepository.findById(id).orElse(null);
            if (transaction == null) return ResponseEntity.notFound().build();

            transaction.setStatus("CONFIRMED");
            Transaction updated = transactionRepository.save(transaction);

            return ResponseEntity.ok(mapToResponse(updated));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{id}/ship")
    @SuppressWarnings("null")
    public ResponseEntity<TransactionResponse> shipTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionRepository.findById(id).orElse(null);
            if (transaction == null) return ResponseEntity.notFound().build();

            transaction.setStatus("SHIPPED");
            Transaction updated = transactionRepository.save(transaction);

            return ResponseEntity.ok(mapToResponse(updated));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{id}/deliver")
    @SuppressWarnings("null")
    public ResponseEntity<TransactionResponse> deliverTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionRepository.findById(id).orElse(null);
            if (transaction == null) return ResponseEntity.notFound().build();

            transaction.setStatus("DELIVERED");
            Transaction updated = transactionRepository.save(transaction);

            return ResponseEntity.ok(mapToResponse(updated));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/{id}/cancel")
    @SuppressWarnings("null")
    public ResponseEntity<Void> cancelTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionRepository.findById(id).orElse(null);
            if (transaction == null) return ResponseEntity.notFound().build();

            transaction.setStatus("CANCELLED");
            transactionRepository.save(transaction);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionRepository.findById(id).orElse(null);
            if (transaction == null) return ResponseEntity.notFound().build();

            return ResponseEntity.ok(mapToResponse(transaction));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
