package com.campusmart.campus_mart.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.Transaction;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.TransactionRepository;
import com.campusmart.campus_mart.repository.UserRepository;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ListingRepository listingRepository;

    public Transaction createTransaction(Long buyerId, Long listingId) {
        @SuppressWarnings("null")
        Optional<User> buyer = userRepository.findById(buyerId);
        @SuppressWarnings("null")
        Optional<Listing> listing = listingRepository.findById(listingId);

        if (buyer.isEmpty() || listing.isEmpty()) {
            return null;
        }

        User seller = listing.get().getUser();
        if (seller == null) {
            return null;
        }

        Transaction transaction = new Transaction();
        transaction.setBuyer(buyer.get());
        transaction.setSeller(seller);
        transaction.setListing(listing.get());
        transaction.setAmount(listing.get().getPrice() != null ? listing.get().getPrice() : 0.0);
        transaction.setStatus("PENDING");
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    public List<Transaction> getBuyerTransactions(Long buyerId) {
        @SuppressWarnings("null")
        Optional<User> buyer = userRepository.findById(buyerId);
        if (buyer.isEmpty()) {
            return List.of();
        }
        return transactionRepository.findByBuyer(buyer.get());
    }

    public List<Transaction> getSellerTransactions(Long sellerId) {
        @SuppressWarnings("null")
        Optional<User> seller = userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            return List.of();
        }
        return transactionRepository.findBySeller(seller.get());
    }

    public Optional<Transaction> getTransaction(Long id) {
        @SuppressWarnings("null")
        Optional<Transaction> result = transactionRepository.findById(id);
        return result;
    }

    public Transaction updateTransactionStatus(Long id, String status) {
        @SuppressWarnings("null")
        Optional<Transaction> transaction = transactionRepository.findById(id);
        if (transaction.isEmpty()) {
            return null;
        }

        Transaction trans = transaction.get();
        trans.setStatus(status);

        return transactionRepository.save(trans);
    }

    public void cancelTransaction(Long id) {
        @SuppressWarnings("null")
        Optional<Transaction> transaction = transactionRepository.findById(id);
        if (transaction.isPresent()) {
            Transaction trans = transaction.get();
            trans.setStatus("CANCELLED");
            transactionRepository.save(trans);
        }
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
